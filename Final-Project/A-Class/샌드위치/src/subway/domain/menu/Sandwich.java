package subway.domain.menu;

import subway.domain.menu.ingredient.Ingredient;
import subway.domain.menu.ingredient.IngredientType;
import subway.exception.InvalidCustomizationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 고객이 커스터마이징한 샌드위치 한 개.
 * 선택한 재료 목록은 외부에서 직접 수정할 수 없고,
 * addIngredient()를 통해서만 규칙(최대 개수, 중복 금지)을 지키며 추가된다 (은닉성).
 * 가격은 기본 가격 + 각 재료가 스스로 알고 있는 추가 요금의 합이다.
 */
public class Sandwich implements MenuItem {

    private final SandwichMenu menu;
    private final SandwichSize size;
    private final Map<IngredientType, List<Ingredient>> selections = new EnumMap<>(IngredientType.class);
    private final Map<IngredientType, List<Ingredient>> allOptions = new EnumMap<>(IngredientType.class);
    private boolean toasted;

    /**
     * exclusionBase: 빌지에 "제외"로 표시할 단계의 전체 재료 목록 (예: 야채 전부).
     * 고객이 고른 것 외의 나머지를 계산하는 기준으로만 쓰며, 처음부터 들어가 있지는 않다.
     */
    public Sandwich(SandwichMenu menu, SandwichSize size, List<Ingredient> exclusionBase) {
        this.menu = menu;
        this.size = size;
        for (IngredientType type : IngredientType.values()) {
            selections.put(type, new ArrayList<>());
            allOptions.put(type, new ArrayList<>());
        }
        for (Ingredient ingredient : exclusionBase) {
            if (!ingredient.getType().showsExcludedOnTicket()) {
                throw new IllegalArgumentException(ingredient.getName() + "은(는) 제외 표시 대상 재료가 아닙니다.");
            }
            allOptions.get(ingredient.getType()).add(ingredient);
        }
    }

    public void addIngredient(Ingredient ingredient) {
        IngredientType type = ingredient.getType();
        List<Ingredient> list = selections.get(type);
        if (list.contains(ingredient)) {
            throw new InvalidCustomizationException(ingredient.getName() + "은(는) 이미 선택했습니다.");
        }
        if (list.size() >= type.getMaxCount()) {
            throw new InvalidCustomizationException(
                    type.getLabel() + "은(는) 최대 " + type.getMaxCount() + "개까지 선택할 수 있습니다.");
        }
        list.add(ingredient);
    }

    /** 이 재료가 이 샌드위치 메뉴의 썹픽인가 (메뉴에게 물어본다) */
    public boolean isRecommended(Ingredient ingredient) {
        return menu.isRecommended(ingredient);
    }

    public void clearIngredients(IngredientType type) {
        selections.get(type).clear();
    }

    /** 전체 재료 중 고객이 고르지 않은 것 (빌지의 "OO 제외") */
    public List<Ingredient> getExcludedIngredients(IngredientType type) {
        List<Ingredient> selected = selections.get(type);
        return allOptions.get(type).stream().filter(i -> !selected.contains(i)).toList();
    }

    public List<Ingredient> getIngredients(IngredientType type) {
        return Collections.unmodifiableList(selections.get(type));
    }

    public void setToasted(boolean toasted) {
        this.toasted = toasted;
    }

    /** 한 단계의 규칙 검사 (필수 단계 미선택 등) */
    public void validate(IngredientType type) {
        if (type.isRequired() && selections.get(type).isEmpty()) {
            throw new InvalidCustomizationException(type.getLabel() + "은(는) 반드시 선택해야 합니다.");
        }
    }

    @Override
    public void validate() {
        for (IngredientType type : IngredientType.values()) {
            validate(type);
        }
    }

    @Override
    public String getName() {
        return menu.getName() + " (" + size.getLabel() + ")";
    }

    @Override
    public int getPrice() {
        int extra = selections.values().stream()
                .flatMap(List::stream)
                .mapToInt(Ingredient::getExtraPrice)
                .sum();
        return menu.getPrice(size) + extra;
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>();
        lines.add("기본 재료: " + String.join(", ", menu.getFillings()));
        for (IngredientType type : IngredientType.values()) {
            List<Ingredient> list = selections.get(type);
            if (!list.isEmpty()) {
                String names = list.stream().map(Ingredient::toString).collect(Collectors.joining(", "));
                lines.add(type.getLabel() + ": " + names);
            }
        }
        lines.add("토스팅: " + (toasted ? "예" : "아니오"));
        return lines;
    }

    @Override
    public List<String> getTicketLines() {
        List<String> lines = getTicketBody();
        lines.add("세트 선택 : 단품");
        return lines;
    }

    /** 세트 여부를 뺀 빌지 본문. SetMenu가 재사용한다. */
    List<String> getTicketBody() {
        List<String> lines = new ArrayList<>();
        lines.add(getName());
        lines.add(ticketLine(IngredientType.BREAD));
        lines.add(ticketLine(IngredientType.CHEESE));
        lines.add("토스팅 : " + (toasted ? "토스팅" : "토스팅 안함"));
        lines.add(ticketLine(IngredientType.SAUCE));
        lines.add(ticketLine(IngredientType.VEGETABLE));
        if (!selections.get(IngredientType.TOPPING).isEmpty()) {
            lines.add(ticketLine(IngredientType.TOPPING));
        }
        return lines;
    }

    private String ticketLine(IngredientType type) {
        String prefix = type.getLabel() + " 선택 : ";
        List<Ingredient> selected = selections.get(type);
        if (selected.isEmpty()) {
            return prefix + type.getNoneLabel();
        }
        if (type.showsExcludedOnTicket()) {
            List<Ingredient> excluded = getExcludedIngredients(type);
            if (excluded.isEmpty()) {
                return prefix + type.getLabel() + " 전부";
            }
            return prefix + excluded.stream().map(i -> i.getName() + " 제외").collect(Collectors.joining(" / "));
        }
        return prefix + selected.stream().map(Ingredient::getName).collect(Collectors.joining(" / "));
    }
}

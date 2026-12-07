package subway.domain.menu;

import subway.domain.menu.ingredient.Ingredient;
import subway.domain.menu.ingredient.IngredientType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 메뉴판. 판매 중인 샌드위치·재료·사이드 목록을 보관하고 조회한다.
 * 어떤 메뉴를 얼마에 파는지(데이터)는 DemoData가 정하고, 이 클래스는 보관·조회 규칙만 맡는다 (단일 책임).
 */
public class MenuCatalog {

    private final List<SandwichMenu> sandwichMenus = new ArrayList<>();
    private final Map<IngredientType, List<Ingredient>> ingredients = new EnumMap<>(IngredientType.class);
    private final List<Drink> drinks = new ArrayList<>();
    private final List<SetSideItem> setSides = new ArrayList<>();

    public MenuCatalog() {
        for (IngredientType type : IngredientType.values()) {
            ingredients.put(type, new ArrayList<>());
        }
    }

    public void addSandwichMenu(SandwichMenu menu) {
        sandwichMenus.add(menu);
    }

    public void addIngredient(Ingredient ingredient) {
        ingredients.get(ingredient.getType()).add(ingredient);
    }

    public void addDrink(Drink drink) {
        drinks.add(drink);
    }

    public void addSetSide(SetSideItem side) {
        setSides.add(side);
    }

    public List<SandwichMenu> getSandwichMenus() {
        return List.copyOf(sandwichMenus);
    }

    public List<Ingredient> getIngredients(IngredientType type) {
        return List.copyOf(ingredients.get(type));
    }

    /** 빌지에 "제외"로 표시할 단계의 전체 재료 (예: 야채 전부). 고객이 안 고른 것을 계산하는 기준. */
    public List<Ingredient> getExclusionBaseIngredients() {
        List<Ingredient> result = new ArrayList<>();
        for (IngredientType type : IngredientType.values()) {
            if (type.showsExcludedOnTicket()) {
                result.addAll(ingredients.get(type));
            }
        }
        return result;
    }

    public List<Drink> getDrinks() {
        return List.copyOf(drinks);
    }

    /** 특정 세트에 들어갈 수 있는 사이드 목록 (예: 쿠키 세트 → 쿠키들) */
    public List<SetSideItem> getSetSides(SetType type) {
        return setSides.stream().filter(s -> s.getSetType() == type).toList();
    }

    /** 단품으로 살 수 있는 모든 사이드 (음료 + 쿠키·웨지감자·칩) */
    public List<SideItem> getSideItems() {
        List<SideItem> all = new ArrayList<>(drinks);
        all.addAll(setSides);
        return all;
    }

    /** 썹픽에 적은 재료 이름이 메뉴판에 실제로 있는지 검사 (오타 방지) */
    public void validateRecommendations() {
        for (SandwichMenu menu : sandwichMenus) {
            for (IngredientType type : IngredientType.values()) {
                for (String name : menu.getRecommendedNames(type)) {
                    boolean exists = ingredients.get(type).stream().anyMatch(i -> i.getName().equals(name));
                    if (!exists) {
                        throw new IllegalStateException(
                                menu.getName() + "의 썹픽 '" + name + "'이(가) " + type.getLabel() + " 목록에 없습니다.");
                    }
                }
            }
        }
    }
}

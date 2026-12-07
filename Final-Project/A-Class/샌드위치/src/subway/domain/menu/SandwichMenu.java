package subway.domain.menu;

import subway.domain.menu.ingredient.Ingredient;
import subway.domain.menu.ingredient.IngredientType;

import java.io.Serializable;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 메뉴판에 있는 샌드위치 종류 (이탈리안 BMT 등), 기본으로 들어가는 재료, 크기별 기본 가격,
 * 그리고 이 메뉴에 어울리는 추천 재료(썹픽).
 * 썹픽은 메뉴마다 다르므로 각 메뉴 객체가 스스로 알고 있다.
 */
public class SandwichMenu implements Serializable {

    private final String name;
    private final List<String> fillings;
    private final int price15;
    private final int price30;
    private final Map<IngredientType, Set<String>> recommendations = new EnumMap<>(IngredientType.class);

    public SandwichMenu(String name, List<String> fillings, int price15, int price30) {
        if (price15 <= 0 || price30 <= price15) {
            throw new IllegalArgumentException("가격 설정이 올바르지 않습니다: " + name);
        }
        this.name = name;
        this.fillings = List.copyOf(fillings);
        this.price15 = price15;
        this.price30 = price30;
    }

    /** 썹픽 등록. 메뉴판을 만들 때 이어서 호출할 수 있도록 자기 자신을 돌려준다. */
    public SandwichMenu recommend(IngredientType type, String... ingredientNames) {
        recommendations.computeIfAbsent(type, t -> new LinkedHashSet<>()).addAll(List.of(ingredientNames));
        return this;
    }

    /** 이 재료가 이 메뉴의 썹픽인가 */
    public boolean isRecommended(Ingredient ingredient) {
        return getRecommendedNames(ingredient.getType()).contains(ingredient.getName());
    }

    public Set<String> getRecommendedNames(IngredientType type) {
        return Set.copyOf(recommendations.getOrDefault(type, Set.of()));
    }

    public int getPrice(SandwichSize size) {
        return size == SandwichSize.CM15 ? price15 : price30;
    }

    public String getName() {
        return name;
    }

    public List<String> getFillings() {
        return fillings;
    }
}

package subway;

import subway.domain.menu.Drink;
import subway.domain.menu.MenuCatalog;
import subway.domain.menu.Sandwich;
import subway.domain.menu.SandwichMenu;
import subway.domain.menu.SandwichSize;
import subway.domain.menu.SetSideItem;
import subway.domain.menu.SetType;
import subway.domain.menu.ingredient.Ingredient;
import subway.domain.menu.ingredient.IngredientType;

/** 테스트에서 공통으로 쓰는 메뉴·재료 준비 도구 */
public final class Fixtures {

    public static final MenuCatalog CATALOG = DemoData.menu();

    private Fixtures() {
    }

    public static SandwichMenu menu(String name) {
        return CATALOG.getSandwichMenus().stream()
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    public static Ingredient ingredient(IngredientType type, String name) {
        return CATALOG.getIngredients(type).stream()
                .filter(i -> i.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    public static Drink drink(String name) {
        return CATALOG.getDrinks().stream().filter(d -> d.getName().equals(name)).findFirst().orElseThrow();
    }

    public static SetSideItem setSide(SetType type, String name) {
        return CATALOG.getSetSides(type).stream().filter(s -> s.getName().equals(name)).findFirst().orElseThrow();
    }

    /** 아무 재료도 고르지 않은 샌드위치 */
    public static Sandwich emptySandwich(String menuName, SandwichSize size) {
        return new Sandwich(menu(menuName), size, CATALOG.getExclusionBaseIngredients());
    }

    /** 빵만 고른, 주문 가능한 이탈리안 BMT 15cm */
    public static Sandwich bmtWithBread() {
        Sandwich sandwich = emptySandwich("이탈리안 BMT", SandwichSize.CM15);
        sandwich.addIngredient(ingredient(IngredientType.BREAD, "화이트"));
        return sandwich;
    }
}

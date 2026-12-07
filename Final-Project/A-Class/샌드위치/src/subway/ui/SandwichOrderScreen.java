package subway.ui;

import subway.domain.menu.Drink;
import subway.domain.menu.MenuCatalog;
import subway.domain.menu.MenuItem;
import subway.domain.menu.Sandwich;
import subway.domain.menu.SandwichMenu;
import subway.domain.menu.SandwichSize;
import subway.domain.menu.SetMenu;
import subway.domain.menu.SetSideItem;
import subway.domain.menu.SetType;
import subway.domain.menu.SideItem;
import subway.domain.menu.ingredient.Ingredient;
import subway.domain.menu.ingredient.IngredientType;
import subway.domain.order.Cart;
import subway.exception.InvalidCustomizationException;
import subway.util.Money;

import java.util.List;
import java.util.function.Function;

/** 샌드위치 주문 화면: 메뉴 → 크기 → 재료 단계별 선택(썹픽 표시) → 토스팅 → 세트 변경 → 장바구니 */
class SandwichOrderScreen implements Screen {

    private final ConsoleInput input;
    private final MenuCatalog catalog;
    private final Cart cart;

    SandwichOrderScreen(ConsoleInput input, MenuCatalog catalog, Cart cart) {
        this.input = input;
        this.catalog = catalog;
        this.cart = cart;
    }

    @Override
    public String title() {
        return "샌드위치 주문";
    }

    @Override
    public void show() {
        Sandwich sandwich = customizeSandwich();
        if (sandwich == null) {
            return;
        }
        MenuItem item = offerSetUpgrade(sandwich);
        cart.add(item);
        System.out.println("✔ 장바구니에 담았습니다: " + item.getName() + " " + Money.format(item.getPrice()));
    }

    private Sandwich customizeSandwich() {
        List<SandwichMenu> menus = catalog.getSandwichMenus();
        System.out.println("\n[샌드위치 선택]");
        for (int i = 0; i < menus.size(); i++) {
            SandwichMenu m = menus.get(i);
            System.out.printf("%d. %s (%s) - 15cm %s / 30cm %s%n", i + 1, m.getName(),
                    String.join(", ", m.getFillings()),
                    Money.format(m.getPrice(SandwichSize.CM15)), Money.format(m.getPrice(SandwichSize.CM30)));
        }
        System.out.println("0. 취소");
        int menuChoice = input.readInt("> ", 0, menus.size());
        if (menuChoice == 0) {
            return null;
        }

        SandwichSize[] sizes = SandwichSize.values();
        System.out.println("\n[크기 선택]");
        for (int i = 0; i < sizes.length; i++) {
            System.out.println((i + 1) + ". " + sizes[i].getLabel());
        }
        SandwichSize size = sizes[input.readInt("> ", 1, sizes.length) - 1];

        Sandwich sandwich = new Sandwich(menus.get(menuChoice - 1), size, catalog.getExclusionBaseIngredients());
        // 단계가 추가되어도 이 반복문은 수정할 필요가 없다 (IngredientType 순서대로 진행)
        for (IngredientType type : IngredientType.values()) {
            selectIngredients(sandwich, type);
        }
        sandwich.setToasted(input.readYesNo("토스팅 하시겠습니까?"));
        return sandwich;
    }

    private void selectIngredients(Sandwich sandwich, IngredientType type) {
        List<Ingredient> options = catalog.getIngredients(type);
        System.out.println("\n[" + type.getLabel() + " 선택] (" + type.getRuleDescription() + ")");
        for (int i = 0; i < options.size(); i++) {
            Ingredient option = options.get(i);
            String pick = sandwich.isRecommended(option) ? " (썹픽)" : "";
            System.out.println((i + 1) + ". " + option + pick);
        }

        while (true) {
            sandwich.clearIngredients(type);
            List<Integer> picks;
            if (type.getMaxCount() == 1) {
                int min = type.isRequired() ? 1 : 0;
                if (!type.isRequired()) {
                    System.out.println("0. 선택 안 함");
                }
                int pick = input.readInt("> ", min, options.size());
                picks = pick == 0 ? List.of() : List.of(pick);
            } else {
                picks = input.readNumbers("번호 입력 (쉼표로 구분, 엔터 = 선택 안 함) > ", 1, options.size());
            }

            try {
                for (int pick : picks) {
                    sandwich.addIngredient(options.get(pick - 1));
                }
                sandwich.validate(type);
                return;
            } catch (InvalidCustomizationException e) {
                System.out.println("  ! " + e.getMessage() + " 다시 선택해 주세요.");
            }
        }
    }

    private MenuItem offerSetUpgrade(Sandwich sandwich) {
        if (!input.readYesNo("세트로 변경하시겠습니까? (음료 + 사이드)")) {
            return sandwich;
        }
        SetType[] types = SetType.values();
        System.out.println("\n[세트 선택] (모든 세트에 음료 포함, 캔 음료는 +" + Money.format(Drink.CAN_SET_EXTRA) + ")");
        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i].getLabel() + " (+" + Money.format(types[i].getUpcharge()) + ")");
        }
        SetType type = types[input.readInt("> ", 1, types.length) - 1];

        Drink drink = chooseSide(catalog.getDrinks(), "세트 음료",
                d -> d.getSetExtra() > 0 ? " (+" + Money.format(d.getSetExtra()) + ")" : "");
        SetSideItem side = chooseSide(catalog.getSetSides(type), type.getLabel() + " 사이드", s -> "");
        return new SetMenu(sandwich, drink, side);
    }

    /** suffix: 선택지 이름 뒤에 붙일 안내 (예: 캔 음료 추가 금액) */
    private <T extends SideItem> T chooseSide(List<T> items, String title, Function<T, String> suffix) {
        if (items.size() == 1) { // 선택지가 하나뿐이면 묻지 않는다 (예: 웨지감자)
            System.out.println("[" + title + "] " + items.get(0).getName());
            return items.get(0);
        }
        System.out.println("\n[" + title + " 선택]");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).getName() + suffix.apply(items.get(i)));
        }
        return items.get(input.readInt("> ", 1, items.size()) - 1);
    }
}

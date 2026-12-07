package subway.ui;

import subway.domain.menu.MenuCatalog;
import subway.domain.menu.SideItem;
import subway.domain.order.Cart;
import subway.util.Money;

import java.util.List;

/** 사이드 메뉴 단품(음료·쿠키·웨지감자·칩) 담기 화면 */
class SideMenuScreen implements Screen {

    private final ConsoleInput input;
    private final MenuCatalog catalog;
    private final Cart cart;

    SideMenuScreen(ConsoleInput input, MenuCatalog catalog, Cart cart) {
        this.input = input;
        this.catalog = catalog;
        this.cart = cart;
    }

    @Override
    public String title() {
        return "사이드 메뉴 담기";
    }

    @Override
    public void show() {
        List<SideItem> items = catalog.getSideItems();
        System.out.println("\n[사이드 메뉴 단품]");
        for (int i = 0; i < items.size(); i++) {
            SideItem item = items.get(i);
            System.out.println((i + 1) + ". [" + item.getCategoryLabel() + "] " + item.getName()
                    + " " + Money.format(item.getPrice()));
        }
        System.out.println("0. 취소");
        int choice = input.readInt("> ", 0, items.size());
        if (choice == 0) {
            return;
        }
        SideItem chosen = items.get(choice - 1);
        cart.add(chosen);
        System.out.println("✔ 장바구니에 담았습니다: " + chosen.getCategoryLabel() + " " + chosen.getName());
    }
}

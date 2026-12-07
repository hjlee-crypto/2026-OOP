package subway.ui;

import subway.domain.menu.MenuItem;
import subway.domain.order.Cart;
import subway.util.Money;

import java.util.List;

/** 장바구니 보기·삭제 화면. 장바구니 출력(print)은 결제 화면에서도 같이 쓴다. */
class CartScreen implements Screen {

    private final ConsoleInput input;
    private final Cart cart;

    CartScreen(ConsoleInput input, Cart cart) {
        this.input = input;
        this.cart = cart;
    }

    @Override
    public String title() {
        return "장바구니";
    }

    @Override
    public void show() {
        if (cart.isEmpty()) {
            System.out.println("장바구니가 비어 있습니다.");
            return;
        }
        print(cart);
        int index = input.readInt("삭제할 상품 번호 (0 = 뒤로) > ", 0, cart.size());
        if (index > 0) {
            MenuItem removed = cart.remove(index - 1);
            System.out.println("✔ 삭제했습니다: " + removed.getName());
        }
    }

    static void print(Cart cart) {
        System.out.println("\n[장바구니]");
        List<MenuItem> items = cart.getItems();
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i); // 단품이든 세트든 같은 방식으로 출력 (다형성)
            System.out.println((i + 1) + ". " + item.getName() + "  " + Money.format(item.getPrice()));
            for (String line : item.getDetailLines()) {
                System.out.println("     - " + line);
            }
        }
        System.out.println("합계: " + Money.format(cart.getTotalPrice()));
    }
}

package subway.ui;

import subway.domain.menu.MenuItem;
import subway.domain.order.Order;

/** 매장 모드에서 보는 주문 빌지 출력 */
public final class KitchenTicketPrinter {

    private static final String LINE = "----------------------------------------";

    private KitchenTicketPrinter() {
    }

    public static void print(Order order) {
        System.out.println("\n========================================");
        System.out.println("[ 주문번호 " + order.getId() + " ]   현재 상태: " + order.getStateName());
        System.out.println("(" + order.getDiningOption().getLabel() + ")");
        for (MenuItem item : order.getItems()) {
            System.out.println(LINE);
            // 단품·세트·사이드마다 서식이 다르지만, 각 상품이 자기 서식을 알고 있다 (다형성)
            item.getTicketLines().forEach(System.out::println);
        }
        System.out.println("========================================");
    }
}

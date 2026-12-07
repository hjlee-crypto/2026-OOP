package subway.ui;

import subway.domain.menu.MenuItem;
import subway.domain.order.Order;
import subway.util.Money;

import java.time.format.DateTimeFormatter;
import java.util.List;

/** 주문 영수증 출력 */
public final class ReceiptPrinter {

    private static final String LINE = "----------------------------------------";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ReceiptPrinter() {
    }

    public static void print(Order order) {
        System.out.println("\n========================================");
        System.out.println("          SUBWAY 주문 영수증");
        System.out.println(" 주문번호 #" + order.getId() + "   " + order.getOrderedAt().format(TIME));
        System.out.println(" 주문자: " + order.getCustomer().getName());
        System.out.println(" 식사 방법: " + order.getDiningOption().getLabel());
        System.out.println(LINE);
        List<MenuItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            System.out.printf(" %d. %s  %s%n", i + 1, item.getName(), Money.format(item.getPrice()));
            for (String detail : item.getDetailLines()) {
                System.out.println("      - " + detail);
            }
        }
        System.out.println(LINE);
        System.out.println(" 상품 합계      " + Money.format(order.getTotalPrice()));
        if (order.getDiscountAmount() > 0) {
            System.out.println(" 쿠폰 할인     -" + Money.format(order.getDiscountAmount())
                    + "  (" + order.getDiscountPolicy().getName() + ")");
        }
        if (order.getUsedPoints() > 0) {
            System.out.println(" 포인트 사용   -" + Money.format(order.getUsedPoints()));
        }
        System.out.println(" 결제 금액      " + Money.format(order.getPaidAmount())
                + "  (" + order.getPaymentMethod().getName() + ")");
        System.out.println(" 주문 상태      " + order.getStateName());
        System.out.println("========================================");
    }
}

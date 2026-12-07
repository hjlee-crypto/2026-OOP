package subway.ui;

import subway.AppContext;
import subway.domain.order.Order;
import subway.domain.user.Customer;
import subway.exception.SubwayException;
import subway.service.OrderService;
import subway.util.Money;

import java.util.List;
import java.util.Optional;

/** 내 주문 현황과 취소 화면. 취소 가능 여부는 주문의 상태 객체가 판단한다. */
class MyOrdersScreen implements Screen {

    private final Customer customer;
    private final ConsoleInput input;
    private final OrderService orderService;
    private final AppContext context;

    MyOrdersScreen(Customer customer, AppContext context) {
        this.customer = customer;
        this.context = context;
        this.input = context.getInput();
        this.orderService = context.getOrderService();
    }

    @Override
    public String title() {
        return "내 주문 현황/취소";
    }

    boolean hasOrders() {
        return !orderService.findOrdersOf(customer).isEmpty();
    }

    @Override
    public void show() {
        List<Order> orders = orderService.findOrdersOf(customer);
        if (orders.isEmpty()) {
            System.out.println("주문 내역이 없습니다.");
            return;
        }
        System.out.println("\n[내 주문 현황]");
        for (Order o : orders) {
            System.out.printf("#%d [%s] %s - %s%n", o.getId(), o.getStateName(),
                    o.getItemSummary(), Money.format(o.getPaidAmount()));
        }
        int id = input.readInt("취소할 주문 번호 (0 = 뒤로) > ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        Optional<Order> target = orderService.findById(id);
        if (target.isEmpty()) {
            System.out.println("  ! 존재하지 않는 주문 번호입니다.");
            return;
        }
        try {
            orderService.cancel(target.get(), customer);
            context.save();
            System.out.println("✔ 주문 #" + id + "이(가) 취소되었습니다. 결제 금액·사용 포인트·쿠폰이 돌아갑니다.");
        } catch (SubwayException e) {
            System.out.println("✖ " + e.getMessage());
        }
    }
}

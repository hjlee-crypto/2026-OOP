package subway.ui;

import subway.AppContext;
import subway.domain.order.Order;
import subway.domain.user.StoreStaff;
import subway.exception.SubwayException;
import subway.service.OrderService;
import subway.util.Money;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** 매장 모드 화면. 주문 상태를 제조 중·완료로 바꾼다. */
public class StoreMode implements Mode {

    private final StoreStaff staff;
    private final ConsoleInput input;
    private final OrderService orderService;
    private final AppContext context;

    public StoreMode(StoreStaff staff, AppContext context) {
        this.staff = staff;
        this.context = context;
        this.input = context.getInput();
        this.orderService = context.getOrderService();
    }

    @Override
    public void run() {
        while (true) {
            System.out.println("\n[매장 모드 - " + staff.getName() + "]");
            System.out.println("1. 진행 중 주문 빌지   2. 제조 시작   3. 완료 처리   4. 전체 주문 내역");
            System.out.println("0. 로그아웃");
            int choice = input.readInt("> ", 0, 4);
            switch (choice) {
                case 1 -> printTickets();
                case 2 -> changeState("제조 시작", orderService::startPreparing);
                case 3 -> changeState("완료 처리", order -> {
                    int earned = orderService.complete(order);
                    if (order.getCustomer().isMember()) {
                        System.out.println("  " + order.getCustomer().getName() + "님께 " + earned + "P 적립");
                    }
                });
                case 4 -> printOrders(orderService.findAllOrders(), false);
                default -> {
                    return;
                }
            }
        }
    }

    /**
     * 상태 변경 공통 흐름. 어떤 변경을 할지는 함수로 전달받는다.
     * 변경이 가능한지는 여기서 검사하지 않고 주문의 상태 객체가 판단한다.
     */
    private void changeState(String actionName, Consumer<Order> action) {
        List<Order> active = orderService.findActiveOrders();
        if (active.isEmpty()) {
            System.out.println("진행 중인 주문이 없습니다.");
            return;
        }
        printOrders(active, false);
        int id = input.readInt(actionName + "할 주문 번호 (0 = 뒤로) > ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        Optional<Order> target = orderService.findById(id);
        if (target.isEmpty()) {
            System.out.println("  ! 존재하지 않는 주문 번호입니다.");
            return;
        }
        try {
            action.accept(target.get());
            context.save();
            System.out.println("✔ 주문 #" + id + " → " + target.get().getStateName());
        } catch (SubwayException e) {
            System.out.println("✖ " + e.getMessage());
        }
    }

    private void printTickets() {
        List<Order> active = orderService.findActiveOrders();
        if (active.isEmpty()) {
            System.out.println("진행 중인 주문이 없습니다.");
            return;
        }
        active.forEach(KitchenTicketPrinter::print);
    }

    private void printOrders(List<Order> orders, boolean withDetail) {
        if (orders.isEmpty()) {
            System.out.println("주문이 없습니다.");
            return;
        }
        for (Order o : orders) {
            System.out.printf("#%d [%s] %s님 - %s (%s)%n", o.getId(), o.getStateName(),
                    o.getCustomer().getName(), o.getItemSummary(), Money.format(o.getPaidAmount()));
            if (withDetail) {
                o.getItems().forEach(item -> item.getDetailLines()
                        .forEach(line -> System.out.println("      - " + line)));
            }
        }
    }
}

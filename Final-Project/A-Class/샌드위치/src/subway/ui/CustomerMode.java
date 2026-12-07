package subway.ui;

import subway.AppContext;
import subway.domain.order.Cart;
import subway.domain.user.Customer;
import subway.util.Money;

import java.util.List;

/**
 * 고객 모드. 메뉴를 보여주고 고른 화면(Screen)에게 일을 넘기기만 한다.
 *
 * [SOLID - S 개선] 개선 전에는 이 클래스 하나(약 400줄)가 샌드위치 만들기·사이드·장바구니·결제·주문 내역·
 * 내 정보·충전을 모두 처리했다. 지금은 화면마다 클래스를 나눠, 결제 화면을 고쳐도 다른 화면은 건드리지 않는다.
 */
public class CustomerMode implements Mode {

    private final Customer customer;
    private final ConsoleInput input;
    private final Cart cart = new Cart();
    private final List<Screen> screens;
    private final MyOrdersScreen myOrders;

    public CustomerMode(Customer customer, AppContext context) {
        this.customer = customer;
        this.input = context.getInput();
        this.myOrders = new MyOrdersScreen(customer, context);
        this.screens = List.of(
                new SandwichOrderScreen(input, context.getCatalog(), cart),
                new SideMenuScreen(input, context.getCatalog(), cart),
                new CartScreen(input, cart),
                new CheckoutScreen(customer, cart, context),
                myOrders,
                new MyInfoScreen(customer, context));
    }

    @Override
    public void run() {
        while (true) {
            System.out.println("\n[고객 모드] 장바구니 " + cart.size() + "개 / " + Money.format(cart.getTotalPrice()));
            printMenu();
            int choice = input.readInt("> ", 0, screens.size());
            if (choice == 0) {
                warnBeforeLogout();
                return;
            }
            screens.get(choice - 1).show();
        }
    }

    private void printMenu() {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < screens.size(); i++) {
            line.append(i + 1).append(". ").append(screens.get(i).title()).append("   ");
            if (i % 3 == 2 || i == screens.size() - 1) {
                System.out.println(line.toString().stripTrailing());
                line.setLength(0);
            }
        }
        System.out.println("0. 로그아웃");
    }

    private void warnBeforeLogout() {
        if (!cart.isEmpty()) {
            System.out.println("※ 결제하지 않은 장바구니는 비워집니다.");
        }
        if (!customer.isMember() && myOrders.hasOrders()) {
            System.out.println("※ 비회원 주문은 로그아웃하면 다시 조회할 수 없습니다. 주문번호를 기억해 주세요.");
        }
    }
}

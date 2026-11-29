package console;

import static console.ConsoleHelper.*;

import domain.cart.Cart;
import domain.customer.Customer;
import domain.payment.*;
import domain.product.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 첫 화면: 구매자용 / 판매자용 / 종료.
 * 저장소와 Scanner를 하나씩만 만들어 두 화면에 똑같이 넘김
 * → 판매자가 추가한 상품이 구매자 화면에 바로 보인다.
 */
public class MainConsole {

    private final Scanner scanner;
    private final ConsolePrint buyerConsole;
    private final AdminConsole sellerConsole;

    public MainConsole(ProductRepository repository, Scanner scanner) {
        this.scanner = scanner;

        // 시연용 고객 1명과 그 고객의 결제 수단 (카드 한도 100만, 계좌 50만, 상품권 5만, 포인트)
        Customer customer = new Customer(1, "고객 A");
        List<PaymentMethod> methods = new ArrayList<>();
        methods.add(new CardPayment(1000000));
        methods.add(new BankTransferPayment(500000));
        methods.add(new GiftCardPayment(50000));
        methods.add(new PointPayment(customer));

        this.buyerConsole = new ConsolePrint(repository, new Cart(), customer,
                new PaymentService(), methods, scanner);
        this.sellerConsole = new AdminConsole(repository, scanner);
    }

    public void start() {
        try {
            while (true) {
                printBanner(BRIGHT_CYAN + BOLD, "한성쇼핑에 오신 걸 환영합니다.");
                colorPrintln(CYAN, "1.구매자용");
                colorPrintln(CYAN, "2.판매자용");
                colorPrintln(WHITE, "3.프로그램 종료");
                printLine();

                int choice = readInt(scanner, "선택 : ", 1, 3);
                switch (choice) {
                    case 1: buyerConsole.run(); break;
                    case 2: sellerConsole.run(); break;
                    case 3:
                        colorPrintln(WHITE, "프로그램을 종료합니다.");
                        return;
                }
            }
        } catch (InputClosedException e) {
            System.out.println();
            colorPrintln(WHITE, "입력이 끝나 프로그램을 종료합니다.");
        }
    }

    /** 실행: java -cp out console.MainConsole */
    public static void main(String[] args) {
        new MainConsole(new ProductRepository(), new Scanner(System.in)).start();
    }
}

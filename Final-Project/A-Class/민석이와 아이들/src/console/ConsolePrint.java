package console;

import static console.ConsoleHelper.*;

import domain.cart.Cart;
import domain.cart.CartItem;
import domain.customer.Customer;
import domain.payment.BankTransferPayment;
import domain.payment.CardPayment;
import domain.payment.GiftCardPayment;
import domain.payment.PaymentMethod;
import domain.payment.PaymentReceipt;
import domain.payment.PaymentService;
import domain.payment.PointPayment;
import domain.product.Product;
import domain.product.ProductCategory;
import domain.product.ProductRepository;
import java.util.List;
import java.util.Scanner;

/**
 * 구매자용 화면.
 * 카테고리 선택 → 상품 목록 → 수량 입력 → 장바구니 담기 / 장바구니 보기 / 결제하기
 * 그리기·입력 검증은 ConsoleHelper, 값 검사·계산은 도메인(Product, Cart, PaymentService)이 한다.
 * 장바구니 규칙(재고 초과, 판매 불가, 배송비 계산)은 Cart·CartItem이 검사하고, 콘솔은 메시지만 보여 준다.
 */
public class ConsolePrint {

    private final ProductRepository repository;   // 판매자 화면과 같은 저장소 공유
    private final Cart cart;
    private final Customer customer;              // 지금 쇼핑 중인 고객
    private final PaymentService paymentService;
    private final List<PaymentMethod> paymentMethods;   // 고객이 가진 결제 수단 (카드, 계좌, 상품권, 포인트 ...)
    private final Scanner scanner;                // System.in Scanner는 프로그램 전체에서 하나만

    public ConsolePrint(ProductRepository repository, Cart cart, Customer customer,
                        PaymentService paymentService, List<PaymentMethod> paymentMethods, Scanner scanner) {
        this.repository = repository;
        this.cart = cart;
        this.customer = customer;
        this.paymentService = paymentService;
        this.paymentMethods = paymentMethods;
        this.scanner = scanner;
    }

    /** 구매자 메뉴. 분류 목록(enum에서 만듦) 뒤에 장바구니 보기·결제하기·돌아가기가 붙는다 */
    public void run() {
        ProductCategory[] categories = ProductCategory.values();
        int cartNo = categories.length + 1;
        int payNo = categories.length + 2;
        int back = categories.length + 3;

        while (true) {
            printLine();
            colorPrintln(GRAY, customer.getName() + "님 (" + customer.getGrade() + ", "
                    + String.format("%,d", customer.getPoints()) + "P) | 장바구니 "
                    + cart.getItemKindCount() + "종 " + cart.getTotalQuantity() + "개 "
                    + String.format("%,d", cart.getTotalProductPrice()) + "원");
            for (int i = 0; i < categories.length; i++) {
                colorPrintln(CYAN, (i + 1) + "." + categories[i].getLabel() + " 카테고리");
            }
            colorPrintln(CYAN, cartNo + ".장바구니 보기");
            colorPrintln(BRIGHT_YELLOW, payNo + ".결제하기");
            colorPrintln(WHITE, back + ".돌아가기");
            printLine();

            int choice = readInt(scanner, "선택 : ", 1, back);
            if (choice == back) {
                return;
            }
            try {
                if (choice == cartNo) {
                    cartMenu();
                } else if (choice == payNo) {
                    checkoutMenu();
                } else {
                    productMenu(categories[choice - 1]);
                }
            } catch (InputClosedException e) {
                throw e;
            } catch (RuntimeException e) {
                printError(e.getMessage());   // Cart·Product가 던진 한글 메시지
            }
        }
    }

    // ==================== 상품 목록 · 담기 ====================

    /** 상품 목록. 0이 "돌아가기". 상품을 담은 뒤에도 목록에 남아서 계속 고를 수 있음 */
    private void productMenu(ProductCategory category) {
        while (true) {
            List<Product> products = repository.findSellableByCategory(category);   // 재고 0·유통기한 지난 상품 제외

            printBanner(CYAN, "[" + category.getLabel() + " 카테고리]");
            if (products.isEmpty()) {
                colorPrintln(GRAY, "(판매 중인 상품이 없습니다)");
            }
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                String sale = p.getDiscountRate() > 0 ? " (" + p.getDiscountRate() + "% 적용중)" : "";
                System.out.println((i + 1) + "." + p.getName() + " "
                        + String.format("%,d", p.getDisplayPrice()) + "원" + sale);
            }
            colorPrintln(WHITE, "0.돌아가기");
            printLine();

            int choice = readInt(scanner, "선택 : ", 0, products.size());
            if (choice == 0) {
                return;
            }
            askQuantity(products.get(choice - 1));
        }
    }

    /** "몇 개를 장바구니에 담으시겠습니까?" 0이면 취소 */
    private void askQuantity(Product product) {
        int canAdd = product.getStock() - quantityInCart(product);   // 이미 담은 만큼은 빼고
        printLine();
        System.out.println(product.getName() + " (" + product.getDetailInfo() + ")");
        if (canAdd <= 0) {
            printError("이미 재고만큼 장바구니에 담았습니다.");
            return;
        }
        System.out.println("몇 개를 장바구니에 담으시겠습니까?");
        System.out.println("0 입력 시 취소");
        int quantity = readInt(scanner, ": ", 0, canAdd);
        if (quantity == 0) {
            colorPrintln(GRAY, "-> 취소했습니다.");
            return;
        }
        cart.addItem(product, quantity);
        colorPrintln(BRIGHT_GREEN, "-> " + product.getName() + " " + quantity + "개를 담았습니다. (상품 합계 "
                + String.format("%,d", cart.getTotalProductPrice()) + "원)");
    }

    // ==================== 장바구니 보기 ====================

    private void cartMenu() {
        while (true) {
            printBanner(CYAN, "[장바구니]");
            List<CartItem> items = printCart();
            if (items.isEmpty()) {
                return;
            }
            System.out.println("1.수량 변경  2.상품 빼기  3.전체 비우기  0.돌아가기");
            int choice = readInt(scanner, "선택 : ", 0, 3);
            switch (choice) {
                case 0:
                    return;
                case 1: {
                    CartItem item = items.get(readInt(scanner, "상품 번호 : ", 1, items.size()) - 1);
                    Product p = item.getProduct();
                    int q = readInt(scanner, "새 수량 (0 입력 시 빼기, 최대 " + p.getStock() + ") : ", 0, p.getStock());
                    cart.updateQuantity(p.getId(), q);   // 0이면 Cart가 알아서 뺌
                    colorPrintln(BRIGHT_GREEN, "-> 변경했습니다.");
                    break;
                }
                case 2: {
                    CartItem item = items.get(readInt(scanner, "뺄 상품 번호 : ", 1, items.size()) - 1);
                    cart.removeItem(item.getProduct().getId());
                    colorPrintln(BRIGHT_GREEN, "-> " + item.getProduct().getName() + "을(를) 뺐습니다.");
                    break;
                }
                case 3:
                    if (readInt(scanner, "정말 비울까요? (1.예 0.아니오) : ", 0, 1) == 1) {
                        cart.clear();
                        colorPrintln(BRIGHT_GREEN, "-> 장바구니를 비웠습니다.");
                    }
                    break;
            }
        }
    }

    /** 장바구니 내용을 번호와 함께 출력하고, 그 순서의 항목 목록을 돌려준다 (번호로 고를 때 사용) */
    private List<CartItem> printCart() {
        List<CartItem> items = cart.getItems();
        if (items.isEmpty()) {
            colorPrintln(GRAY, "(장바구니가 비어 있습니다)");
            return items;
        }
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            Product p = item.getProduct();
            String warning = (!p.isSellable() || item.getQuantity() > p.getStock()) ? "  ※ 재고/판매 상태 확인 필요" : "";
            System.out.println((i + 1) + "." + p.getName() + " | " + String.format("%,d", p.getDisplayPrice()) + "원 x "
                    + item.getQuantity() + "개 = " + String.format("%,d", item.getSubtotalPrice()) + "원"
                    + " (배송비 " + String.format("%,d", item.getShippingFee()) + "원)" + warning);
        }
        printLine();
        System.out.println("상품 금액 " + String.format("%,d", cart.getTotalProductPrice()) + "원"
                + " + 배송비 " + String.format("%,d", cart.getTotalShippingFee()) + "원");
        colorPrintln(BOLD, "최종 결제 예정 금액 " + String.format("%,d", cart.getFinalPrice()) + "원");
        return items;
    }

    // ==================== 결제하기 ====================

    private void checkoutMenu() {
        printBanner(BRIGHT_YELLOW, "[결제하기]");
        cart.validateForCheckout();   // 비었거나 재고가 바뀌었으면 여기서 예외 → 메시지 보여 주고 메뉴로
        printCart();

        int amount = cart.getFinalPrice();   // 상품 금액 + 배송비

        System.out.println("결제 수단을 선택하세요.");
        for (int i = 0; i < paymentMethods.size(); i++) {
            PaymentMethod m = paymentMethods.get(i);
            System.out.println((i + 1) + "." + methodName(m) + " (" + methodBalance(m) + ")");
        }
        System.out.println("0.취소");
        int choice = readInt(scanner, "선택 : ", 0, paymentMethods.size());
        if (choice == 0) {
            colorPrintln(GRAY, "-> 결제를 취소했습니다.");
            return;
        }
        PaymentMethod method = paymentMethods.get(choice - 1);

        PaymentReceipt receipt = paymentService.pay(customer, method, amount);
        if (receipt == null) {
            printError(methodName(method) + " 결제에 실패했습니다. (한도·잔액·포인트 부족)");
            return;
        }
        cart.completeCheckout();   // 결제 성공 → 재고 감소, 장바구니 비우기

        printBanner(BRIGHT_GREEN, "결제 완료");
        System.out.println("결제 금액 : " + String.format("%,d", receipt.getAmount()) + "원 (" + methodName(method) + ")");
        System.out.println("적립 포인트 : " + String.format("%,d", receipt.getEarnedPoints()) + "P"
                + (method.earnsRewards() ? "" : " (포인트 결제는 적립 제외)"));
        System.out.println("현재 등급 : " + customer.getGrade() + " / 보유 포인트 "
                + String.format("%,d", customer.getPoints()) + "P");
        System.out.println("남은 잔액 : " + methodBalance(method));
    }

    // ==================== 도우미 ====================

    /** 이 상품을 장바구니에 몇 개 담았는지 (없으면 0) */
    private int quantityInCart(Product product) {
        CartItem item = cart.findByProductId(product.getId());
        return item == null ? 0 : item.getQuantity();
    }

    // 결제 수단 이름·잔액은 종류마다 꺼내는 메서드가 달라서 화면에서 구분해 보여 줌
    private String methodName(PaymentMethod m) {
        if (m instanceof CardPayment) return "카드";
        if (m instanceof BankTransferPayment) return "계좌이체";
        if (m instanceof GiftCardPayment) return "상품권";
        if (m instanceof PointPayment) return "포인트";
        return "기타";
    }

    private String methodBalance(PaymentMethod m) {
        if (m instanceof CardPayment) return "남은 한도 " + String.format("%,d", ((CardPayment) m).getAvailableLimit()) + "원";
        if (m instanceof BankTransferPayment) return "잔액 " + String.format("%,d", ((BankTransferPayment) m).getBalance()) + "원";
        if (m instanceof GiftCardPayment) return "잔액 " + String.format("%,d", ((GiftCardPayment) m).getBalance()) + "원";
        if (m instanceof PointPayment) return "보유 " + String.format("%,d", customer.getPoints()) + "P";
        return "-";
    }
}

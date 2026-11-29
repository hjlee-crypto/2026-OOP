package console;

import static console.ConsoleHelper.*;

import domain.product.Product;
import domain.product.ProductCategory;
import domain.product.ProductRepository;
import java.util.List;
import java.util.Scanner;

/**
 * 판매자용 화면. 상품 추가·제거·수정.
 * 역할: 입력 받기 → 도메인(Product, Repository)에 시키기 → 결과·오류 메시지 보여 주기
 * 값 검사는 여기서 하지 않는다. (잘못된 값은 Product가 예외로 막고, 여기서는 메시지만 보여 줌)
 * 등록은 repository.register(), 번호로 찾기는 repository.getById()를 쓴다 → 콘솔에 null 검사·add() 누락이 없음
 */
public class AdminConsole {

    private final ProductRepository repository;
    private final Scanner scanner;

    public AdminConsole(ProductRepository repository, Scanner scanner) {
        this.repository = repository;
        this.scanner = scanner;
    }

    /** 4(돌아가기)를 고를 때까지 반복 */
    public void run() {
        while (true) {
            printBanner(BRIGHT_CYAN + BOLD, "한성쇼핑에 오신 걸 환영합니다.");
            colorPrintln(CYAN, "1.상품 추가");
            colorPrintln(CYAN, "2.상품 제거");
            colorPrintln(CYAN, "3.상품 수정");
            colorPrintln(WHITE, "4.돌아가기");
            printLine();

            int choice = readInt(scanner, "선택 : ", 1, 4);
            if (choice == 4) {
                return;
            }
            // 한 작업에서 예외가 나도 꺼지지 않고 메뉴로 돌아오게 함
            try {
                switch (choice) {
                    case 1: register(); break;
                    case 2: delete(); break;
                    case 3: edit(); break;
                }
            } catch (InputClosedException e) {
                throw e;
            } catch (RuntimeException e) {
                printError(e.getMessage());
            }
        }
    }

    // ---------- 1. 상품 추가 ----------

    /** 분류 선택 → "이름, 가격, 할인율(선택)" 양식 한 줄 → 재고·매장·분류 전용 값 → repository.register() */
    private void register() {
        printBanner(CYAN, "1.상품 추가");
        ProductCategory category = chooseCategory();

        System.out.println("이름, 가격, 할인율(선택)을 양식에 맞춰 작성해주세요.");
        colorPrintln(GRAY, "예) 후드티, 40000, 10   또는   후드티, 40000");
        String[] form = readLine(scanner, ": ").split(",");
        if (form.length < 2 || form.length > 3) {
            throw new IllegalArgumentException("양식이 맞지 않습니다. (이름, 가격, 할인율)");
        }
        String name = form[0].trim();
        int price = parseNumber(form[1], "가격");
        int discountRate = (form.length == 3) ? parseNumber(form[2], "할인율") : 0;   // 생략하면 할인 없음

        int stock = readInt(scanner, "재고(개) : ", 0, Integer.MAX_VALUE);
        String storeName = readLine(scanner, "매장 이름 : ");
        String extra = readLine(scanner, category.getExtraLabel() + " : ");   // 분류마다 입력칸 이름이 다름

        Product product = repository.register(category, name, price, discountRate, stock, storeName, extra);   // 생성 + 저장
        colorPrintln(BRIGHT_GREEN, "등록 완료: " + product.getId() + "번 " + product);
    }

    // ---------- 2. 상품 제거 ----------

    private void delete() {
        printBanner(CYAN, "2.상품 제거");
        printProducts(repository.findAll());
        int id = readInt(scanner, "제거할 상품 번호 (0 입력 시 취소) : ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            colorPrintln(GRAY, "-> 취소했습니다.");
            return;
        }
        if (repository.remove(id)) {
            colorPrintln(BRIGHT_GREEN, id + "번 상품을 제거했습니다.");
        } else {
            printError("그런 번호의 상품이 없습니다: " + id);
        }
    }

    // ---------- 3. 상품 수정 ----------

    private void edit() {
        printBanner(CYAN, "3.상품 수정");
        printProducts(repository.findAll());
        int id = readInt(scanner, "수정할 상품 번호 (0 입력 시 취소) : ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            colorPrintln(GRAY, "-> 취소했습니다.");
            return;
        }
        Product product = repository.getById(id);   // 없으면 예외 → run()의 catch가 메시지 출력

        System.out.println("수정할 상품: " + product);
        System.out.println("1.이름  2.가격  3.할인율  4.재고 입고  0.취소");
        int choice = readInt(scanner, "수정할 항목 : ", 0, 4);
        switch (choice) {
            case 0: colorPrintln(GRAY, "-> 취소했습니다."); return;
            case 1: product.setName(readLine(scanner, "새 이름 : ")); break;
            case 2: product.setOriginalPrice(readInt(scanner, "새 가격(원) : ", 0, Integer.MAX_VALUE)); break;
            case 3: product.setDiscountRate(readInt(scanner, "새 할인율(0~100) : ", 0, 100)); break;
            case 4: product.increaseStock(readInt(scanner, "입고 수량 : ", 1, Integer.MAX_VALUE)); break;
        }
        colorPrintln(BRIGHT_GREEN, "수정 완료: " + product + " / 재고 " + product.getStock() + "개");
    }

    // ---------- 도우미 ----------

    /** 분류 목록을 enum에서 꺼내 번호로 고르게 함 → 분류가 늘어도 이 코드는 그대로 */
    private ProductCategory chooseCategory() {
        ProductCategory[] categories = ProductCategory.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + "." + categories[i].getLabel());
        }
        int number = readInt(scanner, "분류 번호 : ", 1, categories.length);
        return categories[number - 1];
    }

    /** 양식에서 꺼낸 글자를 숫자로. 범위 검사는 Product가 함 */
    private int parseNumber(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + "은(는) 숫자로 입력해 주세요: " + text.trim());
        }
    }

    private void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            colorPrintln(GRAY, "(상품이 없습니다)");
            return;
        }
        System.out.println("번호 | 분류 | 제품명 | 표시가격 | 재고 | 매장 | 상세 | 판매");
        for (Product p : products) {
            System.out.println(p.getId() + " | " + p.getCategoryName() + " | " + p.getName()
                    + " | " + String.format("%,d", p.getDisplayPrice()) + "원 | " + p.getStock() + "개"
                    + " | " + p.getStoreName() + " | " + p.getDetailInfo()
                    + " | " + (p.isSellable() ? "판매중" : "판매불가"));
        }
    }
}

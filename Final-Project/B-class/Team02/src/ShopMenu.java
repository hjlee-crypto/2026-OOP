import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

final class ShopMenu {
    private final Account account;
    private final ProductDB products;
    private final Scanner input;
    private String query = "";

    ShopMenu(Account account, ProductDB products, Scanner input) {
        this.account = account;
        this.products = products;
        this.input = input;
    }

    void run() {
        try {
            browse();
        } catch (Logout logout) {
            // Return to the login screen, including from nested prompts.
        }
    }

    private void browse() {
        while (true) {
            List<Product> catalog = products.search(query, true).stream()
                    .filter(product -> !account.getAccountId().equals(product.getSellerId()))
                    .toList();
            showHome(catalog);
            try {
                String command = read("메뉴 선택");
                if (command.equals("0")) return;
                switch (command) {
                    case "1" -> {
                        TerminalScreen.show("상품 검색", List.of("상품명으로 검색"));
                        query = read("검색어 (빈칸: 전체)");
                        continue;
                    }
                    case "2" -> selectProduct(catalog);
                    case "3" -> editCart();
                    case "4" -> manageOrders();
                    case "5" -> registerProduct();
                    case "6" -> manageProducts();
                    default -> notice("안내", "메뉴 번호를 확인해 주세요.");
                }
            } catch (NumberFormatException error) {
                notice("입력 확인", "정수를 입력해 주세요.");
            } catch (IllegalArgumentException | ArithmeticException error) {
                notice("입력 확인", error.getMessage());
            }
            checkLogout(TerminalScreen.pause(input));
        }
    }

    private void showHome(List<Product> catalog) {
        List<String> lines = new ArrayList<>();
        lines.add("%s님  ·  %s 등급  ·  %,dP".formatted(
                account.getName(), account.getMembershipGrade().getGradeName(), account.getPoints()));
        lines.add("");
        if (!query.isEmpty()) lines.add("검색: " + query);
        if (catalog.isEmpty()) lines.add("일치하는 상품이 없습니다.");
        int shown = Math.min(catalog.size(), TerminalScreen.catalogRows());
        lines.addAll(productRows(catalog.subList(0, shown), false));
        if (shown < catalog.size()) lines.add("2번에서 전체 보기");
        lines.add("");
        TerminalScreen.show("쇼핑몰 메뉴", lines);
        TerminalScreen.options(List.of("1 검색   2 상품 선택   3 장바구니   4 주문   5 등록   6 내 상품   0 로그아웃"));
    }

    private void selectProduct(List<Product> results) {
        showProducts("상품 선택", results);
        if (results.isEmpty()) return;
        int index = pickIndex(results.size());
        if (index < 0) return;
        Product selected = results.get(index);

        TerminalScreen.show(selected.getName(), List.of(
                "%,d원  ·  %d개".formatted(selected.getPrice(), selected.getStock())));
        TerminalScreen.options(List.of("1 장바구니   2 바로 구매   0 돌아가기"));
        switch (read("메뉴 선택")) {
            case "1" -> {
                int quantity = number("수량");
                account.addToCart(selected, quantity);
                notice("장바구니", "%s %d개를 장바구니에 담았습니다.".formatted(selected.getName(), quantity));
            }
            case "2" -> buyProduct(selected);
            case "0" -> { }
            default -> notice("안내", "메뉴 번호를 확인해 주세요.");
        }
    }

    private void registerProduct() {
        TerminalScreen.show("상품 등록", List.of());
        Product product = products.add(account.getAccountId(), read("상품명"),
                number("가격"), number("재고"));
        notice("상품 등록", "등록 완료: " + product.getName());
    }

    private void manageProducts() {
        List<Product> owned = products.bySeller(account.getAccountId());
        showProducts("내 상품 관리", owned);
        if (owned.isEmpty()) return;
        TerminalScreen.options(List.of("1 수정   2 판매 상태   0 돌아가기"));
        String action = read("메뉴 선택");
        switch (action) {
            case "1" -> {
                int index = pickIndex(owned.size());
                if (index < 0) return;
                Product product = owned.get(index);
                String name = read("새 상품명");
                int price = number("새 가격");
                int stock = number("새 재고");
                if (stock < 0) throw new IllegalArgumentException("재고는 0 이상이어야 합니다.");
                product.edit(name, price);
                product.setStock(stock);
                notice("내 상품 관리", "상품을 수정했습니다.");
            }
            case "2" -> {
                int index = pickIndex(owned.size());
                if (index < 0) return;
                Product product = owned.get(index);
                product.setActive(!product.getSale());
                notice("내 상품 관리", "판매 상태: " + (product.getSale() ? "판매 중" : "판매 중지"));
            }
            case "0" -> { }
            default -> notice("안내", "메뉴 번호를 확인해 주세요.");
        }
    }

    private void editCart() {
        List<CartItem> items = account.getCart().getItems();
        if (items.isEmpty()) {
            notice("장바구니", "장바구니가 비어 있습니다.");
            return;
        }
        List<String> lines = numbered(items, item -> "%s × %d  ·  %,d원".formatted(
                item.product().getName(), item.quantity(), item.calculateAmount()));
        lines.add("");
        lines.add("합계 %,d원".formatted(account.getCart().calculateTotalAmount()));
        TerminalScreen.show("장바구니", lines);
        TerminalScreen.options(List.of("1 수량   2 주문   0 돌아가기"));
        switch (read("메뉴 선택")) {
            case "1" -> {
                int index = pickIndex(items.size());
                if (index >= 0) {
                    account.getCart().changeQuantity(items.get(index).product().getId(), number("수량 (0: 제거)"));
                }
            }
            case "2" -> {
                notice("장바구니 주문 확인", account.quoteCart());
                if (read("구매 확정 (y/N)").equalsIgnoreCase("y")) {
                    notice("장바구니 주문", "주문 완료: " + account.buyCart());
                }
            }
            case "0" -> { }
            default -> notice("안내", "메뉴 번호를 확인해 주세요.");
        }
    }

    private void buyProduct(Product product) {
        int quantity = number("수량");
        notice("바로 구매 확인", account.quoteProduct(product, quantity));
        if (read("구매 확정 (y/N)").equalsIgnoreCase("y")) {
            notice("바로 구매", "주문 완료: " + account.buyProduct(product, quantity));
        }
    }

    private void manageOrders() {
        List<String> orders = account.orderSummaries();
        if (orders.isEmpty()) {
            notice("주문 내역", "주문 내역이 없습니다.");
            return;
        }
        TerminalScreen.show("주문 내역", orders);
        int id = number("주문 번호 (0: 돌아가기)");
        if (id == 0) return;
        TerminalScreen.show("주문 상세", account.orderDetails(id).lines().toList());
        if (read("전체 취소 (y/N)").equalsIgnoreCase("y")) {
            account.cancelOrder(id);
            notice("주문 취소", "주문 취소 완료. 재고를 복구하고 적립 포인트와 구매 실적을 차감했습니다.");
        }
    }

    private void showProducts(String title, List<Product> list) {
        if (list.isEmpty()) {
            notice(title, "표시할 상품이 없습니다.");
            return;
        }
        TerminalScreen.show(title, productRows(list, true));
    }

    private static List<String> productRows(List<Product> products, boolean showNumbers) {
        int nameWidth = products.stream()
                .mapToInt(product -> TerminalScreen.width(product.getName()))
                .max().orElse(0);
        int numberWidth = Integer.toString(products.size()).length();
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            String name = product.getName();
            String prefix = showNumbers ? ("%" + numberWidth + "d. ").formatted(i + 1) : "";
            String gap = " ".repeat(nameWidth - TerminalScreen.width(name) + 3);
            rows.add(prefix + name + gap + "%,13d원  %,13d개".formatted(
                    product.getPrice(), product.getStock()));
        }
        return rows;
    }

    private int pickIndex(int size) {
        int choice = number("목록 번호 (0: 돌아가기)");
        if (choice < 0 || choice > size) {
            throw new IllegalArgumentException("목록에 있는 번호를 선택해 주세요.");
        }
        return choice - 1;
    }

    private static <T> List<String> numbered(List<T> items, Function<T, String> label) {
        List<String> lines = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            lines.add((index + 1) + ". " + label.apply(items.get(index)));
        }
        return lines;
    }

    private void notice(String title, String message) {
        TerminalScreen.show(title, message.lines().toList());
    }

    private String read(String label) {
        return checkLogout(TerminalScreen.read(input, label));
    }

    private static String checkLogout(String value) {
        if (value.equalsIgnoreCase("l") || value.equals("로그아웃")) throw new Logout();
        return value;
    }

    private static final class Logout extends RuntimeException {}

    private int number(String label) { return Integer.parseInt(read(label)); }
}
import cart.Cart;
import order.Order;
import order.OrderManager;
import order.OrderStatus;
import product.Product;
import product.ProductManager;

/**
 * 주요 기능 자동 테스트.
 * 입력 없이 실행하면 각 항목의 결과를 [통과] / [실패]로 출력한다.
 * 외부 테스트 라이브러리 없이 if 문으로 기대값과 실제값을 비교한다.
 */
public class ShopTest {
    private static int passCount = 0;
    private static int failCount = 0;

    public static void main(String[] args) {
        testProductPrice();
        testProductValidation();
        testProductManager();
        testCart();
        testOrderAndCancel();
        testOrderOutOfStock();

        System.out.println("\n===== 결과: 통과 " + passCount + "개, 실패 " + failCount + "개 =====");
    }

    /** 결과 하나를 확인하고 출력한다 */
    private static void check(String name, boolean result) {
        if (result) {
            passCount++;
            System.out.println("[통과] " + name);
        } else {
            failCount++;
            System.out.println("[실패] " + name);
        }
    }

    // 다형성: 같은 Product 타입이지만 실제 객체에 따라 다른 가격 계산
    private static void testProductPrice() {
        System.out.println("\n--- 상품 가격 계산 (다형성) ---");
        ProductManager pm = new ProductManager();
        Product normal = pm.addNormalProduct("볼펜", 1500, 10);
        Product discount = pm.addDiscountProduct("마우스", 25000, 10, 20);

        check("일반 상품 판매가 = 정가 1,500원", normal.getFinalPrice() == 1500);
        check("할인 상품 판매가 = 25,000원의 20% 할인 = 20,000원", discount.getFinalPrice() == 20000);
        check("상품 종류 이름도 객체마다 다름 (일반 / 할인 20%)",
                normal.getTypeName().equals("일반") && discount.getTypeName().equals("할인 20%"));
    }

    // 은닉성: 잘못된 값은 저장되지 않는다
    private static void testProductValidation() {
        System.out.println("\n--- 상품 값 검사 (은닉성) ---");
        ProductManager pm = new ProductManager();
        Product p = pm.addNormalProduct("노트", 3000, 5);

        check("가격 0원 수정 거부", !p.setPrice(0) && p.getPrice() == 3000);
        check("빈 이름 수정 거부", !p.setName("  ") && p.getName().equals("노트"));
        check("음수 재고 수정 거부", !p.setStock(-1) && p.getStock() == 5);
        check("재고보다 많이 차감 거부", !p.decreaseStock(6) && p.getStock() == 5);
        check("정상 차감 5 -> 3", p.decreaseStock(2) && p.getStock() == 3);
        check("재고 복구 3 -> 5", p.increaseStock(2) && p.getStock() == 5);
    }

    private static void testProductManager() {
        System.out.println("\n--- 상품 등록/조회/수정/삭제 ---");
        ProductManager pm = new ProductManager();

        check("가격 0원 상품 등록 거부", pm.addNormalProduct("연필", 0, 5) == null);
        check("할인율 150% 상품 등록 거부", pm.addDiscountProduct("모자", 20000, 5, 150) == null);

        Product p = pm.addNormalProduct("연필", 500, 5);
        check("정상 등록 후 1번으로 조회", pm.findById(1) == p);
        check("없는 번호 조회 시 null", pm.findById(99) == null);
        check("정보 수정 성공", pm.updateProduct(1, "샤프", 2000, 8) && p.getName().equals("샤프"));
        check("없는 상품 수정 실패", !pm.updateProduct(99, "샤프", 2000, 8));
        check("삭제 후 목록 비어 있음", pm.removeProduct(1) == p && pm.isEmpty());
        check("없는 상품 삭제 시 null", pm.removeProduct(1) == null);
    }

    private static void testCart() {
        System.out.println("\n--- 장바구니 ---");
        ProductManager pm = new ProductManager();
        Product pen = pm.addNormalProduct("볼펜", 1500, 10);
        Product mouse = pm.addDiscountProduct("마우스", 25000, 3, 20);
        Cart cart = new Cart();

        check("수량 0 담기 거부", !cart.addProduct(pen, 0));
        check("재고 초과 담기 거부 (재고 3, 4개)", !cart.addProduct(mouse, 4));
        check("볼펜 3개 담기", cart.addProduct(pen, 3));
        check("같은 상품 추가 시 수량 합산 3+2=5", cart.addProduct(pen, 2) && cart.getItems().get(0).getQuantity() == 5);
        check("합친 수량이 재고 초과면 거부 (5+6 > 10)", !cart.addProduct(pen, 6));
        check("마우스 2개 담기", cart.addProduct(mouse, 2));
        check("총액 = 1,500x5 + 20,000x2 = 47,500원", cart.getTotalPrice() == 47500);
        check("수량 변경 5 -> 1", cart.changeQuantity(pen.getId(), 1) && cart.getTotalPrice() == 41500);
        check("재고 초과 수량 변경 거부", !cart.changeQuantity(mouse.getId(), 4));
        check("장바구니에 없는 상품 제거 실패", !cart.removeProduct(99));
        check("상품 제거", cart.removeProduct(pen.getId()) && cart.getItems().size() == 1);
    }

    private static void testOrderAndCancel() {
        System.out.println("\n--- 주문 및 취소 ---");
        ProductManager pm = new ProductManager();
        Product pen = pm.addNormalProduct("볼펜", 1500, 10);
        Cart cart = new Cart();
        OrderManager om = new OrderManager();

        check("빈 장바구니 주문 거부", om.placeOrder(cart) == null);

        cart.addProduct(pen, 4);
        Order order = om.placeOrder(cart);
        check("주문 생성", order != null && order.getTotalPrice() == 6000);
        check("주문 후 재고 차감 10 -> 6", pen.getStock() == 6);
        check("주문 후 장바구니 비워짐", cart.isEmpty());

        pen.setPrice(3000);
        check("상품 가격이 바뀌어도 주문 금액 유지 (6,000원)", order.getTotalPrice() == 6000);

        check("주문 취소 성공", om.cancelOrder(order.getId()) && order.getStatus() == OrderStatus.CANCELED);
        check("취소 후 재고 복구 6 -> 10", pen.getStock() == 10);
        check("이미 취소된 주문 재취소 거부", !om.cancelOrder(order.getId()) && pen.getStock() == 10);
        check("없는 주문 취소 거부", !om.cancelOrder(99));
    }

    private static void testOrderOutOfStock() {
        System.out.println("\n--- 주문 시 재고 부족 ---");
        ProductManager pm = new ProductManager();
        Product pen = pm.addNormalProduct("볼펜", 1500, 10);
        Product key = pm.addNormalProduct("키보드", 50000, 5);
        Cart cart = new Cart();
        OrderManager om = new OrderManager();

        cart.addProduct(pen, 2);
        cart.addProduct(key, 5);
        key.setStock(2); // 담은 뒤 관리자가 재고를 줄인 상황

        check("재고 부족 상품 찾기", om.findOutOfStockItem(cart).getProduct() == key);
        check("재고 부족이면 주문 거부", om.placeOrder(cart) == null);
        check("주문 실패 시 다른 상품 재고도 그대로 (볼펜 10)", pen.getStock() == 10 && key.getStock() == 2);
        check("주문 실패 시 장바구니 유지", cart.getItems().size() == 2);
    }
}

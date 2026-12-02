package check;

import domain.cart.Cart;
import domain.cart.CartItem;
import domain.product.Product;
import domain.product.ProductRepository;

public class CartCheck {
    public static void main(String[] args) {
        ProductRepository repo = new ProductRepository();
        Cart cart = new Cart();

        // ProductRepository 샘플 상품 조회 (1: 면 티셔츠, 2: 청바지, 3: 우유 1L, 4: 무선 이어폰)
        Product tshirt = repo.findById(1);
        Product milk = repo.findById(3);
        Product earphones = repo.findById(4);

        System.out.println("=== 1. 상품 담기 및 중복 합산 테스트 ===");
        cart.addItem(tshirt, 2);     // 18,000원 * 2 = 36,000원 (배송비 2,500원)
        cart.addItem(milk, 3);       // 3,000원 * 3 = 9,000원 (배송비 3,000원)
        cart.addItem(tshirt, 1);     // 면 티셔츠 수량 2 -> 3개로 합산 (54,000원)
        cart.addItem(earphones, 1);  // 127,500원 * 1 = 127,500원 (배송비 0원)

        for (CartItem item : cart.getItems()) {
            System.out.println(item);
        }
        System.out.printf("상품 총액: %,d원 | 배송비: %,d원 | 최종 결제 예정액: %,d원%n",
                cart.getTotalProductPrice(), cart.getTotalShippingFee(), cart.getFinalPrice());

        System.out.println("\n=== 2. 재고 초과 예외 차단 테스트 ===");
        try {
            cart.addItem(earphones, 10); // 현재 1개 담김 + 10개 추가 = 11개 (재고 10개 초과)
        } catch (IllegalStateException e) {
            System.out.println("[정상 차단] " + e.getMessage());
        }

        System.out.println("\n=== 3. 결제 완료 및 재고 차감 연동 테스트 ===");
        cart.completeCheckout();
        System.out.println("결제 후 장바구니 비움 여부: " + cart.isEmpty());
        System.out.println("결제 후 면 티셔츠 남은 재고(기존 30개): " + tshirt.getStock() + "개");
        System.out.println("결제 후 무선 이어폰 남은 재고(기존 10개): " + earphones.getStock() + "개");
    }
}
package check;

import domain.productsub.FoodProduct;
import domain.product.Product;
import java.time.LocalDate;

/** [7번] FoodProduct만 따로 확인하는 main. 정상 케이스와 예외 케이스를 모두 확인 */
public class FoodCheck {

    public static void main(String[] args) {
        LocalDate today = LocalDate.now();   // 오늘 기준으로 날짜를 만들어서 언제 실행해도 같은 결과

        // ---------- 1. 정상 생성 ----------
        System.out.println("=== [정상] 식품 상품 만들기 ===");
        FoodProduct milk = new FoodProduct("우유", 3000, 0, 20, "식품관", today.plusDays(7));
        System.out.println("id=" + milk.getId() + ", 이름=" + milk.getName()
                + ", 표시가격=" + milk.getDisplayPrice() + ", 재고=" + milk.getStock()
                + ", 매장=" + milk.getStoreName());
        System.out.println("분류=" + milk.getCategoryName() + ", 상세=" + milk.getDetailInfo()
                + ", 배송비=" + milk.getShippingFee());
        System.out.println("toString: " + milk);
        System.out.println("만료?=" + milk.isExpired() + ", 판매 가능?=" + milk.isSellable());

        // ---------- 2. 유통기한 경계: 식품만의 규칙 ----------
        System.out.println();
        System.out.println("=== [정상] 유통기한 경계 ===");
        FoodProduct todayBread = new FoodProduct("빵", 4000, 0, 5, "식품관", today);
        System.out.println("오늘까지인 빵: 만료?=" + todayBread.isExpired() + ", 판매 가능?=" + todayBread.isSellable());
        FoodProduct oldMilk = new FoodProduct("지난 우유", 3000, 0, 20, "식품관", today.minusDays(1));
        System.out.println("어제까지인 우유: 만료?=" + oldMilk.isExpired() + ", 판매 가능?=" + oldMilk.isSellable()
                + " (재고 " + oldMilk.getStock() + "개 있어도)");
        milk.setExpirationDate(today.minusDays(3));   // 관리자가 유통기한을 수정한 상황
        System.out.println("우유 유통기한을 3일 전으로 수정 → 판매 가능?=" + milk.isSellable());

        // ---------- 3. 유통기한 규칙 위반: 전부 "막힘"이 나와야 정상 ----------
        System.out.println();
        System.out.println("=== [예외] 식품 규칙 ===");
        try {
            new FoodProduct("사과", 5000, 0, 10, "식품관", null);
            System.out.println("[유통기한 null 생성] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[유통기한 null 생성] OK 막힘 -> " + e.getMessage());
        }
        try {
            milk.setExpirationDate(null);
            System.out.println("[유통기한 null 수정] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[유통기한 null 수정] OK 막힘 -> " + e.getMessage());
        }

        // ---------- 4. 다형성: Product 타입으로 받아도 식품 규칙이 적용되는지 ----------
        System.out.println();
        System.out.println("=== [정상] 다형성 ===");
        Product p = oldMilk;
        System.out.println("Product로 받아도 판매 가능?=" + p.isSellable() + " (식품 규칙 적용)");
    }
}
package check;   // src/check 폴더에 맞춘 패키지

import domain.productsub.ClothingProduct;   // 다른 패키지라 import 필요
import domain.product.Product;

/** [6번] ClothingProduct만 따로 확인하는 main. 정상 케이스와 예외 케이스를 모두 확인 */
public class ClothingCheck {

    public static void main(String[] args) {

        // ---------- 1. 정상 생성: 부모 기능을 물려받았는지 ----------
        System.out.println("=== [정상] 의류 상품 만들기 ===");
        ClothingProduct tee = new ClothingProduct("티셔츠", 20000, 10, 10, "셔츠하우스", " L ");
        System.out.println("id=" + tee.getId()
                + ", 이름=" + tee.getName()
                + ", 표시가격=" + tee.getDisplayPrice()      // 20000원 10% 할인 → 18000
                + ", 재고=" + tee.getStock()
                + ", 매장=" + tee.getStoreName());

        // ---------- 2. 자식이 채운 추상 메서드 3개 ----------
        System.out.println("분류=" + tee.getCategoryName()
                + ", 상세=" + tee.getDetailInfo()            // " L " → 공백 지워져서 "L"
                + ", 배송비=" + tee.getShippingFee());
        System.out.println("toString: " + tee);              // 부모 toString에 [의류]가 붙는지

        // ---------- 3. 사이즈 수정 ----------
        tee.setSize("XL");   // 관리자가 사이즈를 고친 상황
        System.out.println("사이즈 수정 후 상세=" + tee.getDetailInfo());

        // ---------- 4. 사이즈 규칙 위반: 전부 "막힘"이 나와야 정상 ----------
        System.out.println();
        System.out.println("=== [예외] 의류 사이즈 규칙 ===");
        try {
            new ClothingProduct("바지", 50000, 0, 3, "셔츠하우스", "  ");   // 사이즈 공백으로 생성
            System.out.println("[사이즈 공백 생성] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[사이즈 공백 생성] OK 막힘 -> " + e.getMessage());
        }
        try {
            tee.setSize(null);   // 사이즈를 null로 수정 시도
            System.out.println("[사이즈 null 수정] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[사이즈 null 수정] OK 막힘 -> " + e.getMessage()
                    + " (사이즈는 그대로 " + tee.getSize() + ")");
        }

        // ---------- 5. 부모 규칙도 그대로 적용되는지 ----------
        try {
            new ClothingProduct("바지", -50000, 0, 3, "셔츠하우스", "M");   // 음수 원가
            System.out.println("[음수 원가] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[음수 원가] OK 막힘 -> " + e.getMessage());   // Product의 검사가 동작
        }

        // ---------- 6. 다형성: 부모 타입(Product)으로 받아도 자식의 답이 나오는지 ----------
        System.out.println();
        System.out.println("=== [정상] 다형성 ===");
        Product p = tee;
        System.out.println("Product로 받아도 분류=" + p.getCategoryName() + ", 배송비=" + p.getShippingFee());
    }
}
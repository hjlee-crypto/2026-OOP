package check;   // src/check 폴더에 맞춘 패키지

import domain.product.Product;
import domain.productsub.ElectronicsProduct;

/** [8번] ElectronicsProduct만 따로 확인하는 main. 정상 케이스와 예외 케이스를 모두 확인 */
public class ElectronicsCheck {

    public static void main(String[] args) {

        // ---------- 1. 정상 생성 ----------
        System.out.println("=== [정상] 전자제품 만들기 ===");
        ElectronicsProduct tv = new ElectronicsProduct("TV", 1000000, 10, 3, "전자랜드관", 24);
        System.out.println("분류=" + tv.getCategoryName() + ", 상세=" + tv.getDetailInfo()
                + ", 배송비=" + tv.getShippingFee() + ", 표시가격=" + tv.getDisplayPrice());   // 900000, 배송비 0
        System.out.println("toString: " + tv);

        // ---------- 2. 보증기간 수정 ----------
        System.out.println();
        System.out.println("=== [정상] 보증기간 수정 ===");
        tv.setWarrantyMonths(36);
        System.out.println("수정 후: " + tv.getDetailInfo());
        tv.setWarrantyMonths(0);
        System.out.println("0개월(보증 없음)도 허용: " + tv.getDetailInfo());

        // ---------- 3. 예외: 전부 "막힘"이 나와야 정상 ----------
        System.out.println();
        System.out.println("=== [예외] 잘못된 값은 막혀야 함 ===");
        try {
            new ElectronicsProduct("라디오", 50000, 0, 3, "전자랜드관", -1);
            System.out.println("[음수 보증기간 생성] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[음수 보증기간 생성] OK 막힘 -> " + e.getMessage());
        }
        try {
            tv.setWarrantyMonths(-5);
            System.out.println("[음수 보증기간 수정] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[음수 보증기간 수정] OK 막힘 -> " + e.getMessage()
                    + " (보증기간은 그대로 " + tv.getWarrantyMonths() + "개월)");
        }
        try {
            new ElectronicsProduct("라디오", -50000, 0, 3, "전자랜드관", 12);   // 부모 검사도 물려받았는지
            System.out.println("[음수 원가] FAIL: 예외가 안 났음");
        } catch (IllegalArgumentException e) {
            System.out.println("[음수 원가] OK 막힘 -> " + e.getMessage());
        }

        // ---------- 4. 다형성 ----------
        System.out.println();
        System.out.println("=== [정상] 다형성 ===");
        Product p = tv;   // Product 변수로 받아도 전자제품의 답이 나옴
        System.out.println("Product로 받아도 분류=" + p.getCategoryName() + ", 배송비=" + p.getShippingFee()
                + ", 판매 가능=" + p.isSellable());
    }
}

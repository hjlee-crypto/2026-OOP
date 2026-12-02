package domain.product;

import domain.productsub.ClothingProduct;
import domain.productsub.ElectronicsProduct;
import domain.productsub.FoodProduct;
import java.time.LocalDate;                              // 날짜 클래스, String타입을 날짜 타입으로 변환
import java.time.format.DateTimeParseException;          // 날짜 변환에 실패된 예외 종류

/**
 * 상품 분류. 분류마다 고정된 정보(화면 이름, 배송비, 추가 입력 이름)를 한 곳에 모으고,
 * 그 분류의 상품 객체를 만들어 주는 create()도 분류가 직접 가진다.
 *
 * 전에는 자식 클래스마다 getCategoryName(), getShippingFee()를 오버라이딩해서 같은 모양이 반복됐다.
 * → 고정값은 여기에 두고, Product가 자기 분류를 기억해서 꺼내 쓰게 한다.
 * → 새 상품은 "if (분류 == 의류) ... else if (식품) ..." 대신 category.create(...) 한 줄로 만든다.
 */
// enum 클래스, 상수별 메서드 구현
public enum ProductCategory {

    // 옷 분류 객체 생성
    CLOTHING("의류", 2500, "사이즈") {
        // 이 파일 아래쪽의 abstract create()를 의류 방식으로 오버라이딩
        @Override
        //옷 객체를 만드는 메서드
        public Product create(String name, int originalPrice, int discountRate,
                              int stock, String storeName, String extra) {
            // 받은 정보를 통해 객체 생성 후 반환
            return new ClothingProduct(name, originalPrice, discountRate, stock, storeName, extra);
        }
    },

    // 음식 분류 객체 생성
    FOOD("식품", 3000, "유통기한(yyyy-MM-dd)") {
        // 이 파일 아래쪽의 abstract create()를 음식 방식으로 오버라이딩
        @Override
        // 음식 객체를 만드는 메서드
        public Product create(String name, int originalPrice, int discountRate,
                              int stock, String storeName, String extra) {
            // 빈 값 입력시 오류
            if (extra == null) {
                // 오류시 메서드를 멈추고 이 메서드를 부른 쪽에서 catch 찾기
                throw new IllegalArgumentException("식품은 유통기한을 입력해야 합니다.");
            }
            try {
                // LocalDate.parse 날짜 입력값 날짜 타입 변환 + 검사
                LocalDate expirationDate = LocalDate.parse(extra.trim());
                return new FoodProduct(name, originalPrice, discountRate, stock, storeName, expirationDate);
                // 날짜관련 문제 일시 catch
            } catch (DateTimeParseException e) {
                // 사용자가 읽을 한글 메시지로 바꿔서 던짐
                throw new IllegalArgumentException("유통기한은 yyyy-MM-dd 형식으로 입력해야 합니다. (예: 2026-12-01)");
            }
        }
    },

    // 전자제품 분류 객체 생성
    ELECTRONICS("전자제품", 0, "보증기간(개월)") {
        // 이 파일 아래쪽의 abstract create()를 전자제품 방식으로 오버라이딩
        @Override
        // 전자제품 객체를 만드는 메서드
        public Product create(String name, int originalPrice, int discountRate,
                              int stock, String storeName, String extra) {
            // 빈 값 입력시 오류
            if (extra == null) {
                throw new IllegalArgumentException("전자제품은 보증기간을 입력해야 합니다.");
            }
            try {
                // 보증기간 입력값 숫자 타입으로 변환 + 검사
                int warrantyMonths = Integer.parseInt(extra.trim());
                return new ElectronicsProduct(name, originalPrice, discountRate, stock, storeName, warrantyMonths);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("보증기간은 숫자로 입력해야 합니다. (예: 12)");
            }
        }
    };


    // 필드
    private final String label;         // 화면에 보여 줄 이름 (한 번 정하면 안 바뀜 → final)
    private final int shippingFee;      // 이 분류의 배송비
    private final String extraLabel;    // 관리자 화면에서 "분류 전용 입력칸" 이름 (의류 → "사이즈")


    // enum 생성자: 위 상수들을 만들 때 자동으로 한 번씩 실행됨 (바깥에서 new 할 수 없음)
    ProductCategory(String label, int shippingFee, String extraLabel) {
        this.label = label;
        this.shippingFee = shippingFee;
        this.extraLabel = extraLabel;
    }


    // private 값을 밖에서 읽을 수 있도록 함 (getter)
    public String getLabel() { return label; }
    public int getShippingFee() { return shippingFee; }
    public String getExtraLabel() { return extraLabel; }


    // 모든 분류가 가져야 하는 상품 생성 메서드, 위의 상수가 오버라이딩하여 값을 채움
    // extra: 분류 전용 값을 글자로 받음 (의류=사이즈, 식품=유통기한, 전자제품=보증기간)
    public abstract Product create(String name, int originalPrice, int discountRate,
                                   int stock, String storeName, String extra);


    // 출력하거나 메뉴에 보여 줄 때 CLOTHING 대신 "의류"가 나오게 함
    @Override
    public String toString() { return label; }
}

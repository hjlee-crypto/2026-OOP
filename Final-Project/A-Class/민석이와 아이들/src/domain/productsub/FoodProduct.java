package domain.productsub;   // 이 파일이 있는 폴더(productsub)와 같아야 함

import domain.product.Product;           // Product는 다른 패키지라 import 필요
import domain.product.ProductCategory;
import java.time.LocalDate;

public class FoodProduct extends Product {


    // 필드
    // FoodProduct에서 추가될 식품 정보 유통기한(LocalDate 타입), 수정가능, 캡슐화
    private LocalDate expirationDate;


    // 생성자: 부모 필드 5개(설명 삭제) + 분류는 super로 넘김 + 전용 필드 1개
    // public: 바깥(FoodCheck, 관리자 화면)에서 new로 식품 상품을 만들 수 있어야함
    public FoodProduct(String name, int originalPrice,
                       int discountRate, int stock, String storeName, LocalDate expirationDate) {
        // 공통 정보는 부모 클래스에서 검토, 저장
        // 분류(FOOD)를 함께 넘김 → 분류 이름·배송비는 부모가 enum에서 꺼내 씀
        super(name, originalPrice, discountRate, stock, storeName, ProductCategory.FOOD);
        // 유통기한은 현 클래스에서 setter로 검토, 저장
        setExpirationDate(expirationDate);
    }


    // Getter (값 꺼내기) private 필드 값들을 보여주기 위해서
    public LocalDate getExpirationDate() { return expirationDate; }


    // Setter (값 바꾸기 + 검사): 잘못된 값은 여기서 예외로 막는다
    public void setExpirationDate(LocalDate expirationDate) {
        if(expirationDate == null) {
            throw new IllegalArgumentException("식품은 유통기한을 입력해야 합니다.");
        }
        this.expirationDate = expirationDate;
    }

    // 유통기한이 지났는가? 오늘이 유통기한보다 뒤면 true (당일까지는 판매 가능)
    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    // 오버라이딩: 부모 규칙(재고 > 0)에 "유통기한이 안 지났을 것"을 덧붙임
    @Override
    public boolean isSellable() {
        return super.isSellable() && !isExpired();
    }


    // Product가 abstract로 비워 둔 빈칸(getDetailInfo)에 식품의 답을 씀
    // @Override: 부모 메서드를 다시 정의한다는 표시 (이름 오타가 있으면 컴파일러가 잡아 줌)


    /** 식품만의 특징 → 상품 표의 "상세정보" 칸 */
    @Override
    public String getDetailInfo() { return "유통기한: " + expirationDate; }

}
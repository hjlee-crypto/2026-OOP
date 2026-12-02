package domain.productsub;   // 이 파일이 있는 폴더(productsub)와 같아야 함

import domain.product.Product;           // Product는 다른 패키지라 import 필요
import domain.product.ProductCategory;

/**
 * 전자제품 상품. Product(부모)를 상속한다.
 * 부모에게 물려받는 것: 이름, 가격, 할인율, 재고, 매장, 표시가격 계산, 재고 증감, 분류 이름·배송비(enum)
 * 직접 추가하는 것:   보증기간(개월)
 * 직접 채우는 것:     상세 정보
 */
public class ElectronicsProduct extends Product {

    // 필드
    // 전자제품만 가진 정보: 보증기간(개월). 수정 가능, 캡슐화(private)
    private int warrantyMonths;


    // 생성자: 부모 공통 필드 5개 + 전용 필드 1개 (분류는 ELECTRONICS로 고정해서 넘김)
    // public: 바깥(ElectronicsCheck, 관리자 화면)에서 new로 전자제품을 만들 수 있어야 함
    public ElectronicsProduct(String name, int originalPrice,
                              int discountRate, int stock, String storeName, int warrantyMonths) {
        // 공통 정보는 부모 클래스에서 검토, 저장 / 분류(ELECTRONICS)를 함께 넘김
        super(name, originalPrice, discountRate, stock, storeName, ProductCategory.ELECTRONICS);
        // 보증기간은 현 클래스에서 setter로 검토, 저장
        setWarrantyMonths(warrantyMonths);
    }


    // Getter (값 꺼내기)
    public int getWarrantyMonths() { return warrantyMonths; }

    // Setter (값 바꾸기 + 검사): 잘못된 값은 여기서 예외로 막는다
    public void setWarrantyMonths(int warrantyMonths) {
        // 보증기간이 음수면 말이 안 됨 (0은 "보증 없음"으로 허용)
        if (warrantyMonths < 0) {
            throw new IllegalArgumentException("보증기간은 0개월 이상이어야 합니다.");
        }
        this.warrantyMonths = warrantyMonths;
    }


    // Product가 abstract로 비워 둔 빈칸(getDetailInfo)에 전자제품의 답을 씀
    /** 전자제품만의 특징 → 상품 표의 "상세정보" 칸 */
    @Override
    public String getDetailInfo() { return "보증기간: " + warrantyMonths + "개월"; }

}
package domain.productsub;   // 이 파일이 있는 폴더(productsub)와 같아야 함

import domain.product.Product;           // Product는 다른 패키지라 import 필요
import domain.product.ProductCategory;

/**
 * 의류 상품. Product(부모)를 상속한다.
 * 부모에게 물려받는 것: 이름, 가격, 할인율, 재고, 매장, 표시가격 계산, 재고 증감
 * 직접 추가하는 것:   사이즈
 * 직접 채우는 것:     상세 정보 (분류 이름·배송비는 ProductCategory enum에서 옴)
 */
// Product 클래스를 물려받아서 작성
public class ClothingProduct extends Product {


    //필드
    // ClothingProduct에서 추가될 의류 정보 사이즈(String타입), 수정가능, 캡슐화
    private String size;


    // 생성자: 부모 필드 5개(설명 삭제) + 분류는 super로 넘김 + 전용 필드 1개
    // public: 바깥(ClothingCheck, 관리자 화면)에서 new로 의류 상품을 만들 수 있어야 함
    public ClothingProduct(String name, int originalPrice,
                           int discountRate, int stock, String storeName, String size) {
        // 공통 정보는 부모 클래스에서 검토, 저장
        // 분류(CLOTHING)를 함께 넘김 → 분류 이름·배송비는 부모가 enum에서 꺼내 씀
        super(name, originalPrice, discountRate, stock, storeName, ProductCategory.CLOTHING);
        // 사이즈는 현 클래스에서 setter로 검토, 저장
        setSize(size);
    }


    // Getter (값 꺼내기) private 필드 값들을 보여주기 위해서
    public String getSize() { return size; }

    // Setter (값 바꾸기 + 검사): 잘못된 값은 여기서 예외로 막는다
    public void setSize(String size) {
        // 의류인데 사이즈가 없거나 공백뿐이면 막음
        if (size == null || size.trim().isEmpty()) {
            throw new IllegalArgumentException("의류는 사이즈를 입력해야 합니다.");
        }
        this.size = size.trim();   // 앞뒤 공백 지워서 저장 (" L " → "L")
    }


    // Product가 abstract로 비워 둔 빈칸(getDetailInfo)에 의류의 답을 씀
    // @Override: 부모 메서드를 다시 정의한다는 표시 (이름 오타가 있으면 컴파일러가 잡아 줌)


    /** 의류만의 특징 → 상품 표의 "상세정보" 칸 */
    @Override
    public String getDetailInfo() { return "사이즈: " + size; }

}
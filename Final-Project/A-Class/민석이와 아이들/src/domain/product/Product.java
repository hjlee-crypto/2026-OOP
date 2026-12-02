package domain.product;   // 폴더 경로 src/domain/product

/**
 * 백화점(온라인몰) 상품의 공통 부분을 정의한 클래스.
 *
 * 상품의 종류를 자식 클래스로 분류하고 자식 클래스로만 생성되게 하기 위해 추상클래스로 제작
 * (new Product() 직접 생성 불가, 추상 메서드는 자식이 반드시 구현)
 *
 * 모든 필드는 private → 바깥에서 직접 못 바꾸고, 검사가 들어 있는 메서드로만 바뀜 (은닉성)
 */
// 추상 클래스로 자식 클래스에서만 제작 가능하도록 만들고 각 자식 클래스로 제품을 분류
public abstract class Product {

    // 필드
    private static int nextId = 1;  // 모든 제품에 순차적으로 id를 부여

    private final int id;   // 이름이 같거나 바뀌어도 상품을 구분하기 위한 번호 (final 변경 불가)

    private String name;            // 제품명 (수정 가능)
    private int originalPrice;      // 원가 (할인 전 가격) (수정 가능)
    private int discountRate;       // 할인율 0~100 (%) (수정 가능)
    private int displayPrice;       // 표시가격. setter 없이 원가·할인율로 자동 계산
    private int stock;              // 재고. 생성 후에는 decreaseStock/increaseStock으로만 변경

    // 온라인 백화점의 입점 브랜드관 이름 (예: "셔츠하우스")
    // 모든 상품은 어느 브랜드관 상품인지 알아야 하므로 Product에 둔다
    private final String storeName;
    // 이 상품의 분류. 분류 이름·배송비 같은 고정값은 enum에 있고, 여기서는 "어느 분류인지"만 기억
    // 상품이 분류를 바꾸지 않으므로 final
    private final ProductCategory category;


    //  생성자
    //  생성순서: 공통 정보(매장 이름·분류 포함) -> 자식의 고유 특징
    //  protected: 자식 클래스가 super로 호출해 공통 정보를 채운다 (자식 전용)
    //  id와 displayPrice는 받지 않음 -> id 중복 방지, 가격 계산 실수 방지
    protected Product(String name, int originalPrice,
                      int discountRate, int stock, String storeName, ProductCategory category) {

        // 매장 이름이 없거나 공백뿐이면 빠르게 예외처리
        // throw 사용이유: 관리자 화면(AdminConsole)의 try-catch가 이 예외를 받아 오류 메시지를 보여 주고, 메뉴로 돌아가 다시 입력하게 함
        if (storeName == null || storeName.trim().isEmpty()) {
            // Java 기본 예외 객체에 메시지를 담아 던짐 → 나중에 catch에서 e.getMessage()로 꺼냄
            throw new IllegalArgumentException("매장 이름이 없습니다.");
        }
        this.storeName = storeName.trim();   // 앞뒤 공백을 지워서 저장 ("셔츠하우스 " 같은 실수 방지)


        // 분류가 없으면 분류 이름·배송비를 알 수 없으므로 빠르게 예외처리
        if (category == null) {
            throw new IllegalArgumentException("상품 분류가 없습니다.");
        }
        this.category = category;


        // setter를 거쳐 넣는다 → 생성할 때도 잘못된 값을 검사하기 위해
        // 대부분 위 매장정보 예외 처리와 동일한 방식
        setName(name);                   // 이름의 공백 예외
        setOriginalPrice(originalPrice); // 음수면 예외
        setDiscountRate(discountRate);   // 0~100 밖이면 예외
        setStock(stock);                 // 음수면 예외

        // 공통 검사를 모두 통과한 뒤 번호표를 뽑는다 → 이름·가격 등이 틀린 상품은 번호를 쓰지 않음
        // 단, 자식의 검사(사이즈·보증기간 등)는 이 뒤에 하므로 거기서 실패하면 번호가 하나 빔 (DB 자동 번호와 같음)
        this.id = nextId++;              // 지금 값을 id에 넣고, 그다음 nextId를 1 올림
    }


    //  분류 이름·배송비 같은 분류별 고정값은 enum(ProductCategory)에서 꺼내 온다
    //  → 자식 클래스가 같은 모양으로 오버라이딩할 필요가 없음
    /** 분류 이름: 자식이 오버라이딩하지 않아도 enum에서 꺼내 옴 (의류 → "의류") */
    public String getCategoryName() { return category.getLabel(); }

    //  추상 메서드: 종류마다 답이 달라서 자식이 반드시 구현 (몸통 { } 없이 세미콜론으로 끝남)
    /** 종류별 상세 정보 (의류 → "사이즈: L", 식품 → "유통기한: 2026-12-01") */
    public abstract String getDetailInfo();

    /** 배송비 기본값: enum에서 꺼내 옴. 규칙이 다른 상품만 오버라이딩 (isSellable과 같은 패턴) */
    public int getShippingFee() { return category.getShippingFee(); }


    //  기본 동작이 있고, 규칙이 다른 자식만 오버라이딩하는 메서드
    /** 판매 가능한가? 기본 규칙: 재고 1개 이상이면 OK
     *  식품은 "유통기한 안 지남" 조건을 덧붙이려고 오버라이딩한다 */
    public boolean isSellable() {
        return stock > 0;
    }


    //  표시가격 계산
    // 원가나 할인율이 바뀔 때마다 setter 안에서 호출 → 표시가격이 항상 최신
    // private: 바깥에서 부를 일이 없는 내부 도우미
    // 표시가격 계산 후 이 객체의 필드에 담는다
    private void updateDisplayPrice() {
        // (long)으로 바꿔 곱하는 이유 오버플로우 예방
        long discount = (long) originalPrice * discountRate / 100;
        this.displayPrice = (int) (originalPrice - discount);
    }


    //  재고 증감: 생성 후 재고는 이 두 메서드로만 바뀐다
    // 여기서 던진 예외는 이 메서드를 부른 화면(관리자 입고, 장바구니·주문)에서 catch해 사용자에게 보여 줌
    /** 재고를 quantity만큼 줄인다. (주문할 때 호출) */
    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            // 잘못된 값 수량이 0, 음수이면 예외 처리
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        } else if (quantity > stock) {
            // 수량은 정상인데 재고가 부족함
            throw new IllegalStateException("재고가 부족합니다: " + name
                    + " (재고 " + stock + "개, 요청 " + quantity + "개)");
        }
        stock -= quantity;  // 검사를 모두 통과하면 재고 - 수량
    }

    /** 재고를 quantity만큼 늘린다. (주문 취소, 입고할 때 호출) */
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }
        stock += quantity;
    }


    //  Getter (값 꺼내기) private 필드 값들을 보여주기 위해서
    public int getId() { return id; }
    public String getName() { return name; }
    public int getOriginalPrice() { return originalPrice; }   // 관리자 화면에서 원가 표시용
    public int getDiscountRate() { return discountRate; }    // 관리자 화면에서 할인율 표시용
    public int getDisplayPrice() { return displayPrice; }
    public int getStock() { return stock; }
    public String getStoreName() { return storeName; }
    public ProductCategory getCategory() { return category; }   // 분류별로 찾을 때 == 로 비교하는 용도

    // Setter (값 바꾸기 + 검사): 잘못된 값은 여기서 예외로 막는다
    public void setName(String name) {
        // null이거나 공백뿐인 이름("   ")을 막기 위해 trim 후 검사
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("제품명은 비워 둘 수 없습니다.");
        }
        this.name = name.trim();   // 앞뒤 공백 제거해서 저장
    }

    public void setOriginalPrice(int originalPrice) {
        if (originalPrice < 0) {
            throw new IllegalArgumentException("원가는 0원 이상이어야 합니다.");
        }
        this.originalPrice = originalPrice;
        updateDisplayPrice();      // 원가가 바뀌었으니 표시가격 다시 계산
    }

    public void setDiscountRate(int discountRate) {
        if (discountRate < 0 || discountRate > 100) {
            throw new IllegalArgumentException("할인율은 0~100 사이여야 합니다.");
        }
        this.discountRate = discountRate;
        updateDisplayPrice();      // 할인율이 바뀌었으니 표시가격 다시 계산
    }

    // private: 생성자에서만 사용. 아무 데서나 재고를 바꾸면 재고 검사를 건너뛸 수 있어서 막음
    private void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("재고는 0개 이상이어야 합니다.");
        }
        this.stock = stock;
    }

    // 표시가격 setter는 일부러 없음 → 원가·할인율로만 결정되는 값이라서


    //  출력용: 관리자 화면에서 "등록 완료: 5번 [의류] 셔츠 (27,000원)"처럼 상품을 한 줄로 보여 줄 때 사용
    // System.out.println(상품) 할 때 자동 호출. 없으면 "Product@1b6d3586" 같은 글자가 나옴 메모리 주소
    // getCategoryName()은 상품이 가진 분류(enum) 값에서 이름을 꺼내 옴 → 의류면 "[의류]", 식품이면 "[식품]"
    // (자식이 오버라이딩해서 달라지는 게 아니라, 분류 값이 달라서 결과가 달라짐)
    @Override   // Object의 toString()을 다시 정의 (이름에 오타가 있으면 컴파일러가 잡아준다)
    public String toString() {
        return "[" + getCategoryName() + "] " + name
                + " (" + String.format("%,d", displayPrice) + "원)";   // %,d → 27000을 27,000으로
    }
}
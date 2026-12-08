package product;

/**
 * 모든 상품의 공통 속성과 기능을 정의하는 추상 클래스.
 * - 추상성: 상품마다 다른 "최종 가격 계산" 방법을 추상 메소드로 선언한다.
 * - 은닉성: 필드를 private으로 숨기고, 값 변경은 검사가 있는 메소드로만 허용한다.
 *   잘못된 값이 들어오면 값을 바꾸지 않고 false를 돌려준다.
 */
public abstract class Product {
    private final int id;     // 상품 번호 (한 번 정해지면 바뀌지 않음)
    private String name;      // 상품 이름
    private int price;        // 정가 (원)
    private int stock;        // 재고 수량

    /** 값 검사는 ProductManager가 객체를 만들기 전에 끝낸다. */
    protected Product(int id, String name, int price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /** 실제로 판매되는 1개당 가격. 자식 클래스가 각자 다르게 구현한다. (다형성) */
    public abstract int getFinalPrice();

    /** 상품 종류 이름 (예: "일반", "할인 20%") */
    public abstract String getTypeName();

    /** 목록에 한 줄로 보여줄 정보 */
    public String getSummary() {
        return String.format("[%d] %s (%s) | %,d원 | 재고 %d개",
                id, name, getTypeName(), getFinalPrice(), stock);
    }

    /** 상세 조회용 정보. 자식 클래스가 내용을 덧붙일 수 있다. */
    public String getDetail() {
        return "상품 번호 : " + id + "\n"
                + "상품 이름 : " + name + "\n"
                + "상품 종류 : " + getTypeName() + "\n"
                + String.format("정가      : %,d원%n", price)
                + String.format("판매가    : %,d원%n", getFinalPrice())
                + "재고      : " + stock + "개";
    }

    // ===== 재고 관리: 재고는 이 메소드들로만 바뀐다 =====

    /** quantity개를 팔 수 있을 만큼 재고가 있는지 */
    public boolean hasStock(int quantity) {
        return quantity > 0 && stock >= quantity;
    }

    /** 주문 시 재고 차감. 수량이 잘못되었거나 재고가 부족하면 false */
    public boolean decreaseStock(int quantity) {
        if (!hasStock(quantity)) {
            return false;
        }
        stock -= quantity;
        return true;
    }

    /** 주문 취소 시 재고 복구. 수량이 잘못되었으면 false */
    public boolean increaseStock(int quantity) {
        if (quantity <= 0) {
            return false;
        }
        stock += quantity;
        return true;
    }

    // ===== getter / 검사가 있는 setter (성공하면 true) =====

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        this.name = name.trim();
        return true;
    }

    public int getPrice() {
        return price;
    }

    public boolean setPrice(int price) {
        if (price <= 0) {
            return false;
        }
        this.price = price;
        return true;
    }

    public int getStock() {
        return stock;
    }

    /** 관리자가 재고 수량을 직접 수정할 때 사용 */
    public boolean setStock(int stock) {
        if (stock < 0) {
            return false;
        }
        this.stock = stock;
        return true;
    }
}

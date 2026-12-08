package product;

/** 할인율이 적용되는 상품. 판매가 = 정가 x (100 - 할인율) / 100 */
public class DiscountProduct extends Product {
    public static final int MIN_RATE = 1;   // 최소 할인율 (%)
    public static final int MAX_RATE = 90;  // 최대 할인율 (%)

    private int discountRate; // 할인율 (%)

    public DiscountProduct(int id, String name, int price, int stock, int discountRate) {
        super(id, name, price, stock);
        this.discountRate = discountRate;
    }

    @Override
    public int getFinalPrice() {
        return getPrice() * (100 - discountRate) / 100;
    }

    @Override
    public String getTypeName() {
        return "할인 " + discountRate + "%";
    }

    @Override
    public String getDetail() {
        // 부모의 상세 정보에 할인율 줄만 덧붙인다
        return super.getDetail() + "\n할인율    : " + discountRate + "%";
    }

    public int getDiscountRate() {
        return discountRate;
    }

    /** 할인율이 1~90% 범위가 아니면 false */
    public boolean setDiscountRate(int discountRate) {
        if (discountRate < MIN_RATE || discountRate > MAX_RATE) {
            return false;
        }
        this.discountRate = discountRate;
        return true;
    }
}

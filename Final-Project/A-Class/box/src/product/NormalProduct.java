package product;

/** 할인이 없는 일반 상품. 판매가 = 정가 */
public class NormalProduct extends Product {

    public NormalProduct(int id, String name, int price, int stock) {
        super(id, name, price, stock);
    }

    @Override
    public int getFinalPrice() {
        return getPrice();
    }

    @Override
    public String getTypeName() {
        return "일반";
    }
}

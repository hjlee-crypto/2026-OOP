package subway.domain.menu;

/**
 * 음료. 세트 음료는 16oz(디스펜서) 기준이고, 캔 음료로 고르면 세트 가격이 조금 오른다.
 * 그 추가 금액은 음료 객체가 스스로 알려준다 (세트는 묻기만 하면 됨).
 */
public class Drink extends SideItem {

    /** 매장 가격표: 모든 캔 세트는 16oz 음료 세트 가격 +100원 */
    public static final int CAN_SET_EXTRA = 100;

    private final boolean can;

    /** 16oz 컵 음료 */
    public Drink(String name, int price) {
        this(name, price, false);
    }

    public Drink(String name, int price, boolean can) {
        super(name, price);
        this.can = can;
    }

    public boolean isCan() {
        return can;
    }

    /** 세트 음료로 골랐을 때 세트 가격에 더해지는 금액 */
    public int getSetExtra() {
        return can ? CAN_SET_EXTRA : 0;
    }

    @Override
    public String getCategoryLabel() {
        return "음료";
    }
}

package subway.domain.menu;

/**
 * 세트 종류와 세트 추가 요금(매장 판매가, 16oz 음료 기준). 세트는 모두 음료 + 사이드 1개로 구성된다.
 * 캔 음료를 고르면 Drink.CAN_SET_EXTRA(100원)가 더해진다.
 * 새 세트를 추가하려면 상수 하나와 SetSideItem 하위 클래스 하나를 만들면 된다.
 */
public enum SetType {
    COOKIE("쿠키 세트", 3_000),
    WEDGE("웨지감자 세트", 3_500),
    CHIPS("칩 세트", 3_000);

    private final String label;
    private final int upcharge;

    SetType(String label, int upcharge) {
        this.label = label;
        this.upcharge = upcharge;
    }

    public String getLabel() {
        return label;
    }

    public int getUpcharge() {
        return upcharge;
    }
}

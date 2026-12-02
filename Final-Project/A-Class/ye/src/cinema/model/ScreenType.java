package cinema.model;

/**
 * 상영 형태(2D / 3D / IMAX)와 각각의 추가 요금.
 * 정해진 몇 가지 값만 쓰기 때문에 enum으로 만들었다.
 * 추가 요금을 enum 안에 함께 두어서, 요금 계산 코드에 if문이 필요 없다.
 */
public enum ScreenType {

    TWO_D("2D", 0),
    THREE_D("3D", 3000),
    IMAX("IMAX", 5000);

    private final String label;
    private final int surcharge;   // 추가 요금(원)

    ScreenType(String label, int surcharge) {
        this.label = label;
        this.surcharge = surcharge;
    }

    public int getSurcharge() {
        return surcharge;
    }

    @Override
    public String toString() {
        return label;
    }
}

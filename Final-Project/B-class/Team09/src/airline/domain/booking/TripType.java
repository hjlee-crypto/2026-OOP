package airline.domain.booking;

/** 여정 종류 */
public enum TripType {
    ONE_WAY("편도"),
    ROUND_TRIP("왕복");

    private final String displayName;

    /** 화면에 표시할 이름을 지정해 여정 종류 상수를 만든다. */
    TripType(String displayName) {
        this.displayName = displayName;
    }

    /** 화면에 표시할 여정 종류 이름(편도/왕복)을 반환한다. */
    public String getDisplayName() {
        return displayName;
    }

    /** 문자열 출력용 표시 이름을 반환한다. */
    @Override
    public String toString() {
        return displayName;
    }
}

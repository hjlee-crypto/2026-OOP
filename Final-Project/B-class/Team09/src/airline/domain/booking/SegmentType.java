package airline.domain.booking;

/**
 * 여정의 구간. 편도는 가는 편만, 왕복은 가는 편과 오는 편이 있다.
 * 좌석·수하물·체크인은 구간마다 따로 관리한다.
 */
public enum SegmentType {
    OUTBOUND("가는 편"),
    INBOUND("오는 편");

    private final String displayName;

    /** 화면에 표시할 이름을 지정해 구간 상수를 만든다. */
    SegmentType(String displayName) {
        this.displayName = displayName;
    }

    /** 화면에 표시할 구간 이름(가는 편/오는 편)을 반환한다. */
    public String getDisplayName() {
        return displayName;
    }

    /** 문자열 출력용 표시 이름을 반환한다. */
    @Override
    public String toString() {
        return displayName;
    }
}

package airline.domain.booking;

/**
 * 예약 전체의 상태와 허용되는 상태 변화.
 * 예약 확정 → 취소만 가능하다. 체크인은 구간(BookingSegment)마다 따로 기록한다.
 */
public enum BookingStatus {
    CONFIRMED("예약 확정"),
    CANCELLED("취소됨");

    private final String displayName;

    /** 화면에 표시할 이름을 지정해 상태 상수를 만든다. */
    BookingStatus(String displayName) {
        this.displayName = displayName;
    }

    /** 현재 상태에서 next 상태로 바꿀 수 있는지 판단한다. 확정 → 취소만 허용한다. */
    public boolean canTransitionTo(BookingStatus next) {
        return this == CONFIRMED && next == CANCELLED;
    }

    /** 화면에 표시할 상태 이름을 반환한다. */
    public String getDisplayName() {
        return displayName;
    }

    /** 콤보박스·문자열 출력용 표시 이름을 반환한다. */
    @Override
    public String toString() {
        return displayName;
    }
}

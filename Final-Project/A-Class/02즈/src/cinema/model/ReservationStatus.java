package cinema.model;

public enum ReservationStatus {
    CONFIRMED("예약완료"),
    CANCELLED("취소됨");

    private final String label;

    ReservationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

package cinema.exception;

public class ReservationNotFoundException extends CinemaException {
    public ReservationNotFoundException(String id) {
        super("예약 번호를 찾을 수 없습니다: " + id);
    }
}

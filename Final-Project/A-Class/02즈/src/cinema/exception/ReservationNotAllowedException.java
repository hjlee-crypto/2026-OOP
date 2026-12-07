package cinema.exception;

/** 연령 제한, 이미 시작한 상영, 인원 초과 등 예약 규칙 위반. */
public class ReservationNotAllowedException extends CinemaException {
    public ReservationNotAllowedException(String message) {
        super(message);
    }
}

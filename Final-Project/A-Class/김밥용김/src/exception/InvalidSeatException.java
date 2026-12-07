package exception;

/** 존재하지 않는 좌석이거나 같은 좌석을 중복 선택했을 때 발생한다. */
public class InvalidSeatException extends ReservationException {
    public InvalidSeatException(String message) {
        super(message);
    }
}

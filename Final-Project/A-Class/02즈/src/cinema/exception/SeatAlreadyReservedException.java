package cinema.exception;

public class SeatAlreadyReservedException extends CinemaException {
    public SeatAlreadyReservedException(String seatCode) {
        super("이미 예약된 좌석입니다: " + seatCode);
    }
}

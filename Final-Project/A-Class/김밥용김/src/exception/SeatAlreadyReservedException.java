package exception;

/** 이미 예매된 좌석을 다시 예매하려 할 때 발생한다 (중복 예매 방지). */
public class SeatAlreadyReservedException extends ReservationException {
    public SeatAlreadyReservedException(String seatCode) {
        super("이미 예매된 좌석입니다: " + seatCode);
    }
}

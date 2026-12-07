package exception;

/** 예매 도메인에서 발생하는 모든 업무 예외의 최상위 클래스. UI는 이 타입 하나만 잡으면 된다. */
public class ReservationException extends RuntimeException {
    public ReservationException(String message) {
        super(message);
    }
}

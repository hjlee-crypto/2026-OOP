package airline.exception;

/** 예약 마감 시간이 지난 항공권을 예약하려는 경우 */
public class BookingClosedException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public BookingClosedException(String message) {
        super(message);
    }

    /** 알림창 제목 "예약 마감"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "예약 마감";
    }
}

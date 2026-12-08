package airline.exception;

/** 예약번호와 성이 일치하는 예약이 없을 때 */
public class BookingNotFoundException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public BookingNotFoundException(String message) {
        super(message);
    }

    /** 알림창 제목 "예약 조회 실패"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "예약 조회 실패";
    }
}

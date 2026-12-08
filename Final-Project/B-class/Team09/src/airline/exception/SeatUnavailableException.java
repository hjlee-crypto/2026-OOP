package airline.exception;

/** 이미 예약된 좌석을 고르거나 한 좌석을 두 명이 고른 경우 */
public class SeatUnavailableException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public SeatUnavailableException(String message) {
        super(message);
    }

    /** 알림창 제목 "좌석 선택 불가"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "좌석 선택 불가";
    }
}

package airline.exception;

/** 체크인 가능 시간이 아니거나 이미 체크인한 경우 */
public class CheckInNotAvailableException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public CheckInNotAvailableException(String message) {
        super(message);
    }

    /** 알림창 제목 "체크인 불가"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "체크인 불가";
    }
}

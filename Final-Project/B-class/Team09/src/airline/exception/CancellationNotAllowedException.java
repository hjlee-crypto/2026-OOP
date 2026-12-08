package airline.exception;

/** 이미 취소됐거나 체크인을 마쳤거나 출발한 예약을 취소하려는 경우 */
public class CancellationNotAllowedException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public CancellationNotAllowedException(String message) {
        super(message);
    }

    /** 알림창 제목 "취소 불가"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "취소 불가";
    }
}

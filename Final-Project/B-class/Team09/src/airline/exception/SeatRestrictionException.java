package airline.exception;

/** 좌석은 비어 있지만 이 승객이 앉을 수 없는 경우 (비상구석 나이 제한, 다른 등급 좌석 등) */
public class SeatRestrictionException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public SeatRestrictionException(String message) {
        super(message);
    }

    /** 알림창 제목 "좌석 이용 제한"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "좌석 이용 제한";
    }
}

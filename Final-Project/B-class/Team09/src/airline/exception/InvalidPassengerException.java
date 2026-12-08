package airline.exception;

/** 인원 구성, 이름, 나이, 여권, 보호자 규칙을 어겼을 때 */
public class InvalidPassengerException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public InvalidPassengerException(String message) {
        super(message);
    }

    /** 알림창 제목 "탑승객 정보 확인"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "탑승객 정보 확인";
    }
}

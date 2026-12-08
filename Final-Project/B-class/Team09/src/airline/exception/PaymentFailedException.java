package airline.exception;

/** 결제 수단의 규칙(할부 최소 금액, 간편결제 한도 등)에 걸린 경우 */
public class PaymentFailedException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public PaymentFailedException(String message) {
        super(message);
    }

    /** 알림창 제목 "결제 실패"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "결제 실패";
    }
}

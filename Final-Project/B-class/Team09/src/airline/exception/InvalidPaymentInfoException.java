package airline.exception;

/** 결제 정보 형식이 잘못된 경우 (카드번호, 유효기간, CVC, 계좌번호 등) */
public class InvalidPaymentInfoException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public InvalidPaymentInfoException(String message) {
        super(message);
    }

    /** 알림창 제목 "결제 정보 확인"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "결제 정보 확인";
    }
}

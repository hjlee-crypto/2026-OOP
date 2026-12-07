package subway.exception;

/** 카드 한도 초과, 잔액 부족 등 결제 실패 */
public class PaymentException extends SubwayException {

    public PaymentException(String message) {
        super(message);
    }
}

package subway.exception;

/** 빈 장바구니 주문, 다른 고객의 주문 취소 시도 등 */
public class OrderException extends SubwayException {

    public OrderException(String message) {
        super(message);
    }
}

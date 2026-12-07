package subway.exception;

/** 현재 주문 상태에서 허용되지 않는 상태 변경 (예: 제조 중 주문 취소) */
public class InvalidOrderStateException extends SubwayException {

    public InvalidOrderStateException(String message) {
        super(message);
    }
}

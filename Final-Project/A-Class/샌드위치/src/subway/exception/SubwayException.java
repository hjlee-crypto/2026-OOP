package subway.exception;

/** 앱에서 발생하는 모든 업무 예외의 부모 클래스 */
public class SubwayException extends RuntimeException {

    public SubwayException(String message) {
        super(message);
    }
}

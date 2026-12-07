package subway.exception;

/** 포인트 부족, 최소 사용 기준 미달 등 */
public class PointException extends SubwayException {

    public PointException(String message) {
        super(message);
    }
}

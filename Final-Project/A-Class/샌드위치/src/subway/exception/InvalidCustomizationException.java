package subway.exception;

/** 빵 미선택, 선택 개수 초과 등 커스터마이징 규칙 위반 */
public class InvalidCustomizationException extends SubwayException {

    public InvalidCustomizationException(String message) {
        super(message);
    }
}

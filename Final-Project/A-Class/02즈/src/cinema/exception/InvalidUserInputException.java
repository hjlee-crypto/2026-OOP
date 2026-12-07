package cinema.exception;

/** 회원가입 입력값 검증 실패 */
public class InvalidUserInputException extends CinemaException {
    public InvalidUserInputException(String message) {
        super(message);
    }
}

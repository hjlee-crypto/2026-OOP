package cinema.exception;

public class DuplicateUserException extends CinemaException {
    public DuplicateUserException(String userId) {
        super("이미 사용 중인 아이디입니다: " + userId);
    }
}

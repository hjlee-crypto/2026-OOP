package cinema.exception;

/** 아이디가 없거나 비밀번호가 틀린 경우 (어느 쪽인지 알려주지 않는다). */
public class LoginFailedException extends CinemaException {
    public LoginFailedException() {
        super("아이디 또는 비밀번호가 올바르지 않습니다.");
    }
}

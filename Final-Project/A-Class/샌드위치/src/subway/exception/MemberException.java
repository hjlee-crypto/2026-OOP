package subway.exception;

/** 아이디 중복, 잘못된 아이디 형식 등 회원가입 실패 */
public class MemberException extends SubwayException {

    public MemberException(String message) {
        super(message);
    }
}

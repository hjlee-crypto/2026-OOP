package airline.exception;

/** 회원가입·로그인 규칙 위반 (아이디 형식, 비밀번호 불일치, 중복 아이디 등) */
public class AuthException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public AuthException(String message) {
        super(message);
    }

    /** 알림창 제목 "로그인 확인"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "로그인 확인";
    }
}

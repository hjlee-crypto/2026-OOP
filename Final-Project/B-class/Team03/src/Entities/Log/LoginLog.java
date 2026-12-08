package Entities.Log;

import Entities.Account.Account;

// Log를 상속받는 로그인 기록 클래스
public class LoginLog extends Log {

    // 생성자
    public LoginLog(Account user, String content) {
        super(user, content);
    }

    // 행동 종류 반환
    @Override
    public String getActionType() {
        return "Login";
    }
}
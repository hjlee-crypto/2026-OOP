package Entities.Log;

import Entities.Account.Account;

// Log를 상속받는 구독 기록 클래스
public class SubscriptionLog extends Log {

    // 생성자
    public SubscriptionLog(Account user, String content) {
        super(user, content);
    }

    // 행동 종류 반환
    @Override
    public String getActionType() {
        return "Subscription";
    }
}
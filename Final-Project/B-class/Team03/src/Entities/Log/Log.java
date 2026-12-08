package Entities.Log;

import java.time.LocalDateTime;
import Entities.Account.Account;
import Entities.Interfaces.Timestamped;

// 행동 기록의 공통 정보를 관리하는 추상 클래스
public abstract class Log implements Timestamped {

    // 속성
    private final Account user;
    private final String content;
    private final LocalDateTime timestamp;

    // 생성자
    public Log(Account user, String content) {
        this.user = user;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    // 행동을 수행한 사용자 반환
    public Account getUser() {
        return user;
    }

    // 행동 내용 반환
    public String getContent() {
        return content;
    }

    // 행동 발생 시간 반환
    @Override
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    // 행동 종류를 반환하는 추상 메소드
    public abstract String getActionType();
}
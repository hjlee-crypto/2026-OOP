package Entities;

import java.time.LocalDateTime;
import Entities.Account.Account;
import Entities.Interfaces.Timestamped;

// 채널 구독 정보를 관리하는 클래스
public class Subscription implements Timestamped {

    // 속성
    private final Account user;
    private final Channel channel;
    private final LocalDateTime timestamp;

    // 생성자
    public Subscription(Account user, Channel channel) {
        this.user = user;
        this.channel = channel;
        this.timestamp = LocalDateTime.now();
    }

    // 구독한 사용자 반환
    public Account getUser() {
        return user;
    }

    // 구독 대상 채널 반환
    public Channel getChannel() {
        return channel;
    }

    // 구독 날짜 및 시간 반환
    @Override
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
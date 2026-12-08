package Entities.Account;

import java.util.ArrayList;
import java.util.List;
import Entities.Subscription;
import Entities.Interfaces.Identifiable;

// 계정의 공통 정보와 기능을 관리하는 추상 클래스
public abstract class Account implements Identifiable {

    // 속성
    private final String userId;
    private final String nickname;
    private final List<Subscription> subscriptions;

    // 생성자
    public Account(String userId, String nickname) {
        this.userId = userId;
        this.nickname = nickname;
        this.subscriptions = new ArrayList<>();
    }

    // 사용자 아이디 반환
    @Override
    public String getId() {
        return userId;
    }

    // 닉네임 반환
    public String getNickname() {
        return nickname;
    }

    // 구독 목록 반환
    public List<Subscription> getSubscriptions() {
        return new ArrayList<>(subscriptions);
    }

    // 구독 정보 추가
    public void addSubscription(Subscription subscription) {
        subscriptions.add(subscription);
    }

    // 구독 정보 삭제
    public void removeSubscription(Subscription subscription) {
        subscriptions.remove(subscription);
    }

    // 계정 종류를 반환하는 추상 메소드
    public abstract String getAccountType();
}
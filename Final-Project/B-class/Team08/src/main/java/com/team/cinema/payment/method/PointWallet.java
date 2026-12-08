package com.team.cinema.payment.method;

import org.springframework.stereotype.Component;

/** 은닉성: 잔액은 private 이며 use()/restore() 로만 바뀐다. (회원 기능이 없어 시연용 지갑 하나를 공유) */
@Component
public class PointWallet {
    private int balance = 50_000;

    public synchronized void use(int amount) {
        if (amount > balance)
            throw new IllegalStateException("포인트가 부족합니다. (잔액 " + balance + "P)");
        balance -= amount;
    }

    public synchronized void restore(int amount) { balance += amount; }

    public synchronized int getBalance() { return balance; }
}

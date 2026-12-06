package com.bank.model;

/**
 * [상속성] 예금 계좌. 만기 개월 수를 가지며 이자 계산만 다르다.
 */
public class SavingsAccount extends Account {

    private final int months;

    public SavingsAccount(String accountNumber, String ownerName, long initialBalance, int months) {
        super(accountNumber, ownerName, initialBalance, new InterestPolicy.Savings(months));
        this.months = months;
    }

    public int getMonths() { return months; }

    @Override
    public String getAccountTypeName() { return "예금"; }

    @Override
    public long calculateInterest() {
        return getInterestPolicy().calculateInterest(getBalance());
    }
}

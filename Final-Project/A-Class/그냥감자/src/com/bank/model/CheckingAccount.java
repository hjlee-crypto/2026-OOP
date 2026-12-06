package com.bank.model;

/**
 * [상속성] 입출금 계좌. 공통 필드/메서드는 Account에서 그대로 물려받고
 * 이자 계산만 오버라이딩한다.
 */
public class CheckingAccount extends Account {

    public CheckingAccount(String accountNumber, String ownerName, long initialBalance) {
        super(accountNumber, ownerName, initialBalance, new InterestPolicy.Checking());
    }

    @Override
    public String getAccountTypeName() { return "입출금"; }

    @Override
    public long calculateInterest() {
        return getInterestPolicy().calculateInterest(getBalance());
    }
}

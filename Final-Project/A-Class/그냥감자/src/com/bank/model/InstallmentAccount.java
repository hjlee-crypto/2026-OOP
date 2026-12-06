package com.bank.model;

/**
 * [상속성] 적금 계좌. 매월 납입금과 납입 회차를 가지며 이자 계산만 다르다.
 *
 * 중복 지급 방지 규칙은 InterestPolicy.Installment.isPayableOnce()가 선언하고
 * 지급 절차는 Account 한 곳에만 있으므로, 이 클래스는 지급 로직을 갖지 않는다.
 */
public class InstallmentAccount extends Account {

    private final long monthlyDeposit;
    private final int months;

    public InstallmentAccount(String accountNumber, String ownerName, long monthlyDeposit, int months) {
        super(accountNumber, ownerName, 0L,
                new InterestPolicy.Installment(monthlyDeposit, months));
        this.monthlyDeposit = monthlyDeposit;
        this.months = months;
    }

    public long getMonthlyDeposit() { return monthlyDeposit; }
    public int getMonths() { return months; }

    @Override
    public String getAccountTypeName() { return "적금"; }

    @Override
    public long calculateInterest() {
        return getInterestPolicy().calculateInterest(getBalance());
    }
}

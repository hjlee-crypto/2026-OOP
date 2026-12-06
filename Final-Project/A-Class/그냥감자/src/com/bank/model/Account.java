package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InvalidInputException;

/**
 * [추상성] 모든 계좌의 공통 뼈대.
 *
 * 책임은 "자기 잔액을 지키는 것" 하나로 제한한다.
 *  - balance는 private으로 잠그고 deposit()/withdraw()/applyInterest()로만 변경한다(은닉성). setter 없음.
 *  - 이자 "계산"은 InterestPolicy에, 이자 "지급 절차"는 이 클래스에 있다.
 *  - 목록 관리/검색/개설은 서비스 계층(Bank, AccountRepository)이 담당한다.
 *
 * [중복 지급 방지] "1회 지급 상품인가"를 InterestPolicy.isPayableOnce()가 선언하고,
 * 지급 절차와 플래그는 이 클래스 한 곳에만 존재한다.
 *  -> 새 계좌 종류가 만기 일시 지급이어도 Account 코드는 고치지 않는다.
 */
public abstract class Account {

    private final String accountNumber;
    private final String ownerName;
    private final InterestPolicy interestPolicy;

    /** [은닉성] 외부에서 직접 접근 불가. 변경은 오직 deposit/withdraw/applyInterest 경로만. */
    private long balance;

    /** 1회 지급 상품의 이자 지급 여부. 매회 지급 상품에서는 항상 false로 남는다. */
    private boolean interestPaid;

    protected Account(String accountNumber, String ownerName, long initialBalance,
                      InterestPolicy interestPolicy) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new InvalidInputException("계좌번호는 비어 있을 수 없습니다.");
        }
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new InvalidInputException("예금주명은 비어 있을 수 없습니다.");
        }
        if (interestPolicy == null) {
            throw new InvalidInputException("이자 정책은 반드시 지정해야 합니다.");
        }
        if (initialBalance < 0) {
            throw new InvalidAmountException("최초 입금액은 0원 이상이어야 합니다.", initialBalance);
        }
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.interestPolicy = interestPolicy;
        this.balance = initialBalance;
    }

    // ---------- 공통 조회 ----------
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public long getBalance() { return balance; }
    public InterestPolicy getInterestPolicy() { return interestPolicy; }
    public boolean isInterestPaid() { return interestPaid; }

    /** 계좌 종류 이름(다형적 표시용) */
    public abstract String getAccountTypeName();

    /**
     * [추상성 + 다형성] 계좌 종류별 이자 계산.
     * 하위 클래스는 이 메서드만 오버라이딩한다.
     */
    public abstract long calculateInterest();

    // ---------- 금액 변경 (유일한 통로) ----------
    public void deposit(long amount) {
        validatePositive(amount);
        balance += amount;
    }

    public void withdraw(long amount) {
        validatePositive(amount);
        ensureSufficient(amount);
        balance -= amount;
    }

    /**
     * 이자를 잔액에 반영한다.
     * 1회 지급 상품(적금)은 이미 지급했으면 0원을 돌려주고 아무 것도 바꾸지 않는다.
     */
    public long applyInterest() {
        if (interestPolicy.isPayableOnce() && interestPaid) {
            return 0L;
        }
        long interest = calculateInterest();
        if (interest > 0) {
            balance += interest;
            if (interestPolicy.isPayableOnce()) {
                interestPaid = true;
            }
        }
        return interest;
    }

    // ---------- 내부 유틸 ----------
    /** 금액 검증: 0원 이하/음수는 업무 규칙 위반이므로 전용 예외로 알린다. */
    private void validatePositive(long amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("금액은 0원보다 커야 합니다. 입력값: " + amount, amount);
        }
    }

    private void ensureSufficient(long amount) {
        if (balance < amount) {
            throw new InsufficientBalanceException(accountNumber, amount, balance);
        }
    }

    @Override
    public String toString() {
        return String.format("%-12s | %-6s | %-10s | %,14d원 | %.2f%%",
                accountNumber, getAccountTypeName(), ownerName, balance,
                interestPolicy.getAnnualRate());
    }
}

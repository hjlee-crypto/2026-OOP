package com.bank.service;

import com.bank.exception.UnsupportedAccountTypeException;
import com.bank.model.Account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 은행의 "창구" 역할. 화면(Main)이 쓰는 단일 진입점이다.
 *
 * 책임을 나눠 갖는다.
 *  - 계좌 저장/조회  -> AccountRepository
 *  - 계좌 생성 규칙  -> AccountFactory (종류 코드로 조회)
 *  - 이자 계산/지급  -> Account + InterestPolicy
 *  - 번호 발급       -> 이 클래스(접두어 + 일련번호)
 *
 * [OCP] 새 상품은 register(new XxxFactory()) 한 줄로 추가되고,
 * 개설 요청은 종류 코드 문자열 하나로 처리된다. 이 클래스는 수정할 필요가 없다.
 */
public class Bank {

    private final String bankName;
    private final AccountRepository accountRepository = new AccountRepository();
    private final Map<String, AccountFactory> factories = new LinkedHashMap<>();
    private long sequence = 1000L;

    public Bank(String bankName) {
        this.bankName = bankName;
        register(new AccountFactory.Checking());
        register(new AccountFactory.Savings());
        register(new AccountFactory.Installment());
    }

    /** 상품 등록. 새 계좌 종류를 붙이는 유일한 지점. */
    public Bank register(AccountFactory factory) {
        factories.put(factory.typeCode(), factory);
        return this;
    }

    public String getBankName() { return bankName; }

    // ---------- 계좌 개설/조회 ----------
    /**
     * 종류 코드 기반 개설. 새 상품이 늘어도 이 메서드는 그대로다(OCP).
     * @param months 개월 수가 필요 없는 상품은 0을 넘긴다.
     */
    public Account openAccount(String typeCode, String ownerName, long amount, int months) {
        AccountFactory factory = findFactory(typeCode);
        String accountNumber = String.format("%s-%04d", factory.numberPrefix(), ++sequence);
        Account account = factory.create(accountNumber, ownerName, amount, months);
        accountRepository.save(account);
        return account;
    }

    public Account findAccount(String accountNumber) {
        return accountRepository.get(accountNumber);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    /** 등록된 상품 목록(화면의 종류 선택 안내용). */
    public List<AccountFactory> getFactories() {
        return Collections.unmodifiableList(new ArrayList<>(factories.values()));
    }

    /** 종류 코드로 상품 조회. 없는 코드면 UnsupportedAccountTypeException. */
    public AccountFactory getFactory(String typeCode) {
        return findFactory(typeCode);
    }

    private AccountFactory findFactory(String typeCode) {
        AccountFactory factory = factories.get(typeCode);
        if (factory == null) {
            throw new UnsupportedAccountTypeException(typeCode,
                    new ArrayList<>(factories.keySet()));
        }
        return factory;
    }

    // ---------- 이자 ----------
    /** 이자 지급 결과 1건. 화면 표시에 필요한 값만 담는다. */
    public static class InterestResult {

        private final Account account;
        private final long interest;

        public InterestResult(Account account, long interest) {
            this.account = account;
            this.interest = interest;
        }

        public Account getAccount() { return account; }
        public long getInterest() { return interest; }
        public boolean isPaid() { return interest > 0; }
    }

    /** 전체 계좌에 이자를 한 번씩 지급하고, 계좌별 결과를 돌려준다. */
    public List<InterestResult> applyInterestToAll() {
        List<InterestResult> results = new ArrayList<>();
        for (Account account : accountRepository.findAll()) {
            results.add(new InterestResult(account, account.applyInterest()));
        }
        return Collections.unmodifiableList(results);
    }

    public long getTotalBalance() {
        long total = 0L;
        for (Account account : accountRepository.findAll()) {
            total += account.getBalance();
        }
        return total;
    }
}

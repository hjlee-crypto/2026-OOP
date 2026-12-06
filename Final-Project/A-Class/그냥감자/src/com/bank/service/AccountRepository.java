package com.bank.service;

import com.bank.exception.AccountNotFoundException;
import com.bank.model.Account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [SRP] 계좌 "저장/조회"만 담당한다.
 *
 * Main이 List<Account>를 직접 들고 다니지 않도록 저장 책임을 한 곳에 모은다.
 * 계산/업무 규칙은 다른 객체(Account, InterestPolicy, Bank)가 맡는다.
 */
public class AccountRepository {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public void save(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    /** 없으면 예외. 호출부가 null 검사를 반복하지 않도록 한다. */
    public Account get(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    public boolean exists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    /** 방어적 복사본. 외부에서 목록을 변형할 수 없다. */
    public List<Account> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(accounts.values()));
    }

    public int count() {
        return accounts.size();
    }
}

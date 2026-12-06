package bank.service;

import bank.domain.Account;
import bank.domain.Money;
import bank.repository.AccountRepository;
import bank.repository.AccountRepository.AccountPair;

import java.math.BigDecimal;
import java.util.List;

public final class TransferService {
    private final AccountRepository accounts;

    public TransferService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public List<Account> accounts() {
        return accounts.findAll();
    }

    public void transfer(String from, String to, BigDecimal amount) {
        if (from.equals(to)) {
            throw new IllegalArgumentException("출금 계좌와 입금 계좌를 다르게 선택하세요.");
        }
        BigDecimal value = Money.positive(amount);
        accounts.updatePair(from, to, pair -> new AccountPair(
                pair.first().withdraw(value), pair.second().deposit(value)));
    }
}

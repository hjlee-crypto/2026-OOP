package bank.repository;

import bank.domain.Account;

import java.util.List;
import java.util.function.UnaryOperator;

public interface AccountRepository {
    record AccountPair(Account first, Account second) {}

    List<Account> findAll();

    /** Reads two distinct accounts and commits both replacements as one operation. */
    void updatePair(String firstNumber, String secondNumber, UnaryOperator<AccountPair> update);
}

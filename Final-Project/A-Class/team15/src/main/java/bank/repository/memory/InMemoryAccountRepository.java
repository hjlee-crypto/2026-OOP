package bank.repository.memory;

import bank.domain.Account;
import bank.repository.AccountRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public final class InMemoryAccountRepository implements AccountRepository {
    private Map<String, Account> accounts = new LinkedHashMap<>();
    private boolean updating;

    public InMemoryAccountRepository(List<Account> initialAccounts) {
        for (Account account : initialAccounts) {
            if (accounts.putIfAbsent(account.number(), account) != null) {
                throw new IllegalArgumentException("중복된 계좌번호입니다.");
            }
        }
    }

    @Override public synchronized List<Account> findAll() {
        return List.copyOf(accounts.values());
    }

    @Override public synchronized void updatePair(String firstNumber, String secondNumber,
                                                  UnaryOperator<AccountPair> update) {
        if (updating) throw new IllegalStateException("계좌 갱신 작업을 중첩할 수 없습니다.");
        if (firstNumber.equals(secondNumber)) throw new IllegalArgumentException("서로 다른 계좌를 선택하세요.");
        AccountPair current = new AccountPair(requireAccount(firstNumber), requireAccount(secondNumber));
        updating = true;
        try {
            AccountPair replacement = update.apply(current);
            if (!firstNumber.equals(replacement.first().number()) || !secondNumber.equals(replacement.second().number())) {
                throw new IllegalArgumentException("갱신할 계좌번호가 일치하지 않습니다.");
            }
            Map<String, Account> next = new LinkedHashMap<>(accounts);
            next.put(firstNumber, replacement.first());
            next.put(secondNumber, replacement.second());
            accounts = next;
        } finally {
            updating = false;
        }
    }

    private Account requireAccount(String number) {
        Account account = accounts.get(number);
        if (account == null) throw new IllegalArgumentException("존재하지 않는 계좌입니다.");
        return account;
    }
}

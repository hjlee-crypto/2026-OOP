package bank;

import bank.domain.Account;
import bank.domain.Deposit;
import bank.domain.InstallmentSavings;
import bank.repository.memory.InMemoryAccountRepository;
import bank.service.TransferService;
import bank.ui.MainFrame;

import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.util.List;

public final class BankApp {
    private BankApp() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var accounts = new InMemoryAccountRepository(List.of(
                    new Account("110-100001-01", "홍길동", BigDecimal.valueOf(100_000)),
                    new Account("110-100002-01", "김지수", BigDecimal.valueOf(50_000))));
            var rate = new BigDecimal("3.0");
            MainFrame.open(new TransferService(accounts),
                    List.of(new Deposit(rate, 12), new InstallmentSavings(rate, 12)));
        });
    }
}

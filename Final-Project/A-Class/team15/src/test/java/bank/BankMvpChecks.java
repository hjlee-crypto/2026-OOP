package bank;

import bank.domain.Account;
import bank.domain.Deposit;
import bank.domain.FinancialProduct;
import bank.domain.InstallmentSavings;
import bank.repository.memory.InMemoryAccountRepository;
import bank.service.TransferService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class BankMvpChecks {
    private BankMvpChecks() {}

    public static void main(String[] args) {
        checkTransfer();
        checkProductEstimates();
        System.out.println("Bank MVP checks passed.");
    }

    private static void checkTransfer() {
        var repository = new InMemoryAccountRepository(List.of(
                new Account("A", "홍길동", won(100_000)),
                new Account("B", "김지수", won(50_000))));
        var service = new TransferService(repository);

        service.transfer("A", "B", won(10_000));
        same(List.of(won(90_000), won(60_000)), balances(service));

        rejected(() -> service.transfer("A", "B", won(100_000)));
        rejected(() -> service.transfer("A", "missing", won(1)));
        rejected(() -> service.transfer("A", "A", won(1)));
        rejected(() -> service.transfer("A", "B", won(0)));
        rejected(() -> service.transfer("A", "B", new BigDecimal("1.5")));
        rejected(() -> repository.updatePair("A", "B", pair -> {
            pair.first().withdraw(won(10));
            throw new IllegalArgumentException("Simulated update failure");
        }));
        same(List.of(won(90_000), won(60_000)), balances(service));
    }

    private static void checkProductEstimates() {
        FinancialProduct deposit = new Deposit(won(3), 12);
        FinancialProduct installment = new InstallmentSavings(won(3), 12);

        var lumpSum = deposit.estimate(won(100_000));
        same(new FinancialProduct.Estimate(won(100_000), won(3_000)), lumpSum);
        same(won(103_000), lumpSum.total());

        var monthly = installment.estimate(won(100_000));
        same(new FinancialProduct.Estimate(won(1_200_000), won(19_500)), monthly);
        same(won(1_219_500), monthly.total());
        rejected(() -> installment.estimate(won(-1)));
    }

    private static List<BigDecimal> balances(TransferService service) {
        return service.accounts().stream().map(Account::balance).toList();
    }

    private static BigDecimal won(long amount) { return BigDecimal.valueOf(amount); }

    private static void same(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }

    private static void rejected(Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected the operation to be rejected");
    }
}

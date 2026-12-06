package bank.ui;

import bank.domain.Account;
import bank.service.TransferService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

final class TransferPanel extends JPanel {
    private record AccountChoice(String number, String owner) {
        @Override public String toString() { return owner + " · " + number; }
    }

    private final TransferService transfers;
    private final JComboBox<AccountChoice> source;
    private final JComboBox<AccountChoice> destination;
    private final JTextField amount = new JTextField(13);
    private final JLabel feedback = Ui.feedback("이체할 계좌와 금액을 선택하세요.");
    private final DefaultTableModel balances = new DefaultTableModel(new String[]{"계좌번호", "예금주", "잔액"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    TransferPanel(TransferService transfers) {
        super(new BorderLayout(0, 10));
        this.transfers = transfers;
        List<Account> accounts = transfers.accounts();
        var choices = accounts.stream().map(account -> new AccountChoice(account.number(), account.owner()))
                .toArray(AccountChoice[]::new);
        source = new JComboBox<>(choices);
        destination = new JComboBox<>(choices);
        if (choices.length >= 2) destination.setSelectedIndex(1);

        var form = new Ui.Form().addField("출금 계좌", source).addField("입금 계좌", destination)
                .addField("이체 금액 (원)", amount);
        var inputs = Ui.surface(new BorderLayout(0, 5));
        inputs.add(form, BorderLayout.NORTH);
        JButton send = Ui.primary("이체", this::transfer);
        send.setEnabled(choices.length >= 2);
        inputs.add(Ui.buttons(send), BorderLayout.SOUTH);
        amount.addActionListener(event -> send.doClick());

        var table = new JTable(balances);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setPreferredScrollableViewportSize(new Dimension(320, 105));
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        presentBalances(accounts);

        var columns = new JPanel(new GridLayout(1, 2, 10, 0));
        columns.add(Ui.section("이체", Ui.inset(inputs)));
        columns.add(Ui.section("샘플 계좌 잔액", Ui.scroll(table)));
        add(columns, BorderLayout.NORTH);
        add(feedback, BorderLayout.SOUTH);
    }

    private void transfer() {
        try {
            AccountChoice from = source.getItemAt(source.getSelectedIndex());
            AccountChoice to = destination.getItemAt(destination.getSelectedIndex());
            var value = Ui.amount(amount);
            transfers.transfer(from.number(), to.number(), value);
            presentBalances(transfers.accounts());
            Ui.showResult(feedback, Ui.won(value) + " 이체 완료", Ui.GREEN, Ui.GREEN_PALE);
            amount.setText("");
        } catch (IllegalArgumentException e) {
            Ui.showResult(feedback, e.getMessage(), Ui.RED, Ui.RED_PALE);
        }
    }

    private void presentBalances(List<Account> accounts) {
        balances.setRowCount(0);
        for (Account account : accounts) {
            balances.addRow(new Object[]{account.number(), account.owner(), Ui.won(account.balance())});
        }
    }
}

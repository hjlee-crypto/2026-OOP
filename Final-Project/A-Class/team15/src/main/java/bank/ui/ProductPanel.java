package bank.ui;

import bank.domain.FinancialProduct;

import javax.swing.*;
import java.awt.*;
import java.util.List;

final class ProductPanel extends JPanel {
    private final JComboBox<FinancialProduct> product;
    private final JTextField payment = new JTextField(13);
    private final JLabel terms = Ui.muted("");
    private final JLabel principal = Ui.heading("—", 15);
    private final JLabel interest = Ui.heading("—", 15);
    private final JLabel total = Ui.heading("—", 18);
    private final JLabel feedback = Ui.feedback("세전 예상 금액");

    ProductPanel(List<FinancialProduct> products) {
        super(new BorderLayout(0, 10));
        product = new JComboBox<>(products.toArray(FinancialProduct[]::new));

        var form = new Ui.Form().addField("상품", product).addField("약정 조건", terms)
                .addField("납입액 (원)", payment);
        var inputs = Ui.surface(new BorderLayout(0, 5));
        inputs.add(Ui.muted("예금은 일시납, 적금은 월 납입액"), BorderLayout.NORTH);
        inputs.add(form, BorderLayout.CENTER);
        inputs.add(Ui.buttons(Ui.primary("계산", this::calculate)), BorderLayout.SOUTH);

        total.setForeground(Ui.BLUE);
        var estimate = new Ui.Form().addField("납입 원금", principal).addField("예상 이자", interest)
                .addField("만기 예상액", total);
        var columns = new JPanel(new GridLayout(1, 2, 10, 0));
        columns.add(Ui.section("예금·적금 계산", Ui.inset(inputs)));
        columns.add(Ui.section("예상 수령액", Ui.inset(estimate)));
        add(columns, BorderLayout.NORTH);
        add(feedback, BorderLayout.SOUTH);

        payment.addActionListener(event -> calculate());
        product.addActionListener(event -> showProduct());
        showProduct();
    }

    private FinancialProduct selectedProduct() {
        return product.getItemAt(product.getSelectedIndex());
    }

    private void showProduct() {
        FinancialProduct selected = selectedProduct();
        terms.setText("연 " + Ui.pct(selected.rate()) + " · " + selected.months() + "개월");
        clearEstimate();
        Ui.showResult(feedback, "세전 예상 금액", Ui.MUTED, Ui.PALE);
    }

    private void calculate() {
        try {
            var estimate = selectedProduct().estimate(Ui.amount(payment));
            principal.setText(Ui.won(estimate.principal()));
            interest.setText(Ui.won(estimate.interest()));
            total.setText(Ui.won(estimate.total()));
            Ui.showResult(feedback, "계산 완료 · 세전 예상 금액", Ui.GREEN, Ui.GREEN_PALE);
        } catch (IllegalArgumentException e) {
            clearEstimate();
            Ui.showResult(feedback, e.getMessage(), Ui.RED, Ui.RED_PALE);
        }
    }

    private void clearEstimate() {
        principal.setText("—");
        interest.setText("—");
        total.setText("—");
    }
}

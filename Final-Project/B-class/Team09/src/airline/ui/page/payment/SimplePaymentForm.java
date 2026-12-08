package airline.ui.page.payment;

import airline.exception.InvalidPaymentInfoException;
import airline.payment.PaymentMethod;
import airline.payment.SimplePayment;

import javax.swing.JComboBox;

/**
 * 간편결제 폼: 서비스 선택만 받는다 (카카오페이 / 네이버페이 / 토스페이).
 * 1회 결제 한도 검사는 SimplePayment가 결제할 때 한다.
 */
public class SimplePaymentForm extends AbstractPaymentForm {

    private final JComboBox<String> providerBox =
            new JComboBox<>(SimplePayment.PROVIDERS.toArray(new String[0]));

    /** 간편결제 서비스 선택 콤보박스를 배치한다. */
    public SimplePaymentForm() {
        addField("간편결제", providerBox, 0, 0, 150);
        fillRemainingSpace(1);
    }

    /** 결제 수단 선택 버튼에 표시할 이름을 반환한다. */
    @Override
    public String getTitle() {
        return "간편결제";
    }

    /** 선택한 서비스로 간편결제 객체를 만든다. */
    @Override
    public PaymentMethod createPayment() throws InvalidPaymentInfoException {
        return new SimplePayment((String) providerBox.getSelectedItem());
    }

    /** 결제 후 선택을 첫 항목으로 되돌린다. */
    @Override
    public void clear() {
        providerBox.setSelectedIndex(0);
    }
}

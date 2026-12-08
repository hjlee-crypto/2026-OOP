package airline.ui.page.payment;

import airline.exception.InvalidPaymentInfoException;
import airline.payment.BankTransferPayment;
import airline.payment.PaymentMethod;

import javax.swing.JComboBox;
import javax.swing.JTextField;

/**
 * 실시간 계좌이체 입력 폼: 은행 | 계좌번호 | 예금주 | [시연용 예시 입력]
 *
 * 계좌번호는 은행마다 하이픈 위치가 달라서 숫자만 받는다 (최대 14자리).
 * 자릿수(10~14)와 예금주 검사는 BankTransferPayment 생성자가 한다.
 */
public class BankTransferForm extends AbstractPaymentForm {

    private static final int ACCOUNT_MAX_DIGITS = 14;

    private final JComboBox<String> bankBox =
            new JComboBox<>(BankTransferPayment.BANKS.toArray(new String[0]));
    private final JTextField accountField = new JTextField();
    private final JTextField holderField = new JTextField();

    /** 은행·계좌번호·예금주 입력칸을 배치하고 계좌번호에 숫자 자동 정리를 건다. */
    public BankTransferForm() {
        AutoFormatFilter.install(accountField, raw -> InputFormats.digits(raw, ACCOUNT_MAX_DIGITS));

        addField("은행", bankBox, 0, 0, 150);
        addField("계좌번호", accountField, 1, 0, 230);
        addField("예금주", holderField, 2, 0, 140);
        addSampleButton(3, 0, this::fillSample);
        fillRemainingSpace(4);
    }

    /** 결제 수단 선택 버튼에 표시할 이름을 반환한다. */
    @Override
    public String getTitle() {
        return "계좌이체";
    }

    /** 입력값으로 계좌이체 결제 객체를 만든다. 형식 검사는 BankTransferPayment 생성자가 한다. */
    @Override
    public PaymentMethod createPayment() throws InvalidPaymentInfoException {
        return new BankTransferPayment((String) bankBox.getSelectedItem(), accountField.getText(),
                holderField.getText());
    }

    /** [시연용 예시 입력] 버튼 동작. 형식 검사를 통과하는 예시 계좌와 예금주를 채운다. */
    private void fillSample() {
        bankBox.setSelectedIndex(0);
        accountField.setText("12345678901234");
        holderField.setText("홍길동");
    }

    /** 결제 후 계좌번호·예금주 입력을 지운다. */
    @Override
    public void clear() {
        accountField.setText("");
        holderField.setText("");
    }
}

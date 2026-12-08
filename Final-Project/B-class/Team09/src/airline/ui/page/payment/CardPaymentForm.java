package airline.ui.page.payment;

import airline.exception.InvalidPaymentInfoException;
import airline.payment.CreditCardPayment;
import airline.payment.PaymentMethod;

import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.util.Arrays;

/**
 * 신용카드 입력 폼.
 *
 *   카드사 | 카드번호(4자리마다 자동 띄어쓰기) | 유효기간(MMYY, 입력하면 MM/YY로 표시) | [시연용 예시 입력]
 *   CVC   | 생년월일 6자리 | 비밀번호 앞 2자리 | 할부
 *
 * 형식 검사(자릿수, 카드번호 체크섬, 월 01~12 등)는 CreditCardPayment 생성자가 한다.
 * 이 폼은 입력을 받고 모양만 정리한다.
 * CVC와 비밀번호는 화면에 ●로 가려지는 JPasswordField로 받는다.
 */
public class CardPaymentForm extends AbstractPaymentForm {

    /** 시연용 카드번호. 카드번호 체크섬(Luhn)을 통과하는 국제 표준 테스트 번호다. */
    private static final String SAMPLE_CARD_NUMBER = "4111111111111111";

    /** 할부 선택지: 0번째는 일시불, 나머지는 2~12개월 */
    private static final String[] INSTALLMENTS = buildInstallments();

    private final JComboBox<String> companyBox =
            new JComboBox<>(CreditCardPayment.CARD_COMPANIES.toArray(new String[0]));
    private final JTextField numberField = new JTextField();
    private final JTextField expiryField = new JTextField();
    private final JPasswordField cvcField = new JPasswordField();
    private final JTextField birthField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> installmentBox = new JComboBox<>(INSTALLMENTS);

    /** 카드 입력칸을 배치하고 카드번호·유효기간·숫자 칸에 자동 서식을 건다. */
    public CardPaymentForm() {
        // 입력할 때마다 자동으로 모양을 맞춘다 (숫자 외 문자 제거, 길이 제한, 띄어쓰기)
        AutoFormatFilter.install(numberField, InputFormats::cardNumber);
        AutoFormatFilter.install(expiryField, InputFormats::expiry);
        AutoFormatFilter.install(cvcField, raw -> InputFormats.digits(raw, 4));      // 아멕스는 4자리
        AutoFormatFilter.install(birthField, raw -> InputFormats.digits(raw, 6));
        AutoFormatFilter.install(passwordField, raw -> InputFormats.digits(raw, 2));

        // 첫째 줄
        addField("카드사", companyBox, 0, 0, 150);
        addField("카드번호", numberField, 1, 0, 230);
        addField("유효기간 (MMYY)", expiryField, 2, 0, 110);
        addSampleButton(3, 0, this::fillSample);
        // 둘째 줄
        addField("CVC", cvcField, 0, 1, 150);
        addField("생년월일 6자리", birthField, 1, 1, 230);
        addField("비밀번호 앞 2자리", passwordField, 2, 1, 90);
        addField("할부", installmentBox, 3, 1, 120);
        fillRemainingSpace(4);
    }

    /** 결제 수단 선택 버튼에 표시할 이름을 반환한다. */
    @Override
    public String getTitle() {
        return "신용카드";
    }

    /** 입력값으로 신용카드 결제 객체를 만든다. CVC·비밀번호 글자 배열은 사용 후 지운다. */
    @Override
    public PaymentMethod createPayment() throws InvalidPaymentInfoException {
        // getPassword()는 String이 아니라 char[]를 준다. 다 쓴 배열은 0으로 덮어서 메모리에 남기지 않는다.
        char[] cvc = cvcField.getPassword();
        char[] password = passwordField.getPassword();
        try {
            return new CreditCardPayment((String) companyBox.getSelectedItem(), numberField.getText(),
                    expiryField.getText(), new String(cvc), birthField.getText(), new String(password),
                    selectedInstallmentMonths());
        } finally {
            Arrays.fill(cvc, '\0');
            Arrays.fill(password, '\0');
        }
    }

    /**
     * [시연용 예시 입력] 버튼 동작. 형식 검사를 통과하는 예시 값을 채운다.
     * 자동 서식 필터를 거치므로 카드번호는 4자리씩, 유효기간은 MM/YY로 표시된다.
     */
    private void fillSample() {
        companyBox.setSelectedIndex(0);
        numberField.setText(SAMPLE_CARD_NUMBER);
        expiryField.setText("1230");          // 2030년 12월
        cvcField.setText("123");
        birthField.setText("950315");
        passwordField.setText("12");
        installmentBox.setSelectedIndex(0);   // 일시불
    }

    /** 결제 후 모든 카드 입력을 지운다. */
    @Override
    public void clear() {
        numberField.setText("");
        expiryField.setText("");
        cvcField.setText("");
        birthField.setText("");
        passwordField.setText("");
        installmentBox.setSelectedIndex(0);
    }

    /** 할부 콤보박스 위치 → 개월 수. 0번(일시불)은 0, 1번(2개월)은 2, … */
    private int selectedInstallmentMonths() {
        int index = installmentBox.getSelectedIndex();
        return index <= 0 ? 0 : index + 1;
    }

    /** 할부 선택 항목(일시불, 2~12개월)을 만든다. */
    private static String[] buildInstallments() {
        String[] items = new String[CreditCardPayment.MAX_INSTALLMENT_MONTHS];   // 일시불 + 2~12개월 = 12개
        items[0] = "일시불";
        for (int months = 2; months <= CreditCardPayment.MAX_INSTALLMENT_MONTHS; months++) {
            items[months - 1] = months + "개월";
        }
        return items;
    }
}

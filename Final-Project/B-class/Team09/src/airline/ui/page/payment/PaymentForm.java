package airline.ui.page.payment;

import airline.exception.InvalidPaymentInfoException;
import airline.payment.PaymentMethod;

import javax.swing.JComponent;

/**
 * 결제 수단별 입력 폼이 지켜야 하는 약속.
 *
 * [다형성] PaymentPage는 지금 선택된 폼이 카드인지 계좌이체인지 모른 채
 *         createPayment()만 호출한다. 결제 수단이 하나 늘어도 PaymentPage는 고칠 필요가 없다 (개방-폐쇄 원칙).
 */
public interface PaymentForm {

    /** 결제 수단 선택 버튼에 쓸 이름. 예) "신용카드" */
    String getTitle();

    /** 화면에 붙일 입력칸 묶음 */
    JComponent getComponent();

    /**
     * 입력값으로 결제 수단 객체를 만든다.
     * 형식 검사는 결제 클래스(CreditCardPayment 등)의 생성자가 하고, 틀리면 예외를 던진다.
     */
    PaymentMethod createPayment() throws InvalidPaymentInfoException;

    /** 입력값을 모두 지운다 (결제가 끝난 뒤 카드번호 등이 화면에 남지 않도록) */
    void clear();
}

package com.team.cinema.payment.method;

/** 카드 결제(모의). 할부는 5만원 이상일 때 2~12개월만 가능하다. 카드번호는 받지 않는다. */
public class CardPayment extends ValidatedPaymentMethod {
    static final int MIN_INSTALLMENT_AMOUNT = 50_000;

    private final int installmentMonths;   // 0 = 일시불

    public CardPayment(int installmentMonths) {
        if (installmentMonths != 0 && (installmentMonths < 2 || installmentMonths > 12))
            throw new IllegalArgumentException("할부는 2~12개월만 선택할 수 있습니다.");
        this.installmentMonths = installmentMonths;
    }

    @Override
    protected void approve(int amount) {
        if (installmentMonths > 0 && amount < MIN_INSTALLMENT_AMOUNT)
            throw new IllegalStateException("할부는 5만원 이상부터 가능합니다.");
    }

    @Override public void refund(int amount) { /* 모의 결제: 카드 승인 취소 */ }

    @Override public String getName() {
        return installmentMonths == 0 ? "카드(일시불)" : "카드(" + installmentMonths + "개월 할부)";
    }
}

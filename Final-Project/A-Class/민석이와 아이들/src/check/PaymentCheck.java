package check;

import domain.customer.*;
import domain.payment.*;

public class PaymentCheck {
    private static int count;

    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name);
        count++;
    }

    public static void main(String[] args) {
        PaymentService service = new PaymentService();
        Customer a = new Customer(1, "A");
        Customer b = new Customer(2, "B");
        CardPayment card = new CardPayment(1500000);
        BankTransferPayment bank = new BankTransferPayment(600000);
        GiftCardPayment gift = new GiftCardPayment(10000);
        PointPayment point = new PointPayment(a);

        PaymentReceipt r1 = service.pay(a, card, 500000);
        check("카드 결제 및 VIP 승급", r1 != null && card.getAvailableLimit() == 1000000
                && a.getGrade() == MembershipGrade.VIP && a.getPoints() == 5000);
        check("카드 영수증 금액", r1.getAmount() == 500000 && r1.getEarnedPoints() == 5000);

        PaymentReceipt r2 = service.pay(a, bank, 500000);
        check("계좌이체 및 VVIP 승급", r2 != null && bank.getBalance() == 100000
                && a.getGrade() == MembershipGrade.VVIP && a.getPoints() == 20000);

        PaymentReceipt r3 = service.pay(a, gift, 1000);
        check("상품권 결제 및 적립", r3 != null && gift.getBalance() == 9000
                && a.getPoints() == 20050);

        PaymentReceipt r4 = service.pay(a, point, 1000);
        check("포인트 결제는 적립 및 실적 제외", r4 != null && a.getPoints() == 19050
                && a.getTotalPurchaseAmount() == 1001000
                && r4.getEarnedPoints() == 0 && r4.getPurchaseAmount() == 0);

        check("다른 고객의 포인트 결제 거부", service.pay(b, point, 100) == null
                && a.getPoints() == 19050);
        check("카드 한도 부족", service.pay(a, card, 1000001) == null
                && card.getAvailableLimit() == 1000000);
        check("계좌 잔액 부족", service.pay(a, bank, 100001) == null
                && bank.getBalance() == 100000);
        check("상품권 잔액 부족", service.pay(a, gift, 9001) == null
                && gift.getBalance() == 9000);
        check("포인트 부족", service.pay(a, point, 19051) == null
                && a.getPoints() == 19050);

        for (PaymentMethod method : new PaymentMethod[]{card, bank, gift, point}) {
            check("0원 및 음수 결제 거부: " + method.getClass().getSimpleName(),
                    service.pay(a, method, 0) == null && service.pay(a, method, -1) == null);
        }
        check("실패 후 고객 상태 불변", a.getPoints() == 19050
                && a.getTotalPurchaseAmount() == 1001000);
        check("null 고객 및 결제 수단 거부", service.pay(null, card, 100) == null
                && service.pay(a, null, 100) == null);
        check("초기 잔액 음수 거부", rejectsNegativeCard());
        check("다른 고객의 포인트 직접 결제 보호", !point.supportsCustomer(b));
        check("결제 기록에 실제 결제 수단 저장", r1.getPaymentMethod() == card);
        check("포인트 결제 성공 시 잔액 차감", a.getPoints() == 19050);

        // 남은 카드 한도보다 큰 금액을 방지하고 적립 포인트 오버플로도 검사한다.
        check("잔액 부족 시 카드 한도 불변", service.pay(a, card, 1100000) == null
                && card.getAvailableLimit() == 1000000);
        a.addPoints(Integer.MAX_VALUE - a.getPoints());
        check("포인트 오버플로 방지", service.pay(a, card, 100) == null
                && card.getAvailableLimit() == 1000000);

        System.out.println("PaymentCheck: " + count + " passed");
    }

    private static boolean rejectsNegativeCard() {
        try {
            new CardPayment(-1);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }
}

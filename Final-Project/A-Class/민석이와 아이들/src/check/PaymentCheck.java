package check;
import domain.customer.*;
import domain.payment.*;

public class PaymentCheck {
    private static int count;
    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name); count++;
    }
    public static void main(String[] args) {
        PaymentService s = new PaymentService();
        Customer a = new Customer(1,"A"), b = new Customer(2,"B");
        CardPayment card = new CardPayment(1500000);
        BankTransferPayment bank = new BankTransferPayment(600000);
        GiftCardPayment gift = new GiftCardPayment(10000);
        PointPayment point = new PointPayment(a);
        PaymentReceipt r1 = s.pay(a,card,500000);
        check("카드 및 VIP 승급, 이전 등급 적립", r1!=null && card.getAvailableLimit()==1000000 && a.getGrade()==MembershipGrade.VIP && a.getPoints()==5000);
        PaymentReceipt r2 = s.pay(a,bank,500000);
        check("계좌 및 VVIP 승급", r2!=null && bank.getBalance()==100000 && a.getGrade()==MembershipGrade.VVIP && a.getPoints()==20000);
        PaymentReceipt r3 = s.pay(a,gift,1000);
        check("상품권 및 VVIP 적립", r3!=null && gift.getBalance()==9000 && a.getPoints()==20050);
        PaymentReceipt r4 = s.pay(a,point,1000);
        check("포인트 결제 혜택 제외", r4!=null && a.getPoints()==19050 && a.getTotalPurchaseAmount()==1001000 && r4.getEarnedPoints()==0 && r4.getPurchaseAmount()==0);
        check("다른 고객 포인트 거부", s.pay(b,point,100)==null && a.getPoints()==19050);
        check("카드 한도 부족", s.pay(a,card,1000001)==null && card.getAvailableLimit()==1000000);
        check("계좌 잔액 부족", s.pay(a,bank,100001)==null && bank.getBalance()==100000);
        check("상품권 잔액 부족", s.pay(a,gift,9001)==null && gift.getBalance()==9000);
        check("포인트 부족", s.pay(a,point,19051)==null && a.getPoints()==19050);
        for (PaymentMethod m : new PaymentMethod[]{card,bank,gift,point}) {
            check("0원/음수 거부: " + m.getClass().getSimpleName(), s.pay(a,m,0)==null && s.pay(a,m,-1)==null);
        }
        check("실패 후 고객 상태 불변", a.getPoints()==19050 && a.getTotalPurchaseAmount()==1001000);
        check("포인트 환불", s.refund(r4) && a.getPoints()==20050);
        check("상품권 환불", s.refund(r3) && gift.getBalance()==10000 && a.getPoints()==20000);
        check("계좌 환불 및 VIP 강등", s.refund(r2) && bank.getBalance()==600000 && a.getPoints()==5000 && a.getGrade()==MembershipGrade.VIP);
        check("카드 환불 및 NORMAL 강등", s.refund(r1) && card.getAvailableLimit()==1500000 && a.getPoints()==0 && a.getTotalPurchaseAmount()==0 && a.getGrade()==MembershipGrade.NORMAL);
        check("중복 환불 거부", !s.refund(r1) && card.getAvailableLimit()==1500000);
        PaymentReceipt r5=s.pay(a,card,10000);
        PaymentReceipt r6=s.pay(a,point,100);
        check("적립 포인트 부족 환불 실패", !s.refund(r5) && !r5.isRefunded() && card.getAvailableLimit()==1490000 && a.getTotalPurchaseAmount()==10000 && a.getPoints()==0);
        check("포인트 복원 후 환불 재시도", s.refund(r6) && s.refund(r5) && a.getPoints()==0 && a.getTotalPurchaseAmount()==0);
        check("null 요청 거부", s.pay(null,card,100)==null && s.pay(a,null,100)==null && !s.refund(null));
        check("미결제 금액 환불 거부", !card.refund(1) && !bank.refund(1) && !gift.refund(1) && !point.refund(1));
        a.addPoints(Integer.MAX_VALUE);
        check("포인트 오버플로 예방", s.pay(a,card,100)==null && card.getAvailableLimit()==1500000);
        System.out.println("PaymentCheck: " + count + " passed");
    }
}

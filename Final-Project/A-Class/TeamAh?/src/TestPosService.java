import service.PosService;

import product.Product;
import product.GeneralProduct;
import product.RestrictedProduct;

import discount.PercentDiscount;

import payment.CashPayment;
import payment.CardPayment;

import sale.SaleRecord;

public class TestPosService{

    public static void main(String[] args){

        PosService pos=new PosService();

        // 1. 상품 등록
        pos.registerProduct(new GeneralProduct("101","콜라",2000,20,true));
        pos.registerProduct(new GeneralProduct("102","과자",1500,30,false));
        pos.registerProduct(new GeneralProduct("103","우유",1800,15,true));
        pos.registerProduct(new RestrictedProduct("104","맥주",3000,10));

        System.out.println("===== 상품 등록 테스트 =====");
        System.out.println("상품 종류: "+pos.getProducts().size());
        System.out.println("상품 검색: "+pos.findProduct("101").getName());


        // 2. 장바구니 추가
        pos.addToCart("101");
        pos.addToCart("101");
        pos.addToCart("102");

        System.out.println("\n===== 장바구니 테스트 =====");
        System.out.println("콜라 수량: "+pos.getCart().getQuantity("101"));
        System.out.println("상품 총금액: "+pos.getSubtotal());


        // 3. 할인 적용
        pos.setDiscountPolicy(new PercentDiscount());

        System.out.println("\n===== 할인 테스트 =====");
        System.out.println("할인금액: "+pos.getDiscountAmount());
        System.out.println("최종 결제금액: "+pos.getFinalAmount());


        // 4. 현금 결제
        CashPayment cash=new CashPayment(10000);

        SaleRecord record1=pos.checkout(cash,false);

        System.out.println("\n===== 현금 결제 테스트 =====");
        System.out.println("결제금액: "+record1.getFinalAmount());
        System.out.println("거스름돈: "+cash.getChange());
        System.out.println("콜라 재고: "+pos.findProduct("101").getStock());
        System.out.println("과자 재고: "+pos.findProduct("102").getStock());
        System.out.println("장바구니 비었는가: "+pos.getCart().isEmpty());


        // 5. 카드 결제
        pos.addToCart("101");
        pos.addToCart("101");
        pos.addToCart("101");

        CardPayment card=new CardPayment("1001",pos.getCardServer());

        SaleRecord record2=pos.checkout(card,false);

        System.out.println("\n===== 카드 결제 테스트 =====");
        System.out.println("결제금액: "+record2.getFinalAmount());
        System.out.println("콜라 재고: "+pos.findProduct("101").getStock());


        // 6. 카드 잔액 부족
        pos.addToCart("101");
        pos.addToCart("101");

        System.out.println("\n===== 잔액 부족 테스트 =====");

        try{
            pos.checkout(card,false);
            System.out.println("오류: 결제가 성공하면 안 됩니다.");
        }catch(IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

        System.out.println("콜라 재고: "+pos.findProduct("101").getStock());
        System.out.println("장바구니 수량: "+pos.getCart().getQuantity("101"));

        pos.clearCart();


        // 7. 성인 미확인 테스트
        pos.addToCart("104");

        System.out.println("\n===== 판매 제한 테스트 =====");

        try{
            pos.checkout(new CashPayment(5000),false);
            System.out.println("오류: 결제가 성공하면 안 됩니다.");
        }catch(IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

        System.out.println("맥주 재고: "+pos.findProduct("104").getStock());


        // 8. 성인 확인 후 결제
        SaleRecord record3=pos.checkout(new CashPayment(5000),true);

        System.out.println("\n===== 성인 확인 후 결제 =====");
        System.out.println("결제금액: "+record3.getFinalAmount());
        System.out.println("맥주 재고: "+pos.findProduct("104").getStock());


        // 9. 판매 내역 및 전체 매출 조회
        System.out.println("\n===== 판매 내역 조회 =====");

        for(int i=0;i<pos.getSaleRecords().size();i++){

            SaleRecord record=pos.getSaleRecords().get(i);

            System.out.println("거래 번호: "+(i+1));
            System.out.println(record.getItemDetails());
            System.out.println("결제금액: "+record.getFinalAmount());
            System.out.println("결제수단: "+record.getPaymentMethod());
        }

        System.out.println("\n===== 전체 매출 조회 =====");
        System.out.println("판매 건수: "+pos.getSaleRecords().size());
        System.out.println("전체 매출: "+pos.getTotalSales());
    }
}
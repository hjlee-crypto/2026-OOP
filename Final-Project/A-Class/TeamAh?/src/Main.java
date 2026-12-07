import java.util.Scanner;
import java.util.ArrayList;

import product.Product;
import product.GeneralProduct;
import product.RestrictedProduct;

import cart.Cart;

import discount.NoDiscount;
import discount.PercentDiscount;

import payment.PaymentMethod;
import payment.CashPayment;
import payment.CardPayment;

import sale.SaleRecord;
import service.PosService;

public class Main{

    public static void main(String[] args){

        Scanner sc=new Scanner(System.in);
        PosService pos=createPosService();

        String menu="";

        //메뉴 반복 실행
        while(!menu.equals("0")){

            System.out.println("\n====== 편의점 POS ======");
            System.out.println("1. 전체 상품 조회");
            System.out.println("2. 바코드로 상품 검색");
            System.out.println("3. 장바구니 상품 추가");
            System.out.println("4. 장바구니 상품 제거");
            System.out.println("5. 장바구니 조회");
            System.out.println("6. 할인 정책 설정");
            System.out.println("7. 결제");
            System.out.println("8. 판매 내역 조회");
            System.out.println("9. 전체 매출 조회");
            System.out.println("10. 장바구니 비우기");
            System.out.println("0. 프로그램 종료");
            System.out.print("메뉴 선택: ");

            menu=sc.nextLine();

            try{

                switch(menu){

                    case "1":
                        printProducts(pos);
                        break;

                    case "2":
                        System.out.print("바코드 입력: ");

                        String barcode=sc.nextLine();
                        Product product=pos.findProduct(barcode);

                        if(product==null){
                            System.out.println("등록되지 않은 상품입니다.");
                        }
                        else{
                            printProduct(product);
                        }
                        break;

                    case "3":
                        System.out.print("바코드 입력: ");
                        pos.addToCart(sc.nextLine());
                        System.out.println("상품 추가 완료");
                        break;

                    case "4":
                        System.out.print("삭제할 상품 바코드: ");
                        pos.removeFromCart(sc.nextLine());
                        System.out.println("상품 제거 완료");
                        break;

                    case "5":
                        printCart(pos);
                        break;

                    case "6":
                        selectDiscount(pos,sc);
                        break;

                    case "7":
                        processPayment(pos,sc);
                        break;

                    case "8":
                        printSaleRecords(pos);
                        break;

                    case "9":
                        System.out.println("판매 건수: "+pos.getSaleRecords().size());
                        System.out.println("전체 매출: "+pos.getTotalSales()+"원");
                        break;

                    case "10":
                        pos.clearCart();
                        pos.setDiscountPolicy(new NoDiscount());
                        System.out.println("장바구니 초기화 완료");
                        break;

                    case "0":
                        System.out.println("프로그램을 종료합니다.");
                        break;

                    default:
                        System.out.println("잘못된 메뉴입니다.");
                }

            }catch(IllegalArgumentException e){
                System.out.println("오류: "+e.getMessage());
            }
        }

        sc.close();
    }

    /** Creates a fresh POS with the shared starter catalog for console and web use. */
    public static PosService createPosService(){
        PosService pos=new PosService();
        // 일반 상품 (GeneralProduct)
        pos.registerProduct(new GeneralProduct("105", "삼각김밥", 1300, 25, true));
        pos.registerProduct(new GeneralProduct("106", "컵라면", 1400, 40, false));
        pos.registerProduct(new GeneralProduct("107", "생수", 1000, 50, false));
        pos.registerProduct(new GeneralProduct("108", "도시락", 4800, 10, true));
        pos.registerProduct(new GeneralProduct("109", "샌드위치", 2800, 12, true));
        pos.registerProduct(new GeneralProduct("110", "아이스크림", 1500, 35, true));
        pos.registerProduct(new GeneralProduct("111", "충전케이블", 8000, 8, false));

        // 성인 인증 제한 상품 (RestrictedProduct)
        pos.registerProduct(new RestrictedProduct("112", "소주", 2000, 20));
        pos.registerProduct(new RestrictedProduct("113", "담배", 4500, 50));
        pos.registerProduct(new RestrictedProduct("114", "와인", 15000, 5));

        return pos;
    }


    //전체 상품 조회
    public static void printProducts(PosService pos){

        ArrayList<Product> products=pos.getProducts();

        System.out.println("\n===== 전체 상품 목록 =====");

        for(int i=0;i<products.size();i++){
            printProduct(products.get(i));
        }
    }


    //개별 상품 정보 출력
    public static void printProduct(Product product){

        System.out.println("바코드: "+product.getBarcode());
        System.out.println("상품명: "+product.getName());
        System.out.println("가격: "+product.getPrice()+"원");
        System.out.println("재고: "+product.getStock()+"개");

        if(product.isDiscountable()){
            System.out.println("할인 가능 여부: 가능");
        }
        else{
            System.out.println("할인 가능 여부: 불가능");
        }

        System.out.println("--------------------");
    }


    //장바구니 조회
    public static void printCart(PosService pos){

        Cart cart=pos.getCart();

        System.out.println("\n===== 장바구니 =====");

        if(cart.isEmpty()){
            System.out.println("장바구니가 비어 있습니다.");
            return;
        }

        for(int i=0;i<cart.getSize();i++){

            Product product=cart.getProduct(i);
            int quantity=cart.getQuantity(i);
            int price=product.getPrice()*quantity;

            System.out.println("상품명: "+product.getName());
            System.out.println("수량: "+quantity+"개");
            System.out.println("금액: "+price+"원");
            System.out.println("--------------------");
        }

        System.out.println("상품 총금액: "+pos.getSubtotal()+"원");
        System.out.println("할인금액: "+pos.getDiscountAmount()+"원");
        System.out.println("최종 결제금액: "+pos.getFinalAmount()+"원");
    }


    //할인 정책 설정
    public static void selectDiscount(PosService pos,Scanner sc){

        System.out.println("\n===== 할인 정책 =====");
        System.out.println("1. 할인 없음");
        System.out.println("2. 할인 대상 상품 10% 할인");
        System.out.print("선택: ");

        String choice=sc.nextLine();

        if(choice.equals("1")){
            pos.setDiscountPolicy(new NoDiscount());
        }
        else if(choice.equals("2")){
            pos.setDiscountPolicy(new PercentDiscount());
        }
        else{
            throw new IllegalArgumentException("잘못된 할인 정책입니다.");
        }

        System.out.println("할인 정책 설정 완료");
        System.out.println("할인금액: "+pos.getDiscountAmount()+"원");
        System.out.println("최종 결제금액: "+pos.getFinalAmount()+"원");
    }


    //결제 처리
    public static void processPayment(PosService pos,Scanner sc){

        if(pos.getCart().isEmpty()){
            throw new IllegalArgumentException("장바구니가 비어 있습니다.");
        }

        printCart(pos);

        Cart cart=pos.getCart();
        boolean adultConfirmed=false;

        //판매제한 상품 확인
        for(int i=0;i<cart.getSize();i++){

            Product product=cart.getProduct(i);

            if(!product.canSell(false)){

                System.out.print("성인 확인 완료 여부(Y/N): ");
                String answer=sc.nextLine();

                if(answer.equals("Y") || answer.equals("y")){
                    adultConfirmed=true;
                }
                else{
                    throw new IllegalArgumentException("판매제한 상품을 구매할 수 없습니다.");
                }

                break;
            }
        }

        //결제수단 선택
        System.out.println("\n===== 결제수단 선택 =====");
        System.out.println("1. 현금결제");
        System.out.println("2. 카드결제");
        System.out.print("선택: ");

        String choice=sc.nextLine();

        PaymentMethod payment;

        //현금결제
        if(choice.equals("1")){

            System.out.print("받은 현금: ");

            int receivedCash=Integer.parseInt(sc.nextLine());

            payment=new CashPayment(receivedCash);
        }

        //카드결제
        else if(choice.equals("2")){

            System.out.print("카드번호 입력: ");

            String cardNumber=sc.nextLine();

            payment=new CardPayment(cardNumber,pos.getCardServer());
        }

        else{
            throw new IllegalArgumentException("잘못된 결제수단입니다.");
        }

        //결제 요청
        SaleRecord record=pos.checkout(payment,adultConfirmed);

        System.out.println("결제 성공!");

        //영수증 출력
        printReceipt(record);

        //현금결제일 경우 거스름돈 출력
        if(payment instanceof CashPayment){

            CashPayment cash=(CashPayment)payment;

            System.out.println("거스름돈: "+cash.getChange()+"원");
        }
    }


    //판매 내역 조회
    public static void printSaleRecords(PosService pos){

        ArrayList<SaleRecord> saleRecords=pos.getSaleRecords();

        if(saleRecords.isEmpty()){
            System.out.println("판매 내역이 없습니다.");
            return;
        }

        for(int i=0;i<saleRecords.size();i++){

            System.out.println("\n거래 번호: "+(i+1));

            printReceipt(saleRecords.get(i));
        }
    }


    //영수증 출력
    public static void printReceipt(SaleRecord record){

        System.out.println("\n===== 판매 영수증 =====");
        System.out.println("판매 시간: "+record.getSaleTime());

        System.out.println("--------------------");

        System.out.print(record.getItemDetails());

        System.out.println("--------------------");

        System.out.println("상품 총금액: "+record.getSubtotal()+"원");
        System.out.println("할인금액: "+record.getDiscountAmount()+"원");
        System.out.println("결제금액: "+record.getFinalAmount()+"원");
        System.out.println("결제수단: "+record.getPaymentMethod());

        System.out.println("====================");
    }
}

package service;

import java.util.ArrayList;
import product.Product;
import product.GeneralProduct;
import product.RestrictedProduct;

import cart.Cart;

import discount.DiscountPolicy;
import discount.NoDiscount;
import discount.PercentDiscount;

import payment.PaymentMethod;
import payment.CardServer;
import payment.CardPayment;
import payment.CashPayment;

import sale.SaleRecord;

public class PosService{

    private ArrayList<Product>products;
    private Cart cart;
    private DiscountPolicy discountPolicy;
    private CardServer cardServer;
    private ArrayList<SaleRecord> saleRecords;

    public PosService(){
        this.products=new ArrayList<>();
        this.cart=new Cart();
        this.discountPolicy=new NoDiscount();
        this.cardServer=new CardServer();
        this.saleRecords=new ArrayList<>();
    }

    public void registerProduct(Product product){
        if(product==null){
            throw new IllegalArgumentException("상품이 없습니다.");
        }

        if(findProduct(product.getBarcode())!=null){
            throw new IllegalArgumentException("이미 등록된 상품입니다.");
        }

        products.add(product);
    }

    public ArrayList<Product> getProducts(){
        return new ArrayList<>(products);
    }

    public Product findProduct(String barcode){
        for(int i=0;i<products.size();i++){
            if(products.get(i).getBarcode().equals(barcode)){
                return products.get(i);
            }
        }
        return null;
    }

    public void addToCart(String barcode){
        Product product=findProduct(barcode);

        if(product==null){
            throw new IllegalArgumentException("등록되지 않은 상품입니다.");
        }

        cart.addProduct(product);
    }

    public void removeFromCart(String barcode){
        cart.removeProduct(barcode);
    }

    public Cart getCart(){
        return cart;
    }

    public void clearCart(){
        cart.clear();
    }

    public void setDiscountPolicy(DiscountPolicy policy){
        if(policy==null){
            throw new IllegalArgumentException("할인 정책이 없습니다.");
        }

        this.discountPolicy=policy;
    }

    public int getSubtotal(){
        return cart.getSubtotal();
    }

    public int getDiscountAmount(){
        return discountPolicy.calculateDiscount(cart);
    }

    public int getFinalAmount(){
        return getSubtotal()-getDiscountAmount();
    }

    public CardServer getCardServer(){
        return cardServer;
    }

    public SaleRecord checkout(PaymentMethod payment, boolean adultConfirmed){
        if(cart.isEmpty()){
            throw new IllegalArgumentException("장바구니가 비어 있습니다.");
        }


        if(payment==null){
            throw new IllegalArgumentException("결재수단이 없습니다.");
        }

        for(int i=0;i<cart.getSize();i++){

            Product product=cart.getProduct(i);
            int quantity=cart.getQuantity(i);

            if(!product.canSell(adultConfirmed)){
                throw new IllegalArgumentException("판매제한 상품입니다.");
            }

            if(!product.hasStock(quantity)){
                throw new IllegalArgumentException("재고가 부족합니다.");
            }
        }

        //결재금액계산
        int subtotal=getSubtotal();
        int discountAmount=getDiscountAmount();
        int finalAmount=subtotal-discountAmount;

        if(finalAmount<=0){
            throw new IllegalArgumentException("잘못된 결제금액입니다.");
        }

        //구매상품 내역 저장
        String itemDetails="";

        for(int i=0;i<cart.getSize();i++){

            itemDetails+=cart.getProduct(i).getName()+" "+cart.getQuantity(i)+"개\n";
        }

        //결제 요청 및 승인여부 확인
        if(!payment.pay(finalAmount)){
            throw new IllegalArgumentException("결제 실패");
        }

        //결제 성공 후 재고차감
        for(int i=0;i<cart.getSize();i++){
            cart.getProduct(i).decreaseStock(cart.getQuantity(i));
        }

        //판매기록 객체생성
        SaleRecord record=new SaleRecord(
            itemDetails,
            subtotal, 
            discountAmount,
            finalAmount, 
            payment.getMethodName()
        );

        //판매기록 리스트에 추가
        saleRecords.add(record);

        //장바구니 및 할인정책 초기화
        cart.clear();
        discountPolicy=new NoDiscount();

        return record;
    }

    public ArrayList<SaleRecord> getSaleRecords(){
        return new ArrayList<>(saleRecords);
    }

    public int getTotalSales(){
        int total=0;

        for(int i=0;i<saleRecords.size();i++){
            total+=saleRecords.get(i).getFinalAmount();
        }
        return total;
    }
}
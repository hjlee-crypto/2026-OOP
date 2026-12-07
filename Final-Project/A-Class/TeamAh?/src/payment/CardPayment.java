package payment;

public class CardPayment implements PaymentMethod{

    private String cardNumber;
    private CardServer cardServer; //new로 선어나면 cardServer가 계속 초기화됌

    public CardPayment(String cardNumber, CardServer cardServer){
        this.cardNumber=cardNumber;
        this.cardServer=cardServer;
    }

    @Override 
    public boolean pay(int amount){
        return cardServer.approve(cardNumber,amount);
    }

    @Override 
    public String getMethodName(){
        return "카드결제";
    }
}
package payment;

public class CashPayment implements PaymentMethod{

    private int receivedCash;
    private int change;

    public CashPayment(int receivedCash){
        this.receivedCash=receivedCash;
        this.change=0;
    }

    @Override 
    public String getMethodName(){
        return "현금";
    }

    @Override 
    public boolean pay(int amount){
        if(receivedCash<0||amount<=0){
            return false;
        }
        else if(receivedCash>=amount){
            change=receivedCash-amount;
            return true;
        }
        else return false;
    }

    public int getChange(){
        return change;
    }

}
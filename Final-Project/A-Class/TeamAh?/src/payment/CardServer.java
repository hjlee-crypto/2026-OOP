package payment;

import java.util.ArrayList;

public class CardServer {

    private ArrayList<String> cardNumbers = new ArrayList<>();
    private ArrayList<Integer> balances = new ArrayList<>();

    public CardServer() {
        cardNumbers.add("1001");
        balances.add(8000);

        cardNumbers.add("1002");
        balances.add(5000);

        cardNumbers.add("1003");
        balances.add(20000);
    }

    public boolean approve(String cardNumber, int amount){
        if(amount<=0) return false;
        for(int i=0;i<cardNumbers.size();i++){
            if(cardNumbers.get(i).equals(cardNumber)){
                if(balances.get(i)>=amount){
                    balances.set(i,balances.get(i)-amount);
                    return true;
                }
                else return false;
            }
        }
        return false;
    }

    
}
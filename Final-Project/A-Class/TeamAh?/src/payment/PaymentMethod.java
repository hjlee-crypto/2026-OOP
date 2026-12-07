package payment;

public interface PaymentMethod{
    String getMethodName();
    boolean pay(int amount);
}
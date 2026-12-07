package sale;

import java.time.LocalDateTime;

public class SaleRecord{
    private LocalDateTime saleTime;   
    private String itemDetails;
    private int subtotal;
    private int discountAmount;
    private int finalAmount;
    private String paymentMethod; 

    public SaleRecord(String itemDetails, int subtotal,
                  int discountAmount, int finalAmount,
                  String paymentMethod){

    this.saleTime = LocalDateTime.now();
    this.itemDetails = itemDetails;
    this.subtotal = subtotal;
    this.discountAmount = discountAmount;
    this.finalAmount = finalAmount;
    this.paymentMethod = paymentMethod;
}

    public LocalDateTime getSaleTime(){
        return saleTime;
    }

    public String getItemDetails(){
        return itemDetails;
    }

    public int getSubtotal(){
        return subtotal;
    }

    public int getDiscountAmount(){
        return discountAmount;
    }

    public int getFinalAmount(){
        return finalAmount;
    }

    public String getPaymentMethod(){
        return paymentMethod;
    }
}
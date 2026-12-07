package cinema.model;

import java.util.List;

/** 예약된 좌석 1석에 대한 티켓 (불변 객체). */
public class Ticket {
    private final Seat seat;
    private final CustomerType customerType;
    private final int basePrice;
    private final int finalPrice;
    private final List<String> appliedDiscounts;

    public Ticket(Seat seat, CustomerType customerType, int basePrice, int finalPrice, List<String> appliedDiscounts) {
        this.seat = seat;
        this.customerType = customerType;
        this.basePrice = basePrice;
        this.finalPrice = finalPrice;
        this.appliedDiscounts = List.copyOf(appliedDiscounts);
    }

    public Seat getSeat() {
        return seat;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public int getBasePrice() {
        return basePrice;
    }

    public int getFinalPrice() {
        return finalPrice;
    }

    public List<String> getAppliedDiscounts() {
        return appliedDiscounts;
    }
}

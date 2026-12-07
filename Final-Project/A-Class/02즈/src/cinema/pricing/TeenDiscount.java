package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Showtime;

public class TeenDiscount extends RateDiscountPolicy {
    public TeenDiscount() {
        super(20);
    }

    @Override
    public String getName() {
        return "청소년 " + getRatePercent() + "%";
    }

    @Override
    public boolean isApplicable(Showtime showtime, CustomerType type) {
        return type == CustomerType.TEEN;
    }
}

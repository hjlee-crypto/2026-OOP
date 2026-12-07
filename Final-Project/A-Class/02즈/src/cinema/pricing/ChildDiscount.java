package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Showtime;

public class ChildDiscount extends RateDiscountPolicy {
    public ChildDiscount() {
        super(50);
    }

    @Override
    public String getName() {
        return "어린이 " + getRatePercent() + "%";
    }

    @Override
    public boolean isApplicable(Showtime showtime, CustomerType type) {
        return type == CustomerType.CHILD;
    }
}

package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Showtime;

public class SeniorDiscount extends RateDiscountPolicy {
    public SeniorDiscount() {
        super(40);
    }

    @Override
    public String getName() {
        return "경로 " + getRatePercent() + "%";
    }

    @Override
    public boolean isApplicable(Showtime showtime, CustomerType type) {
        return type == CustomerType.SENIOR;
    }
}

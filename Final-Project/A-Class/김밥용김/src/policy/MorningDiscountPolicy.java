package policy;

import domain.Screening;
import domain.Seat;

import java.util.List;

/** 오전(12시 이전) 상영은 좌석당 2,000원 할인. */
public class MorningDiscountPolicy extends DiscountPricingPolicy {
    private static final int AMOUNT_PER_SEAT = 2000;

    public MorningDiscountPolicy() {
        this(new StandardPricingPolicy());
    }

    public MorningDiscountPolicy(PricingPolicy basePolicy) {
        super("조조 할인(좌석당 2,000원)", basePolicy);
    }

    @Override
    protected int calculateDiscount(Screening screening, List<Seat> seats, int basePrice) {
        if (screening.getStartTime().getHour() >= 12) {
            return 0;
        }
        return AMOUNT_PER_SEAT * seats.size();
    }
}

public abstract class MembershipGrade {
    private final String gradeName;
    protected final int discountRate, pointRate;

    protected MembershipGrade(String name, int discountRate, int pointRate) {
        gradeName = name;
        this.discountRate = discountRate;
        this.pointRate = pointRate;
    }
    public String getGradeName() { return gradeName; }
    protected long percent(long amount, int rate) {
        return amount / 100 * rate + amount % 100 * rate / 100;
    }
    int appliedDiscountRate(long total) { return discountRate; }
    int appliedPointRate(long paid) { return pointRate; }

    public abstract long calculateDiscount(long total);
    public abstract long calculatePoints(long paid);
    public long calculateFinalAmount(long total) { return total - calculateDiscount(total); }
}

final class NormalGrade extends MembershipGrade {
    public static final NormalGrade INSTANCE = new NormalGrade();
    private NormalGrade() { super("일반", 0, 1); }
    @Override
    public long calculateDiscount(long total) { return percent(total, appliedDiscountRate(total)); }
    @Override
    public long calculatePoints(long paid) { return percent(paid, appliedPointRate(paid)); }
}

final class SilverGrade extends MembershipGrade {
    public static final SilverGrade INSTANCE = new SilverGrade();
    private static final long MAX_DISCOUNT = 5000;
    private SilverGrade() { super("실버", 3, 2); }
    @Override
    public long calculateDiscount(long total) { return Math.min(MAX_DISCOUNT, percent(total, appliedDiscountRate(total))); }
    @Override
    public long calculatePoints(long paid) { return percent(paid, appliedPointRate(paid)); }
}

final class GoldGrade extends MembershipGrade {
    public static final GoldGrade INSTANCE = new GoldGrade();
    private static final long DISCOUNT_THRESHOLD = 30000, POINT_THRESHOLD = 50000;
    private static final int HIGH_DISCOUNT_RATE = 5, HIGH_POINT_RATE = 5;
    private GoldGrade() { super("골드", 3, 3); }
    @Override
    int appliedDiscountRate(long total) {
        return total >= DISCOUNT_THRESHOLD ? HIGH_DISCOUNT_RATE : discountRate;
    }
    @Override
    int appliedPointRate(long paid) {
        return paid >= POINT_THRESHOLD ? HIGH_POINT_RATE : pointRate;
    }
    @Override
    public long calculateDiscount(long total) {
        return percent(total, appliedDiscountRate(total));
    }
    @Override
    public long calculatePoints(long paid) {
        return percent(paid, appliedPointRate(paid));
    }
}

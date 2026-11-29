package domain.customer;

public enum MembershipGrade {
    NORMAL(0, 1), VIP(500000, 3), VVIP(1000000, 5);

    private final long minimumPurchase;
    private final int rewardRate;

    MembershipGrade(long minimumPurchase, int rewardRate) {
        this.minimumPurchase = minimumPurchase;
        this.rewardRate = rewardRate;
    }

    public int getRewardRate() { return rewardRate; }
    public long getMinimumPurchase() { return minimumPurchase; }

    public static MembershipGrade fromPurchaseAmount(long amount) {
        if (amount >= VVIP.minimumPurchase) return VVIP;
        if (amount >= VIP.minimumPurchase) return VIP;
        return NORMAL;
    }
}

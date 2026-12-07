package subway.domain.user;

/** 누적 결제 금액에 따른 회원 등급과 적립률. NONE은 비회원(적립 0%) */
public enum MembershipGrade {
    NONE("비회원", 0, 0.0),
    BRONZE("브론즈", 0, 0.01),
    SILVER("실버", 30_000, 0.03),
    GOLD("골드", 100_000, 0.05);

    private final String label;
    private final int threshold;
    private final double earnRate;

    MembershipGrade(String label, int threshold, double earnRate) {
        this.label = label;
        this.threshold = threshold;
        this.earnRate = earnRate;
    }

    public int calculatePoints(int paidAmount) {
        return (int) (paidAmount * earnRate);
    }

    public static MembershipGrade of(int totalSpent) {
        MembershipGrade result = BRONZE;
        for (MembershipGrade grade : values()) {
            if (grade != NONE && totalSpent >= grade.threshold) {
                result = grade;
            }
        }
        return result;
    }

    public String getLabel() {
        return label;
    }

    public int getThreshold() {
        return threshold;
    }

    public int getEarnPercent() {
        return (int) Math.round(earnRate * 100);
    }
}

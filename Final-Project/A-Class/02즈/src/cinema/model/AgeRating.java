package cinema.model;

public enum AgeRating {
    ALL(0, "전체 관람가", "ALL"),
    AGE_12(12, "12세 이상", "12"),
    AGE_15(15, "15세 이상", "15"),
    AGE_19(19, "청소년 관람불가", "19");

    private final int minAge;
    private final String label;
    private final String shortLabel;

    AgeRating(int minAge, String label, String shortLabel) {
        this.minAge = minAge;
        this.label = label;
        this.shortLabel = shortLabel;
    }

    public boolean isAllowed(int age) {
        return age >= minAge;
    }

    public String getLabel() {
        return label;
    }

    /** 포스터 배지에 표시할 짧은 문구 (ALL / 12 / 15 / 19) */
    public String getShortLabel() {
        return shortLabel;
    }
}

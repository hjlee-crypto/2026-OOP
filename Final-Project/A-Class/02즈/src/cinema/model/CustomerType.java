package cinema.model;

public enum CustomerType {
    ADULT("성인", "만 19~64세", 30),
    TEEN("청소년", "만 13~18세", 16),
    CHILD("어린이", "만 12세 이하", 8),
    SENIOR("경로", "만 65세 이상", 70);

    private final String label;
    private final String ageHint;
    private final int representativeAge;

    CustomerType(String label, String ageHint, int representativeAge) {
        this.label = label;
        this.ageHint = ageHint;
        this.representativeAge = representativeAge;
    }

    public String getLabel() {
        return label;
    }

    public String getAgeHint() {
        return ageHint;
    }

    /** 인원 유형만 고르는 예매 화면에서 연령 제한 검사에 쓰는 대표 나이 */
    public int getRepresentativeAge() {
        return representativeAge;
    }

    public static CustomerType fromAge(int age) {
        if (age < 13) return CHILD;
        if (age < 19) return TEEN;
        if (age >= 65) return SENIOR;
        return ADULT;
    }
}

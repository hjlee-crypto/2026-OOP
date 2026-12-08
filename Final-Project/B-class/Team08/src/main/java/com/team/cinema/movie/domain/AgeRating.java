package com.team.cinema.movie.domain;

/** 관람등급. 등급별 최소 나이를 스스로 알고 있다. */
public enum AgeRating {
    ALL("전체관람가", 0),
    TWELVE("12세 이상", 12),
    FIFTEEN("15세 이상", 15),
    ADULT("청소년 관람불가", 19);

    private final String label;
    private final int minAge;

    AgeRating(String label, int minAge) {
        this.label = label;
        this.minAge = minAge;
    }

    /** 청소년(만 19세 미만)의 기준 나이 */
    public static final int ADULT_AGE = 19;

    public boolean allows(int age) { return age >= minAge; }

    /** 청소년 관람이 가능한 등급인지 (청소년 관람불가만 false) */
    public boolean allowsYouth() { return minAge < ADULT_AGE; }
    public String getLabel() { return label; }
    public int getMinAge() { return minAge; }
}

// 패키지 경로: src/com/fitness/domain/activity/workout/WeightType.java
package com.fitness.domain.activity.workout;

/**
 * 무산소(웨이트) 운동 종류와 운동 계수.
 *
 * 같은 볼륨(중량 × 반복 × 세트)이라도 여러 관절·큰 근육을 쓰는 운동(데드리프트, 스쿼트)은
 * 소모가 크고, 작은 근육 하나를 쓰는 운동(덤벨 컬)은 작다. 이를 계수로 반영한다.
 * 레그 프레스는 기계가 무게를 받쳐 주어 큰 중량을 다루므로 계수를 낮췄다.
 * ※ 프로젝트용 단순화 모델의 계수다.
 */
public enum WeightType {
    //               이름               계수
    DEADLIFT       ("데드리프트",       1.3),
    SQUAT          ("스쿼트",           1.2),
    BENCH_PRESS    ("벤치프레스",       1.0),
    BARBELL_ROW    ("바벨 로우",        1.0),
    OVERHEAD_PRESS ("오버헤드 프레스",  0.9),
    LAT_PULLDOWN   ("랫풀다운",         0.8),
    LEG_PRESS      ("레그 프레스",      0.7),
    DUMBBELL_CURL  ("덤벨 컬",          0.6);

    private final String displayName;
    private final double factor;

    WeightType(String displayName, double factor) {
        this.displayName = displayName;
        this.factor = factor;
    }

    public String getDisplayName() { return displayName; }
    public double getFactor() { return factor; }

    @Override
    public String toString() { return displayName; }
}

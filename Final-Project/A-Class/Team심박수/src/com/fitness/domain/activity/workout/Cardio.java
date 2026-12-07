// 패키지 경로: src/com/fitness/domain/activity/workout/Cardio.java
package com.fitness.domain.activity.workout;

import java.util.Objects;

/**
 * 유산소 운동.
 * 계산 기준: '운동 종류 + 강도 + 시간' → 소모 칼로리 = MET(종류·강도별) × 체중(kg) × 운동 시간(h)
 *
 * 이름을 자유롭게 적는 대신 CardioType(운동 목록)에서 고르게 해서,
 * 운동 종류에 따라 MET가 달라지고 소모 칼로리도 달라진다.
 */
public class Cardio extends Workout {

    private final CardioType type;
    private final Intensity intensity;

    public Cardio(CardioType type, int durationMinutes, double bodyWeightKg, Intensity intensity) {
        // 운동 이름은 선택한 종류에서 가져와 부모에게 전달 (공통 속성 초기화·검증은 부모에게 위임)
        super(Objects.requireNonNull(type, "운동 종류를 선택해야 합니다.").getDisplayName(),
              durationMinutes, bodyWeightKg);
        this.type = type;
        this.intensity = Objects.requireNonNull(intensity, "운동 강도를 선택해야 합니다.");
    }

    public CardioType getType() { return type; }
    public Intensity getIntensity() { return intensity; }

    /** 이 운동에 적용되는 MET */
    public double getMet() {
        return type.getMet(intensity);
    }

    @Override
    public double calculateCalories() {
        double hours = getDurationMinutes() / 60.0;
        return getMet() * getBodyWeightKg() * hours;
    }

    @Override
    public String getDetails() {
        return String.format("[유산소] %s %d분 (강도 %s, MET %.1f) → %.0f kcal 소모",
                getName(), getDurationMinutes(), intensity, getMet(), calculateCalories());
    }
}

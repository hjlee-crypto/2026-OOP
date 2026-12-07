// 패키지 경로: src/com/fitness/domain/activity/workout/Weight.java
package com.fitness.domain.activity.workout;

import java.util.Objects;

/**
 * 무산소(웨이트) 운동.
 * 계산 기준: '운동 종류 + 세트와 중량'
 *   소모 칼로리 = 총 볼륨(중량 × 반복 × 세트) × 0.05 × 운동 계수(종류별) + 세트 수 × 3
 * ※ 프로젝트용 단순화 모델이며, 계수는 상수·WeightType으로 분리해 쉽게 조정할 수 있다.
 */
public class Weight extends Workout {

    private static final double KCAL_PER_VOLUME_KG = 0.05;
    private static final double KCAL_PER_SET = 3.0;

    private final WeightType type;
    private final double liftedKg;   // 사용한 중량
    private final int sets;
    private final int reps;

    public Weight(WeightType type, int durationMinutes, double bodyWeightKg,
                  double liftedKg, int sets, int reps) {
        // 운동 이름은 선택한 종류에서 가져와 부모에게 전달 (공통 속성 초기화·검증은 부모에게 위임)
        super(Objects.requireNonNull(type, "운동 종류를 선택해야 합니다.").getDisplayName(),
              durationMinutes, bodyWeightKg);
        if (liftedKg < 0) {
            throw new IllegalArgumentException("중량은 0kg 이상이어야 합니다.");
        }
        if (sets <= 0 || reps <= 0) {
            throw new IllegalArgumentException("세트와 반복 수는 1 이상이어야 합니다.");
        }
        this.type = type;
        this.liftedKg = liftedKg;
        this.sets = sets;
        this.reps = reps;
    }

    public WeightType getType() { return type; }
    public double getLiftedKg() { return liftedKg; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }

    /** 총 볼륨(kg) = 중량 × 반복 × 세트 */
    public double getTotalVolume() {
        return liftedKg * reps * sets;
    }

    @Override
    public double calculateCalories() {
        return getTotalVolume() * KCAL_PER_VOLUME_KG * type.getFactor() + sets * KCAL_PER_SET;
    }

    @Override
    public String getDetails() {
        return String.format("[무산소] %s %.1fkg × %d회 × %d세트 (볼륨 %.0fkg, 계수 %.1f) → %.0f kcal 소모",
                getName(), liftedKg, reps, sets, getTotalVolume(), type.getFactor(), calculateCalories());
    }
}

// 패키지 경로: src/com/fitness/domain/activity/workout/Workout.java
package com.fitness.domain.activity.workout;

import com.fitness.domain.activity.Activity;

/**
 * 모든 운동의 공통 뼈대.
 * - 공통 속성(이름, 운동 시간, 운동한 사람의 체중)은 private으로 숨기고 getter만 공개
 * - 생성자에서 공통 속성을 한 번만 검증 → 하위 클래스는 super(...)로 넘기기만 하면 된다
 * - 소모 칼로리 계산식은 운동마다 다르므로 abstract로 남겨 하위 클래스가 오버라이딩한다
 */
public abstract class Workout implements Activity {
    @Override public final boolean isIntake() { return false; }

    private final String name;
    private final int durationMinutes;
    private final double bodyWeightKg;

    protected Workout(String name, int durationMinutes, double bodyWeightKg) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("운동 이름은 비어 있을 수 없습니다.");
        }
        if (durationMinutes <= 0 || durationMinutes > 600) {
            throw new IllegalArgumentException("운동 시간은 1~600분이어야 합니다. 입력값: " + durationMinutes);
        }
        if (bodyWeightKg <= 0) {
            throw new IllegalArgumentException("체중은 0보다 커야 합니다.");
        }
        this.name = name.trim();
        this.durationMinutes = durationMinutes;
        this.bodyWeightKg = bodyWeightKg;
    }

    public String getName() { return name; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getBodyWeightKg() { return bodyWeightKg; }

    /** 소모 칼로리(kcal). 운동 종류별 계산식은 하위 클래스가 구현한다. */
    @Override
    public abstract double calculateCalories();
}

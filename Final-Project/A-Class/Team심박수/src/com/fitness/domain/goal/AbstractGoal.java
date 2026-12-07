// 패키지 경로: src/com/fitness/domain/goal/AbstractGoal.java
package com.fitness.domain.goal;

import com.fitness.domain.user.User;

import java.util.Objects;

/**
 * 세 목표(감량·증량·유지)의 공통 뼈대. [상속성 + 템플릿 메서드 패턴]
 *
 * [설계 개선] 원래 WeightLoss·MuscleGain·Maintenance가 각자
 *  "TDEE + 보정값을 1000~5000으로 제한" 계산과 "상태별 안내 문구" switch 문을
 *  똑같이 복사해 가지고 있었다(세 파일이 숫자와 문구만 다른 복붙 코드).
 *  → 공통 알고리즘은 여기서 final 메서드로 한 번만 구현하고,
 *    목표마다 다른 부분(보정 칼로리, 조언 문구)만 하위 클래스가 오버라이딩한다.
 *  목표 범위 규칙을 바꾸려면 이 클래스 한 곳만 고치면 된다.
 */
public abstract class AbstractGoal implements Goal {

    private static final double MIN_TARGET_KCAL = 1000;
    private static final double MAX_TARGET_KCAL = 5000;

    /** 템플릿 메서드: TDEE + 목표별 보정값, 안전 범위로 제한 */
    @Override
    public final double getTargetCalories(User user) {
        Objects.requireNonNull(user, "사용자는 null일 수 없습니다.");
        double target = user.calculateTdee() + calorieOffset();
        return Math.max(MIN_TARGET_KCAL, Math.min(MAX_TARGET_KCAL, target));
    }

    /** 템플릿 메서드: 공통 상태 문구 + 목표별 조언 */
    @Override
    public final String recommend(GoalStatus status) {
        Objects.requireNonNull(status, "목표 상태는 null일 수 없습니다.");
        String statusText = switch (status) {
            case UNDER -> "기록된 섭취량이 목표보다 적습니다. ";
            case OVER -> "기록된 섭취량이 목표보다 많습니다. ";
            case ACHIEVED -> "기록된 섭취량이 목표 범위입니다. ";
        };
        return statusText + advice();
    }

    /** TDEE에 더할 보정 칼로리 (감량 -300, 증량 +300, 유지 0) — 하위 클래스가 결정 */
    protected abstract double calorieOffset();

    /** 목표별 조언 문구 — 하위 클래스가 결정 */
    protected abstract String advice();

    @Override
    public String toString() { return getLabel(); }
}

// 패키지 경로: src/com/fitness/domain/goal/WeightLoss.java
package com.fitness.domain.goal;

/** 감량 목표: TDEE − 300 kcal */
public final class WeightLoss extends AbstractGoal {

    @Override public String getLabel() { return "감량"; }
    @Override public String getMacroRatio() { return "45 : 30 : 25"; }
    @Override protected double calorieOffset() { return -300; }
    @Override protected String advice() { return "균형 잡힌 식사와 무리하지 않는 유산소 운동을 고려하세요."; }
}

// 패키지 경로: src/com/fitness/domain/goal/MuscleGain.java
package com.fitness.domain.goal;

/** 증량 목표: TDEE + 300 kcal */
public final class MuscleGain extends AbstractGoal {

    @Override public String getLabel() { return "증량"; }
    @Override public String getMacroRatio() { return "45 : 30 : 25"; }
    @Override protected double calorieOffset() { return 300; }
    @Override protected String advice() { return "충분한 식사와 회복, 근력 운동을 고려하세요."; }
}

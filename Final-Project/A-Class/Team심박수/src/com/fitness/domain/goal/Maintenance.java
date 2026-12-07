// 패키지 경로: src/com/fitness/domain/goal/Maintenance.java
package com.fitness.domain.goal;

/** 유지 목표: TDEE 그대로 */
public final class Maintenance extends AbstractGoal {

    @Override public String getLabel() { return "유지"; }
    @Override public String getMacroRatio() { return "50 : 20 : 30"; }
    @Override protected double calorieOffset() { return 0; }
    @Override protected String advice() { return "규칙적인 식사와 운동 습관을 유지하세요."; }
}

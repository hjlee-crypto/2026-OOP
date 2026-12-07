// 패키지 경로: src/com/fitness/domain/activity/Activity.java
package com.fitness.domain.activity;

/**
 * 칼로리에 영향을 주는 모든 활동(운동, 음식)의 공통 규약.
 * [추상성] "무엇을 하는가"만 정의하고 "어떻게 계산하는가"는 구현 클래스에 맡긴다.
 *          시스템의 다른 부분은 이 인터페이스만 보고 운동/음식을 똑같이 다룰 수 있다.
 */
public interface Activity {

    /** 이 활동의 칼로리(kcal). 운동은 소모량, 음식은 섭취량을 반환한다. */
    double calculateCalories();

    boolean isIntake();

    /** 화면이나 리포트에 보여 줄 상세 설명 */
    String getDetails();
}

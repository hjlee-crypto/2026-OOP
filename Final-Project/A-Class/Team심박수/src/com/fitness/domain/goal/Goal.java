// 패키지 경로: src/com/fitness/domain/goal/Goal.java
package com.fitness.domain.goal;

import com.fitness.domain.user.User;

/**
 * 사용자 목표(감량·증량·유지)의 공통 규약. [추상성]
 *
 * User는 구체 목표 클래스를 모르고 Goal 타입만 보유한다(전략 패턴).
 * 목표가 바뀌어도 User·ReportService 코드는 수정하지 않는다.
 */
public interface Goal {

    /** 이 목표에 맞는 하루 목표 섭취 칼로리(kcal) */
    double getTargetCalories(User user);

    /** 목표 대비 상태에 따른 추천 문구 */
    String recommend(GoalStatus status);

    /** 화면 표시용 이름 (감량/증량/유지) */
    String getLabel();

    /** 탄수화물 : 단백질 : 지방 예시 비율 (수업용 예시) */
    String getMacroRatio();
}

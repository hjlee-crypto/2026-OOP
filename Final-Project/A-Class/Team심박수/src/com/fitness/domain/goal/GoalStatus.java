// 패키지 경로: src/com/fitness/domain/goal/GoalStatus.java
package com.fitness.domain.goal;

/**
 * 목표 대비 하루 기록의 상태.
 *
 * [설계 개선] 원래 service.DailyReport 안의 중첩 enum이었다.
 *  그 때문에 domain.goal(Goal 구현체)이 service 패키지를 import 해야 했고,
 *  service → domain → service 로 이어지는 패키지 순환 의존이 생겼다.
 *  "목표 상태"는 도메인 개념이므로 domain.goal로 옮겨 의존 방향을 service → domain 한 방향으로 정리했다.
 */
public enum GoalStatus {
    UNDER("목표보다 부족"),
    ACHIEVED("목표 달성"),
    OVER("목표 초과");

    private final String label;

    GoalStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}

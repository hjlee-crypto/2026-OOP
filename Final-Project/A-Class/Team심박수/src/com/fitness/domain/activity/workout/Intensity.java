// 패키지 경로: src/com/fitness/domain/activity/workout/Intensity.java
package com.fitness.domain.activity.workout;

/** 유산소 운동 강도 (화면에는 한글 라벨로 표시) */
public enum Intensity {
    LOW("가볍게"),
    MEDIUM("보통"),
    HIGH("힘들게");

    private final String label;

    Intensity(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }   // 콤보박스·출력에 한글로 보이도록
}

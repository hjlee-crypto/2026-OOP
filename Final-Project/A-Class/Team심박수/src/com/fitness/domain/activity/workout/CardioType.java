// 패키지 경로: src/com/fitness/domain/activity/workout/CardioType.java
package com.fitness.domain.activity.workout;

/**
 * 유산소 운동 종류와 강도별 MET(운동 강도 지수).
 *
 * MET 값은 Compendium of Physical Activities(신체활동 열량 표준표)를 참고한 근사값이다.
 * 같은 "힘들게"라도 러닝(11.8)과 걷기(4.3)는 소모량이 크게 다르므로,
 * 운동 종류를 목록에서 고르게 해서 이름만 바꿔 적는 방식으로는 칼로리가 바뀌지 않던 문제를 막는다.
 *
 * 새 운동 추가 = 이 enum에 한 줄 추가. Cardio 클래스와 화면 코드는 수정할 필요가 없다.
 */
public enum CardioType {
    //            이름            가볍게  보통   힘들게
    WALKING     ("걷기",          3.0,   3.5,   4.3),
    RUNNING     ("러닝",          8.3,   9.8,  11.8),
    CYCLING     ("자전거",        4.0,   8.0,  10.0),
    SWIMMING    ("수영",          5.8,   8.3,   9.8),
    JUMP_ROPE   ("줄넘기",        8.8,  11.8,  12.3),
    HIKING      ("등산",          5.3,   6.0,   7.8),
    STAIRS      ("계단 오르기",   4.0,   6.8,   8.8),
    ROWING      ("로잉머신",      4.8,   7.0,   8.5),
    AEROBICS    ("에어로빅·댄스", 5.0,   6.5,   7.3);

    private final String displayName;
    private final double lowMet;
    private final double mediumMet;
    private final double highMet;

    CardioType(String displayName, double lowMet, double mediumMet, double highMet) {
        this.displayName = displayName;
        this.lowMet = lowMet;
        this.mediumMet = mediumMet;
        this.highMet = highMet;
    }

    public String getDisplayName() { return displayName; }

    /** 운동 종류 + 강도 → MET */
    public double getMet(Intensity intensity) {
        return switch (intensity) {
            case LOW -> lowMet;
            case MEDIUM -> mediumMet;
            case HIGH -> highMet;
        };
    }

    @Override
    public String toString() { return displayName; }
}

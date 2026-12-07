package com.library.model;

/**
 * 한 시간 카드의 업무 상태. 판정 우선순위는 PAST, RESERVED, AVAILABLE/UNAVAILABLE이다.
 * 표시 문구와 JavaFX 스타일은 화면 계층에서 결정한다.
 */
public enum RoomTimeSlotStatus {
    AVAILABLE,
    RESERVED,
    PAST,
    UNAVAILABLE
}

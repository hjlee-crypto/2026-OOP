package com.library.model;

/** 팀룸 정보. 수용 인원 수정은 검증된 새 객체로 교체한다. */
public final class StudyRoom {
    private final String roomId;
    private final String name;
    private final int capacity;

    public StudyRoom(String roomId, String name, int capacity) {
        this.roomId = Validation.requiredText(roomId, "roomId");
        this.name = Validation.requiredText(name, "name");
        if (capacity < 1) throw new IllegalArgumentException("수용 인원은 1명 이상이어야 합니다.");
        this.capacity = capacity;
    }

    public String getRoomId() { return roomId; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }

    public StudyRoom withUpdatedInfo(String name, int capacity) {
        return new StudyRoom(roomId, name, capacity);
    }

    @Override
    public String toString() { return name + " (" + roomId + ", " + capacity + "명)"; }
}

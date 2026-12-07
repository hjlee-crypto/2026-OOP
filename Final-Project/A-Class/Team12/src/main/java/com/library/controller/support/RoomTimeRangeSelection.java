package com.library.controller.support;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;
import java.util.function.BiConsumer;

/** JavaFX와 무관한 클릭/선택 상태. 예약 가능 여부와 이용 시간 제한은 외부 검증에 맡긴다. */
public final class RoomTimeRangeSelection {
    public enum Change { STARTED, START_MOVED, COMPLETED }

    private final int slotMinutes;
    private LocalTime selectedStart;
    private LocalTime selectedEnd;

    public RoomTimeRangeSelection(int slotMinutes) {
        if (slotMinutes < 1 || slotMinutes >= 24 * 60) {
            throw new IllegalArgumentException("시간 칸 길이는 1분 이상, 하루 미만이어야 합니다.");
        }
        this.slotMinutes = slotMinutes;
    }

    /** 검증이 예외를 던지면 종료점을 확정하지 않고 기존 시작점을 유지한다. */
    public Change click(LocalTime clickedTime, BiConsumer<LocalTime, LocalTime> validateRange) {
        Objects.requireNonNull(clickedTime, "clickedTime");
        Objects.requireNonNull(validateRange, "validateRange");
        if (selectedStart == null || isComplete()) {
            selectedStart = clickedTime;
            selectedEnd = null;
            return Change.STARTED;
        }
        if (clickedTime.isBefore(selectedStart)) {
            selectedStart = clickedTime;
            return Change.START_MOVED;
        }

        LocalTime end = clickedTime.plusMinutes(slotMinutes);
        if (!end.isAfter(clickedTime)) {
            throw new IllegalArgumentException("선택 구간은 같은 날짜 안에 있어야 합니다.");
        }
        validateRange.accept(selectedStart, end);
        selectedEnd = end;
        return Change.COMPLETED;
    }

    public LocalTime getStart() { return selectedStart; }
    public LocalTime getEnd() { return selectedEnd; }
    public boolean isComplete() { return selectedEnd != null; }

    public long getDurationMinutes() {
        if (!isComplete()) {
            throw new IllegalStateException("선택 구간이 아직 완성되지 않았습니다.");
        }
        return Duration.between(selectedStart, selectedEnd).toMinutes();
    }

    public boolean isStartSlot(LocalTime time) {
        return Objects.requireNonNull(time, "time").equals(selectedStart);
    }

    public boolean isEndSlot(LocalTime time) {
        Objects.requireNonNull(time, "time");
        return isComplete() && time.equals(selectedEnd.minusMinutes(slotMinutes));
    }

    public boolean contains(LocalTime time) {
        Objects.requireNonNull(time, "time");
        return isComplete() && !time.isBefore(selectedStart) && time.isBefore(selectedEnd);
    }

    public void clear() {
        selectedStart = null;
        selectedEnd = null;
    }
}

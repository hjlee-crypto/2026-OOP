package com.library.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/** 불변 예약. 취소는 같은 ID의 새 객체를 반환하고 이력을 남긴다. */
public final class RoomReservation {
    private final String reservationId;
    private final String roomId;
    private final String memberId;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int participants;
    private final boolean cancelled;

    public RoomReservation(String reservationId, String roomId, String memberId, LocalDate date,
                           LocalTime startTime, LocalTime endTime, int participants) {
        this(reservationId, roomId, memberId, date, startTime, endTime, participants, false);
    }

    private RoomReservation(String reservationId, String roomId, String memberId, LocalDate date,
                            LocalTime startTime, LocalTime endTime, int participants, boolean cancelled) {
        this.reservationId = Validation.requiredText(reservationId, "reservationId");
        this.roomId = Validation.requiredText(roomId, "roomId");
        this.memberId = Validation.requiredText(memberId, "memberId");
        this.date = Objects.requireNonNull(date, "date");
        this.startTime = Objects.requireNonNull(startTime, "startTime");
        this.endTime = Objects.requireNonNull(endTime, "endTime");
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("같은 날짜 안에서 종료 시각이 시작 시각보다 늦어야 합니다.");
        }
        if (participants < 1) throw new IllegalArgumentException("예약 인원은 1명 이상이어야 합니다.");
        this.participants = participants;
        this.cancelled = cancelled;
    }

    public String getReservationId() { return reservationId; }
    public String getRoomId() { return roomId; }
    public String getMemberId() { return memberId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public int getParticipants() { return participants; }
    public boolean isCancelled() { return cancelled; }

    /** [시작, 종료) 구간. 맞닿은 예약과 취소된 예약은 겹치지 않는다. */
    public boolean overlaps(LocalDate date, LocalTime startTime, LocalTime endTime) {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(startTime, "startTime");
        Objects.requireNonNull(endTime, "endTime");
        return !cancelled && this.date.equals(date)
                && this.startTime.isBefore(endTime) && startTime.isBefore(this.endTime);
    }

    public RoomReservation cancel() {
        if (cancelled) throw new IllegalStateException("이미 취소된 예약입니다.");
        return new RoomReservation(reservationId, roomId, memberId, date,
                startTime, endTime, participants, true);
    }
}

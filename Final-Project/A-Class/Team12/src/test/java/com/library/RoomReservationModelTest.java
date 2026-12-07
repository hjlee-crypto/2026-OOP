package com.library;

import com.library.model.RoomReservation;
import com.library.model.StudyRoom;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class RoomReservationModelTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 9);

    @Test
    void roomRejectsInvalidFieldsAndPreservesOriginalWhenUpdated() {
        assertThrows(NullPointerException.class, () -> new StudyRoom(null, "방", 4));
        assertThrows(IllegalArgumentException.class, () -> new StudyRoom(" ", "방", 4));
        assertThrows(IllegalArgumentException.class, () -> new StudyRoom("r1", " ", 4));
        assertThrows(IllegalArgumentException.class, () -> new StudyRoom("r1", "방", 0));
        assertThrows(IllegalArgumentException.class, () -> new StudyRoom("r1", "방", -1));
        var room = new StudyRoom(" r1 ", " 방 ", 4);
        var updated = room.withUpdatedInfo("새 방", 8);
        assertEquals("r1", updated.getRoomId());
        assertEquals("새 방", updated.getName());
        assertEquals(8, updated.getCapacity());
        assertEquals(4, room.getCapacity());
        assertEquals("방", room.getName());
    }

    @Test
    void reservationRejectsInvalidState() {
        assertThrows(IllegalArgumentException.class, () -> reservation(" ", "r1", "m1", 1));
        assertThrows(IllegalArgumentException.class, () -> reservation("id", " ", "m1", 1));
        assertThrows(IllegalArgumentException.class, () -> reservation("id", "r1", " ", 1));
        assertThrows(IllegalArgumentException.class, () -> reservation("id", "r1", "m1", 0));
        assertThrows(NullPointerException.class, () -> new RoomReservation("id", "r1", "m1", null,
                LocalTime.of(10, 0), LocalTime.of(11, 0), 1));
        assertThrows(IllegalArgumentException.class, () -> new RoomReservation("id", "r1", "m1", DATE,
                LocalTime.NOON, LocalTime.NOON, 1));
        assertThrows(IllegalArgumentException.class, () -> new RoomReservation("id", "r1", "m1", DATE,
                LocalTime.NOON, LocalTime.of(11, 0), 1));
    }

    @Test
    void cancellationAndOverlapUseImmutableHalfOpenIntervals() {
        var original = reservation("id", "r1", "m1", 2);
        assertTrue(original.overlaps(DATE, LocalTime.of(10, 30), LocalTime.of(11, 30)));
        assertFalse(original.overlaps(DATE, LocalTime.of(11, 0), LocalTime.NOON));
        assertFalse(original.overlaps(DATE.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0)));
        var cancelled = original.cancel();
        assertTrue(cancelled.isCancelled());
        assertFalse(original.isCancelled());
        assertFalse(cancelled.overlaps(DATE, LocalTime.of(10, 0), LocalTime.of(11, 0)));
        assertEquals(original.getDate(), cancelled.getDate());
        assertEquals(original.getStartTime(), cancelled.getStartTime());
        assertEquals(original.getEndTime(), cancelled.getEndTime());
        assertEquals(original.getRoomId(), cancelled.getRoomId());
        assertEquals(original.getMemberId(), cancelled.getMemberId());
        assertEquals(original.getParticipants(), cancelled.getParticipants());
        assertThrows(IllegalStateException.class, cancelled::cancel);
    }

    private RoomReservation reservation(String id, String room, String member, int participants) {
        return new RoomReservation(id, room, member, DATE, LocalTime.of(10, 0), LocalTime.of(11, 0), participants);
    }
}

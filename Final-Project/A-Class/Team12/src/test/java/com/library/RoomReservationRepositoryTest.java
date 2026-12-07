package com.library;

import com.library.model.RoomReservation;
import com.library.repository.InMemoryRoomReservationRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomReservationRepositoryTest {
    @Test
    void queriesFilterRoomDateAndMemberAndRetainCancelledHistory() {
        var repository = new InMemoryRoomReservationRepository();
        var date = LocalDate.of(2026, 11, 9);
        var first = reservation("1", "r1", "m1", date);
        var otherRoom = reservation("2", "r2", "m2", date);
        var otherDate = reservation("3", "r1", "m1", date.plusDays(1));
        repository.save(first);
        repository.save(otherRoom);
        repository.save(otherDate);
        var snapshot = repository.findByRoomAndDate("r1", date);
        var cancelled = first.cancel();
        repository.save(cancelled);
        assertEquals(List.of(first), snapshot);
        assertEquals(List.of(cancelled), repository.findByRoomAndDate("r1", date));
        assertEquals(List.of(cancelled, otherDate), repository.findByMemberId("m1"));
        assertTrue(repository.findByMemberId("missing").isEmpty());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertThrows(UnsupportedOperationException.class, () -> repository.findByMemberId("m1").clear());
        assertEquals(3, repository.findAll().size());
        assertTrue(repository.deleteById("1"));
        assertFalse(repository.deleteById("1"));
        assertTrue(repository.findById("1").isEmpty());
    }

    @Test
    void rejectsNullsAndKeepsSnapshotsUnmodifiable() {
        var repository = new InMemoryRoomReservationRepository();
        assertThrows(NullPointerException.class, () -> repository.save(null));
        assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertThrows(NullPointerException.class, () -> repository.deleteById(null));
        assertThrows(NullPointerException.class, () -> repository.findByMemberId(null));
        assertThrows(NullPointerException.class, () -> repository.findByRoomAndDate("r1", null));
        assertThrows(NullPointerException.class, () -> repository.findByRoomAndDate(null, LocalDate.now()));
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().clear());
    }

    private RoomReservation reservation(String id, String room, String member, LocalDate date) {
        return new RoomReservation(id, room, member, date, LocalTime.of(10, 0), LocalTime.of(11, 0), 2);
    }
}

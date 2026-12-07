package com.library;

import com.library.model.Member;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.service.RoomReservationService;
import com.library.support.CountingRoomReservationRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class RoomReservationQueryCountTest {
    @ParameterizedTest
    @ValueSource(ints = {30, 180})
    void availableStartListingReadsReservationsOnceForTheWholeRequest(int duration) {
        var rooms = new InMemoryRepository<StudyRoom, String>(StudyRoom::getRoomId);
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var reservations = new CountingRoomReservationRepository();
        rooms.save(new StudyRoom("r1", "팀룸", 4));
        var clock = Clock.fixed(Instant.parse("2026-12-05T23:00:00Z"), ZoneId.of("Asia/Seoul"));
        var service = new RoomReservationService(rooms, members, reservations, clock);

        var starts = service.getAvailableStartTimes("r1", LocalDate.of(2026, 12, 6), duration, 2);

        assertEquals((720 - duration) / 30 + 1, starts.size());

        assertEquals(1, reservations.getRoomDateQueries());
        assertEquals(0, reservations.getAllQueries());
    }
}

package com.library;

import com.library.model.Member;
import com.library.model.RoomReservation;
import com.library.model.RoomTimeSlotStatus;
import com.library.model.StudentMember;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.service.RoomReservationService;
import com.library.support.AdjustableClock;
import com.library.support.CountingRoomReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.library.model.RoomTimeSlotStatus.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

class RoomTimeSlotStatesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 25);
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private final InMemoryRepository<StudyRoom, String> rooms = new InMemoryRepository<>(StudyRoom::getRoomId);
    private final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
    private final InMemoryRoomReservationRepository reservations = new InMemoryRoomReservationRepository();
    private final RoomReservationService service = at("2026-11-25T01:10:00Z");

    RoomTimeSlotStatesTest() {
        rooms.save(new StudyRoom("r1", "팀룸 A", 4));
        rooms.save(new StudyRoom("r2", "팀룸 B", 8));
        members.save(new StudentMember("m1", "회원", "010", TODAY.minusDays(1)));
        reservations.save(new RoomReservation("existing", "r1", "m1", TODAY, t(11, 0), t(12, 0), 2));
    }

    private RoomReservationService at(String instant) {
        return new RoomReservationService(rooms, members, reservations, Clock.fixed(Instant.parse(instant), ZONE));
    }

    private static LocalTime t(int hour, int minute) { return LocalTime.of(hour, minute); }

    @Test
    void returnsAllTwentyFourSlotsInTimeOrderAsAnImmutableMap() {
        Map<LocalTime, RoomTimeSlotStatus> states = service.getTimeSlotStates("r1", TODAY, 2);
        List<LocalTime> times = new ArrayList<>(states.keySet());
        assertEquals(24, states.size());
        assertEquals(t(9, 0), times.getFirst());
        assertEquals(t(20, 30), times.getLast());
        for (int i = 0; i < times.size(); i++) {
            assertEquals(t(9, 0).plusMinutes(i * 30L), times.get(i));
        }
        assertThrows(UnsupportedOperationException.class, () -> states.put(t(9, 0), AVAILABLE));
        assertThrows(UnsupportedOperationException.class, states::clear);
        assertThrows(UnsupportedOperationException.class, () -> states.entrySet().iterator().next().setValue(AVAILABLE));
    }

    @Test
    void usesTheInjectedClockAndGivesPastTimePriorityOverReservations() {
        reservations.save(new RoomReservation("past", "r1", "m1", TODAY, t(9, 0), t(10, 30), 2));
        var states = service.getTimeSlotStates("r1", TODAY, 2);
        assertEquals(PAST, states.get(t(9, 0)));
        assertEquals(PAST, states.get(t(10, 0)), "서울 10:10 기준이며 UTC 01:10이 아니다");
        assertEquals(AVAILABLE, states.get(t(10, 30)));
        assertEquals(RESERVED, states.get(t(11, 0)));
        assertEquals(AVAILABLE, states.get(t(12, 0)));
    }

    @Test
    void exactCurrentStartIsAvailableAndOneNanosecondLaterIsPast() {
        assertEquals(AVAILABLE, at("2026-11-25T01:30:00Z").getTimeSlotStates("r1", TODAY, 2).get(t(10, 30)));
        assertEquals(PAST, at("2026-11-25T01:30:00.000000001Z").getTimeSlotStates("r1", TODAY, 2).get(t(10, 30)));
    }

    @Test
    void usesHalfOpenOverlapRulesAndAgreesWithIsAvailable() {
        LocalDate tomorrow = TODAY.plusDays(1);
        reservations.save(new RoomReservation("next", "r1", "m1", tomorrow, t(11, 0), t(12, 0), 2));
        var states = service.getTimeSlotStates("r1", tomorrow, 2);
        assertEquals(AVAILABLE, states.get(t(10, 30)));
        assertEquals(RESERVED, states.get(t(11, 0)));
        assertEquals(RESERVED, states.get(t(11, 30)));
        assertEquals(AVAILABLE, states.get(t(12, 0)));
        states.forEach((start, state) -> assertEquals(
                service.isAvailable("r1", tomorrow, start, start.plusMinutes(30), 2), state == AVAILABLE));
    }

    @Test
    void cancellationFreesCardsWithoutChangingPreviousSnapshot() {
        var before = service.getTimeSlotStates("r1", TODAY, 2);
        service.cancelReservation("existing", "m1");
        var after = service.getTimeSlotStates("r1", TODAY, 2);
        assertEquals(RESERVED, before.get(t(11, 0)));
        assertEquals(AVAILABLE, after.get(t(11, 0)));
        assertTrue(reservations.findById("existing").orElseThrow().isCancelled());
    }

    @Test
    void otherRoomsAndDatesHaveIndependentStatesAndTrimmedIdsWork() {
        assertEquals(RESERVED, service.getTimeSlotStates(" r1 ", TODAY, 2).get(t(11, 0)));
        assertEquals(AVAILABLE, service.getTimeSlotStates("r2", TODAY, 2).get(t(11, 0)));
        assertEquals(AVAILABLE, service.getTimeSlotStates("r1", TODAY.plusDays(1), 2).get(t(11, 0)));
    }

    @Test
    void disabledQueryPreservesPastAndReservedLabelsAndDisablesAllFreeCards() {
        var states = service.getUnavailableTimeSlotStates("r1", TODAY);
        assertEquals(PAST, states.get(t(9, 0)));
        assertEquals(RESERVED, states.get(t(11, 0)));
        assertEquals(UNAVAILABLE, states.get(t(12, 0)));
        assertFalse(states.containsValue(AVAILABLE));
        assertThrows(UnsupportedOperationException.class, states::clear);
        service.cancelReservation("existing", "m1");
        assertEquals(RESERVED, states.get(t(11, 0)));
        assertEquals(UNAVAILABLE, service.getUnavailableTimeSlotStates("r1", TODAY).get(t(11, 0)));
    }

    @Test
    void pastDateShowsPastCardsInDisabledQueryButCannotBeBooked() {
        assertThrows(IllegalArgumentException.class, () -> service.getTimeSlotStates("r1", TODAY.minusDays(1), 2));
        var states = service.getUnavailableTimeSlotStates("r1", TODAY.minusDays(1));
        assertEquals(24, states.size());
        assertTrue(states.values().stream().allMatch(state -> state == PAST));
    }

    @Test
    void newQueryApisRejectNullWithNullPointerException() {
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> service.getTimeSlotStates(null, TODAY, 2)),
                () -> assertThrows(NullPointerException.class, () -> service.getTimeSlotStates("r1", null, 2)),
                () -> assertThrows(NullPointerException.class, () -> service.getUnavailableTimeSlotStates(null, TODAY)),
                () -> assertThrows(NullPointerException.class, () -> service.getUnavailableTimeSlotStates("r1", null)));
    }

    @Test
    void bookingCancellationAndRebookingRefreshNewSnapshotsOnly() {
        LocalTime start = t(13, 0), end = t(14, 0);
        var before = service.getTimeSlotStates("r1", TODAY, 2);
        var booking = service.reserveRoom("r1", "m1", TODAY, start, end, 2);
        var booked = service.getTimeSlotStates("r1", TODAY, 2);
        assertEquals(AVAILABLE, before.get(start));
        assertEquals(RESERVED, booked.get(start));
        service.cancelReservation(booking.getReservationId(), "m1");
        assertEquals(AVAILABLE, service.getTimeSlotStates("r1", TODAY, 2).get(start));
        var rebooked = service.reserveRoom("r1", "m1", TODAY, start, end, 2);
        assertNotEquals(booking.getReservationId(), rebooked.getReservationId());
        assertEquals(RESERVED, service.getTimeSlotStates("r1", TODAY, 2).get(start));
        assertEquals(AVAILABLE, service.getTimeSlotStates("r2", TODAY, 2).get(start));
        assertEquals(AVAILABLE, service.getTimeSlotStates("r1", TODAY.plusDays(1), 2).get(start));
        assertEquals(AVAILABLE, before.get(start));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void eachStateRequestReadsReservationsExactlyOnce(boolean enabled) {
        var counting = new CountingRoomReservationRepository();
        counting.save(reservations.findAll().getFirst());
        var queryService = new RoomReservationService(rooms, members, counting,
                Clock.fixed(Instant.parse("2026-11-25T01:10:00Z"), ZONE));

        var states = enabled ? queryService.getTimeSlotStates("r1", TODAY, 2)
                : queryService.getUnavailableTimeSlotStates("r1", TODAY);

        assertEquals(24, states.size());
        assertEquals(1, counting.getRoomDateQueries());
        assertEquals(0, counting.getAllQueries());
        assertEquals(RESERVED, states.get(t(11, 0)));
        assertEquals(enabled ? AVAILABLE : UNAVAILABLE, states.get(t(12, 0)));
    }

    @Test
    void invalidStrictQueriesFailBeforeReadingReservationHistory() {
        var counting = new CountingRoomReservationRepository();
        var queryService = new RoomReservationService(rooms, members, counting,
                Clock.fixed(Instant.parse("2026-11-25T01:10:00Z"), ZONE));
        assertThrows(IllegalArgumentException.class, () -> queryService.getTimeSlotStates("r1", TODAY, 0));
        assertThrows(IllegalArgumentException.class, () -> queryService.getTimeSlotStates("r1", TODAY, 5));
        assertThrows(IllegalArgumentException.class,
                () -> queryService.getTimeSlotStates("r1", TODAY.minusDays(1), 2));
        assertEquals(0, counting.getRoomDateQueries());
        assertEquals(0, counting.getAllQueries());
    }

    @ParameterizedTest
    @CsvSource({
            "2026-11-25T09:00:00+09:00, 0, true, AVAILABLE",
            "2026-11-25T09:00:00+09:00, 0, false, UNAVAILABLE",
            "2026-11-25T23:59:59.999999999+09:00, 0, true, PAST",
            "2026-11-25T23:59:59.999999999+09:00, 0, false, PAST",
            "2026-11-25T23:59:59.999999999+09:00, 1, true, AVAILABLE",
            "2026-11-25T23:59:59.999999999+09:00, 1, false, UNAVAILABLE"
    })
    void stateQueriesUseOneTimeSnapshotAtSlotAndMidnightBoundaries(
            String initial, int days, boolean enabled, RoomTimeSlotStatus expected) {
        var clock = new AdjustableClock(ZonedDateTime.parse(initial).toInstant(), ZONE, Duration.ofNanos(1));
        var queryService = new RoomReservationService(rooms, members, reservations, clock);
        LocalDate date = TODAY.plusDays(days);

        var states = enabled ? queryService.getTimeSlotStates("r1", date, 2)
                : queryService.getUnavailableTimeSlotStates("r1", date);

        assertEquals(expected, states.get(t(9, 0)));
        assertEquals(1, clock.getReads());
        if (expected == PAST) assertTrue(states.values().stream().allMatch(value -> value == PAST));
    }

    @Test
    void strictStateQueryReadsANewTimeOnTheNextRequest() {
        var clock = new AdjustableClock(Instant.parse("2026-11-25T00:00:00Z"), ZONE, Duration.ofNanos(1));
        var queryService = new RoomReservationService(rooms, members, reservations, clock);
        var before = queryService.getTimeSlotStates("r1", TODAY, 2);
        var after = queryService.getTimeSlotStates("r1", TODAY, 2);
        assertEquals(AVAILABLE, before.get(t(9, 0)));
        assertEquals(PAST, after.get(t(9, 0)));
        assertEquals(2, clock.getReads());
    }

    @Test
    void availableCardsDoNotApproveAnInvalidWholeRangeOrAStaleReservation() {
        var states = service.getTimeSlotStates("r1", TODAY, 2);
        assertEquals(AVAILABLE, states.get(t(10, 30)));
        assertEquals(AVAILABLE, states.get(t(12, 0)));
        assertFalse(service.isAvailable("r1", TODAY, t(10, 30), t(12, 30), 2));
        assertThrows(IllegalArgumentException.class,
                () -> service.isAvailable("r1", TODAY, t(12, 0), t(15, 30), 2));

        var intervening = service.reserveRoom("r1", "m1", TODAY, t(13, 0), t(13, 30), 2);
        assertEquals(AVAILABLE, states.get(t(13, 0)), "이전 조회 결과는 불변이지만 예약 허가증이 아니다");
        var before = reservations.findAll();
        assertThrows(IllegalStateException.class,
                () -> service.reserveRoom("r1", "m1", TODAY, t(13, 0), t(13, 30), 2));
        assertReservationStates(before, reservations.findAll());
        assertFalse(intervening.isCancelled());
    }

    @Test
    void invalidReferencesAndParticipantsAreRejectedWithoutChangingRepositories() {
        var beforeRooms = rooms.findAll();
        var beforeMembers = members.findAll();
        var beforeReservations = reservations.findAll();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.getTimeSlotStates(" ", TODAY, 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getTimeSlotStates("missing", TODAY, 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUnavailableTimeSlotStates(" ", TODAY)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUnavailableTimeSlotStates("missing", TODAY)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getTimeSlotStates("r1", TODAY, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getTimeSlotStates("r1", TODAY, -1)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getTimeSlotStates("r1", TODAY, 5)));
        service.getTimeSlotStates("r1", TODAY, 4);
        service.getUnavailableTimeSlotStates("r1", TODAY);
        assertRoomStates(beforeRooms, rooms.findAll());
        assertMemberStates(beforeMembers, members.findAll());
        assertReservationStates(beforeReservations, reservations.findAll());
    }
}

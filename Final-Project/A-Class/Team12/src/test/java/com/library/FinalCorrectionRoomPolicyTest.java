package com.library;

import com.library.model.*;
import com.library.repository.*;
import com.library.service.RoomReservationService;
import com.library.support.AdjustableClock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.*;
import java.util.List;
import static com.library.support.DomainAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

class FinalCorrectionRoomPolicyTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 7);
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private final InMemoryRepository<StudyRoom, String> rooms = new InMemoryRepository<>(StudyRoom::getRoomId);
    private final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
    private final InMemoryRoomReservationRepository reservations = new InMemoryRoomReservationRepository();

    private RoomReservationService service(Clock clock) {
        rooms.save(new StudyRoom("r1", "Room", 8));
        members.save(new StudentMember("m1", "Member", "010", DATE.minusDays(1)));
        members.save(new StaffMember("m2", "Other", "011", DATE.minusDays(1)));
        return new RoomReservationService(rooms, members, reservations, clock);
    }
    private static Instant instant(String time) { return DATE.atTime(LocalTime.parse(time)).atZone(ZONE).toInstant(); }
    private static RoomReservation reservation(String id, String room, LocalDate date, int participants) {
        return new RoomReservation(id, room, "m1", date, LocalTime.of(9, 0), LocalTime.of(11, 0), participants);
    }

    @ParameterizedTest
    @CsvSource({"08:59:59.999999999,true", "09:00,false", "09:00:00.000000001,false", "10:00,false",
            "10:59:59.999999999,false", "11:00,false", "11:00:00.000000001,false"})
    void cancellationIsAllowedOnlyStrictlyBeforeStart(String now, boolean allowed) {
        var clock = new AdjustableClock(instant(now), ZONE);
        var service = service(clock);
        var original = reservation("x", "r1", DATE, 8);
        reservations.save(original);
        var beforeRooms = rooms.findAll(); var beforeMembers = members.findAll();
        if (allowed) {
            var cancelled = service.cancelReservation("x", "m1");
            assertTrue(cancelled.isCancelled());
            assertReservationState(cancelled, reservations.findById("x").orElseThrow());
            assertEquals(original.getMemberId(), cancelled.getMemberId());
            assertEquals(original.getReservationId(), cancelled.getReservationId());
        } else {
            var error = assertThrows(IllegalStateException.class, () -> service.cancelReservation("x", "m1"));
            assertTrue(error.getMessage().contains("시작"));
            assertReservationStates(List.of(original), reservations.findAll());
        }
        assertFalse(original.isCancelled());
        assertEquals(1, clock.getReads());
        assertRoomStates(beforeRooms, rooms.findAll());
        assertMemberStates(beforeMembers, members.findAll());
    }

    @ParameterizedTest
    @CsvSource({"08:59:59.999999999,false", "09:00,false", "10:00,false",
            "10:59:59.999999999,false", "11:00,true", "11:00:00.000000001,true"})
    void capacityProtectsFutureAndOngoingReservationsUntilExactEnd(String now, boolean allowed) {
        var clock = new AdjustableClock(instant(now), ZONE);
        var service = service(clock);
        var original = reservation("x", "r1", DATE, 8);
        reservations.save(original);
        var beforeMembers = members.findAll();
        if (allowed) {
            service.updateRoom(new StudyRoom("r1", "Changed", 4));
            assertRoomState(new StudyRoom("r1", "Changed", 4), rooms.findById("r1").orElseThrow());
        } else {
            assertThrows(IllegalStateException.class, () -> service.updateRoom(new StudyRoom("r1", "Changed", 4)));
            assertRoomState(new StudyRoom("r1", "Room", 8), rooms.findById("r1").orElseThrow());
        }
        assertEquals(1, clock.getReads());
        assertReservationStates(List.of(original), reservations.findAll());
        assertMemberStates(beforeMembers, members.findAll());
    }

    @Test
    void cancelledAndOtherRoomReservationsAreExcludedAndEqualCapacityIsAllowed() {
        var service = service(Clock.fixed(instant("08:00"), ZONE));
        var cancelled = reservation("cancelled", "r1", DATE.plusDays(1), 8).cancel();
        var other = reservation("other", "r2", DATE.plusDays(1), 8);
        var active = reservation("active", "r1", DATE.plusDays(1), 4);
        reservations.save(cancelled); reservations.save(other); reservations.save(active);
        service.updateRoom(new StudyRoom("r1", "Changed", 4));
        assertEquals(4, rooms.findById("r1").orElseThrow().getCapacity());
        assertReservationStates(List.of(cancelled, other, active), reservations.findAll());
    }

    @Test
    void ownershipAndAlreadyCancelledErrorsKeepTheirPrecedenceAfterStart() {
        var service = service(Clock.fixed(instant("12:00"), ZONE));
        var original = reservation("x", "r1", DATE, 8);
        reservations.save(original);
        var ownerError = assertThrows(IllegalArgumentException.class, () -> service.cancelReservation("x", "m2"));
        assertTrue(ownerError.getMessage().contains("본인"));
        var cancelled = original.cancel(); reservations.save(cancelled);
        var duplicateError = assertThrows(IllegalStateException.class, () -> service.cancelReservation("x", "m1"));
        assertTrue(duplicateError.getMessage().contains("이미 취소"));
        assertReservationStates(List.of(cancelled), reservations.findAll());
    }

    @Test
    void cancellationUsesOneSnapshotAcrossMidnight() {
        var clock = new AdjustableClock(instant("23:59:59.999999999"), ZONE, Duration.ofDays(1));
        var service = service(clock);
        var tomorrow = reservation("tomorrow", "r1", DATE.plusDays(1), 8);
        reservations.save(tomorrow);
        assertTrue(service.cancelReservation("tomorrow", "m1").isCancelled());
        assertEquals(1, clock.getReads());
        assertFalse(tomorrow.isCancelled());
    }

    @Test
    void capacityUsesOneSnapshotForTheWholeHistoryAcrossMidnight() {
        var clock = new AdjustableClock(instant("23:59:59.999999999"), ZONE, Duration.ofDays(1));
        var service = service(clock);
        var past = reservation("past", "r1", DATE, 8);
        var future = reservation("future", "r1", DATE.plusDays(1), 8);
        reservations.save(past); reservations.save(future);
        assertThrows(IllegalStateException.class, () -> service.updateRoom(new StudyRoom("r1", "Changed", 4)));
        assertEquals(1, clock.getReads());
        assertEquals(8, rooms.findById("r1").orElseThrow().getCapacity());
        assertReservationStates(List.of(past, future), reservations.findAll());
    }

    @Test
    void elapsedReservationRetainsHistoryAndMemberReferenceWithoutBlockingReduction() {
        var clock = new AdjustableClock(instant("08:00"), ZONE);
        var service = service(clock);
        var booked = service.reserveRoom("r1", "m1", DATE, LocalTime.of(9, 0), LocalTime.of(11, 0), 8);
        clock.setInstant(DATE.plusDays(1).atStartOfDay(ZONE).toInstant());
        service.updateRoom(new StudyRoom("r1", "Changed", 4));
        assertThrows(IllegalStateException.class, () -> service.cancelReservation(booked.getReservationId(), "m1"));
        assertReservationStates(List.of(booked), service.getMemberReservations("m1"));
        assertFalse(reservations.findById(booked.getReservationId()).orElseThrow().isCancelled());
        assertTrue(members.findById(booked.getMemberId()).isPresent());
        assertEquals(4, rooms.findById("r1").orElseThrow().getCapacity());
    }
}

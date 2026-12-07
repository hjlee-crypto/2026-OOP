package com.library;

import com.library.model.Member;
import com.library.model.RoomReservation;
import com.library.model.StudentMember;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.service.RoomReservationService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

/** 공유 저장소·시간 주입과 팀룸 업무의 성공·거부·이력 보존 계약. */
class RoomReservationServiceContractTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 9);
    private final InMemoryRepository<StudyRoom, String> rooms = new InMemoryRepository<>(StudyRoom::getRoomId);
    private final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
    private final InMemoryRoomReservationRepository reservations = new InMemoryRoomReservationRepository();
    private final RoomReservationService service = new RoomReservationService(rooms, members, reservations,
            Clock.fixed(Instant.parse("2026-11-08T15:30:00Z"), ZoneId.of("Asia/Seoul")));
    private final StudyRoom room = new StudyRoom("r1", "팀룸", 4);
    private final Member member = new StudentMember("m1", "회원", "010", DATE.minusDays(1));
    private final RoomReservation reservation = new RoomReservation("res1", "r1", "m1", DATE,
            LocalTime.of(9, 0), LocalTime.of(10, 0), 2);

    RoomReservationServiceContractTest() {
        rooms.save(room);
        members.save(member);
        reservations.save(reservation);
    }

    @Test
    void readsSharedRepositoriesAndClockWithoutPrivateCopies() {
        assertEquals(DATE, service.getToday());
        assertRoomStates(List.of(room), service.getAllRooms());
        assertReservationStates(List.of(reservation), service.getAllReservations());
        assertReservationStates(List.of(reservation), service.getRoomReservations(" r1 ", DATE));
        assertTrue(service.getRoomReservations("r1", DATE.plusDays(1)).isEmpty());
        var snapshot = service.getAllReservations();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        var cancelled = reservation.cancel();
        reservations.save(cancelled);
        assertReservationStates(List.of(cancelled), service.getRoomReservations("r1", DATE));
        assertReservationStates(List.of(reservation), snapshot);
        assertThrows(IllegalArgumentException.class, () -> service.getRoomReservations("missing", DATE));
        assertThrows(NullPointerException.class, () -> service.getRoomReservations("r1", null));
        reservations.deleteById("res1");
        rooms.deleteById("r1");
        assertTrue(service.getAllRooms().isEmpty());
        assertTrue(service.getAllReservations().isEmpty());
    }

    @Test
    void registersAndUpdatesRoomsWithoutBreakingExistingReservations() {
        var newRoom = new StudyRoom("r2", "새 팀룸", 6);
        service.registerRoom(newRoom);
        assertRoomStates(List.of(room, newRoom), service.getAllRooms());

        service.updateRoom(room.withUpdatedInfo("수정 팀룸", 3));
        var updated = rooms.findById("r1").orElseThrow();
        assertEquals("수정 팀룸", updated.getName());
        assertEquals(3, updated.getCapacity());
        assertEquals(4, room.getCapacity());

        assertThrows(IllegalStateException.class, () -> service.registerRoom(newRoom));
        assertThrows(IllegalStateException.class,
                () -> service.updateRoom(updated.withUpdatedInfo("축소 불가", 1)));
        assertRoomState(updated, rooms.findById("r1").orElseThrow());
        assertReservationStates(List.of(reservation), reservations.findAll());
    }

    @Test
    void rejectsOverlapsAndAllowsRebookingAfterCancellationWithHistoryPreserved() {
        assertFalse(service.isAvailable("r1", DATE,
                LocalTime.of(9, 30), LocalTime.of(10, 30), 2));
        assertThrows(IllegalStateException.class, () -> service.reserveRoom("r1", "m1", DATE,
                LocalTime.of(9, 30), LocalTime.of(10, 30), 2));
        assertReservationStates(List.of(reservation), reservations.findAll());
        assertTrue(service.isAvailable("r1", DATE,
                LocalTime.of(10, 0), LocalTime.of(11, 0), 2));
        var starts = service.getAvailableStartTimes("r1", DATE, 60, 2);
        assertFalse(starts.contains(LocalTime.of(9, 30)));
        assertTrue(starts.contains(LocalTime.of(10, 0)));

        var adjacent = service.reserveRoom("r1", "m1", DATE,
                LocalTime.of(10, 0), LocalTime.of(11, 0), 2);
        assertReservationState(adjacent, reservations.findById(adjacent.getReservationId()).orElseThrow());
        var cancelled = service.cancelReservation("res1", "m1");
        assertTrue(cancelled.isCancelled());
        assertFalse(reservation.isCancelled());
        assertThrows(IllegalStateException.class, () -> service.cancelReservation("res1", "m1"));

        var rebooked = service.reserveRoom("r1", "m1", DATE,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
        assertNotEquals("res1", rebooked.getReservationId());
        assertReservationStates(List.of(cancelled, adjacent, rebooked), service.getMemberReservations("m1"));
    }

    @Test
    void invalidRequestsNeverChangeStoredData() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "missing", DATE,
                        LocalTime.of(10, 0), LocalTime.of(11, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("missing", "m1", DATE,
                        LocalTime.of(10, 0), LocalTime.of(11, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE,
                        LocalTime.of(10, 0), LocalTime.of(11, 0), 5)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE,
                        LocalTime.of(8, 30), LocalTime.of(9, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE,
                        LocalTime.of(10, 15), LocalTime.of(11, 15), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE.minusDays(1),
                        LocalTime.of(10, 0), LocalTime.of(11, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.cancelReservation("res1", "missing")));
        assertRoomStates(List.of(room), rooms.findAll());
        assertMemberStates(List.of(member), members.findAll());
        assertReservationStates(List.of(reservation), reservations.findAll());
        assertFalse(reservation.isCancelled());
    }
}

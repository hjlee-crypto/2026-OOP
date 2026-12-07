package com.library;

import com.library.model.*;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.service.RoomReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.*;
import java.util.List;

import static com.library.support.DomainAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

/** 기존 감사 의도 중 정식 API 회귀 검증이 부족했던 경계와 실패 무변경 계약. */
class RoomReservationBoundaryContractTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);
    private final InMemoryRepository<StudyRoom, String> rooms = new InMemoryRepository<>(StudyRoom::getRoomId);
    private final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
    private final InMemoryRoomReservationRepository reservations = new InMemoryRoomReservationRepository();
    private final RoomReservationService service = new RoomReservationService(rooms, members, reservations,
            Clock.fixed(Instant.parse("2026-12-05T23:00:00Z"), ZoneId.of("Asia/Seoul")));

    RoomReservationBoundaryContractTest() {
        rooms.save(new StudyRoom("r1", "팀룸", 4));
        members.save(MemberType.STUDENT.createMember("m1", "회원", "010", DATE));
        members.save(MemberType.STAFF.createMember("m2", "다른 회원", "011", DATE));
    }

    @ParameterizedTest
    @CsvSource({"20:30,21:30", "09:00,09:00", "10:00,09:30", "09:00,09:15",
            "09:00:01,09:30", "09:00,09:30:01", "09:00:00.000000001,09:30",
            "09:00,09:30:00.000000001", "23:30,00:30"})
    void invalidWholeRangesCannotWriteReservations(String start, String end) {
        var beforeRooms = rooms.findAll(); var beforeMembers = members.findAll();
        assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE,
                LocalTime.parse(start), LocalTime.parse(end), 2));
        assertTrue(reservations.findAll().isEmpty());
        assertRoomStates(beforeRooms, rooms.findAll());
        assertMemberStates(beforeMembers, members.findAll());
    }

    @ParameterizedTest
    @CsvSource({"09:00,09:30,1", "20:30,21:00,4", "18:00,21:00,4"})
    void openingClosingTimeAndCapacityBoundariesAreAccepted(String start, String end, int participants) {
        var saved = service.reserveRoom("r1", "m1", DATE, LocalTime.parse(start), LocalTime.parse(end), participants);
        assertEquals(LocalTime.parse(end), saved.getEndTime());
        assertEquals(participants, saved.getParticipants());
        assertReservationStates(List.of(saved), reservations.findAll());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -30, 15, 31, 210, Integer.MAX_VALUE})
    void invalidAvailabilityDurationsFailWithoutChangingStoredData(int duration) {
        assertThrows(IllegalArgumentException.class, () -> service.getAvailableStartTimes("r1", DATE, duration, 2));
        assertTrue(reservations.findAll().isEmpty());
    }

    @Test
    void nullRangesMissingReservationAndWrongOwnerPreserveExistingHistory() {
        var saved = service.reserveRoom("r1", "m1", DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", null, LocalTime.NOON, LocalTime.of(13, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE, null, LocalTime.of(13, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE, LocalTime.NOON, null, 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.cancelReservation("missing", "m1")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.cancelReservation(saved.getReservationId(), "m2")));
        assertReservationStates(List.of(saved), reservations.findAll());
        assertFalse(saved.isCancelled());
    }

    @Test
    void historicalReservationAllowsCapacityReductionWithoutCancellingItsHistory() {
        var historical = new RoomReservation("past", "r1", "m1", DATE.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), 4);
        reservations.save(historical);
        service.updateRoom(new StudyRoom("r1", "팀룸", 2));
        assertEquals(2, rooms.findById("r1").orElseThrow().getCapacity());
        assertThrows(IllegalStateException.class, () -> service.cancelReservation("past", "m1"));
        assertReservationStates(List.of(historical), service.getMemberReservations("m1"));
        assertFalse(reservations.findById("past").orElseThrow().isCancelled());
        assertFalse(historical.isCancelled());
    }

    @Test
    void nullQueryIdAndNullMutationIdsKeepTheirDifferentPublicContracts() {
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> service.getRoomReservations(null, DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getMemberReservations(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.isAvailable(null, DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getAvailableStartTimes(null, DATE, 30, 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom(null, "m1", DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", null, DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.cancelReservation(null, "m1")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.cancelReservation("missing", null)));
        assertTrue(reservations.findAll().isEmpty());
        assertEquals(LocalTime.of(8, 0), service.getCurrentTime(), "공개 API는 주입된 시계를 계속 사용한다");
    }
}

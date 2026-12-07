package com.library;

import com.library.model.Member;
import com.library.model.StudentMember;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.service.RoomReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

/** 시간 경계에서도 한 요청은 한 기준 시각을 사용하고, 다음 예약 요청은 최신 시각으로 검증한다. */
class RoomReservationTimeTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);
    private static final LocalTime START = LocalTime.of(9, 0);
    private static final LocalTime END = LocalTime.of(9, 30);
    private final InMemoryRepository<StudyRoom, String> rooms = new InMemoryRepository<>(StudyRoom::getRoomId);
    private final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
    private final InMemoryRoomReservationRepository reservations = new InMemoryRoomReservationRepository();

    RoomReservationTimeTest() {
        rooms.save(new StudyRoom("r1", "팀룸", 4));
        members.save(new StudentMember("m1", "회원", "010", DATE.minusDays(1)));
    }

    @Test
    void startTimeListingUsesTheRequestTimeWhenTheClockCrossesASlotBoundary() {
        var service = service(sequence("2026-12-06T08:59:59.999999999+09:00",
                "2026-12-06T09:00:00.000000001+09:00"));

        var starts = assertDoesNotThrow(() -> service.getAvailableStartTimes("r1", DATE, 30, 2));

        assertEquals(24, starts.size());
        assertEquals(START, starts.getFirst());
        assertEquals(LocalTime.of(20, 30), starts.getLast());
        assertThrows(UnsupportedOperationException.class, starts::clear);
        assertTrue(reservations.findAll().isEmpty());
    }

    @Test
    void listingAtTheEndOfTodayStaysEmptyWhenTheClockCrossesMidnight() {
        var service = service(sequence("2026-12-06T23:59:59.999999999+09:00",
                "2026-12-07T00:00:00+09:00"));

        assertTrue(assertDoesNotThrow(() -> service.getAvailableStartTimes("r1", DATE, 30, 2)).isEmpty());
        assertTrue(reservations.findAll().isEmpty());
    }

    @Test
    void tomorrowListingDoesNotBecomeTodayPartwayThroughTheRequest() {
        var service = service(sequence("2026-12-06T23:59:59.999999999+09:00",
                "2026-12-07T09:00:00.000000001+09:00"));

        var starts = assertDoesNotThrow(() -> service.getAvailableStartTimes("r1", DATE.plusDays(1), 30, 2));

        assertEquals(24, starts.size());
        assertEquals(START, starts.getFirst());
    }

    @Test
    void availabilityUsesTheSameDateAndTimeAtTheExactStartBoundary() {
        var service = service(sequence("2026-12-06T09:00:00+09:00",
                "2026-12-06T09:00:00.000000001+09:00"));

        assertTrue(assertDoesNotThrow(() -> service.isAvailable("r1", DATE, START, END, 2)));
    }

    @Test
    void crossingMidnightCannotMakeAnEarlierSlotAvailable() {
        var service = service(sequence("2026-12-06T23:59:59.999999999+09:00",
                "2026-12-07T00:00:00+09:00"));

        assertThrows(IllegalArgumentException.class, () -> service.isAvailable("r1", DATE,
                LocalTime.of(20, 30), LocalTime.of(21, 0), 2));
        assertTrue(reservations.findAll().isEmpty());
    }

    @Test
    void reservationUsesAConsistentTimeAtTheExactStartBoundary() {
        var service = service(sequence("2026-12-06T09:00:00+09:00",
                "2026-12-06T09:00:00.000000001+09:00"));

        var saved = assertDoesNotThrow(() -> service.reserveRoom("r1", "m1", DATE, START, END, 2));

        assertEquals(DATE, saved.getDate());
        assertEquals(START, saved.getStartTime());
        assertReservationStates(List.of(saved), reservations.findAll());
    }

    @Test
    void reservationCannotSaveAnEarlierSlotWhenTheClockCrossesMidnight() {
        var service = service(sequence("2026-12-06T23:59:59.999999999+09:00",
                "2026-12-07T00:00:00+09:00"));

        assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", DATE,
                LocalTime.of(20, 30), LocalTime.of(21, 0), 2));
        assertTrue(reservations.findAll().isEmpty());
    }

    @Test
    void reservationRechecksTheLatestTimeAfterAnEarlierAvailabilityQuery() {
        var service = service(sequence("2026-12-06T08:59:59.999999999+09:00",
                "2026-12-06T09:00:00.000000001+09:00"));

        assertTrue(service.getAvailableStartTimes("r1", DATE, 30, 2).contains(START));
        assertThrows(IllegalArgumentException.class,
                () -> service.reserveRoom("r1", "m1", DATE, START, END, 2));
        assertTrue(reservations.findAll().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"09:00:00, true", "09:00:00.000000001, false"})
    void exactStartAndOneNanosecondLaterKeepTheExistingBoundaryPolicy(String time, boolean available) {
        var instant = DATE.atTime(LocalTime.parse(time)).atZone(ZONE).toInstant();
        var service = service(Clock.fixed(instant, ZONE));

        assertEquals(available, service.getAvailableStartTimes("r1", DATE, 30, 2).contains(START));
        if (available) {
            assertTrue(service.isAvailable("r1", DATE, START, END, 2));
            assertDoesNotThrow(() -> service.reserveRoom("r1", "m1", DATE, START, END, 2));
        } else {
            assertThrows(IllegalArgumentException.class, () -> service.isAvailable("r1", DATE, START, END, 2));
            assertThrows(IllegalArgumentException.class,
                    () -> service.reserveRoom("r1", "m1", DATE, START, END, 2));
            assertTrue(reservations.findAll().isEmpty());
        }
    }

    private RoomReservationService service(Clock clock) {
        return new RoomReservationService(rooms, members, reservations, clock);
    }

    private static Clock sequence(String first, String later) {
        return new SequenceClock(ZONE,
                List.of(ZonedDateTime.parse(first).toInstant(), ZonedDateTime.parse(later).toInstant()),
                new AtomicInteger());
    }

    /** 마지막 시각에 머무르는 결정적 시계. withZone도 같은 시간 진행을 공유한다. */
    private static final class SequenceClock extends Clock {
        private final ZoneId zone;
        private final List<Instant> instants;
        private final AtomicInteger next;

        private SequenceClock(ZoneId zone, List<Instant> instants, AtomicInteger next) {
            this.zone = zone;
            this.instants = instants;
            this.next = next;
        }

        @Override public ZoneId getZone() { return zone; }
        @Override public Clock withZone(ZoneId zone) { return new SequenceClock(zone, instants, next); }
        @Override public Instant instant() { return instants.get(Math.min(next.getAndIncrement(), instants.size() - 1)); }
    }
}

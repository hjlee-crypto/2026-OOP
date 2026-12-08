package com.team.cinema.seat;

import com.team.cinema.movie.exception.AgeRestrictionException;
import com.team.cinema.movie.exception.PastScreeningException;
import com.team.cinema.movie.repository.MovieRepository;
import com.team.cinema.seat.domain.Audience;
import com.team.cinema.seat.domain.Reservation;
import com.team.cinema.seat.exception.*;
import com.team.cinema.seat.policy.*;
import com.team.cinema.seat.repository.InMemoryReservationRepository;
import com.team.cinema.seat.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** 샘플 데이터: 8번=돌비관(A~H 일반, I~J 프리미엄, 14열) 내일 13시, 4번=리클라이너관 내일 13시,
 *  16번=청소년 관람불가 영화 내일 회차, 0번=이미 지난 회차 */
class ReservationServiceTest {
    static final long DOLBY = 8L;
    ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService(new InMemoryReservationRepository(),
                new MovieRepository(),
                List.of(new MaxSeatCountPolicy(3), new AdjacentSeatPolicy()));
    }

    @Test void 연속_좌석_예약_성공_및_추가요금_합산() {
        Reservation r = service.reserve(DOLBY, List.of("I1", "I2"), Audience.of(1, 1));
        assertEquals(6000, r.getTotalSurcharge());
        assertEquals(2, r.getAudience().getTotal());
    }

    @Test void 관람_인원과_좌석_수가_다르면_예외() {
        assertThrows(InvalidSeatSelectionException.class,
                () -> service.reserve(DOLBY, List.of("A1", "A2"), Audience.of(1, 0)));
    }

    @Test void 이미_예약된_좌석은_예외() {
        service.reserve(DOLBY, List.of("A1"), Audience.of(1, 0));
        assertThrows(SeatAlreadyReservedException.class,
                () -> service.reserve(DOLBY, List.of("A1"), Audience.of(1, 0)));
    }

    @Test void 일부만_예약되지_않는다() {
        service.reserve(DOLBY, List.of("A2"), Audience.of(1, 0));
        assertThrows(SeatAlreadyReservedException.class,
                () -> service.reserve(DOLBY, List.of("A1", "A2"), Audience.of(1, 1)));
        assertTrue(service.getSeats(DOLBY).stream().filter(s -> s.getId().equals("A1")).findFirst().get().isAvailable());
    }

    @Test void 최대_좌석수_초과시_예외() {
        assertThrows(InvalidSeatSelectionException.class,
                () -> service.reserve(DOLBY, List.of("A1", "A2", "A3", "A4"), Audience.of(2, 2)));
    }

    @Test void 연속되지_않은_좌석은_예외() {
        assertThrows(InvalidSeatSelectionException.class,
                () -> service.reserve(DOLBY, List.of("A1", "A3"), Audience.of(2, 0)));
    }

    @Test void 취소하면_좌석이_풀린다() {
        Reservation r = service.reserve(DOLBY, List.of("B1"), Audience.of(1, 0));
        service.cancel(r.getId());
        assertDoesNotThrow(() -> service.reserve(DOLBY, List.of("B1"), Audience.of(0, 1)));
    }

    @Test void 없는_예약_취소시_예외() {
        assertThrows(ReservationNotFoundException.class, () -> service.cancel(999L));
    }

    @Test void 지난_회차는_예약할_수_없다() {
        assertThrows(PastScreeningException.class,
                () -> service.reserve(0L, List.of("A1"), Audience.of(1, 0)));
    }

    @Test void 청소년_관람불가_영화는_청소년이_포함되면_예외() {
        assertThrows(AgeRestrictionException.class,
                () -> service.reserve(16L, List.of("A1", "A2"), Audience.of(1, 1)));
    }

    @Test void 성인만이면_청소년_관람불가_영화도_예약_가능() {
        assertDoesNotThrow(() -> service.reserve(16L, List.of("A1"), Audience.of(1, 0)));
    }

    @Test void 회차가_다르면_같은_좌석도_따로_예약된다() {
        service.reserve(DOLBY, List.of("A1"), Audience.of(1, 0));
        assertDoesNotThrow(() -> service.reserve(4L, List.of("A1"), Audience.of(1, 0)));
    }
}

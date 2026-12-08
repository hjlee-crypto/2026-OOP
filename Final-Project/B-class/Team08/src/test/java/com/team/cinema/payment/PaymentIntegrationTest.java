package com.team.cinema.payment;

import com.team.cinema.common.FareSchedule;
import com.team.cinema.common.TheaterType;
import com.team.cinema.movie.exception.PastScreeningException;
import com.team.cinema.payment.method.*;
import com.team.cinema.seat.domain.ReservationStatus;
import java.time.LocalDateTime;
import com.team.cinema.movie.domain.Screening;
import com.team.cinema.movie.repository.MovieRepository;
import com.team.cinema.payment.domain.*;
import com.team.cinema.payment.policy.FareConditionResolver;
import com.team.cinema.payment.policy.ScreeningFareConditionResolver;
import com.team.cinema.payment.repository.InMemoryPaymentRepository;
import com.team.cinema.payment.service.PaymentService;
import com.team.cinema.payment.service.PriceCalculator;
import com.team.cinema.payment.service.ReservationPaymentService;
import com.team.cinema.seat.domain.Audience;
import com.team.cinema.seat.domain.Reservation;
import com.team.cinema.seat.policy.AdjacentSeatPolicy;
import com.team.cinema.seat.policy.MaxSeatCountPolicy;
import com.team.cinema.seat.repository.InMemoryReservationRepository;
import com.team.cinema.seat.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaymentIntegrationTest {
    static final long DOLBY = 8L;   // 돌비관, 내일 13시 (I~J행 프리미엄석)
    ReservationService reservationService;
    ReservationPaymentService flow;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(new InMemoryReservationRepository(),
                new MovieRepository(),
                List.of(new MaxSeatCountPolicy(8), new AdjacentSeatPolicy()));
        PriceCalculator calculator = new PriceCalculator();
        PaymentService paymentService = new PaymentService(new InMemoryPaymentRepository());
        // 실행 날짜에 따라 금액이 달라지지 않도록 요금 조건을 고정한다.
        FareConditionResolver fixed = s -> new FareConditions(DayType.WEEKDAY, TimeType.NORMAL, TheaterType.NORMAL_2D);
        flow = new ReservationPaymentService(reservationService, calculator, paymentService, fixed);
    }

    private PaymentMethod card() { return new CardPayment(0); }

    private Reservation reserveTwoPremium() {
        return reservationService.reserve(DOLBY, List.of("I1", "I2"), Audience.of(1, 1));
    }

    @Test void 예약_기준_요금_계산() {
        FareBreakdown f = flow.quote(reserveTwoPremium().getId());
        assertEquals(14000, f.getAdultTotal());
        assertEquals(12000, f.getYouthTotal());
        assertEquals(6000, f.getSeatSurcharge());
        assertEquals(32000, f.getTotalPrice());
    }

    @Test void 결제_성공() {
        Payment p = flow.pay(reserveTwoPremium().getId(), card());
        assertEquals(32000, p.getAmount());
        assertEquals(PaymentStatus.COMPLETED, p.getStatus());
    }

    @Test void 같은_예약_중복_결제는_예외() {
        Long id = reserveTwoPremium().getId();
        flow.pay(id, card());
        assertThrows(IllegalStateException.class, () -> flow.pay(id, card()));
    }

    @Test void 예약을_취소하면_환불된다() {
        Long id = reserveTwoPremium().getId();
        Payment p = flow.pay(id, card());
        reservationService.cancel(id);
        assertEquals(PaymentStatus.CANCELLED, p.getStatus());
    }

    @Test void 포인트_결제와_환불() {
        PointWallet wallet = new PointWallet();
        Long id = reserveTwoPremium().getId();
        flow.pay(id, new PointPayment(wallet));
        assertEquals(18000, wallet.getBalance());
        reservationService.cancel(id);
        assertEquals(50000, wallet.getBalance());
    }

    @Test void 포인트가_부족하면_결제_대기_상태로_남는다() {
        PointWallet wallet = new PointWallet();
        wallet.use(40000);
        Reservation r = reserveTwoPremium();
        assertThrows(IllegalStateException.class, () -> flow.pay(r.getId(), new PointPayment(wallet)));
        assertEquals(ReservationStatus.PENDING, r.getStatus());
        assertEquals(10000, wallet.getBalance());
    }

    @Test void 중복_결제는_포인트를_다시_차감하지_않는다() {
        PointWallet wallet = new PointWallet();
        Long id = reserveTwoPremium().getId();
        flow.pay(id, new PointPayment(wallet));
        assertThrows(IllegalStateException.class, () -> flow.pay(id, new PointPayment(wallet)));
        assertEquals(18000, wallet.getBalance());
    }

    @Test void 할부는_5만원_미만이면_거절() {
        Long id = reserveTwoPremium().getId();
        assertThrows(IllegalStateException.class, () -> flow.pay(id, new CardPayment(3)));
    }

    @Test void 상영_시작_후에는_결제와_취소가_안_된다() {
        Reservation r = reserveTwoPremium();
        LocalDateTime later = new MovieRepository().get(DOLBY).getStartTime().plusMinutes(1);
        assertThrows(PastScreeningException.class, () -> r.pay(() -> null, later));
        assertThrows(PastScreeningException.class, () -> r.cancel(later));
    }

    @Test void 취소된_예약은_결제할_수_없다() {
        Long id = reserveTwoPremium().getId();
        reservationService.cancel(id);
        assertThrows(IllegalStateException.class, () -> flow.pay(id, card()));
    }

    @Test void 상영관_종류는_회차의_상영관에서_가져온다() {
        Screening s = new MovieRepository().get(DOLBY);
        FareConditions c = new ScreeningFareConditionResolver().resolve(s);
        assertEquals(TheaterType.DOLBY_ATMOS_2D, c.theaterType());
        assertEquals(TimeType.NORMAL, c.timeType());   // 내일 13시 → 조조 아님
    }

    /** Screening 없이도 요금 조건을 만들 수 있다 (인터페이스에만 의존). */
    @Test void 요금_조건은_FareSchedule만_있으면_된다() {
        record Schedule(boolean isWeekend, boolean isMorning, TheaterType getTheaterType) implements FareSchedule {}
        FareConditions c = new ScreeningFareConditionResolver()
                .resolve(new Schedule(true, true, TheaterType.RECLINER_2D));
        assertEquals(new FareConditions(DayType.WEEKEND, TimeType.MORNING, TheaterType.RECLINER_2D), c);
    }
}

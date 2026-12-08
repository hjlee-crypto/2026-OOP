package com.team.cinema.payment.service;

import com.team.cinema.payment.domain.FareBreakdown;
import com.team.cinema.payment.domain.FareConditions;
import com.team.cinema.payment.domain.Payment;
import com.team.cinema.payment.method.PaymentMethod;
import com.team.cinema.payment.policy.FareConditionResolver;
import com.team.cinema.seat.domain.Audience;
import com.team.cinema.common.AudienceType;
import com.team.cinema.seat.domain.Reservation;
import com.team.cinema.seat.service.ReservationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** 예약의 요금을 계산해 결제를 요청한다. 결제 가능 여부는 Reservation 이 판단한다. */
@Service
public class ReservationPaymentService {
    private final ReservationService reservationService;
    private final PriceCalculator priceCalculator;
    private final PaymentService paymentService;
    private final FareConditionResolver conditionResolver;

    public ReservationPaymentService(ReservationService reservationService,
                                     PriceCalculator priceCalculator,
                                     PaymentService paymentService,
                                     FareConditionResolver conditionResolver) {
        this.reservationService = reservationService;
        this.priceCalculator = priceCalculator;
        this.paymentService = paymentService;
        this.conditionResolver = conditionResolver;
    }

    /** 예약 기준 요금 내역 (결제하지 않고 계산만) */
    public FareBreakdown quote(Long reservationId) {
        return calculate(reservationService.find(reservationId));
    }

    public Payment pay(Long reservationId, PaymentMethod method) {
        Reservation reservation = reservationService.find(reservationId);
        return reservation.pay(() -> paymentService.pay(calculate(reservation), method), LocalDateTime.now());
    }

    private FareBreakdown calculate(Reservation reservation) {
        FareConditions c = conditionResolver.resolve(reservation.getScreening());
        Audience audience = reservation.getAudience();
        return priceCalculator.calculateTotalPrice(
                audience.getCount(AudienceType.ADULT),
                audience.getCount(AudienceType.YOUTH),
                c.dayType(), c.timeType(), c.theaterType(),
                reservation.getTotalSurcharge());
    }
}

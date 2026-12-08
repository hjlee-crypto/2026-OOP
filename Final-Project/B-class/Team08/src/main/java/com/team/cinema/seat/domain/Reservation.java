package com.team.cinema.seat.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

import java.util.List;

/** 예약 1건. 결제 상태를 스스로 관리하며, 취소하면 환불과 좌석 해제까지 처리한다. */
public class Reservation {
    private final Long id;
    private final BookedScreening screening;
    private final SeatHold seatHold;   // 밖으로 내주지 않는다 (좌석 해제 권한)
    private final Audience audience;
    private ReservationStatus status = ReservationStatus.PENDING;
    private Charge payment;   // 결제 전에는 null

    public Reservation(Long id, BookedScreening screening, SeatHold seatHold, Audience audience) {
        this.id = id;
        this.screening = screening;
        this.seatHold = seatHold;
        this.audience = audience;
    }

    /** 결제할 수 있는 상태인지 먼저 확인한 뒤에야 실제 결제(charge)를 실행한다. */
    public synchronized <T extends Charge> T pay(Supplier<T> charge, LocalDateTime now) {
        screening.ensureNotStarted(now);
        if (status == ReservationStatus.CANCELED)
            throw new IllegalStateException("취소된 예약은 결제할 수 없습니다.");
        if (status == ReservationStatus.PAID)
            throw new IllegalStateException("이미 결제된 예약입니다.");
        T result = charge.get();
        payment = result;
        status = ReservationStatus.PAID;
        return result;
    }

    public synchronized void cancel(LocalDateTime now) {
        screening.ensureNotStarted(now);
        if (status == ReservationStatus.CANCELED)
            throw new IllegalStateException("이미 취소된 예약입니다.");
        if (payment != null && !payment.isCancelled()) {
            payment.cancel();
        }   // 환불
        seatHold.release();
        status = ReservationStatus.CANCELED;
    }


    public synchronized int getRefundedAmount() {
        return payment != null && payment.isCancelled() ? payment.getAmount() : 0;
    }

    /** 다형성: 좌석 종류와 무관하게 getSurcharge() 호출 */
    public int getTotalSurcharge() {
        return getSeats().stream().mapToInt(Seat::getSurcharge).sum();
    }

    public Long getId() { return id; }
    public BookedScreening getScreening() { return screening; }
    public List<Seat> getSeats() { return seatHold.getSeats(); }
    public Audience getAudience() { return audience; }
    public ReservationStatus getStatus() { return status; }
}

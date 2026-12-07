package domain;

import exception.ReservationException;
import exception.SeatAlreadyReservedException;

import java.util.Objects;

/**
 * 좌석 공통 규약 (추상성). 예매 상태는 private이고,
 * 상태를 바꾸는 reserve()/cancelReservation()은 패키지 전용이라
 * 같은 패키지의 Screening을 통해서만 변경된다 (은닉성).
 */
public abstract class Seat {
    private final String seatCode;
    private boolean reserved;

    protected Seat(String seatCode) {
        if (seatCode == null || seatCode.isBlank()) {
            throw new IllegalArgumentException("좌석 코드는 비어 있을 수 없습니다.");
        }
        this.seatCode = seatCode.trim().toUpperCase();
        this.reserved = false;
    }

    public String getSeatCode() {
        return seatCode;
    }

    public boolean isReserved() {
        return reserved;
    }

    public abstract String getGradeName();

    public abstract int getExtraCharge();

    /** 좌석 하나가 수용하는 인원. 기본은 1명이고 커플석처럼 다른 좌석은 재정의한다. */
    public int getCapacity() {
        return 1;
    }

    public int calculateSeatPrice(int basePrice) {
        return Math.max(0, basePrice + getExtraCharge());
    }

    void reserve() {
        if (reserved) {
            throw new SeatAlreadyReservedException(seatCode);
        }
        this.reserved = true;
    }

    void cancelReservation() {
        if (!reserved) {
            throw new ReservationException(seatCode + " 좌석은 예매된 상태가 아닙니다.");
        }
        this.reserved = false;
    }

    @Override
    public String toString() {
        String status = reserved ? "예매됨" : "예매가능";
        return String.format("[%s / %s / +%d원 / %s]", seatCode, getGradeName(), getExtraCharge(), status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Seat seat)) return false;
        return Objects.equals(seatCode, seat.seatCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatCode);
    }
}

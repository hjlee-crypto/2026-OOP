package airline.domain.booking;

import airline.domain.passenger.Passenger;
import airline.domain.seat.Seat;

import java.util.Objects;

/**
 * 승객 한 명의 한 구간 발권 내역 (e-티켓).
 * 왕복 2명이면 가는 편 2장 + 오는 편 2장 = 4장이 생긴다.
 * 화면에서 "항공권"은 운항편(Flight)을 뜻하므로, 이 클래스는 화면에서 "e-티켓"이라고 부른다.
 */
public final class Ticket {

    private final String ticketNumber;
    private final Passenger passenger;
    private final Seat seat;                 // 유아는 null
    private final int extraBaggageUnits;
    private final PriceBreakdown price;

    /** 티켓 한 장을 만든다. 유아처럼 좌석이 없는 승객은 seat가 null이다. */
    public Ticket(String ticketNumber, Passenger passenger, Seat seat, int extraBaggageUnits, PriceBreakdown price) {
        this.ticketNumber = Objects.requireNonNull(ticketNumber);
        this.passenger = Objects.requireNonNull(passenger);
        this.price = Objects.requireNonNull(price);
        if (passenger.occupiesSeat() && seat == null) {
            throw new IllegalArgumentException(passenger.getFullName() + " 승객의 좌석이 없습니다.");
        }
        if (extraBaggageUnits < 0) {
            throw new IllegalArgumentException("추가 수하물 수량은 음수일 수 없습니다.");
        }
        this.seat = seat;
        this.extraBaggageUnits = extraBaggageUnits;
    }

    /** e-티켓 번호를 반환한다. */
    public String getTicketNumber() {
        return ticketNumber;
    }

    /** 이 티켓의 승객을 반환한다. */
    public Passenger getPassenger() {
        return passenger;
    }

    /** 좌석이 없으면(유아) null */
    public Seat getSeat() {
        return seat;
    }

    /** 화면 표시용 좌석 이름을 반환한다. 좌석이 없는 유아는 "보호자 좌석"으로 표시한다. */
    public String getSeatLabel() {
        return seat == null ? "보호자 좌석" : seat.getCode();
    }

    /** 추가 수하물 단위 수를 반환한다. */
    public int getExtraBaggageUnits() {
        return extraBaggageUnits;
    }

    /** 이 티켓의 요금 내역을 반환한다. */
    public PriceBreakdown getPrice() {
        return price;
    }
}

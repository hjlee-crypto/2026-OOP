package cinema.service;

import cinema.exception.ReservationNotAllowedException;
import cinema.exception.ReservationNotFoundException;
import cinema.model.*;
import cinema.pricing.PriceCalculator;
import cinema.pricing.PriceResult;
import cinema.pricing.RefundPolicy;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;

/**
 * 예약/취소 업무를 조율하는 서비스.
 * 요금 계산은 PriceCalculator, 환불 규칙은 RefundPolicy에 위임하고
 * 이 클래스는 검증과 흐름 제어만 담당한다 (단일 책임).
 */
public class ReservationService {
    private static final int MAX_SEATS_PER_RESERVATION = 8;

    private final PriceCalculator priceCalculator;
    private final RefundPolicy refundPolicy;
    private final Supplier<LocalDateTime> clock;
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private int sequence = 0;

    public ReservationService(PriceCalculator priceCalculator, RefundPolicy refundPolicy,
                              Supplier<LocalDateTime> clock) {
        this.priceCalculator = priceCalculator;
        this.refundPolicy = refundPolicy;
        this.clock = clock;
    }

    public Reservation reserve(Showtime showtime, String customerName, List<SeatRequest> requests) {
        validate(showtime, customerName, requests);

        // 1단계: 전부 검증하고 티켓을 만든다 (하나라도 실패하면 아무 좌석도 잡지 않음)
        List<Ticket> tickets = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (SeatRequest req : requests) {
            Seat seat = showtime.getSeat(req.seatCode());
            if (!seen.add(seat.getCode())) {
                throw new ReservationNotAllowedException("같은 좌석을 중복 선택했습니다: " + seat.getCode());
            }
            if (seat.isReserved()) {
                throw new cinema.exception.SeatAlreadyReservedException(seat.getCode());
            }
            if (!showtime.getMovie().getRating().isAllowed(req.age())) {
                throw new ReservationNotAllowedException(
                        "관람 연령 제한(" + showtime.getMovie().getRating().getLabel() + ")에 맞지 않습니다: "
                                + seat.getCode() + " (" + req.age() + "세)");
            }
            CustomerType type = CustomerType.fromAge(req.age());
            PriceResult price = priceCalculator.calculate(showtime, seat, type);
            tickets.add(new Ticket(seat, type, price.basePrice(), price.finalPrice(), price.appliedDiscounts()));
        }

        // 2단계: 좌석 확정
        tickets.forEach(t -> t.getSeat().reserve());
        Reservation reservation = new Reservation(nextId(), customerName.trim(), showtime, tickets);
        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    /** 예약을 취소하고 환불 금액을 반환한다. */
    public int cancel(String reservationId) {
        Reservation r = find(reservationId);
        if (r.isCancelled()) {
            throw new ReservationNotAllowedException("이미 취소된 예약입니다: " + reservationId);
        }
        int refund = refundPolicy.calculateRefund(r, clock.get());
        r.cancel();
        return refund;
    }

    /** 취소했을 때 돌려받을 금액을 미리 계산한다 (취소 불가면 예외). 상태는 바꾸지 않는다. */
    public int previewRefund(String reservationId) {
        Reservation r = find(reservationId);
        if (r.isCancelled()) {
            throw new ReservationNotAllowedException("이미 취소된 예약입니다: " + reservationId);
        }
        return refundPolicy.calculateRefund(r, clock.get());
    }

    /** 좌석 1석의 예상 요금 (정가, 적용 할인, 최종가). 예매 화면의 실시간 금액 표시에 쓴다. */
    public PriceResult quote(Showtime showtime, String seatCode, CustomerType type) {
        return priceCalculator.calculate(showtime, showtime.getSeat(seatCode), type);
    }

    public Reservation find(String reservationId) {
        Reservation r = reservations.get(reservationId == null ? "" : reservationId.trim().toUpperCase());
        if (r == null) {
            throw new ReservationNotFoundException(reservationId);
        }
        return r;
    }

    public List<Reservation> findByCustomer(String customerName) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.getCustomerName().equals(customerName.trim())) {
                result.add(r);
            }
        }
        return result;
    }

    private void validate(Showtime showtime, String customerName, List<SeatRequest> requests) {
        if (customerName == null || customerName.isBlank()) {
            throw new ReservationNotAllowedException("예약자 이름을 입력해야 합니다.");
        }
        if (requests == null || requests.isEmpty()) {
            throw new ReservationNotAllowedException("좌석을 한 개 이상 선택해야 합니다.");
        }
        if (requests.size() > MAX_SEATS_PER_RESERVATION) {
            throw new ReservationNotAllowedException("한 번에 최대 " + MAX_SEATS_PER_RESERVATION + "석까지 예약할 수 있습니다.");
        }
        if (!showtime.getStartTime().isAfter(clock.get())) {
            throw new ReservationNotAllowedException("이미 시작한 상영입니다.");
        }
    }

    private String nextId() {
        return String.format("R%04d", ++sequence);
    }
}

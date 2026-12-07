package reservation;

import domain.Screening;
import domain.Seat;
import exception.ReservationException;
import policy.PricingPolicy;
import policy.StandardPricingPolicy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** 예매 내역. 생성 후 금액과 좌석은 바뀌지 않고, 취소 상태만 바뀐다. 화면 출력은 알지 못한다. */
public class Reservation {
    public enum Status {
        CONFIRMED("예매완료"),
        CANCELLED("예매취소");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String reservationId;
    private final String customerName;
    private final Screening screening;
    private final List<Seat> reservedSeats;
    private final int originalPrice;
    private final String policyName;
    private final int totalPrice;
    private final LocalDateTime reservedAt;
    private Status status;

    private Reservation(String customerName, Screening screening, List<Seat> reservedSeats,
                        int originalPrice, String policyName, int totalPrice) {
        this.reservationId = "RSV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.customerName = customerName;
        this.screening = screening;
        this.reservedSeats = Collections.unmodifiableList(new ArrayList<>(reservedSeats));
        this.originalPrice = originalPrice;
        this.policyName = policyName;
        this.totalPrice = totalPrice;
        this.reservedAt = LocalDateTime.now();
        this.status = Status.CONFIRMED;
    }

    /** 요금 정책을 지정하지 않으면 할인 없는 기본 정책을 쓴다. */
    public static Reservation create(String customerName, Screening screening, List<String> seatCodes) {
        return create(customerName, screening, seatCodes, new StandardPricingPolicy());
    }

    public static Reservation create(String customerName, Screening screening, List<String> seatCodes, PricingPolicy pricingPolicy) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("예매자 이름은 비어 있을 수 없습니다.");
        }
        if (screening == null) {
            throw new IllegalArgumentException("상영 회차 정보가 없습니다.");
        }
        if (pricingPolicy == null) {
            throw new IllegalArgumentException("요금 정책은 null일 수 없습니다.");
        }

        List<Seat> seats = screening.reserveSeats(seatCodes); // 중복·없는 좌석이면 여기서 예외
        try {
            int original = screening.calculateListPrice(seats);
            PricingPolicy applied = pricingPolicy.resolve(screening, seats);
            int total = Math.min(original, applied.calculateTotalPrice(screening, seats));
            return new Reservation(customerName.trim(), screening, seats, original, applied.getName(), total);
        } catch (RuntimeException e) {
            screening.releaseSeats(seats); // 금액 계산에 실패하면 좌석을 되돌린다
            throw e;
        }
    }

    public void cancel() {
        if (this.status == Status.CANCELLED) {
            throw new ReservationException("이미 취소된 예매입니다: " + reservationId);
        }
        screening.releaseSeats(reservedSeats);
        this.status = Status.CANCELLED;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Screening getScreening() {
        return screening;
    }

    public List<Seat> getReservedSeats() {
        return reservedSeats;
    }

    public int getOriginalPrice() {
        return originalPrice;
    }

    public String getPolicyName() {
        return policyName;
    }

    public int getDiscountAmount() {
        return originalPrice - totalPrice;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public Status getStatus() {
        return status;
    }
}

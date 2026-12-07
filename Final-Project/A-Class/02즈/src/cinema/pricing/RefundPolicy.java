package cinema.pricing;

import cinema.model.Reservation;

import java.time.LocalDateTime;

/** 환불 정책 규약. 환불 규칙이 바뀌어도 ReservationService는 변경되지 않는다. */
public interface RefundPolicy {
    /** 환불 금액을 반환한다. 취소가 불가능하면 CancellationNotAllowedException을 던진다. */
    int calculateRefund(Reservation reservation, LocalDateTime now);
}

package cinema.pricing;

import cinema.exception.CancellationNotAllowedException;
import cinema.model.Reservation;

import java.time.Duration;
import java.time.LocalDateTime;

/** 상영 60분 전까지 100% 환불, 30분 전까지 50% 환불, 이후 취소 불가. */
public class TimeBasedRefundPolicy implements RefundPolicy {
    @Override
    public int calculateRefund(Reservation reservation, LocalDateTime now) {
        long minutes = Duration.between(now, reservation.getShowtime().getStartTime()).toMinutes();
        int total = reservation.getTotalPrice();
        if (minutes >= 60) return total;
        if (minutes >= 30) return total / 2;
        throw new CancellationNotAllowedException("상영 30분 전 이후에는 취소할 수 없습니다.");
    }
}

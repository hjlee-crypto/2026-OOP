package reservation;

import domain.Screening;
import exception.ReservationException;
import policy.BestPricingPolicy;
import policy.CustomerType;
import policy.PricingPolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 상영·예매 목록을 관리하고 예매 흐름을 조율한다.
 * 공통 요금 정책(조조, 단체 등)은 생성 시 주입받으므로 정책을 추가해도 이 클래스는 바뀌지 않는다.
 */
public class ReservationService {
    private final List<Screening> screenings = new ArrayList<>();
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private final List<PricingPolicy> commonPolicies;

    public ReservationService(List<PricingPolicy> commonPolicies) {
        this.commonPolicies = new ArrayList<>(commonPolicies);
    }

    public void addScreening(Screening screening) {
        screenings.add(screening);
    }

    public List<Screening> getScreenings() {
        return Collections.unmodifiableList(screenings);
    }

    /** 화면에 표시한 번호(1부터)로 상영을 찾는다. */
    public Screening getScreening(int number) {
        if (number < 1 || number > screenings.size()) {
            throw new ReservationException("존재하지 않는 상영 번호입니다: " + number);
        }
        return screenings.get(number - 1);
    }

    public Reservation reserve(String customerName, Screening screening, List<String> seatCodes, CustomerType type) {
        List<PricingPolicy> candidates = new ArrayList<>();
        candidates.add(type.getPolicy());
        candidates.addAll(commonPolicies);

        Reservation reservation = Reservation.create(customerName, screening, seatCodes, new BestPricingPolicy(candidates));
        reservations.put(reservation.getReservationId(), reservation);
        return reservation;
    }

    public Reservation findById(String reservationId) {
        Reservation reservation = reservations.get(reservationId == null ? "" : reservationId.trim().toUpperCase());
        if (reservation == null) {
            throw new ReservationException("존재하지 않는 예매번호입니다: " + reservationId);
        }
        return reservation;
    }

    public List<Reservation> findByCustomer(String customerName) {
        String name = customerName == null ? "" : customerName.trim();
        return reservations.values().stream()
                .filter(r -> r.getCustomerName().equals(name))
                .collect(Collectors.toList());
    }

    public void cancel(String reservationId) {
        findById(reservationId).cancel();
    }
}

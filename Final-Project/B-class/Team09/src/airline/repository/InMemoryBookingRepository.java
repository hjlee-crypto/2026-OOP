package airline.repository;

import airline.domain.booking.Booking;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 메모리(Map)에 예약을 저장하는 구현. 예약번호로 바로 찾을 수 있도록 Map을 사용했다. */
public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    /** 예약을 예약번호를 키로 저장한다. 같은 번호가 있으면 덮어쓴다. */
    @Override
    public void save(Booking booking) {
        bookings.put(booking.getBookingCode(), booking);
    }

    /** 예약번호로 예약을 찾는다. */
    @Override
    public Optional<Booking> findByCode(String bookingCode) {
        return Optional.ofNullable(bookings.get(bookingCode));
    }

    /** 해당 예약번호가 이미 쓰였는지 확인한다. 예약번호 중복 생성을 막는 데 쓴다. */
    @Override
    public boolean exists(String bookingCode) {
        return bookings.containsKey(bookingCode);
    }

    /** 특정 사용자의 예약만 골라 반환한다. */
    @Override
    public List<Booking> findByOwner(String username) {
        return bookings.values().stream()
                .filter(booking -> booking.getOwnerUsername().equals(username))
                .toList();
    }

    /** 저장된 모든 예약을 반환한다. */
    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(bookings.values());
    }
}

package airline.repository;

import airline.domain.booking.Booking;

import java.util.List;
import java.util.Optional;

/** 예약 저장소 */
public interface BookingRepository {

    /** 예약을 저장한다. */
    void save(Booking booking);

    /** 예약번호로 예약을 찾는다. */
    Optional<Booking> findByCode(String bookingCode);

    /** 예약번호가 이미 쓰였는지 확인한다. */
    boolean exists(String bookingCode);

    /** 회원 한 명의 예약 목록 (저장한 순서) */
    List<Booking> findByOwner(String username);

    /** 저장된 모든 예약을 반환한다. */
    List<Booking> findAll();
}

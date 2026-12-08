package com.team.cinema.seat.domain;

import com.team.cinema.seat.policy.SeatSelectionPolicy;

import java.time.LocalDateTime;
import java.util.List;

/** 좌석 예약 서비스가 회차에 요청하는 기능. */
public interface ReservableScreening extends BookedScreening {
    SeatHold reserveSeats(List<String> seatIds, Audience audience,
                          List<SeatSelectionPolicy> policies, LocalDateTime now);
    List<Seat> getSeats();
}

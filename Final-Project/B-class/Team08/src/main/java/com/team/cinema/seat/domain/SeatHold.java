package com.team.cinema.seat.domain;

import java.util.List;

/**
 * 예약에 성공한 좌석 묶음. SeatMap 만 만들 수 있고,
 * 해제(release)는 같은 패키지의 Reservation 만 호출할 수 있다.
 */
public class SeatHold {
    private final SeatMap seatMap;
    private final List<Seat> seats;

    SeatHold(SeatMap seatMap, List<Seat> seats) {
        this.seatMap = seatMap;
        this.seats = List.copyOf(seats);
    }

    public List<Seat> getSeats() { return seats; }

    void release() { seatMap.release(seats); }
}

package com.team.cinema.seat.domain;

import com.team.cinema.common.FareSchedule;

import java.time.LocalDateTime;

/** 만들어진 예약(Reservation)이 회차에 대해 알아야 하는 것. 좌석을 바꾸는 기능은 없다. */
public interface BookedScreening extends FareSchedule {
    Long getId();
    void ensureNotStarted(LocalDateTime now);
}

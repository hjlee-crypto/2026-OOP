package com.team.cinema.movie.domain;

import com.team.cinema.seat.domain.SeatMap;
import com.team.cinema.common.TheaterType;

/** 리클라이너관: 넓은 좌석이라 A~D, 각 8열 (리클라이너 요금은 TheaterType으로 계산) */
public class ReclinerTheater extends Theater {
    public ReclinerTheater(String name) { super(name); }

    @Override public String getTypeLabel() { return "리클라이너 2D"; }
    @Override public TheaterType getTheaterType() { return TheaterType.RECLINER_2D; }
    @Override public SeatMap createSeatMap() { return grid('D', 8, (char) 0); }
}

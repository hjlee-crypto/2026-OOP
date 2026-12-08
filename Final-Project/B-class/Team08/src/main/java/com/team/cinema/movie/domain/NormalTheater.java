package com.team.cinema.movie.domain;

import com.team.cinema.seat.domain.SeatMap;
import com.team.cinema.common.TheaterType;

/** 일반관: A~D 일반석, E~F 프리미엄석, 각 10열 */
public class NormalTheater extends Theater {
    public NormalTheater(String name) { super(name); }

    @Override public String getTypeLabel() { return "일반 2D"; }
    @Override public TheaterType getTheaterType() { return TheaterType.NORMAL_2D; }
    @Override public SeatMap createSeatMap() { return grid('F', 10, 'E'); }
}

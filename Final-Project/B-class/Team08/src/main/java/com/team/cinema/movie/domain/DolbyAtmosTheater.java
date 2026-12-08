package com.team.cinema.movie.domain;

import com.team.cinema.seat.domain.SeatMap;
import com.team.cinema.common.TheaterType;

/** 돌비 애트모스관: 대형관 A~H 일반석, I~J 프리미엄석, 각 14열 */
public class DolbyAtmosTheater extends Theater {
    public DolbyAtmosTheater(String name) { super(name); }

    @Override public String getTypeLabel() { return "돌비 애트모스 2D"; }
    @Override public TheaterType getTheaterType() { return TheaterType.DOLBY_ATMOS_2D; }
    @Override public SeatMap createSeatMap() { return grid('J', 14, 'I'); }
}

package com.team.cinema.movie.domain;

import com.team.cinema.seat.domain.SeatMap;
import com.team.cinema.common.TheaterType;

/** 4DX관 (2D/3D): 움직이는 좌석이라 A~E 일반석, 각 8열 */
public class FourDxTheater extends Theater {
    private final boolean threeD;

    public FourDxTheater(String name, boolean threeD) {
        super(name);
        this.threeD = threeD;
    }

    @Override public String getTypeLabel() { return threeD ? "4DX 3D" : "4DX 2D"; }
    @Override public TheaterType getTheaterType() {
        return threeD ? TheaterType.FOUR_DX_3D : TheaterType.FOUR_DX_2D;
    }
    @Override public SeatMap createSeatMap() { return grid('E', 8, (char) 0); }
}

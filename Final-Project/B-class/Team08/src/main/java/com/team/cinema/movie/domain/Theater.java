package com.team.cinema.movie.domain;

import com.team.cinema.seat.domain.PremiumSeat;
import com.team.cinema.seat.domain.SeatMap;
import com.team.cinema.seat.domain.StandardSeat;

import java.util.Objects;
import com.team.cinema.common.TheaterType;

/**
 * 상영관 (추상 클래스).
 * 상속성: 종류별 하위 클래스가 종류 이름, 결제 파트 요금 기준(TheaterType), 좌석 배치를 오버라이딩한다.
 * 다형성: Screening은 어떤 상영관이든 getTheaterType(), createSeatMap()만 호출한다.
 * 새 상영관 종류 = 하위 클래스 하나 추가 (+ 결제 파트 TheaterType에 값 추가)
 */
public abstract class Theater {
    private final String name;   // 예: "1관"

    protected Theater(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getName() { return name; }

    /** 화면 표시용 종류 이름 (예: "4DX 3D") */
    public abstract String getTypeLabel();

    /** 결제 파트가 요금을 계산하는 기준 */
    public abstract TheaterType getTheaterType();

    /** 회차마다 새 좌석표를 만든다. 상영관마다 좌석 수·배치가 다르다. */
    public abstract SeatMap createSeatMap();

    /** 하위 클래스용 도우미: rows행 × cols열, premiumFrom행부터 프리미엄석 (없으면 0) */
    protected static SeatMap grid(char lastRow, int cols, char premiumFrom) {
        SeatMap map = new SeatMap();
        for (char row = 'A'; row <= lastRow; row++) {
            for (int n = 1; n <= cols; n++) {
                boolean premium = premiumFrom != 0 && row >= premiumFrom;
                map.add(premium ? new PremiumSeat(row, n) : new StandardSeat(row, n));
            }
        }
        return map;
    }
}

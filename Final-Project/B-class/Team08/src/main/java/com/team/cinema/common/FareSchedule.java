package com.team.cinema.common;


/** 요금 계산에 필요한 상영 정보만 정의한다. 결제 파트는 Screening 을 알 필요가 없다. */
public interface FareSchedule {
    boolean isWeekend();
    boolean isMorning();
    TheaterType getTheaterType();
}

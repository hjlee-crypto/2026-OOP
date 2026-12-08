package com.team.cinema.payment.domain;

import com.team.cinema.common.TheaterType;

/** 요금표 조회에 필요한 상영 조건 */
public record FareConditions(DayType dayType, TimeType timeType, TheaterType theaterType) {}

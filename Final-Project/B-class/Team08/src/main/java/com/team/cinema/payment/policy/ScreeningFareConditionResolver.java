package com.team.cinema.payment.policy;

import com.team.cinema.payment.domain.DayType;
import com.team.cinema.payment.domain.FareConditions;
import com.team.cinema.payment.domain.TimeType;
import org.springframework.stereotype.Component;
import com.team.cinema.common.FareSchedule;

/** 회차의 일정 정보(주말·조조 여부)와 상영관 종류를 요금 조건으로 바꾼다. */
@Component
public class ScreeningFareConditionResolver implements FareConditionResolver {
    @Override
    public FareConditions resolve(FareSchedule schedule) {
        return new FareConditions(
                schedule.isWeekend() ? DayType.WEEKEND : DayType.WEEKDAY,
                schedule.isMorning() ? TimeType.MORNING : TimeType.NORMAL,
                schedule.getTheaterType());
    }
}

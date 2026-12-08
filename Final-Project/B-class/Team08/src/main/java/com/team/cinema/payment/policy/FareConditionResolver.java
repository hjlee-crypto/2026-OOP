package com.team.cinema.payment.policy;

import com.team.cinema.payment.domain.FareConditions;
import com.team.cinema.common.FareSchedule;

/** 상영 정보에서 요금 조건(평일/주말, 조조/일반, 상영관 종류)을 결정하는 규약. */
public interface FareConditionResolver {
    FareConditions resolve(FareSchedule schedule);
}

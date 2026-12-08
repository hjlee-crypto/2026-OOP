package com.team.cinema.payment;

import com.team.cinema.common.TheaterType;
import com.team.cinema.payment.domain.DayType;
import com.team.cinema.payment.domain.TimeType;
import com.team.cinema.payment.service.PriceCalculator;
import com.team.cinema.common.AudienceType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceCalculatorTest {
    @ParameterizedTest
    @CsvSource({
            "ADULT, WEEKDAY, MORNING, NORMAL_2D, 10000",
            "YOUTH, WEEKDAY, MORNING, NORMAL_2D, 9000",
            "ADULT, WEEKDAY, NORMAL, NORMAL_2D, 14000",
            "YOUTH, WEEKDAY, NORMAL, NORMAL_2D, 12000",
            "ADULT, WEEKEND, MORNING, NORMAL_2D, 11000",
            "YOUTH, WEEKEND, MORNING, NORMAL_2D, 9000",
            "ADULT, WEEKEND, NORMAL, NORMAL_2D, 15000",
            "YOUTH, WEEKEND, NORMAL, NORMAL_2D, 13000",
            "ADULT, WEEKDAY, MORNING, FOUR_DX_2D, 14000",
            "YOUTH, WEEKDAY, MORNING, FOUR_DX_2D, 13000",
            "ADULT, WEEKDAY, NORMAL, FOUR_DX_2D, 19000",
            "YOUTH, WEEKDAY, NORMAL, FOUR_DX_2D, 14000",
            "ADULT, WEEKEND, MORNING, FOUR_DX_2D, 15000",
            "YOUTH, WEEKEND, MORNING, FOUR_DX_2D, 14000",
            "ADULT, WEEKEND, NORMAL, FOUR_DX_2D, 20000",
            "YOUTH, WEEKEND, NORMAL, FOUR_DX_2D, 14000",
            "ADULT, WEEKDAY, MORNING, FOUR_DX_3D, 17000",
            "YOUTH, WEEKDAY, MORNING, FOUR_DX_3D, 15000",
            "ADULT, WEEKDAY, NORMAL, FOUR_DX_3D, 23000",
            "YOUTH, WEEKDAY, NORMAL, FOUR_DX_3D, 16000",
            "ADULT, WEEKEND, MORNING, FOUR_DX_3D, 18000",
            "YOUTH, WEEKEND, MORNING, FOUR_DX_3D, 16000",
            "ADULT, WEEKEND, NORMAL, FOUR_DX_3D, 24000",
            "YOUTH, WEEKEND, NORMAL, FOUR_DX_3D, 17000",
            "ADULT, WEEKDAY, MORNING, RECLINER_2D, 11000",
            "YOUTH, WEEKDAY, MORNING, RECLINER_2D, 10000",
            "ADULT, WEEKDAY, NORMAL, RECLINER_2D, 15000",
            "YOUTH, WEEKDAY, NORMAL, RECLINER_2D, 13000",
            "ADULT, WEEKEND, MORNING, RECLINER_2D, 12000",
            "YOUTH, WEEKEND, MORNING, RECLINER_2D, 10000",
            "ADULT, WEEKEND, NORMAL, RECLINER_2D, 16000",
            "YOUTH, WEEKEND, NORMAL, RECLINER_2D, 14000",
            "ADULT, WEEKDAY, MORNING, DOLBY_ATMOS_2D, 12000",
            "YOUTH, WEEKDAY, MORNING, DOLBY_ATMOS_2D, 11000",
            "ADULT, WEEKDAY, NORMAL, DOLBY_ATMOS_2D, 16000",
            "YOUTH, WEEKDAY, NORMAL, DOLBY_ATMOS_2D, 14000",
            "ADULT, WEEKEND, MORNING, DOLBY_ATMOS_2D, 13000",
            "YOUTH, WEEKEND, MORNING, DOLBY_ATMOS_2D, 11000",
            "ADULT, WEEKEND, NORMAL, DOLBY_ATMOS_2D, 17000",
            "YOUTH, WEEKEND, NORMAL, DOLBY_ATMOS_2D, 15000"
    })
    void 요금표_40개(AudienceType audience, DayType day, TimeType time, TheaterType theater, int price) {
        assertEquals(price, new PriceCalculator().getTicketPrice(audience, day, time, theater));
    }
}

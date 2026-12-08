package com.team.cinema.payment.service;

import com.team.cinema.payment.domain.DayType;
import com.team.cinema.payment.domain.FareBreakdown;
import com.team.cinema.common.TheaterType;
import com.team.cinema.payment.domain.TimeType;
import com.team.cinema.common.AudienceType;

import java.util.HashMap;
import java.util.Map;

public class PriceCalculator {

    private record PriceKey(
            AudienceType audienceType,
            DayType dayType,
            TimeType timeType,
            TheaterType theaterType
    ) {}

    private final Map<PriceKey, Integer> priceTable = new HashMap<>();

    public PriceCalculator() {
        initializePriceTable();
    }

    // 순서: 평일 조조, 평일 일반, 주말 조조, 주말 일반
    private void initializePriceTable() {
        register(TheaterType.NORMAL_2D,      AudienceType.ADULT, 10000, 14000, 11000, 15000);
        register(TheaterType.NORMAL_2D,      AudienceType.YOUTH,  9000, 12000,  9000, 13000);
        register(TheaterType.FOUR_DX_2D,     AudienceType.ADULT, 14000, 19000, 15000, 20000);
        register(TheaterType.FOUR_DX_2D,     AudienceType.YOUTH, 13000, 14000, 14000, 14000);
        register(TheaterType.FOUR_DX_3D,     AudienceType.ADULT, 17000, 23000, 18000, 24000);
        register(TheaterType.FOUR_DX_3D,     AudienceType.YOUTH, 15000, 16000, 16000, 17000);
        register(TheaterType.RECLINER_2D,    AudienceType.ADULT, 11000, 15000, 12000, 16000);
        register(TheaterType.RECLINER_2D,    AudienceType.YOUTH, 10000, 13000, 10000, 14000);
        register(TheaterType.DOLBY_ATMOS_2D, AudienceType.ADULT, 12000, 16000, 13000, 17000);
        register(TheaterType.DOLBY_ATMOS_2D, AudienceType.YOUTH, 11000, 14000, 11000, 15000);
    }

    private void register(TheaterType theater, AudienceType audience,
                          int weekdayMorning, int weekdayNormal,
                          int weekendMorning, int weekendNormal) {
        setPrice(audience, DayType.WEEKDAY, TimeType.MORNING, theater, weekdayMorning);
        setPrice(audience, DayType.WEEKDAY, TimeType.NORMAL,  theater, weekdayNormal);
        setPrice(audience, DayType.WEEKEND, TimeType.MORNING, theater, weekendMorning);
        setPrice(audience, DayType.WEEKEND, TimeType.NORMAL,  theater, weekendNormal);
    }

    private void setPrice(
            AudienceType audienceType,
            DayType dayType,
            TimeType timeType,
            TheaterType theaterType,
            int price
    ) {
        PriceKey key = new PriceKey(
                audienceType, dayType, timeType, theaterType
        );

        priceTable.put(key, price);
    }

    public int getTicketPrice(
            AudienceType audienceType,
            DayType dayType,
            TimeType timeType,
            TheaterType theaterType
    ) {
        PriceKey key = new PriceKey(
                audienceType, dayType, timeType, theaterType
        );

        Integer price = priceTable.get(key);

        if (price == null) {
            throw new IllegalArgumentException("등록되지 않은 요금 조건입니다.");
        }

        return price;
    }

    public FareBreakdown calculateTotalPrice(
            int adultCount,
            int youthCount,
            DayType dayType,
            TimeType timeType,
            TheaterType theaterType,
            int seatSurcharge
    ) {

        if (adultCount < 0 || youthCount < 0) {
            throw new IllegalArgumentException("인원수는 음수일 수 없습니다.");
        }

        if (adultCount + youthCount == 0) {
            throw new IllegalArgumentException("최소 한 명 이상 선택해야 합니다.");
        }

        if (seatSurcharge < 0) {
            throw new IllegalArgumentException("좌석 추가금은 음수일 수 없습니다.");
        }

        int adultPrice = getTicketPrice(
                AudienceType.ADULT, dayType, timeType, theaterType
        );

        int youthPrice = getTicketPrice(
                AudienceType.YOUTH, dayType, timeType, theaterType
        );

        int adultTotal = adultPrice * adultCount;
        int youthTotal = youthPrice * youthCount;

        return new FareBreakdown(
                adultTotal, youthTotal, seatSurcharge
        );
    }
}
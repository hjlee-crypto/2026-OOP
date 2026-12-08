package airline.domain.flight;

import airline.policy.BaggagePolicy;
import airline.policy.CancellationPolicy;
import airline.policy.DomesticBaggagePolicy;
import airline.policy.DomesticCancellationPolicy;

import java.time.LocalDateTime;

/**
 * 국내선 운항편.
 * 나이 기준과 유아 운임은 대한항공 안내를 참고했고(소아 만 13세 미만, 유아 무료, 보호자 만 13세 이상),
 * 세금·수수료 금액은 과제용 예시 값이다.
 */
public class DomesticFlight extends Flight {

    /** 국내선 성인 기준 나이 (만 13세 이상). 나이 계산기(AgeCalculator)도 이 값을 쓴다. */
    public static final int ADULT_MIN_AGE = 13;
    public static final int GUARDIAN_MIN_AGE = 13;

    private static final CancellationPolicy CANCELLATION_POLICY = new DomesticCancellationPolicy();
    private static final BaggagePolicy BAGGAGE_POLICY = new DomesticBaggagePolicy();

    public DomesticFlight(String flightNumber, Route route, LocalDateTime departureTime,
                          AircraftType aircraft, long adultEconomyFare) {
        super(flightNumber, route, departureTime, aircraft, adultEconomyFare);
        if (!route.isDomestic()) {
            throw new IllegalArgumentException("국내선은 국내 공항끼리만 운항합니다: " + route);
        }
    }

    /** 항공권 종류 이름 "국내선"을 반환한다. */
    @Override
    public String getTypeName() {
        return "국내선";
    }

    /** 국내선 성인 기준 나이(만 13세)를 반환한다. */
    @Override
    public int getAdultMinAge() {
        return ADULT_MIN_AGE;
    }

    /** 국내선 유아 보호자 최소 나이를 반환한다. */
    @Override
    public int getGuardianMinAge() {
        return GUARDIAN_MIN_AGE;
    }

    /** 국내선 유아 운임 비율(0, 무료)을 반환한다. */
    @Override
    public double getInfantFareRate() {
        return 0.0;
    }

    /** 국내선 공항세(1인)를 반환한다. */
    @Override
    protected long getAirportTax() {
        return 4_000;
    }

    /** 체크인 시작 시각(출발 24시간 전)을 시간 단위로 반환한다. */
    @Override
    public int getCheckInOpenHours() {
        return 24;
    }

    /** 체크인·예약 마감 시각(출발 30분 전)을 분 단위로 반환한다. */
    @Override
    public int getCheckInCloseMinutes() {
        return 30;
    }

    /** 국내선은 여권이 필요 없으므로 false를 반환한다. */
    @Override
    public boolean requiresPassport() {
        return false;
    }

    /** 국내선 취소 수수료 규정을 반환한다. */
    @Override
    public CancellationPolicy getCancellationPolicy() {
        return CANCELLATION_POLICY;
    }

    /** 국내선 수하물 규정을 반환한다. */
    @Override
    public BaggagePolicy getBaggagePolicy() {
        return BAGGAGE_POLICY;
    }
}

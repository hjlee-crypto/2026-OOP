package airline.domain.flight;

import airline.policy.BaggagePolicy;
import airline.policy.CancellationPolicy;
import airline.policy.InternationalBaggagePolicy;
import airline.policy.InternationalCancellationPolicy;

import java.time.LocalDateTime;

/**
 * 국제선 운항편.
 * 여권 정보가 필요하고, 유아도 운임의 10%를 내며, 체크인은 48시간 전에 열려 1시간 전에 마감된다.
 * 세금·수수료 금액은 과제용 예시 값이다.
 */
public class InternationalFlight extends Flight {

    /** 국제선 성인 기준 나이 (만 12세 이상). 나이 계산기(AgeCalculator)도 이 값을 쓴다. */
    public static final int ADULT_MIN_AGE = 12;
    public static final int GUARDIAN_MIN_AGE = 18;

    private static final CancellationPolicy CANCELLATION_POLICY = new InternationalCancellationPolicy();
    private static final BaggagePolicy BAGGAGE_POLICY = new InternationalBaggagePolicy();

    public InternationalFlight(String flightNumber, Route route, LocalDateTime departureTime,
                               AircraftType aircraft, long adultEconomyFare) {
        super(flightNumber, route, departureTime, aircraft, adultEconomyFare);
        if (route.isDomestic()) {
            throw new IllegalArgumentException("국제선은 해외 공항이 포함되어야 합니다: " + route);
        }
    }

    /** 항공권 종류 이름 "국제선"을 반환한다. */
    @Override
    public String getTypeName() {
        return "국제선";
    }

    /** 국제선 성인 기준 나이(만 12세)를 반환한다. */
    @Override
    public int getAdultMinAge() {
        return ADULT_MIN_AGE;
    }

    /** 국제선 유아 보호자 최소 나이(만 18세)를 반환한다. */
    @Override
    public int getGuardianMinAge() {
        return GUARDIAN_MIN_AGE;
    }

    /** 국제선 유아 운임 비율(성인 운임의 10%)을 반환한다. */
    @Override
    public double getInfantFareRate() {
        return 0.10;
    }

    /** 국제선 공항세(1인)를 반환한다. */
    @Override
    protected long getAirportTax() {
        return 28_000;
    }

    /** 체크인 시작 시각(출발 48시간 전)을 시간 단위로 반환한다. */
    @Override
    public int getCheckInOpenHours() {
        return 48;
    }

    /** 체크인·예약 마감 시각(출발 60분 전)을 분 단위로 반환한다. */
    @Override
    public int getCheckInCloseMinutes() {
        return 60;
    }

    /** 국제선은 여권이 필요하므로 true를 반환한다. */
    @Override
    public boolean requiresPassport() {
        return true;
    }

    /** 국제선 취소 수수료 규정을 반환한다. */
    @Override
    public CancellationPolicy getCancellationPolicy() {
        return CANCELLATION_POLICY;
    }

    /** 국제선 수하물 규정을 반환한다. */
    @Override
    public BaggagePolicy getBaggagePolicy() {
        return BAGGAGE_POLICY;
    }
}

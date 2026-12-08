package airline.policy;

import airline.domain.seat.CabinClass;

import java.util.Map;

/** 국제선: 개수 기준 (일반석 23kg 1개, 비즈니스석 32kg 2개). 추가 요금은 과제용 예시 값. */
public class InternationalBaggagePolicy implements BaggagePolicy {

    private static final Map<CabinClass, String> FREE_ALLOWANCE = Map.of(
            CabinClass.ECONOMY, "23kg × 1개",
            CabinClass.BUSINESS, "32kg × 2개");

    /** 좌석 등급별 무료 수하물 허용량을 반환한다. */
    @Override
    public String getFreeAllowance(CabinClass cabin) {
        return FREE_ALLOWANCE.get(cabin);
    }

    /** 추가 수하물 1단위 이름("1개 (23kg)")을 반환한다. */
    @Override
    public String getExtraUnitName() {
        return "1개 (23kg)";
    }

    /** 추가 수하물 1단위 요금을 반환한다. */
    @Override
    public long getExtraFeePerUnit() {
        return 100_000;
    }

    /** 승객 1명이 구간당 추가할 수 있는 최대 단위 수를 반환한다. */
    @Override
    public int getMaxExtraUnits() {
        return 2;
    }
}

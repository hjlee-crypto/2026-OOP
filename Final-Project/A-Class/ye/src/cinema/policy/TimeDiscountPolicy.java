package cinema.policy;

import java.time.LocalTime;

/**
 * 상영 시간대에 따른 할인 정책의 규약.
 *
 * "이 시간에 해당하는가?(isApplicable)"와 "얼마나 깎는가?(applyDiscount)"를 약속한다.
 * 새 시간대 할인(예: 평일 낮 할인)이 생기면 이 인터페이스를 구현한 클래스만 추가하면 되고,
 * 요금 계산기(PriceCalculator)는 고칠 필요가 없다. (개방-폐쇄 원칙, OCP)
 */
// [검토] AudienceType과 합치지 않고 따로 둔 이유: 관객 할인은 "누가 보느냐", 시간대 할인은 "언제 보느냐"로 기준이 다름
//        하나로 합치면 조조할인 클래스가 쓸모없는 canWatch()까지 구현해야 함 (인터페이스 분리, ISP)
// [검토] 구현 클래스: MorningDiscount(조조), LunchDiscount(점심), LateNightDiscount(심야)
//        점심 할인은 수연이 이 인터페이스만 구현해서 추가함 → 실제로 PriceCalculator 수정 없이 동작 (OCP 확인)
public interface TimeDiscountPolicy {

    String getName();

    // [검토] 회차 시작 시간을 받아서 이 할인에 해당하는지 판단 → PriceCalculator가 해당하는 정책만 적용
    boolean isApplicable(LocalTime startTime);

    int applyDiscount(int price);
}

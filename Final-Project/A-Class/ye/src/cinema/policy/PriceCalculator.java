package cinema.policy;

import cinema.model.Screening;
import cinema.model.seat.Seat;

import java.util.ArrayList;
import java.util.List;

/**
 * 표 한 장의 가격을 계산하는 클래스. 계산 순서:
 *   ① 좌석 기본 요금      seat.getBasePrice()           ← 좌석 종류마다 다름 (상속 + 오버라이딩)
 *   ② 상영 형태 추가 요금  screenType.getSurcharge()     ← 2D/3D/IMAX
 *   ③ 시간대 할인          TimeDiscountPolicy 목록        ← 해당하는 정책만 적용
 *   ④ 관객 유형 할인       audience.applyDiscount()      ← 성인/청소년/경로마다 다름 (인터페이스)
 *
 * 이 클래스는 구체적인 좌석·관객·할인 클래스 이름을 하나도 모른다.
 * Seat, AudienceType, TimeDiscountPolicy라는 "부모 타입"만 알고 메소드를 호출할 뿐이다. (다형성)
 */
// [검토] 이 클래스의 import에는 Seat·Screening만 있고 NormalSeat·Youth·MorningDiscount 같은 구체 클래스가 하나도 없음
//        → 좌석·관객·시간대 할인을 새로 추가해도 이 클래스는 수정하지 않음 (OCP). 실제로 VIP석·대학생·점심 할인 모두 수정 없이 추가됨
// [검토] 누가 만드나: Main에서 시간대 할인 목록을 넣어 생성 → ReservationService에 전달 (DIP)
public class PriceCalculator {

    private final List<TimeDiscountPolicy> timePolicies;

    /** 어떤 시간대 할인을 쓸지는 밖(Main)에서 정해서 넣어준다. */
    public PriceCalculator(List<TimeDiscountPolicy> timePolicies) {
        // [검토] 받은 리스트를 그대로 쓰지 않고 복사해서 저장 → 밖에서 원본 리스트를 바꿔도 계산기는 영향 없음 (은닉성)
        this.timePolicies = new ArrayList<>(timePolicies);
    }

    /** 최종 가격만 필요할 때 */
    // [검토] calculate()와 explain()이 둘 다 compute() 하나를 부름 → 화면에 보이는 계산 과정과 실제 금액이 절대 어긋나지 않음
    //        calculate(): ReservationService가 표 가격을 정할 때 / explain(): 예매 화면 '요금 확인'에서 과정 문장을 보여 줄 때
    public int calculate(Screening screening, Seat seat, AudienceType audience) {
        return compute(screening, seat, audience, new StringBuilder());
    }

    /** 계산 과정을 문장으로 보고 싶을 때 (화면의 '요금 확인' 버튼에서 사용) */
    public String explain(Screening screening, Seat seat, AudienceType audience) {
        StringBuilder log = new StringBuilder();
        compute(screening, seat, audience, log);
        return log.toString();
    }

    /** 실제 계산은 여기 한 곳에서만 한다. 계산하면서 과정을 log에 기록한다. */
    private int compute(Screening screening, Seat seat, AudienceType audience, StringBuilder log) {
        // [검토] 순서가 중요함: 시간대 할인(정액)을 먼저 빼고 나서 관객 할인(비율)을 적용
        //        예) 조조 일반석 청소년: 12,000 → 조조 -4,000 = 8,000 → 청소년 20% = 6,400원
        //        순서를 바꾸면 12,000×0.8 = 9,600 - 4,000 = 5,600원이 되어 금액이 달라짐
        // ① 좌석 기본 요금
        // [검토] seat의 실제 종류(일반·프리미엄·커플·VIP)에 맞는 getBasePrice()가 불림 (상속 + 오버라이딩 → 다형성)
        int price = seat.getBasePrice();
        log.append(String.format("%s %s %,d", seat.getCode(), seat.getTypeName(), price));

        // ② 상영 형태 추가 요금
        int surcharge = screening.getScreenType().getSurcharge();
        if (surcharge > 0) {
            price += surcharge;
            log.append(String.format(" + %s %,d", screening.getScreenType(), surcharge));
        }

        // ③ 시간대 할인
        // [검토] 목록의 정책마다 "이 시간에 해당하나요?"를 물어보고 해당하는 것만 적용 → if (조조면) 같은 분기가 없음
        for (TimeDiscountPolicy policy : timePolicies) {
            if (policy.isApplicable(screening.getStartTime())) {
                price = policy.applyDiscount(price);
                log.append(" → ").append(policy.getName());
            }
        }

        // ④ 관객 유형 할인
        // [검토] 성인은 그대로, 청소년·대학생은 비율, 경로는 정액 — 어떤 방식인지는 각 클래스가 알아서 함 (다형성)
        price = audience.applyDiscount(price);
        log.append(" → ").append(audience.getName());

        log.append(String.format(" = %,d원", price));
        return price;
    }
}

package cinema.pricing;

import java.util.List;

/** 요금 계산 결과 (정가, 최종가, 적용된 할인 이름들). */
public record PriceResult(int basePrice, int finalPrice, List<String> appliedDiscounts) {
}

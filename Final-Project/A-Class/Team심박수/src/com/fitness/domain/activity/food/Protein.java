// 패키지 경로: src/com/fitness/domain/activity/food/Protein.java
package com.fitness.domain.activity.food;

/**
 * 단백질 위주 음식 (육류, 생선, 달걀, 유제품 등 동물성 식품).
 * 계산 기준: 육류·생선 환산계수 (FAO·USDA)
 *   섭취 칼로리 = 단백질 × 4.27 + 지방 × 9.02 + 탄수화물 × 3.87
 * 동물성 단백질·지방은 흡수율이 높아 일반 계수(4, 9)보다 큰 값을 쓴다.
 */
public class Protein extends Food {

    public static final double PROTEIN_FACTOR = 4.27;
    public static final double FAT_FACTOR = 9.02;
    public static final double CARB_FACTOR = 3.87;

    public Protein(String name, double grams, NutritionFacts facts) {
        super(name, grams, facts);   // 공통 속성 초기화·검증은 부모에게 위임
    }

    @Override
    public String getCategory() {
        return "단백질";
    }

    @Override
    public double calculateCalories() {
        return energyOf(PROTEIN_FACTOR, FAT_FACTOR, CARB_FACTOR);
    }
}

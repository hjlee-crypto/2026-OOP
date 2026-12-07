// 패키지 경로: src/com/fitness/domain/activity/food/Carbs.java
package com.fitness.domain.activity.food;

/**
 * 탄수화물 위주 음식 (밥, 빵, 면, 고구마 등 곡류·전분류).
 * 계산 기준: 곡류 환산계수 (FAO, 백미 기준)
 *   섭취 칼로리 = 단백질 × 3.82 + 지방 × 8.37 + 탄수화물 × 4.16
 * 곡류 단백질은 소화·흡수율이 낮아 일반 계수(4)보다 작은 값을 쓴다.
 */
public class Carbs extends Food {

    public static final double PROTEIN_FACTOR = 3.82;
    public static final double FAT_FACTOR = 8.37;
    public static final double CARB_FACTOR = 4.16;

    public Carbs(String name, double grams, NutritionFacts facts) {
        super(name, grams, facts);   // 공통 속성 초기화·검증은 부모에게 위임
    }

    @Override
    public String getCategory() {
        return "탄수화물";
    }

    @Override
    public double calculateCalories() {
        return energyOf(PROTEIN_FACTOR, FAT_FACTOR, CARB_FACTOR);
    }
}

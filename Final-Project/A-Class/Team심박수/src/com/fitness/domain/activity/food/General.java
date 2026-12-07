// 패키지 경로: src/com/fitness/domain/activity/food/General.java
package com.fitness.domain.activity.food;

/**
 * 일반 음식 (찌개, 볶음밥, 가공식품, 음료 등 여러 식품군이 섞인 음식).
 * 계산 기준: 일반 환산계수 (식품 포장의 영양정보 표시에 쓰는 4·4·9)
 *   섭취 칼로리 = 단백질 × 4 + 지방 × 9 + 탄수화물 × 4
 */
public class General extends Food {

    public static final double PROTEIN_FACTOR = 4.0;
    public static final double FAT_FACTOR = 9.0;
    public static final double CARB_FACTOR = 4.0;

    public General(String name, double grams, NutritionFacts facts) {
        super(name, grams, facts);   // 공통 속성 초기화·검증은 부모에게 위임
    }

    @Override
    public String getCategory() {
        return "일반";
    }

    @Override
    public double calculateCalories() {
        return energyOf(PROTEIN_FACTOR, FAT_FACTOR, CARB_FACTOR);
    }
}

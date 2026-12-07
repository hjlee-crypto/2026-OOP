// 패키지 경로: src/com/fitness/domain/activity/food/Food.java
package com.fitness.domain.activity.food;

import com.fitness.domain.activity.Activity;

import java.util.Objects;

/**
 * 모든 음식의 공통 뼈대.
 * - 공통 속성(이름, 섭취량, 영양성분)은 private으로 숨기고 getter만 공개
 * - 영양성분표(기준량당 값)를 받아, 실제 섭취량에 맞게 환산해 보관한다
 * - 열량 환산계수는 식품군마다 다르므로 calculateCalories()는 abstract로 남겨 하위 클래스가 오버라이딩한다
 *
 * 열량(kcal) = 단백질 g × 단백질 계수 + 지방 g × 지방 계수 + 탄수화물 g × 탄수화물 계수
 *  (Atwater 방식. 계수는 FAO·USDA 식품군별 환산계수를 따른다)
 */
public abstract class Food implements Activity {
    @Override public final boolean isIntake() { return true; }

    private final String name;
    private final double grams;               // 실제 섭취량
    private final NutritionFacts nutrition;   // 섭취량 기준으로 환산된 영양성분

    /**
     * @param grams 실제로 먹은 양(g)
     * @param facts 영양성분표 (기준량당 값, 예: 100g당)
     */
    protected Food(String name, double grams, NutritionFacts facts) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("음식 이름은 비어 있을 수 없습니다.");
        }
        if (grams <= 0 || grams > 5000) {
            throw new IllegalArgumentException("섭취량은 0g 초과 5000g 이하여야 합니다. 입력값: " + grams);
        }
        Objects.requireNonNull(facts, "영양성분을 입력해야 합니다.");
        this.name = name.trim();
        this.grams = grams;
        this.nutrition = facts.scaledTo(grams);
    }

    public String getName() { return name; }
    public double getGrams() { return grams; }

    /** 실제 섭취량 기준 영양성분 (불변 객체이므로 그대로 내보내도 안전) */
    public NutritionFacts getNutrition() { return nutrition; }

    /** 음식 분류 이름 (화면 표시용) */
    public abstract String getCategory();

    /** 섭취 칼로리(kcal). 식품군별 환산계수는 하위 클래스가 정한다. */
    @Override
    public abstract double calculateCalories();

    /** 하위 클래스가 자기 계수를 넣어 쓰는 공통 공식 */
    protected final double energyOf(double proteinFactor, double fatFactor, double carbFactor) {
        return nutrition.getProtein() * proteinFactor
             + nutrition.getFat() * fatFactor
             + nutrition.getCarbohydrate() * carbFactor;
    }

    @Override
    public String getDetails() {
        return String.format("[%s] %s %.0fg (%s) → %.0f kcal 섭취",
                getCategory(), name, grams, nutrition.toMacroString(), calculateCalories());
    }
}

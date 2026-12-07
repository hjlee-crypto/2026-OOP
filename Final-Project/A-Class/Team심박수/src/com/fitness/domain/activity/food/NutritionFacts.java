// 패키지 경로: src/com/fitness/domain/activity/food/NutritionFacts.java
package com.fitness.domain.activity.food;

/**
 * 영양성분표 (식품 포장의 영양정보와 같은 9개 항목).
 *
 * - 불변 객체: 한 번 만들면 값이 바뀌지 않는다 (setter 없음, 모든 필드 final).
 * - 빌더 패턴: 항목이 많아 생성자 인자 순서를 헷갈리기 쉬우므로
 *   NutritionFacts.builder(100).carbohydrate(35).protein(7).fat(2).build() 처럼 이름을 붙여 만든다.
 *   입력하지 않은 항목은 0으로 처리된다.
 * - build() 시점에 값 사이의 관계(예: 당류 ≤ 탄수화물)를 한 번에 검증한다.
 *
 * 무게 단위: g (콜레스테롤·나트륨만 mg)
 */
public final class NutritionFacts {

    /** 반올림 표기 오차 허용치(g) — 라벨 값은 반올림되어 있어 합계가 살짝 넘을 수 있다 */
    private static final double TOLERANCE_G = 0.5;

    /** 아무것도 없는 영양성분 (합계 계산의 시작값) */
    public static final NutritionFacts EMPTY = new NutritionFacts(0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

    private final double referenceGrams;   // 이 값들이 몇 g 기준인지 (예: 100g당)
    private final double carbohydrate;     // 탄수화물 (당류·식이섬유 포함)
    private final double sugars;           // 당류
    private final double dietaryFiber;     // 식이섬유
    private final double protein;          // 단백질
    private final double fat;              // 지방
    private final double saturatedFat;     // 포화지방
    private final double transFat;         // 트랜스지방
    private final double cholesterolMg;    // 콜레스테롤 (mg)
    private final double sodiumMg;         // 나트륨 (mg)

    private NutritionFacts(double referenceGrams, double carbohydrate, double sugars, double dietaryFiber,
                           double protein, double fat, double saturatedFat, double transFat,
                           double cholesterolMg, double sodiumMg) {
        this.referenceGrams = referenceGrams;
        this.carbohydrate = carbohydrate;
        this.sugars = sugars;
        this.dietaryFiber = dietaryFiber;
        this.protein = protein;
        this.fat = fat;
        this.saturatedFat = saturatedFat;
        this.transFat = transFat;
        this.cholesterolMg = cholesterolMg;
        this.sodiumMg = sodiumMg;
    }

    /** @param referenceGrams 영양성분 기준량 (예: 100 → "100g당") */
    public static Builder builder(double referenceGrams) {
        return new Builder(referenceGrams);
    }

    // ===================== 계산 =====================

    /** 실제로 먹은 양(g)에 맞춰 모든 항목을 비례 환산한 새 객체를 반환 */
    public NutritionFacts scaledTo(double grams) {
        double k = grams / referenceGrams;
        return new NutritionFacts(grams, carbohydrate * k, sugars * k, dietaryFiber * k, protein * k, fat * k,
                saturatedFat * k, transFat * k, cholesterolMg * k, sodiumMg * k);
    }

    /** 두 영양성분을 더한 새 객체를 반환 (하루 합계용) */
    public NutritionFacts plus(NutritionFacts o) {
        return new NutritionFacts(referenceGrams + o.referenceGrams,
                carbohydrate + o.carbohydrate, sugars + o.sugars, dietaryFiber + o.dietaryFiber,
                protein + o.protein, fat + o.fat, saturatedFat + o.saturatedFat, transFat + o.transFat,
                cholesterolMg + o.cholesterolMg, sodiumMg + o.sodiumMg);
    }

    /**
     * 탄수화물·단백질·지방이 열량에서 차지하는 비율(%) — 일반 계수(4·4·9) 기준.
     * @return {탄수화물%, 단백질%, 지방%}, 세 영양소가 모두 0이면 {0, 0, 0}
     */
    public double[] macroEnergyRatio() {
        double c = carbohydrate * 4, p = protein * 4, f = fat * 9;
        double sum = c + p + f;
        if (sum == 0) {
            return new double[]{0, 0, 0};
        }
        return new double[]{c / sum * 100, p / sum * 100, f / sum * 100};
    }

    // ===================== Getter =====================

    public double getReferenceGrams() { return referenceGrams; }
    public double getCarbohydrate() { return carbohydrate; }
    public double getSugars() { return sugars; }
    public double getDietaryFiber() { return dietaryFiber; }
    public double getProtein() { return protein; }
    public double getFat() { return fat; }
    public double getSaturatedFat() { return saturatedFat; }
    public double getTransFat() { return transFat; }
    public double getCholesterolMg() { return cholesterolMg; }
    public double getSodiumMg() { return sodiumMg; }

    /** 탄·단·지 요약 (상세 출력용) */
    public String toMacroString() {
        return String.format("탄 %.0fg · 단 %.0fg · 지 %.0fg · 나트륨 %,.0fmg", carbohydrate, protein, fat, sodiumMg);
    }

    // ===================== Builder =====================

    /** 이름이 붙은 메서드로 항목을 채운 뒤 build()에서 한 번에 검증한다 */
    public static final class Builder {
        private final double referenceGrams;
        private double carbohydrate, sugars, dietaryFiber, protein, fat, saturatedFat, transFat;
        private double cholesterolMg, sodiumMg;

        private Builder(double referenceGrams) {
            this.referenceGrams = referenceGrams;
        }

        public Builder carbohydrate(double g) { this.carbohydrate = g; return this; }
        public Builder sugars(double g) { this.sugars = g; return this; }
        public Builder dietaryFiber(double g) { this.dietaryFiber = g; return this; }
        public Builder protein(double g) { this.protein = g; return this; }
        public Builder fat(double g) { this.fat = g; return this; }
        public Builder saturatedFat(double g) { this.saturatedFat = g; return this; }
        public Builder transFat(double g) { this.transFat = g; return this; }
        public Builder cholesterolMg(double mg) { this.cholesterolMg = mg; return this; }
        public Builder sodiumMg(double mg) { this.sodiumMg = mg; return this; }

        public NutritionFacts build() {
            if (referenceGrams <= 0 || referenceGrams > 5000) {
                throw new IllegalArgumentException("영양성분 기준량은 0g 초과 5000g 이하여야 합니다.");
            }
            requireNonNegative(carbohydrate, "탄수화물");
            requireNonNegative(sugars, "당류");
            requireNonNegative(dietaryFiber, "식이섬유");
            requireNonNegative(protein, "단백질");
            requireNonNegative(fat, "지방");
            requireNonNegative(saturatedFat, "포화지방");
            requireNonNegative(transFat, "트랜스지방");
            requireNonNegative(cholesterolMg, "콜레스테롤");
            requireNonNegative(sodiumMg, "나트륨");

            // 값 사이의 관계 검증 (영양성분표의 구조)
            if (carbohydrate + protein + fat > referenceGrams + TOLERANCE_G) {
                throw new IllegalArgumentException(String.format(
                        "탄수화물+단백질+지방(%.1fg)이 기준량(%.0fg)보다 많을 수 없습니다.",
                        carbohydrate + protein + fat, referenceGrams));
            }
            if (sugars + dietaryFiber > carbohydrate + TOLERANCE_G) {
                throw new IllegalArgumentException("당류+식이섬유는 탄수화물에 포함되므로 탄수화물보다 많을 수 없습니다.");
            }
            if (saturatedFat + transFat > fat + TOLERANCE_G) {
                throw new IllegalArgumentException("포화지방+트랜스지방은 지방에 포함되므로 지방보다 많을 수 없습니다.");
            }
            if ((cholesterolMg + sodiumMg) / 1000.0 > referenceGrams) {
                throw new IllegalArgumentException("콜레스테롤·나트륨(mg) 값이 기준량에 비해 너무 큽니다. 단위(mg)를 확인해 주세요.");
            }
            return new NutritionFacts(referenceGrams, carbohydrate, sugars, dietaryFiber, protein, fat,
                    saturatedFat, transFat, cholesterolMg, sodiumMg);
        }

        private static void requireNonNegative(double v, String label) {
            if (v < 0 || Double.isNaN(v)) {
                throw new IllegalArgumentException(label + " 값은 0 이상이어야 합니다.");
            }
        }
    }
}

package com.fitness.domain.activity.food;
public enum FoodCategory {
    CARBS("탄수화물 위주 (밥·빵·면)", Carbs::new, Carbs.PROTEIN_FACTOR, Carbs.FAT_FACTOR, Carbs.CARB_FACTOR),
    PROTEIN("단백질 위주 (고기·생선·달걀)", Protein::new, Protein.PROTEIN_FACTOR, Protein.FAT_FACTOR, Protein.CARB_FACTOR),
    GENERAL("일반 음식 (찌개·가공식품 등)", General::new, General.PROTEIN_FACTOR, General.FAT_FACTOR, General.CARB_FACTOR);
    @FunctionalInterface private interface Factory { Food create(String name, double grams, NutritionFacts facts); }
    private final String label; private final Factory factory; private final double p, f, c;
    FoodCategory(String label, Factory factory, double p, double f, double c) {
        this.label = label; this.factory = factory; this.p = p; this.f = f; this.c = c;
    }
    public Food create(String name, double grams, NutritionFacts facts) { return factory.create(name, grams, facts); }
    public String factorText() { return String.format("%s 계수 (단 %.2f · 지 %.2f · 탄 %.2f)", name(), p, f, c); }
    @Override public String toString() { return label; }
}

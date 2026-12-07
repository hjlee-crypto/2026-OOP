package com.fitness.domain.user;
public enum ActivityLevel {
    SEDENTARY("활동 적음", 1.2), LIGHT("가벼운 활동", 1.375), MODERATE("보통 활동", 1.55),
    ACTIVE("활동 많음", 1.725), VERY_ACTIVE("매우 많음", 1.9);
    private final String label; private final double factor;
    ActivityLevel(String label, double factor) { this.label = label; this.factor = factor; }
    public double getFactor() { return factor; }
    @Override public String toString() { return label; }
}

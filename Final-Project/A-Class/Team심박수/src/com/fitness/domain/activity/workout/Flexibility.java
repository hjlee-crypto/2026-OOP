package com.fitness.domain.activity.workout;
/** 수업용 스트레칭 소모량 추정. */
public final class Flexibility extends Workout {
    private static final double MET = 2.3;
    public Flexibility(int minutes, double bodyWeightKg) { super("스트레칭", minutes, bodyWeightKg); }
    @Override public double calculateCalories() { return MET * getBodyWeightKg() * getDurationMinutes() / 60.0; }
    @Override public String getDetails() { return String.format("[유연성] %s %d분 → %.1f kcal 소모", getName(), getDurationMinutes(), calculateCalories()); }
}

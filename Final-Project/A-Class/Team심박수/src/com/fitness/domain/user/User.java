// 패키지 경로: src/com/fitness/domain/user/User.java
package com.fitness.domain.user;

import com.fitness.domain.goal.Goal;

/**
 * 시스템 사용자.
 * [은닉성] 모든 필드는 private이고, 값은 검증 로직이 있는 setter로만 바뀐다.
 *          생성자도 setter를 거치므로 잘못된 상태의 User 객체는 만들어질 수 없다.
 *          final 클래스로 선언해 하위 클래스가 setter를 오버라이딩해 검증을 우회하는 것도 막는다.
 */
public final class User {

    // ---- 검증 기준값 (매직 넘버 대신 상수로 관리) ----
    private static final double MIN_WEIGHT_KG = 20.0;
    private static final double MAX_WEIGHT_KG = 300.0;
    private static final double MIN_HEIGHT_CM = 100.0;
    private static final double MAX_HEIGHT_CM = 250.0;
    private static final int MIN_AGE = 10;
    private static final int MAX_AGE = 120;
    private static final int MIN_TARGET_KCAL = 1000;
    private static final int MAX_TARGET_KCAL = 5000;

    // ---- 외부에서 직접 접근할 수 없는 상태 ----
    private String name;
    private int age;
    private double heightCm;
    private double weightKg;
    private Sex sex;
    private ActivityLevel activityLevel;
    private Goal goal; // null이면 기존 수동 목표
    private double targetCalories;   // 하루 목표 섭취 칼로리(kcal)

    public User(String name, int age, double heightCm, double weightKg, double targetCalories) {
        setName(name);
        setAge(age);
        setHeightCm(heightCm);
        setWeightKg(weightKg);
        setTargetCalories(targetCalories);
    }

    // ---- Getter ----
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getHeightCm() { return heightCm; }
    public double getWeightKg() { return weightKg; }
    public double getTargetCalories() { return goal == null ? targetCalories : goal.getTargetCalories(this); }
    public double getManualTargetCalories() { return targetCalories; }
    public Sex getSex() { return sex; }
    public ActivityLevel getActivityLevel() { return activityLevel; }
    public Goal getGoal() { return goal; }
    public void setGoalProfile(Sex sex, ActivityLevel level, Goal goal) {
        if (goal != null && (sex == null || level == null || age < 18))
            throw new IllegalArgumentException("자동 목표는 성인 프로필과 성별·활동량 입력이 필요합니다.");
        if (goal != null) {
            double value = bmrOf(sex) * level.getFactor();
            // 검증 후에만 저장 (실제 목표 범위는 자동 계산 결과를 별도로 표시)
            if (!Double.isFinite(value) || value <= 300) throw new IllegalArgumentException("자동 목표를 계산할 수 없습니다.");
        }
        this.sex = sex; this.activityLevel = level; this.goal = goal;
    }
    public double calculateBmr() {
        if (sex == null || age < 18) throw new IllegalStateException("성인 성별 입력이 필요합니다.");
        return bmrOf(sex);
    }

    /** Mifflin–St Jeor 추정식 — BMR 공식을 한 곳에만 둔다 (검증용·조회용 공통) */
    private double bmrOf(Sex s) {
        return 10 * weightKg + 6.25 * heightCm - 5 * age + s.getOffset();
    }
    public double calculateTdee() {
        if (activityLevel == null) throw new IllegalStateException("활동량 입력이 필요합니다.");
        return calculateBmr() * activityLevel.getFactor();
    }

    // ---- 검증 로직이 포함된 Setter ----
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름은 비어 있을 수 없습니다.");
        }
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "나이는 " + MIN_AGE + "~" + MAX_AGE + "세 사이여야 합니다. 입력값: " + age);
        }
        if (goal != null && age < 18) {
            throw new IllegalArgumentException("자동 목표는 성인(18세 이상)만 사용할 수 있습니다. 입력값: " + age);
        }
        this.age = age;
    }

    public void setHeightCm(double heightCm) {
        if (!Double.isFinite(heightCm) || heightCm < MIN_HEIGHT_CM || heightCm > MAX_HEIGHT_CM) {
            throw new IllegalArgumentException(
                    "키는 " + MIN_HEIGHT_CM + "~" + MAX_HEIGHT_CM + "cm 사이여야 합니다. 입력값: " + heightCm);
        }
        this.heightCm = heightCm;
    }

    public void setWeightKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg < MIN_WEIGHT_KG || weightKg > MAX_WEIGHT_KG) {
            throw new IllegalArgumentException(
                    "체중은 " + MIN_WEIGHT_KG + "~" + MAX_WEIGHT_KG + "kg 사이여야 합니다. 입력값: " + weightKg);
        }
        this.weightKg = weightKg;
    }

    public void setTargetCalories(double targetCalories) {
        if (!Double.isFinite(targetCalories) || targetCalories < MIN_TARGET_KCAL || targetCalories > MAX_TARGET_KCAL) {
            throw new IllegalArgumentException(
                    "목표 칼로리는 " + MIN_TARGET_KCAL + "~" + MAX_TARGET_KCAL + "kcal 사이여야 합니다. 입력값: " + targetCalories);
        }
        this.targetCalories = targetCalories;
    }

    // ---- 내부 데이터를 활용한 계산은 객체 스스로 제공 (데이터 대신 기능을 공개) ----
    /** BMI = 체중(kg) / 키(m)^2 */
    public double calculateBmi() {
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    @Override
    public String toString() {
        return String.format("User[%s, %d세, %.1fcm, %.1fkg, 목표 %,.1f kcal, BMI %.1f]",
                name, age, heightCm, weightKg, getTargetCalories(), calculateBmi());
    }
}

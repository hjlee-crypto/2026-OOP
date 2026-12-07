// 패키지 경로: src/com/fitness/service/DailyReport.java
package com.fitness.service;

import com.fitness.domain.activity.food.NutritionFacts;

import java.time.LocalDate;
import com.fitness.domain.goal.Goal;
import com.fitness.domain.goal.GoalStatus;

/**
 * ReportService가 만든 계산 결과를 담는 불변 객체.
 *
 * [SRP] 계산은 하지 않고 "결과를 전달하는 것"만 책임진다.
 *       출력 형식(toString)이 바뀌어도 계산 로직에는 영향이 없다.
 */
public final class DailyReport {

    private final String userName;
    private final LocalDate date;
    private final double totalIntake;
    private final double totalBurned;
    private final double targetCalories;
    private final GoalStatus status;
    private final NutritionFacts nutrition;   // 하루 영양소 합계
    private final boolean sodiumOver;
    private final Goal goal;

    DailyReport(String userName, LocalDate date, double totalIntake, double totalBurned,
                double targetCalories, GoalStatus status, NutritionFacts nutrition, boolean sodiumOver, Goal goal) {
        this.userName = userName;
        this.date = date;
        this.totalIntake = totalIntake;
        this.totalBurned = totalBurned;
        this.targetCalories = targetCalories;
        this.status = status;
        this.nutrition = nutrition;
        this.sodiumOver = sodiumOver;
        this.goal = goal;
    }

    public String getUserName() { return userName; }
    public LocalDate getDate() { return date; }
    public double getTotalIntake() { return totalIntake; }
    public double getTotalBurned() { return totalBurned; }
    public double getNetCalories() { return totalIntake - totalBurned; }
    public double getTargetCalories() { return targetCalories; }
    public GoalStatus getStatus() { return status; }
    public boolean isGoalAchieved() { return status == GoalStatus.ACHIEVED; }
    public NutritionFacts getNutrition() { return nutrition; }
    public boolean usesAutomaticGoal() { return goal != null; }
    public double getComparisonCalories() { return usesAutomaticGoal() ? totalIntake : getNetCalories(); }
    public String getRecommendation() { return goal == null ? "수동 목표 모드" : goal.getLabel() + " · 예시 탄:단:지 " + goal.getMacroRatio() + " · " + goal.recommend(status); }
    public boolean isSodiumOver() { return sodiumOver; }

    @Override
    public String toString() {
        double[] ratio = nutrition.macroEnergyRatio();
        return String.format(
                "===== %s님의 %s 리포트 =====%n" +
                "총 섭취   : %,.0f kcal%n" +
                "총 소모   : %,.0f kcal%n" +
                "순 섭취   : %,.0f kcal (목표 %,.1f kcal)%n" +
                "결과      : %s%n" +
                "----- 영양소 합계 -----%n" +
                "탄수화물  : %.0fg (당류 %.0fg, 식이섬유 %.0fg)%n" +
                "단백질    : %.0fg%n" +
                "지방      : %.0fg (포화지방 %.0fg, 트랜스지방 %.1fg)%n" +
                "콜레스테롤: %,.0fmg%n" +
                "나트륨    : %,.0fmg%s%n" +
                "열량 비율 : 탄수화물 %.0f%% : 단백질 %.0f%% : 지방 %.0f%%%n" +
                "비교 기준 : %s%n추천 : %s",
                userName, date, totalIntake, totalBurned, getNetCalories(), targetCalories, status.getLabel(),
                nutrition.getCarbohydrate(), nutrition.getSugars(), nutrition.getDietaryFiber(),
                nutrition.getProtein(),
                nutrition.getFat(), nutrition.getSaturatedFat(), nutrition.getTransFat(),
                nutrition.getCholesterolMg(),
                nutrition.getSodiumMg(), sodiumOver ? "  ⚠ 권고량(2,000mg) 초과" : "",
                ratio[0], ratio[1], ratio[2], usesAutomaticGoal() ? "총 섭취 (TDEE에 활동량 포함)" : "순 섭취", getRecommendation());
    }
}

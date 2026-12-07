// 패키지 경로: src/com/fitness/service/ReportService.java
package com.fitness.service;

import com.fitness.domain.activity.Activity;
import com.fitness.domain.activity.food.Food;
import com.fitness.domain.activity.food.NutritionFacts;
import com.fitness.domain.activity.workout.Workout;
import com.fitness.domain.record.DailyRecord;
import com.fitness.domain.goal.GoalStatus;

import java.util.List;
import java.util.Objects;

/**
 * DailyRecord를 바탕으로 칼로리 합계를 내고 목표 달성 여부를 판정하는 비즈니스 로직.
 *
 * [SRP] 이 클래스의 책임은 "기록을 분석해 결과를 만드는 것" 하나다.
 *       - 기록을 담고 수정하는 일은 DailyRecord가 한다.
 *       - 기록을 저장·검색하는 일은 RecordRepository가 한다.
 *       - 칼로리를 어떻게 계산할지는 각 Activity(Cardio, Weight, Carbs, Protein)가 안다.
 *       따라서 "목표 달성 기준"이 바뀌면 이 클래스만 고치면 된다.
 *
 * [다형성] 합계를 낼 때 구체 타입을 몰라도 calculateCalories() 호출 한 번으로 처리한다.
 */
public class ReportService {

    /** 목표 칼로리의 ±10% 이내면 달성으로 본다 */
    private static final double TOLERANCE_RATIO = 0.10;

    /** 하루 나트륨 권고 상한(mg) — WHO 권고 기준 */
    public static final double SODIUM_LIMIT_MG = 2000;

    /** 총 섭취 칼로리 (Food 합계) */
    public double calculateTotalIntake(DailyRecord record) {
        return sumCalories(requireRecord(record).getActivities().stream().filter(Activity::isIntake).toList());
    }

    /** 총 소모 칼로리 (Workout 합계) */
    public double calculateTotalBurned(DailyRecord record) {
        return sumCalories(requireRecord(record).getActivities().stream().filter(a -> !a.isIntake()).toList());
    }

    /** 순 섭취 칼로리 = 섭취 − 소모 */
    public double calculateNetCalories(DailyRecord record) {
        return calculateTotalIntake(record) - calculateTotalBurned(record);
    }

    /** 목표 대비 상태 판정 */
    public GoalStatus evaluateGoal(DailyRecord record) {
        double target = requireRecord(record).getUser().getTargetCalories();
        double net = record.getUser().getGoal() == null ? calculateNetCalories(record) : calculateTotalIntake(record);
        double tolerance = target * TOLERANCE_RATIO;

        if (net < target - tolerance) return GoalStatus.UNDER;
        if (net > target + tolerance) return GoalStatus.OVER;
        return GoalStatus.ACHIEVED;
    }

    /** 목표 달성 여부 */
    public boolean isGoalAchieved(DailyRecord record) {
        return evaluateGoal(record) == GoalStatus.ACHIEVED;
    }

    /** 하루 동안 먹은 음식의 영양성분 합계 */
    public NutritionFacts calculateTotalNutrition(DailyRecord record) {
        NutritionFacts total = NutritionFacts.EMPTY;
        for (Food food : requireRecord(record).getActivitiesOf(Food.class)) {
            total = total.plus(food.getNutrition());   // 불변 객체: 더할 때마다 새 객체가 만들어진다
        }
        return total;
    }

    /** 나트륨 권고량 초과 여부 */
    public boolean isSodiumOver(DailyRecord record) {
        return calculateTotalNutrition(record).getSodiumMg() > SODIUM_LIMIT_MG;
    }

    /** 위 계산 결과를 한 번에 묶은 리포트 생성 */
    public DailyReport generateReport(DailyRecord record) {
        requireRecord(record);
        DailyReport report = new DailyReport(
                record.getUser().getName(),
                record.getDate(),
                calculateTotalIntake(record),
                calculateTotalBurned(record),
                record.getUser().getTargetCalories(),
                evaluateGoal(record),
                calculateTotalNutrition(record),
                isSodiumOver(record), record.getUser().getGoal());
        return report;
    }

    // ---- 내부 도우미 ----
    private double sumCalories(List<? extends Activity> activities) {
        double sum = 0;
        for (Activity a : activities) {
            sum += a.calculateCalories();   // 실제 타입별 계산식이 자동으로 선택됨
        }
        return sum;
    }

    private DailyRecord requireRecord(DailyRecord record) {
        return Objects.requireNonNull(record, "기록은 null일 수 없습니다.");
    }
}

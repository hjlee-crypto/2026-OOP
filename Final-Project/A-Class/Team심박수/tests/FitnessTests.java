import com.fitness.domain.user.*;
import com.fitness.domain.goal.*;
import com.fitness.domain.activity.*;
import com.fitness.domain.activity.food.*;
import com.fitness.domain.activity.workout.*;
import com.fitness.domain.record.*;
import com.fitness.repository.*;
import com.fitness.service.*;
import com.fitness.ui.*;
import java.time.LocalDate;
public class FitnessTests {
    static int n;
    static void check(String name, boolean ok) { if (!ok) throw new AssertionError(name); System.out.println("PASS " + (++n) + " " + name); }
    static boolean close(double a, double b) { return Math.abs(a-b) < 0.00001; }
    static boolean rejected(Runnable r) { try { r.run(); return false; } catch (IllegalArgumentException e) { return true; } }
    public static void main(String[] args) throws Exception {
        User u = new User("Test", 25, 175, 70, 2100.5);
        check("manual decimal", close(u.getTargetCalories(),2100.5));
        check("manual invalid", rejected(() -> u.setTargetCalories(Double.NaN)) && rejected(() -> u.setTargetCalories(999)));
        check("invalid weight", rejected(() -> u.setWeightKg(-1)) && rejected(() -> u.setWeightKg(Double.NaN)));
        u.setGoalProfile(Sex.MALE,ActivityLevel.MODERATE,new Maintenance());
        check("BMR", close(u.calculateBmr(),1673.75));
        check("TDEE", close(u.calculateTdee(),2594.3125));
        u.setGoalProfile(Sex.MALE,ActivityLevel.MODERATE,new WeightLoss());
        check("weight loss",close(u.getTargetCalories(),2294.3125));
        u.setGoalProfile(Sex.MALE,ActivityLevel.MODERATE,new MuscleGain());
        check("muscle gain",close(u.getTargetCalories(),2894.3125));
        User minor = new User("Minor",17,170,65,2000);
        check("minor auto goal rejected",rejected(() -> minor.setGoalProfile(Sex.MALE,ActivityLevel.MODERATE,new WeightLoss())));
        RecordRepository repo = new RecordRepository(); LocalDate date = LocalDate.of(2026,11,28);
        check("missing date does not create",repo.findByDate(u,date).isEmpty() && repo.findBetween(u,date,date).isEmpty());
        DailyRecord r = repo.findOrCreate(u,date);
        Activity cardio = new Cardio(CardioType.RUNNING,30,70,Intensity.MEDIUM);
        check("running kcal",close(cardio.calculateCalories(),343));
        Activity flexibility = new Flexibility(30,70);
        check("stretching kcal",close(flexibility.calculateCalories(),80.5));
        check("invalid duration",rejected(() -> new Flexibility(0,70)));
        NutritionFacts f = NutritionFacts.builder(100).carbohydrate(20).protein(10).fat(5).build();
        Food food = FoodCategory.GENERAL.create("Example",100,f);
        check("factory all categories",FoodCategory.CARBS.create("A",100,f) instanceof Carbs && FoodCategory.PROTEIN.create("B",100,f) instanceof Protein && food instanceof General);
        check("food energy",close(food.calculateCalories(),165));
        r.addActivity(food); r.addActivity(cardio); r.addActivity(flexibility);
        ReportService rs = new ReportService(); DailyReport report = rs.generateReport(r);
        check("intake/burn",close(report.getTotalIntake(),165) && close(report.getTotalBurned(),423.5));
        check("automatic compares intake",close(report.getComparisonCalories(),165) && report.getRecommendation().contains("증량"));
        u.setGoalProfile(null,null,null);
        check("manual compares net",close(rs.generateReport(r).getComparisonCalories(),-258.5));
        check("date isolation",repo.findByDate(u,date.plusDays(1)).isEmpty() && repo.findByDate(u,date).orElseThrow()==r);
        check("delete",r.removeActivity(food) && r.size()==2);
        try { InputValidator.parseDouble("abc","test",1,10); throw new AssertionError(); } catch (com.fitness.ui.exception.InvalidInputException e) { check("invalid text",true); }
        // ---- 설계 개선 검증 (AbstractGoal 템플릿 메서드, GoalStatus 도메인 이동) ----
        User small = new User("Small", 60, 140, 30, 1500);
        small.setGoalProfile(Sex.FEMALE, ActivityLevel.SEDENTARY, new WeightLoss());
        check("goal target clamped to 1000", close(small.getTargetCalories(), 1000));
        Goal[] goals = {new WeightLoss(), new MuscleGain(), new Maintenance()};
        boolean polymorphic = true;
        for (Goal g : goals) {
            String msg = g.recommend(GoalStatus.OVER);
            polymorphic &= msg.startsWith("기록된 섭취량이 목표보다 많습니다.") && g instanceof AbstractGoal;
        }
        polymorphic &= !goals[0].recommend(GoalStatus.UNDER).equals(goals[1].recommend(GoalStatus.UNDER));
        check("goal recommend polymorphism", polymorphic);
        User adult = new User("Adult", 20, 170, 60, 2000);
        adult.setGoalProfile(Sex.MALE, ActivityLevel.MODERATE, new Maintenance());
        check("auto goal user cannot become minor", rejected(() -> adult.setAge(17)) && adult.getAge() == 20);
        System.out.println("TOTAL " + n + " PASS");
    }
}

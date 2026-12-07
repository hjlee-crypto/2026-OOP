// 패키지 경로: src/com/fitness/ui/ConsoleUI.java
package com.fitness.ui;

import com.fitness.domain.activity.Activity;
import com.fitness.domain.activity.food.Carbs;
import com.fitness.domain.activity.food.General;
import com.fitness.domain.activity.food.NutritionFacts;
import com.fitness.domain.activity.food.Protein;
import com.fitness.domain.activity.workout.Cardio;
import com.fitness.domain.activity.workout.CardioType;
import com.fitness.domain.activity.workout.Intensity;
import com.fitness.domain.activity.workout.Weight;
import com.fitness.domain.activity.workout.WeightType;
import com.fitness.domain.record.DailyRecord;
import com.fitness.domain.user.*;
import com.fitness.domain.goal.*;
import com.fitness.domain.activity.food.FoodCategory;
import com.fitness.domain.activity.workout.Flexibility;
import com.fitness.repository.RecordRepository;
import com.fitness.service.DailyReport;
import com.fitness.service.ReportService;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 콘솔 메뉴 화면.
 *
 * [SRP] "사용자와 대화하는 것(메뉴 출력, 입력 요청, 결과 출력)"만 책임진다.
 *       - 입력 해석·검증 → ConsoleInput
 *       - 기록 저장      → RecordRepository / DailyRecord
 *       - 칼로리 계산    → ReportService, 각 Activity
 *       화면이 바뀌어도(예: GUI) 아래 계층은 그대로 재사용할 수 있다.
 *
 * 예외 처리 2단계
 *  1) 형식 오류(문자, 범위 밖 숫자)   → ConsoleInput이 InvalidInputException을 잡고 다시 묻는다.
 *  2) 도메인 규칙 위반(생성자/setter) → IllegalArgumentException을 여기서 잡아 메시지를 보여 주고 메뉴로 돌아간다.
 */
public class ConsoleUI {

    private final ConsoleInput input;
    private final RecordRepository repository;
    private final ReportService reportService;

    private User user;   // 프로필 등록 전에는 null

    public ConsoleUI(ConsoleInput input, RecordRepository repository, ReportService reportService) {
        this.input = Objects.requireNonNull(input);
        this.repository = Objects.requireNonNull(repository);
        this.reportService = Objects.requireNonNull(reportService);
    }

    /** 프로그램 메인 루프 */
    public void run() {
        System.out.println("==============================================");
        System.out.println("   맞춤형 피트니스 & 식단 관리 시스템");
        System.out.println("==============================================");

        try {
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = input.readInt("메뉴 선택 > ", 0, 7);
                try {
                    running = handleMenu(choice);
                } catch (IllegalArgumentException e) {
                    // 도메인 객체의 검증 실패: 프로그램을 끝내지 않고 메뉴로 돌아간다
                    System.out.println("  ⚠ 저장하지 못했습니다: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            // 입력 스트림 종료(Ctrl+D, 파일 입력 끝)
            System.out.println("\n입력이 종료되었습니다.");
        }
        System.out.println("프로그램을 종료합니다. 수고하셨습니다!");
    }

    // ===================== 메뉴 =====================

    private void printMainMenu() {
        System.out.println();
        System.out.println("----------------- 메인 메뉴 -----------------");
        System.out.println(" 사용자: " + (user == null ? "(미등록)" : user.getName()) + "   날짜: " + today());
        System.out.println(" 1. 프로필 등록/수정");
        System.out.println(" 2. 운동 기록 추가");
        System.out.println(" 3. 식단 기록 추가");
        System.out.println(" 4. 오늘 기록 보기");
        System.out.println(" 5. 기록 삭제");
        System.out.println(" 6. 오늘 리포트 보기");
        System.out.println(" 7. 날짜별 기록 및 리포트 조회");
        System.out.println(" 0. 종료");
    }

    /** @return 계속 실행하면 true, 종료하면 false */
    private boolean handleMenu(int choice) {
        if (choice == 0) return false;
        if (choice == 1) {
            manageProfile();
            return true;
        }
        if (user == null) {
            System.out.println("  ⚠ 먼저 1번 메뉴에서 프로필을 등록해 주세요.");
            return true;
        }
        switch (choice) {
            case 2 -> addWorkout();
            case 3 -> addFood();
            case 4 -> showRecords();
            case 5 -> deleteRecord();
            case 6 -> showReport();
            case 7 -> showByDate();
            default -> { /* readInt가 범위를 보장하므로 도달하지 않음 */ }
        }
        return true;
    }

    // ===================== 1. 프로필 =====================

    private void manageProfile() {
        if (user == null) {
            System.out.println("\n[프로필 등록]");
            String name = input.readText("이름: ");
            int age = input.readInt("나이(10~120): ", 10, 120);
            double height = input.readDouble("키 cm(100~250): ", 100, 250);
            double weight = input.readDouble("체중 kg(20~300): ", 20, 300);
            double target = input.readDouble("하루 목표 칼로리 kcal(1000~5000): ", 1000, 5000);
            user = new User(name, age, height, weight, target);
            System.out.println("  ✔ 등록 완료: " + user);
            return;
        }

        System.out.println("\n[프로필 수정] 현재: " + user);
        System.out.println(" 1. 체중   2. 수동 목표   3. 키   4. 나이   5. 자동 목표 설정   0. 취소");
        switch (input.readInt("수정할 항목 > ", 0, 5)) {
            case 1 -> user.setWeightKg(input.readDouble("새 체중 kg(20~300): ", 20, 300));
            case 2 -> { user.setTargetCalories(input.readDouble("새 목표 칼로리(1000~5000): ", 1000, 5000)); user.setGoalProfile(user.getSex(), user.getActivityLevel(), null); }
            case 3 -> user.setHeightCm(input.readDouble("새 키 cm(100~250): ", 100, 250));
            case 4 -> user.setAge(input.readInt("새 나이(10~120): ", 10, 120));
            case 5 -> configureGoal();
            default -> { System.out.println("  취소했습니다."); return; }
        }
        System.out.println("  ✔ 수정 완료: " + user);
    }

    // ===================== 2. 운동 =====================

    private void addWorkout() {
        System.out.println("\n[운동 기록 추가]  1. 유산소(Cardio)   2. 무산소(Weight)   3. 유연성(스트레칭)   0. 취소");
        int type = input.readInt("종류 > ", 0, 3);
        if (type == 0) return;

        double bodyWeight = user.getWeightKg();
        Activity workout;

        if (type == 1) {
            // 운동 목록에서 선택 → 종류별 MET가 적용된다
            CardioType[] types = CardioType.values();
            System.out.println(" 운동 선택   [MET: 가볍게 / 보통 / 힘들게]");
            for (int i = 0; i < types.length; i++) {
                CardioType t = types[i];
                System.out.printf("  %d. [%4.1f / %4.1f / %4.1f] %s%n", i + 1,
                        t.getMet(Intensity.LOW), t.getMet(Intensity.MEDIUM), t.getMet(Intensity.HIGH), t);
            }
            CardioType cardioType = types[input.readInt("운동 번호 > ", 1, types.length) - 1];

            Intensity[] levels = Intensity.values();
            System.out.println(" 강도  1. 가볍게   2. 보통   3. 힘들게");
            Intensity intensity = levels[input.readInt("강도 > ", 1, levels.length) - 1];

            int minutes = input.readInt("운동 시간 분(1~600): ", 1, 600);
            workout = new Cardio(cardioType, minutes, bodyWeight, intensity);
        } else if (type == 3) {
            workout = new Flexibility(input.readInt("운동 시간 분(1~600): ", 1, 600), bodyWeight);
        } else {
            WeightType[] types = WeightType.values();
            System.out.println(" 운동 선택   [운동 계수]");
            for (int i = 0; i < types.length; i++) {
                System.out.printf("  %d. [%.1f] %s%n", i + 1, types[i].getFactor(), types[i]);
            }
            WeightType weightType = types[input.readInt("운동 번호 > ", 1, types.length) - 1];

            double lifted = input.readDouble("중량 kg(0~500): ", 0, 500);
            int sets = input.readInt("세트 수(1~50): ", 1, 50);
            int reps = input.readInt("세트당 반복 수(1~200): ", 1, 200);
            int minutes = input.readInt("운동 시간 분(1~600): ", 1, 600);
            workout = new Weight(weightType, minutes, bodyWeight, lifted, sets, reps);
        }
        todayRecord().addActivity(workout);
        System.out.println("  ✔ 추가: " + workout.getDetails());
    }

    // ===================== 3. 식단 =====================

    private void addFood() {
        System.out.println("\n[식단 기록 추가] 0. 취소");
        FoodCategory[] categories = FoodCategory.values();
        for (int i = 0; i < categories.length; i++) System.out.println((i + 1) + ". " + categories[i]);
        int type = input.readInt("종류 > ", 0, categories.length);
        if (type == 0) return;

        String name = input.readText("음식 이름: ");
        double grams = input.readDouble("먹은 양 g(1~5000): ", 1, 5000);
        double ref = input.readDouble("영양성분 기준량 g (예: 100g당이면 100): ", 1, 5000);

        System.out.println("  영양성분표의 값을 입력하세요. (*는 필수, 나머지는 엔터 = 0)");
        NutritionFacts facts = NutritionFacts.builder(ref)
                .carbohydrate(input.readDouble("  * 탄수화물 g: ", 0, 5000))
                .sugars(input.readOptionalDouble("    당류 g: ", 0, 5000))
                .dietaryFiber(input.readOptionalDouble("    식이섬유 g: ", 0, 5000))
                .protein(input.readDouble("  * 단백질 g: ", 0, 5000))
                .fat(input.readDouble("  * 지방 g: ", 0, 5000))
                .saturatedFat(input.readOptionalDouble("    포화지방 g: ", 0, 5000))
                .transFat(input.readOptionalDouble("    트랜스지방 g: ", 0, 5000))
                .cholesterolMg(input.readOptionalDouble("    콜레스테롤 mg: ", 0, 100000))
                .sodiumMg(input.readOptionalDouble("    나트륨 mg: ", 0, 100000))
                .build();   // 값 사이의 관계가 틀리면 IllegalArgumentException → run()에서 처리

        Activity food = categories[type - 1].create(name, grams, facts);
        todayRecord().addActivity(food);
        System.out.println("  ✔ 추가: " + food.getDetails());
    }

    // ===================== 4~6. 조회·삭제·리포트 =====================

    private void showRecords() {
        List<Activity> list = repository.findByDate(user, today()).map(DailyRecord::getActivities).orElse(List.of());
        System.out.println("\n[" + today() + " 기록] 총 " + list.size() + "건");
        if (list.isEmpty()) {
            System.out.println("  (기록이 없습니다)");
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, list.get(i).getDetails());
        }
    }

    private void deleteRecord() {
        DailyRecord record = repository.findByDate(user, today()).orElse(null);
        if (record == null || record.isEmpty()) {
            System.out.println("  삭제할 기록이 없습니다.");
            return;
        }
        showRecords();
        int no = input.readInt("삭제할 번호(0=취소) > ", 0, record.size());
        if (no == 0) return;
        Activity target = record.getActivities().get(no - 1);
        record.removeActivity(target);
        System.out.println("  ✔ 삭제: " + target.getDetails());
    }

    private void showReport() {
        showDate(today());
    }

    private void configureGoal() {
        System.out.println("자동 목표는 성인용 수업 예시입니다. 실제 식단 처방이 아닙니다.");
        Sex sex = Sex.values()[input.readInt("성별 1. 남성 2. 여성 > ", 1, 2) - 1];
        ActivityLevel[] levels = ActivityLevel.values();
        for (int i = 0; i < levels.length; i++) System.out.println((i+1) + ". " + levels[i]);
        ActivityLevel level = levels[input.readInt("활동량 > ", 1, levels.length) - 1];
        Goal goal = switch (input.readInt("목표 1. 감량 2. 증량 3. 유지 > ", 1, 3)) {
            case 1 -> new WeightLoss(); case 2 -> new MuscleGain(); default -> new Maintenance();
        };
        user.setGoalProfile(sex, level, goal);
        System.out.printf("BMR %.1f kcal / TDEE %.1f kcal / 목표 %.1f kcal%n", user.calculateBmr(), user.calculateTdee(), user.getTargetCalories());
    }
    private void showByDate() {
        try { showDate(LocalDate.parse(input.readText("조회 날짜(YYYY-MM-DD): "))); }
        catch (java.time.format.DateTimeParseException e) { System.out.println("날짜 형식이 올바르지 않습니다."); }
    }
    private void showDate(LocalDate date) {
        DailyRecord record = repository.findByDate(user, date).orElse(null);
        if (record == null || record.isEmpty()) { System.out.println(date + " 기록이 없습니다."); return; }
        for (Activity activity : record.getActivities()) System.out.println(activity.getDetails());
        System.out.println(reportService.generateReport(record));
    }
    // ===================== 도우미 =====================

    private DailyRecord todayRecord() {
        return repository.findOrCreate(user, today());
    }

    private LocalDate today() {
        return LocalDate.now();
    }
}

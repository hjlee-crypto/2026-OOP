# 최종 발표 질의응답 대비

과제 안내 10장의 "코드 이해도 확인" 질문 유형별로, **실제 코드 위치**를 근거로 답변을 정리했다.
모든 팀원이 아래 질문에 답할 수 있어야 한다. (경로는 `src/com/fitness/` 기준)

---

## 1. 클래스 구조 — "이 클래스를 별도로 만든 이유는?"

| 질문 대상 | 답변 요지 |
|---|---|
| `DailyRecord`와 `RecordRepository`를 왜 나눴나? | DailyRecord는 **하루치 기록 하나**를 담고 추가·삭제 규칙을 지키는 책임, Repository는 **여러 날짜·사용자 기록을 저장·검색**하는 책임이다. 저장 방식을 파일/DB로 바꿔도 DailyRecord는 그대로다. |
| `ReportService`와 `DailyReport`를 왜 나눴나? | Service는 **계산**(합계·판정), Report는 **결과 전달**(불변 객체). 출력 형식을 바꿔도 계산 로직은 안 건드린다. |
| `InputValidator`를 왜 따로 만들었나? | 콘솔(`ConsoleInput`)과 GUI(`ActivityFormPanel`, `ProfileDialog`)가 **같은 검증 규칙**을 쓰게 하려고. 규칙을 한 곳에서 바꾸면 두 화면에 동시에 적용된다. |
| `NutritionFacts`를 왜 Food 안의 필드 9개가 아니라 별도 클래스로? | 영양성분은 "값 덩어리"라 생성 후 바뀌면 안 되고(불변), 합계(`plus`)·환산(`scaledTo`)·검증(`build`) 기능이 따로 있다. Food는 "어떤 음식을 얼마나 먹었나"에 집중한다. |
| `Main`에 왜 아무 로직이 없나? | Main은 객체를 **만들어 연결(조립)** 하는 곳이다. 저장소·서비스를 바꾸려면 Main 한 줄만 고치면 된다(의존성 주입). |

## 2. 은닉성 — "이 필드를 private으로 선언한 이유는?"

- **`User.weightKg`** (`domain/user/User.java`): 체중이 음수·NaN이면 BMR, 운동 칼로리가 전부 틀어진다. 필드를 private으로 숨기고 `setWeightKg()`에서 `20~300`, `Double.isFinite` 검사 후에만 저장한다. 생성자도 setter를 호출하므로 **잘못된 User는 만들어질 수조차 없다.**
- **왜 `User`가 `final class`인가?** 누군가 User를 상속해 `setWeightKg()`를 오버라이딩하면 검증을 건너뛸 수 있다. final로 막았다.
- **`DailyRecord.activities`**: `getActivities()`는 `Collections.unmodifiableList`를 돌려준다. 받은 쪽에서 `clear()`하면 `UnsupportedOperationException`. 변경은 `addActivity()`(null 거부)로만 가능하다.
- **`NutritionFacts`**: setter가 없고 모든 필드가 final인 불변 객체. 하루 합계를 낼 때도 `plus()`가 새 객체를 반환해 **기록된 원본 값이 절대 바뀌지 않는다.**

## 3. 상속성 — "부모와 자식의 역할을 어떻게 구분했나?"

| 부모 (공통) | 자식 (고유) |
|---|---|
| `Workout`: 이름·시간·체중 필드, 생성자에서 1~600분 등 검증, `isIntake()=false` | `Cardio`: 운동 종류·강도 / `Weight`: 중량·세트·반복 / `Flexibility`: 고정 MET |
| `Food`: 이름·섭취량 검증, 영양성분을 섭취량으로 환산, 공통 공식 `energyOf(p, f, c)` | `Carbs`·`Protein`·`General`: 식품군별 환산계수만 다름 |
| `AbstractGoal`: TDEE+보정값 계산, 1000~5000 제한, 상태 문구 | `WeightLoss`(−300)·`MuscleGain`(+300)·`Maintenance`(0): 보정값과 조언만 |

자식 생성자는 첫 줄에서 `super(...)`로 공통 값을 넘기고, 검증은 부모가 한 번만 한다.

## 4. 다형성 — "부모 타입으로 객체를 처리하는 코드를 보여 주세요"

`service/ReportService.java`

```java
public double calculateTotalIntake(DailyRecord record) {
    return sumCalories(record.getActivities().stream().filter(Activity::isIntake).toList());
}
private double sumCalories(List<? extends Activity> activities) {
    double sum = 0;
    for (Activity a : activities) {
        sum += a.calculateCalories();   // 실제 객체가 Cardio면 MET 공식, Carbs면 곡류 계수 공식
    }
    return sum;
}
```

- 변수 타입은 `Activity`지만 실행되는 메서드는 실제 객체(Cardio/Weight/Carbs…)의 것이다 → **동적 바인딩**.
- `isIntake()`로 섭취/소모를 구분하므로 `instanceof` 분기가 없다.
- 목표도 같다: `User`는 `Goal goal` 필드만 갖고, `goal.getTargetCalories(this)`가 감량/증량/유지에 따라 다르게 동작한다(전략 패턴).

## 5. 추상성 — "추상 클래스·인터페이스를 사용한 이유는?"

- **인터페이스 `Activity`**: 운동과 음식은 공통 속성이 거의 없지만 "칼로리를 계산한다"는 **행동 규약**은 같다 → 인터페이스. 리포트는 이 규약만 알면 된다.
- **추상 클래스 `Workout`·`Food`**: 같은 계열끼리는 **필드와 검증 코드**를 공유해야 한다 → 인터페이스로는 필드를 공유할 수 없어 추상 클래스.
- **`AbstractGoal`의 템플릿 메서드**: `getTargetCalories()`는 `final`로 알고리즘 순서를 고정하고, 달라지는 `calorieOffset()`·`advice()`만 `abstract`로 남겼다.
- 인터페이스 vs 추상 클래스 기준: **"무엇을 할 수 있나"는 인터페이스, "무엇을 공통으로 가지나"는 추상 클래스.**

## 6. 실행 흐름 — "식단 추가 버튼을 누르면 어떤 메서드가 어떤 순서로?"

```
[식단 기록 추가 버튼]
 → ActivityFormPanel.submit(this::buildFood)
   → userSupplier.get()                          프로필 확인 (없으면 안내 후 종료)
   → buildFood(user)
       → InputValidator.parseDouble(...)         형식·범위 검증 (실패 시 InvalidInputException)
       → NutritionFacts.builder(ref)...build()   영양소 관계 검증 (실패 시 IllegalArgumentException)
       → FoodCategory.create(name, grams, facts) → new Carbs/Protein/General(...) → super(...) → Food 생성자
   → onAdd.accept(food)                          = SwingUI.addActivity(food)
       → repository.findOrCreate(user, 오늘).addActivity(food)
       → refresh()
           → reportService.generateReport(record)
               → calculateTotalIntake / Burned → 각 Activity.calculateCalories()  (다형성)
               → evaluateGoal → GoalStatus
               → new DailyReport(...)
           → reportPanel.show(report) → report.getRecommendation() → goal.recommend(status)
   (예외 발생 시) catch → JOptionPane 경고창, 프로그램은 계속 실행
```

콘솔도 `ConsoleUI.addFood()`에서 같은 도메인·서비스 객체를 사용한다.

## 7. 코드 수정 — "새로운 유형이나 기능을 추가하려면 어떤 클래스를 수정하나?"

| 요청 | 수정할 곳 | 수정하지 않아도 되는 곳 |
|---|---|---|
| 유산소 운동 "테니스" 추가 | `CardioType`에 `TENNIS("테니스", 5.0, 7.3, 8.0),` **한 줄** | GUI 세부 탭·콘솔 목록은 `CardioType.values()`로 자동 생성, 계산·리포트 그대로 |
| 무산소 운동 추가 | `WeightType`에 한 줄 | 나머지 전부 |
| 새 음식 분류 "채소 위주" 추가 | `Vegetable extends Food` 작성 + `FoodCategory`에 상수 한 줄 | GUI 콤보박스·생성 코드(`FoodCategory.create`)·리포트 |
| 새 목표 "체지방 감량" 추가 | `AbstractGoal`을 상속한 클래스 작성(`calorieOffset`, `advice` 구현) + **목표 선택 UI 2곳**(`ProfileDialog`의 `goalBox`와 switch, `ConsoleUI.configureGoal()`의 switch) | User, ReportService, DailyReport |
| 목표 달성 허용 범위 ±10% → ±5% | `ReportService.TOLERANCE_RATIO = 0.05` | — |
| 감량 보정값 −300 → −500 | `WeightLoss.calorieOffset()` | — |
| 나트륨 경고 기준 변경 | `ReportService.SODIUM_LIMIT_MG` | — |
| 기록을 파일에 저장 | `RecordRepository` 구현 교체(또는 인터페이스로 추출 후 `FileRecordRepository`) + `Main`의 생성 한 줄 | 도메인·서비스·UI |

**현장 수정 연습 (재컴파일 포함, 2~3분 안에 가능해야 함)**

```sh
# 1) CardioType에 TENNIS 한 줄 추가 → 2) 재컴파일 → 3) 실행해 유산소 탭에 "테니스" 확인
javac -encoding UTF-8 --release 17 -d out -sourcepath src src/com/fitness/app/Main.java
java -cp out com.fitness.app.Main
```

## 8. 예상 추가 질문

| 질문 | 답변 요지 |
|---|---|
| 자동 목표는 왜 순 섭취가 아니라 총 섭취와 비교하나? | TDEE에는 이미 활동량이 반영돼 있어서, 운동 소모를 또 빼면 이중으로 계산된다. 수동 목표는 사용자가 정한 값이라 순 섭취로 비교한다. |
| 같은 탄·단·지인데 Carbs와 Protein의 칼로리가 왜 다른가? | 식품군마다 소화·흡수율이 달라 FAO/USDA가 다른 환산계수를 쓴다(곡류 단백질 3.82, 육류 단백질 4.27). 이 차이를 오버라이딩으로 표현했다. |
| `FoodCategory`는 무슨 패턴인가? | 팩토리. UI는 `new Carbs(...)`를 직접 쓰지 않고 선택된 분류의 `create()`를 호출한다. 새 분류를 추가해도 UI 분기문이 없다. |
| `getActivitiesOf(Class<T>)`는 왜 남겼나? | 영양소 합계는 Food에만 있는 `getNutrition()`이 필요해서 Food만 골라야 한다. 섭취/소모 구분은 `isIntake()`로 다형성 처리했다. |
| 개선한 부분이 있다면? | Goal 3개 클래스의 복붙 코드를 `AbstractGoal` 템플릿 메서드로 통합했고, domain이 service를 참조하던 순환 의존을 `GoalStatus` 이동으로 없앴다(README 7장). |
| 아직 부족한 점은? | 음식 검색 DB·끼니별 분류·영구 저장이 미구현이다. 목표를 선택하는 UI 2곳에 switch가 남아 있어, 목표를 추가하면 UI도 수정해야 한다(개선 시 목표 목록을 한 곳에서 관리). |

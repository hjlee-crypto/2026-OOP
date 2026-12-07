# 맞춤형 피트니스 & 식단 관리 시스템 (SimBakSu)

> 2026 객체지향프로그래밍 최종 프로젝트 · Java 17+ · Swing GUI / 콘솔

## 1. 프로젝트 개요

| 항목 | 내용 |
|---|---|
| 프로젝트명 | 맞춤형 피트니스 & 식단 관리 시스템 |
| 개발 목적 | 운동과 식단을 하나의 "활동(Activity)" 모델로 기록하고, 사용자 목표 대비 칼로리·영양소를 비교해 주는 프로그램을 객체지향 원리에 맞게 설계·구현 |
| 실행 형태 | Swing GUI(기본), 콘솔(`--console`) — 두 화면이 같은 도메인·서비스 객체를 재사용 |

**주요 기능**

1. **프로필 관리**: 이름·나이·키·체중 입력과 검증, BMI 계산
2. **목표 설정**: 수동 목표 칼로리(소수점) 또는 자동 목표(성별·활동량 → BMR/TDEE → 감량 −300 / 증량 +300 / 유지)
3. **운동 기록**: 유산소 9종 × 강도 3단계(MET), 무산소 8종(볼륨 × 운동 계수), 유연성(스트레칭)
4. **식단 기록**: 영양성분표 9개 항목 입력, 식품군별 열량 환산계수(탄수화물 위주·단백질 위주·일반)
5. **일일 리포트**: 총 섭취·총 소모·순 섭취, 목표 달성 판정(±10%), 영양소 합계·열량 비율, 나트륨 경고, 목표별 추천
6. **날짜별 조회·삭제**, 잘못된 입력 처리(문자, 범위 밖 숫자, 영양소 관계 오류)

**미구현(초기 기획 대비)**: 음식 검색 DB, 끼니별 분류, 영구 저장(실행 중 메모리에만 저장). 초기 기획은 [docs/initial-plan.txt](docs/initial-plan.txt).

> 칼로리·영양 계산은 공개된 추정식을 사용한 교육용 예시이며 의료·영양 처방이 아니다.

## 2. 팀 구성

**A분반 · 팀 심박수(SimBakSu)**

| 이름 (학번) | GitHub 계정 | 담당 역할 | 실제 구현·기여 내용 |
|---|---|---|---|
| 박하민 (2593085) | HMPHMP | 주요 프로그램 구성 | 초기 기획(기능·OOP 설계 방향) 작성, 핵심 구조(User·Activity·Workout·Food·DailyRecord·ReportService·ConsoleUI) 구현, Swing GUI·운동 선택(enum)·영양성분 입력 기능 추가, 실행 중 결함 발견(운동 이름과 무관한 칼로리, 수정 미반영 빌드), 최종 점검·설계 개선(AbstractGoal, 순환 의존 제거) |
| 심수현 (2593046) | suhyun319 | 발표 + 오류 수정 | 목표 칼로리 소수점 입력 수정, 유산소 세부 탭(ActivityFormPanel), 목표(Goal)·BMR/TDEE·날짜별 조회·유연성 운동 추가, instanceof 제거(isIntake)·조회 시 빈 기록 생성 오류 수정, README·자동 테스트·제출 문서 초안 작성, 최종 발표 |

**협업 방식**: 카카오톡으로 소통하고, GitHub Desktop으로 공동 저장소([HMPHMP/SimBakSu](https://github.com/HMPHMP/SimBakSu))에 커밋했다. 요구사항은 txt 파일로 공유했다([초기 기획](docs/initial-plan.txt), [추가 요청](docs/initial-requests.txt)).

## 3. 개발 환경

| 항목 | 내용 |
|---|---|
| 언어 | Java (JDK 17 이상, switch 화살표 문법·`Stream.toList()` 사용) |
| GUI | Java Swing (표준 라이브러리) |
| 외부 라이브러리 | 없음 |
| 개발 도구 | Visual Studio Code, Git·GitHub Desktop |
| 테스트 | 외부 라이브러리 없는 실행형 테스트 `tests/FitnessTests.java` |
| UML | 컴파일된 클래스(javap)에서 멤버를 추출해 Graphviz로 생성 |
| 소스 인코딩 | UTF-8 |

## 4. 프로젝트 폴더 구조

```text
src/com/fitness/
├── app/                Main ─ 객체 생성·연결 후 GUI 또는 콘솔 시작 (로직 없음)
├── domain/             ── 핵심 개념(도메인 모델)
│   ├── activity/       Activity(인터페이스)
│   │   ├── workout/    Workout(추상) → Cardio · Weight · Flexibility, CardioType · WeightType · Intensity
│   │   └── food/       Food(추상) → Carbs · Protein · General, NutritionFacts(불변+Builder), FoodCategory(팩토리)
│   ├── goal/           Goal(인터페이스) → AbstractGoal(추상) → WeightLoss · MuscleGain · Maintenance, GoalStatus
│   ├── user/           User(final), Sex, ActivityLevel
│   └── record/         DailyRecord ─ 하루 기록(List<Activity>) 캡슐화
├── repository/         RecordRepository ─ 사용자·날짜별 기록 저장/조회
├── service/            ReportService ─ 합계·목표 판정, DailyReport ─ 결과(불변)
└── ui/                 ConsoleUI · ConsoleInput · InputValidator, exception/InvalidInputException
    └── swing/          SwingUI · ActivityFormPanel · ProfileDialog · ReportPanel · FormPanel
tests/FitnessTests.java 자동 테스트 23개
docs/                   UML(uml/, class-diagram.pdf), 테스트 결과·로그, 실행 화면(screenshots/),
                        AI 활용 내역, 초기 기획, 발표 질의응답 대비(presentation-qna.md)
```

의존 방향은 **ui → service / repository → domain** 한 방향이다. (domain은 상위 계층을 import하지 않는다.)

## 5. 실행 방법

JDK 17 이상을 설치한 뒤 **저장소의 이 폴더(README.md가 있는 곳)** 에서 실행한다.
`-sourcepath src`를 주면 `Main`에서 쓰는 모든 클래스(37개)가 함께 컴파일된다.

**Windows (cmd)**

```bat
chcp 65001
javac -encoding UTF-8 --release 17 -d out -sourcepath src src\com\fitness\app\Main.java
java -cp out com.fitness.app.Main
java -cp out com.fitness.app.Main --console
```

**macOS / Linux**

```sh
javac -encoding UTF-8 --release 17 -d out -sourcepath src src/com/fitness/app/Main.java
java -cp out com.fitness.app.Main              # GUI
java -cp out com.fitness.app.Main --console    # 콘솔
```

**자동 테스트**

```sh
javac -encoding UTF-8 --release 17 -cp out -d out tests/FitnessTests.java
java -cp out FitnessTests                      # TOTAL 23 PASS
```

- GUI 실행 시 프로필 등록 창이 먼저 뜬다. 화면이 없는 환경에서는 자동으로 콘솔 모드로 실행된다.
- 소스를 고친 뒤에는 반드시 다시 컴파일한다. 예전 `out` 폴더가 섞이면 `out`을 지우고 다시 컴파일한다.
- `chcp 65001`은 콘솔 모드에서 한글이 깨질 때만 필요하다.

## 6. OOP 적용 내용

![클래스 다이어그램 개요](docs/uml/class-diagram-overview.png)

전체 UML: [① 도메인 모델](docs/uml/class-diagram-1-domain.png) · [② 애플리케이션 계층](docs/uml/class-diagram-2-application.png) · [PDF](docs/class-diagram.pdf)

| 원리 | 적용 클래스·메서드 | 적용 이유 |
|---|---|---|
| **은닉성** | `User`의 모든 필드 private, `setWeightKg()`·`setTargetCalories()` 등에서 범위·NaN 검증, 생성자도 setter를 거침, `final class`로 검증 우회 차단 | 잘못된 체중·목표값이 들어가면 모든 칼로리 계산이 틀어지므로, 상태 변경 통로를 검증 메서드로 제한 |
| | `DailyRecord.getActivities()`가 `Collections.unmodifiableList` 반환, 변경은 `addActivity()`·`removeActivity()`로만 | 외부에서 기록 목록을 직접 `clear()`·`add(null)` 하지 못하게 함 |
| | `NutritionFacts`: final 필드·setter 없음, `Builder.build()`에서 관계 검증(당류+식이섬유 ≤ 탄수화물 등) | 영양성분은 생성 후 바뀌면 안 되는 값 객체. 하루 합계(`plus()`)도 새 객체를 만들어 원본 기록 보존 |
| **상속성** | `Workout`(이름·시간·체중 검증) → `Cardio`·`Weight`·`Flexibility` / `Food`(이름·섭취량·영양성분 환산) → `Carbs`·`Protein`·`General` / `AbstractGoal` → `WeightLoss`·`MuscleGain`·`Maintenance` | 공통 속성과 검증은 부모 생성자에서 한 번만, 자식은 `super(...)` 호출 후 자기 고유 값만 관리 |
| **다형성** | `ReportService`가 `List<Activity>`를 돌며 `calculateCalories()`·`isIntake()` 호출 → 실제 타입별 계산식 실행 (Cardio: MET×체중×시간, Weight: 볼륨×계수, Carbs/Protein/General: 식품군별 환산계수) | 새 운동·음식 유형을 추가해도 리포트·UI 합계 코드는 수정하지 않음(OCP) |
| | `User`는 `Goal` 타입만 보유, `getTargetCalories()`·`recommend()`가 목표별로 다르게 동작 (전략 패턴) | 목표 종류가 늘어도 User·ReportService 수정 불필요 |
| **추상성** | `Activity` 인터페이스(`calculateCalories()`, `isIntake()`, `getDetails()`), `Goal` 인터페이스 | 운동과 음식, 세 목표의 "할 일"만 규약으로 정하고 방법은 구현 클래스에 위임 |
| | `Workout`·`Food`·`AbstractGoal` 추상 클래스 — `AbstractGoal.getTargetCalories()`는 final 템플릿 메서드, `calorieOffset()`·`advice()`는 추상 메서드 | 공통 알고리즘은 한 곳에, 달라지는 부분만 하위 클래스가 구현 |
| **SRP·의존성 주입** | `DailyRecord`(기록 보관) / `RecordRepository`(저장·검색) / `ReportService`(분석) / `DailyReport`(결과 전달) / UI(입출력) / `Main`(조립만) | 바뀌는 이유별로 클래스를 나눠, 저장 방식·리포트 기준·화면을 독립적으로 교체 가능 (GUI 추가 시 하위 계층 수정 0줄) |

## 7. 객체지향 설계 개선 (초기 → 최종)

| 초기 설계 | 문제점 | 최종 설계 | 개선 이유 |
|---|---|---|---|
| 운동 이름을 문자열로 직접 입력 | "숨쉬기"를 HARD로 적어도 러닝과 같은 칼로리 (이름이 계산에 쓰이지 않음) | `CardioType`·`WeightType` enum에서 선택, 종류별 MET·계수 | 데이터(운동별 MET)를 타입에 묶어 잘못된 입력 자체를 차단, 새 운동은 enum 한 줄 추가 |
| 음식 함량을 % 두 개만 입력 | 지방·나트륨 등 주요 영양소 누락 | `NutritionFacts` 불변 객체 + Builder, 식품군별 Atwater 환산계수 | 9개 항목을 이름 붙여 안전하게 생성, 오버라이딩에 실제 근거(식품군별 계수) 부여 |
| UI에서 `instanceof Food`로 섭취/소모 구분 | 새 타입 추가 시 분기 수정 필요 | `Activity.isIntake()` (Workout/Food에서 final 구현) | 타입 검사 대신 다형성으로 질문 |
| 조회할 때 `findOrCreate` | 조회만 해도 빈 기록 생성 | 조회 `findByDate`, 추가 시에만 `findOrCreate` | 읽기와 쓰기 분리 |
| `WeightLoss`·`MuscleGain`·`Maintenance`가 계산·문구 코드를 각자 복사 | 3개 파일에 같은 코드 중복, 규칙 변경 시 3곳 수정 | **`AbstractGoal`** 템플릿 메서드 + `calorieOffset()`·`advice()`만 오버라이딩 | 중복 제거, 목표 범위 규칙을 한 곳에서 관리 |
| `GoalStatus`가 `service.DailyReport` 안에 있고 `Goal.recommend(DailyReport)` | domain → service → domain **패키지 순환 의존** | `GoalStatus`를 `domain.goal`로 이동, `recommend(GoalStatus)` | 의존 방향을 ui → service → domain 한 방향으로 정리 |
| `User` 안에 BMR 공식 2곳 | 공식 수정 시 불일치 위험 | `bmrOf(Sex)` 한 곳 | 중복 제거 |

## 8. 기능 테스트 결과

- 컴파일: `-Xlint:all` 경고 0건, Java 17 호환(`--release 17`)
- 자동 테스트: **23 / 23 PASS** ([로그](docs/test-output.txt))
- 콘솔 시나리오 10단계 정상 ([로그](docs/console-test-output.txt))
- GUI 7개 항목 정상, 실행 화면 [docs/screenshots](docs/screenshots/)
- 팀 실행 확인: macOS·Windows 모두 README 실행 방법대로 정상 실행 (2026-12-07)

| 기능 | 예상 결과 | 실제 결과 |
|---|---|---|
| 자동 목표(25세 남성 175cm 70kg, 보통 활동, 감량) | BMR 1673.75, TDEE 2594.31, 목표 2294.31 | 일치 |
| 러닝·보통·30분(70kg) | 9.8 × 70 × 0.5 = 343 kcal | 343 kcal |
| 현미밥 210g(곡류 계수) | 331 kcal | 331 kcal |
| 문자·음수·0 입력 | 경고 후 재입력, 프로그램 유지 | 정상 |
| 기록 없는 날짜 조회 | 안내, 빈 기록 생성 안 함 | 정상 |

오류 수정 이력과 전체 표: [docs/test-results.md](docs/test-results.md)

![실행 화면](docs/screenshots/03_main_cardio.png)

## 9. 생성형 AI 활용

| 항목 | 내용 |
|---|---|
| 사용 도구 | Claude (Anthropic), ChatGPT (OpenAI) |
| 활용 수준 | **4단계 — 바이브코딩 중심으로 프로그램 대부분 구현** |
| 팀이 결정한 것 | 주제, 기능 목록, OOP 설계 방향([initial-plan.txt](docs/initial-plan.txt)), 단계별 요구 조건, 실행 확인과 결함 발견 |

**주요 프롬프트** (원문: [docs/prompt.txt](docs/prompt.txt))

1. "User 클래스: 체중, 목표 칼로리 등을 private 필드로 선언하고, setter에 검증 로직을 포함해 줘. Activity 인터페이스에 `calculateCalories()`와 `getDetails()`를 정의하고 Workout·Food 추상 클래스가 구현하게 해 줘."
2. "Cardio·Weight, Carbs·Protein을 만들고 각 클래스에서 `calculateCalories()`를 오버라이딩해 서로 다른 계산식을 적용해 줘. 생성자에서 `super()`를 올바르게 호출해 줘."
3. "DailyRecord가 `List<Activity>`를 저장하되 외부에서 직접 수정하지 못하게 캡슐화하고, ReportService가 섭취·소모 합계와 목표 달성 여부를 계산하게 해 줘. SRP를 주석으로 설명해 줘."
4. "Scanner 콘솔 메뉴와 try-catch, 커스텀 예외(InvalidInputException)를 쓰고, Main에는 비즈니스 로직이 없게 해 줘."
5. "유산소에서 숨쉬기를 HARD로 적어도 러닝과 같은 칼로리가 기록된다. 운동을 선택해서 그에 맞는 칼로리가 계산되게 해 줘."
6. "식단은 모든 주요 영양소를 적어서 계산할 수 있게 해 줘."

**검토·수정**: AI 출력은 컴파일·자동 테스트·실제 실행으로 검증했다. 팀이 실행 중 계산 결함(운동 이름 무관 동일 칼로리)과 빌드 문제(예전 소스 컴파일)를 발견해 수정을 요청했고, 최종 점검에서 Goal 중복 코드와 패키지 순환 의존을 찾아 리팩터링했다. 상세: [docs/ai-usage.md](docs/ai-usage.md)

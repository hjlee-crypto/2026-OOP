# 생성형 AI 활용 내역

## 1. 요약

| 항목 | 내용 |
|---|---|
| 사용 도구 | **Claude** (Anthropic), **ChatGPT** (OpenAI) |
| 활용 수준 | **4단계 — 바이브코딩 중심으로 프로그램 대부분 구현** |
| 주요 활용 | 클래스 구조 설계, 코드 생성, 기능 추가, 리팩터링, 오류 원인 분석, 테스트·UML·문서 작성 |
| 팀의 역할 | 주제·기능·OOP 설계 방향 결정([initial-plan.txt](initial-plan.txt)), 단계별 요구사항 작성, 실행 확인과 수정 요청, 최종 검토 |

> 활용 수준은 과제 안내의 0~4단계 기준이다. 프로그램 코드 대부분을 AI가 생성했으므로 4단계로 표기한다.

## 2. 팀이 직접 결정한 객체지향 설계

AI에게 코드를 요청하기 **전에** 팀이 작성한 초기 기획([initial-plan.txt](initial-plan.txt))에서 다음을 결정했다.

- 운동·식단을 공통 규약으로 묶는 구조 (초기안: `Exercise` 추상 클래스, `Nutrient` 인터페이스 → 최종: `Activity` 인터페이스)
- 운동 3종 계층 (유산소·근력·유연성) — 상속성
- `Goal` 인터페이스와 감량·증량·유지 구현 — 다형성·추상성
- `User`의 private 필드와 setter 검증, `DailyRecord`의 수정 불가 목록 — 은닉성
- UI는 입출력만 담당하고 계산은 서비스로 분리 — 책임 분리

AI 요청문(아래 3장)도 팀이 이 설계를 단계별로 쪼개 조건으로 명시한 것이다. (예: "setter에 검증 로직", "`List<Activity>`로 다형성 처리", "Main에는 비즈니스 로직이 없어야 해")

## 3. 주요 프롬프트와 결과 (시간순)

### 3-1. Claude — 핵심 구조 4단계 (2026-11-04, 원문: [prompt.txt](prompt.txt))

| 단계 | 팀의 요청(요약) | AI가 생성한 코드 |
|---|---|---|
| 1 | User의 private 필드와 검증 setter, `Activity` 인터페이스(`calculateCalories()`, `getDetails()`), Workout·Food 추상 클래스 | User, Activity, Workout, Food |
| 2 | Cardio·Weight, Carbs·Protein 구현, 각각 다른 계산식으로 `calculateCalories()` 오버라이딩, `super()` 호출 | Cardio, Weight, Carbs, Protein |
| 3 | `List<Activity>` 기록 캡슐화, 섭취·소모 합계와 목표 달성 판정, SRP 주석 | DailyRecord, RecordRepository, ReportService, DailyReport |
| 4 | Scanner 콘솔 메뉴, try-catch와 커스텀 예외, 로직 없는 Main | ConsoleUI, ConsoleInput, InvalidInputException, Main |

### 3-2. Claude — 기능 확장 (2026-11-04 ~ 11-18)

| 팀의 요청 | 결과 |
|---|---|
| "GUI를 추가하고 싶다. 콘솔도 유지" | Swing GUI(SwingUI, ActivityFormPanel, ProfileDialog, ReportPanel, FormPanel), 콘솔·GUI가 함께 쓰는 InputValidator |
| "유산소 탭에서 운동을 골라 그에 맞는 칼로리가 계산되게. 숨쉬기를 HARD로 적어도 러닝과 같은 칼로리가 나온다" (팀이 발견한 **계산 결함**) | 운동 이름 자유 입력 → `CardioType`·`WeightType` enum 선택, 종류별 MET·계수 적용 |
| "식단은 모든 주요 영양소를 적어서 계산" | `NutritionFacts`(불변 객체 + Builder), 식품군별 열량 환산계수, `General` 클래스, 영양소 합계 리포트 |
| "수정 내용이 반영되지 않은 것 같다" | 원인 분석: 예전 `fitness-domain/src`를 컴파일하고 있었음 → 최신 `src` 기준으로 빌드하도록 안내 |

### 3-3. ChatGPT — 누락 기능 보완 (2026-11-28)

| 요청 | 생성·수정 범위 |
|---|---|
| 팀원 수정 요청 반영 | 목표 칼로리 소수점(double) 입력, 유산소 세부 탭 |
| 초기 기획의 누락 기능 보완 | Goal·WeightLoss·MuscleGain·Maintenance, 성별·활동량, BMR/TDEE, 날짜별 조회, 유연성 운동(Flexibility) |
| 구조 개선 | FoodCategory 팩토리, `Activity.isIntake()`로 instanceof 제거, 조회 시 빈 기록 생성 방지(findByDate) |
| 제출물 초안 | README, 자동 테스트 20개, 테스트 문서, 발표·다이어그램 초안 |

### 3-4. Claude — 최종 점검 (2026-12-05)

| 요청 | 결과 |
|---|---|
| "과제에 필요한 자료가 없으면 생성하고 평가해 달라" | 루브릭 기준 평가 → **설계 결함 2건 발견 후 수정**, UML 재작성, GUI 실행 화면 캡처, README·발표자료 보완 |
| 수정 ① Goal 구현체 3개가 같은 계산·문구 코드를 복사해 가짐 | `AbstractGoal` 추상 클래스(템플릿 메서드)로 공통 로직 통합 |
| 수정 ② `domain.goal`이 `service.DailyReport`를 import → 패키지 순환 의존 | `GoalStatus`를 `domain.goal`로 이동, `recommend(GoalStatus)`로 변경 |
| 수정 ③ User 안에 BMR 공식이 두 번 존재 | `bmrOf(Sex)` 하나로 통합, 18세 미만 오류 메시지 분리 |
| 검증 | 테스트 3개 추가(총 23개 통과), 콘솔·GUI 재실행 |

## 4. AI 생성 코드에 대한 검토·수정 내역

| 발견한 문제 | 발견 방법 | 조치 |
|---|---|---|
| 운동 이름을 무엇으로 적든 칼로리가 같음 | 팀이 GUI 실행 중 발견 | enum 기반 운동 선택으로 재설계 |
| 수정한 코드가 실행 결과에 반영되지 않음 | 팀이 실행 중 발견 | 중복 소스 폴더 정리, 빌드 명령 통일 |
| 목표 칼로리가 정수만 입력됨 | 팀 요구사항([initial-requests.txt](initial-requests.txt)) | double로 변경 |
| Goal 구현체 중복 코드, 패키지 순환 의존 | 최종 루브릭 점검 | AbstractGoal, GoalStatus 이동 |
| 유산소 세부 탭이 없어 운동을 고르기 불편함 | 팀 요구사항([initial-requests.txt](initial-requests.txt)) | ActivityFormPanel에 운동 종류별 세부 탭 추가 (심수현) |

AI 출력은 그대로 정답으로 가정하지 않고 **컴파일(경고 0), 자동 테스트 23개, 콘솔·GUI 실행**으로 검증했다.

## 5. 팀원별 검토 기록 (Git 커밋 이력 기준)

| 담당자 | 직접 수정·검토한 파일과 이유 | 테스트·커밋 |
|---|---|---|
| 박하민 (HMPHMP) — 주요 프로그램 구성 | 11-04: 초기 기획서(소통용 txt)와 단계별 프롬프트 작성, AI가 생성한 핵심 구조 23개 파일이 요구 조건(private+검증 setter, `List<Activity>` 다형성, SRP, 커스텀 예외)을 지키는지 확인 후 반영<br>11-18: GUI·운동 선택·영양성분 기능을 실행하며 검토, "운동 이름과 무관하게 같은 칼로리" 결함과 "예전 소스가 컴파일되는" 빌드 문제를 발견해 수정 요청, 추가 요구사항(need_to_add.txt) 정리<br>12-05: 최종 점검 결과(AbstractGoal 도입, GoalStatus 이동) 검토 후 반영 | 커밋 10회(11-04 ~ 11-18) + 최종 개선 커밋, 콘솔·GUI 실행 확인 |
| 심수현 (suhyun319) — 발표 + 오류 수정 | 11-28: 목표 칼로리 int → double 변경(User·ReportService·UI 7개 파일), 유산소 세부 탭(ActivityFormPanel), 목표·BMR/TDEE·Flexibility·FoodCategory 등 19개 파일의 기능 추가와 오류 수정 검토(instanceof 제거, 조회 시 빈 기록 생성 방지)<br>11-30: README·테스트 문서·발표 초안 작성, 중복 소스 폴더와 문서 정리 | 커밋 5회(11-18 ~ 11-30), 자동 테스트 20개 작성·통과, macOS·Windows 실행 확인 |

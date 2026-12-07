# 기능 테스트 결과

## 1. 테스트 환경

| 항목 | 내용 |
|---|---|
| JDK | OpenJDK 21, `javac --release 17 -encoding UTF-8` (Java 17 호환) |
| 컴파일 | `-Xlint:all` 경고 0건 |
| 자동 테스트 | `tests/FitnessTests.java` — 외부 라이브러리 없이 실행되는 단언(assert) 방식, **23 / 23 PASS** ([로그](test-output.txt)) |
| 콘솔 시나리오 | 표준 입력으로 전체 메뉴 실행 ([로그](console-test-output.txt)) |
| GUI | Linux 가상 디스플레이(Xvfb)에서 실제 Swing 화면 실행 후 캡처 ([screenshots](screenshots/)) |

## 2. 자동 테스트 (tests/FitnessTests.java)

| 번호 | 대상 | 입력/조건 | 기대 결과 | 결과 |
|---|---|---|---|---|
| 1 | User | 수동 목표 2100.5 | 소수점 유지 | PASS |
| 2 | User | 목표 NaN, 999 | 거부(IllegalArgumentException) | PASS |
| 3 | User | 체중 -1, NaN | 거부 | PASS |
| 4 | User | 남성, 25세, 175cm, 70kg | BMR 1673.75 | PASS |
| 5 | User | 활동계수 1.55 | TDEE 2594.3125 | PASS |
| 6 | WeightLoss | 감량 | 2294.3125 (TDEE − 300) | PASS |
| 7 | MuscleGain | 증량 | 2894.3125 (TDEE + 300) | PASS |
| 8 | User | 17세 자동 목표 | 거부 | PASS |
| 9 | RecordRepository | 없는 날짜 조회 | 빈 결과, 기록 생성 안 함 | PASS |
| 10 | Cardio | 러닝, 70kg, 30분, 보통 | 343 kcal | PASS |
| 11 | Flexibility | 스트레칭, 70kg, 30분 | 80.5 kcal | PASS |
| 12 | Workout | 운동 0분 | 거부 | PASS |
| 13 | FoodCategory | 3개 분류 생성 | Carbs·Protein·General 객체 | PASS |
| 14 | General | 탄20·단10·지5g | 165 kcal | PASS |
| 15 | ReportService | 음식 + 운동 기록 | 섭취 165 / 소모 423.5 | PASS |
| 16 | ReportService | 자동 목표 리포트 | 총 섭취로 비교, 증량 추천 문구 | PASS |
| 17 | ReportService | 수동 목표 리포트 | 순 섭취 −258.5로 비교 | PASS |
| 18 | RecordRepository | 다른 날짜 조회 | 기존 기록과 분리 | PASS |
| 19 | DailyRecord | 음식 삭제 | 남은 기록 2개 | PASS |
| 20 | InputValidator | 숫자 칸에 "abc" | InvalidInputException | PASS |
| 21 | AbstractGoal | TDEE가 매우 낮은 사용자 감량 | 하한 1000 kcal로 제한 | PASS (신규) |
| 22 | AbstractGoal | 세 목표의 `recommend(OVER)` | 공통 상태 문구 + 목표별 조언 (다형성) | PASS (신규) |
| 23 | User | 자동 목표 사용자의 나이를 17로 변경 | 거부, 기존 나이 유지 | PASS (신규) |

## 3. 콘솔 시나리오 ([console-test-output.txt](console-test-output.txt))

| 단계 | 입력 | 기대 결과 | 실제 결과 |
|---|---|---|---|
| 1 | 메뉴에 `abc` | 경고 후 재입력 | "정수만 입력할 수 있습니다" 후 재입력 ✔ |
| 2 | 프로필 등록 전 2번 메뉴 | 안내 후 메뉴 복귀 | "먼저 1번 메뉴에서 프로필을 등록해 주세요" ✔ |
| 3 | 나이 `-5` | 범위 경고 후 재입력 | "10 ~ 120 사이의 값" 후 재입력 ✔ |
| 4 | 자동 목표(남성·보통 활동·감량) | BMR/TDEE/목표 출력 | BMR 1673.8 / TDEE 2594.3 / 목표 2294.3 ✔ |
| 5 | 러닝·보통·30분 | 343 kcal 소모 | 343 kcal ✔ |
| 6 | 데드리프트 60kg×10회×5세트 | 210 kcal 소모 | 210 kcal ✔ |
| 7 | 현미밥 210g(100g당 영양성분) | 곡류 계수로 계산 | 331 kcal ✔ |
| 8 | 오늘 리포트 | 합계·영양소·추천 출력 | 감량 추천 문구 포함 ✔ |
| 9 | 날짜 `2026-13-01` | 형식 오류 안내 | "날짜 형식이 올바르지 않습니다" ✔ |
| 10 | 기록 없는 날짜 `2020-01-01` | 기록 없음 안내 | "2020-01-01 기록이 없습니다" ✔ |

## 4. GUI 테스트 ([screenshots](screenshots/))

| 기능 | 기대 결과 | 실제 결과 | 화면 |
|---|---|---|---|
| 프로필 등록(자동 목표: 감량) | 성별·활동량·목표 선택 가능 | 정상 | 01_profile.png |
| 자동 목표 계산 안내 | BMR·TDEE·목표 표시 | BMR 1673.8 / TDEE 2594.3 / 감량 목표 2294.3 | 02_auto_goal.png |
| 유산소 세부 탭(9종) | 종류·강도·시간에 따라 예상 칼로리 갱신 | 수영·힘들게·40분 → 약 457 kcal | 03_main_cardio.png |
| 기록 표·리포트 | 섭취(+)/소모(−) 구분, 합계·영양소·추천 | 섭취 720 / 소모 677 / 나트륨·열량 비율·감량 추천 | 03_main_cardio.png |
| 식단 영양성분 입력 | 입력 중 예상 칼로리 미리보기 | 달걀 100g → 약 145 kcal (육류 계수) | 04_main_food.png |
| 무산소 세트 0 | 경고창, 저장 안 함 | "[세트 수] 1 ~ 50 사이의 값" | 05_invalid_range.png |
| 숫자 칸에 문자 | 경고창, 프로그램 유지 | "[세트 수] 정수만 입력할 수 있습니다" | 06_invalid_text.png |
| Windows·macOS 실제 실행 | README 명령으로 동일 동작 | 정상 (팀 확인, 2026-12-07) | — |

## 5. 오류 수정 이력

| 발견한 오류 | 원인 | 수정 |
|---|---|---|
| 운동 이름을 무엇으로 입력해도 같은 칼로리 | 이름이 계산에 쓰이지 않음 | CardioType/WeightType enum 선택 + 종류별 MET·계수 |
| 수정 사항이 실행 결과에 반영되지 않음 | 예전 소스 폴더를 컴파일 | 빌드 명령을 저장소 루트의 `src` 기준으로 통일 |
| 날짜 조회만 해도 빈 기록이 생성됨 | 조회에 findOrCreate 사용 | 조회는 findByDate, 추가만 findOrCreate |
| 목표 칼로리를 소수점으로 입력 불가 | int 타입 | double로 변경 |
| 18세 미만 오류에 "10~120세" 메시지가 나옴 | 두 조건을 한 메시지로 처리 | 조건별 메시지 분리 |

미구현으로 테스트하지 않은 항목: 음식 검색 DB, 끼니별 분류, 영구 저장(파일·DB).

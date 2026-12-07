# 영화 예매 시스템 — 콘솔 기반 영화 상영·좌석 예매 프로그램

> `[A]` `[김밥용김]`
>
> 팀 대표 GitHub(Fork 저장소, 커밋 이력): https://github.com/danmoojiii/2026-OOP

---

## 1. 프로젝트명 및 개발 목적

**프로젝트명:** 영화 예매 시스템 (Movie Reservation System)

**개발 목적**
- 영화 상영 회차를 조회하고 좌석을 골라 예매·취소하는 과정을 콘솔 프로그램으로 구현한다.
- 좌석 등급(일반·프라임·커플)과 할인 정책(어린이·경로·단체·조조)이 늘어나도 기존 코드를 고치지 않고 확장할 수 있는 구조를 만든다.
- **은닉성·상속성·다형성·추상성**을 형식적인 문법 사용이 아니라 실제 기능(중복 예매 방지, 요금 계산, 할인 선택)에 적용하는 것을 목표로 한다.

---

## 2. 팀원 구성 및 역할

| 이름 | GitHub ID | 담당 | 주요 개발 내용 |
|---|---|---|---|
| 유혁주 | harry6531 | **1~2단계: 도메인 모델·예매 로직** | `Movie`, `Seat`·`StandardSeat`·`PrimeSeat`·`CoupleSeat`, `Screening`, `Reservation`, `PricingPolicy`, `StandardPricingPolicy` |
| 오윤혁 (팀 대표) | danmoojiii | **3~4단계: 할인 정책·서비스·콘솔** | 할인 정책 계층(`DiscountPricingPolicy` 외), `BestPricingPolicy`, `CustomerType`, `ReservationService`, `ConsoleUI`, 출력 포맷터, 예외 클래스, 시나리오 테스트 |

> 개발 참여 내역은 GitHub 커밋 이력(danmoojiii, harry6531)으로 확인할 수 있다. 통합 과정에서 1~2단계 코드도 함께 개선했다(좌석 상태 변경 범위 축소, 출력 책임 분리 등). 상세 내용은 5장 "설계 개선 내용"과 9장에 정리했다.

---

## 3. 주요 기능

### 예매자 (콘솔 메뉴)
| 메뉴 | 기능 |
|---|---|
| 1. 상영 목록 | 영화·회차·상영 시각·잔여 좌석 수 표시 |
| 2. 좌석 조회 | 행별 좌석 배치도와 등급·요금 표시, 예매된 좌석은 `[XX]`로 표시 |
| 3. 예매하기 | 상영 번호 → 이름 → 나이 → 좌석(쉼표 구분, 예: `A1,A2`) 입력 후 영수증 출력 |
| 4. 내 예매 조회 | 이름으로 예매 내역(영수증) 조회, 취소된 예매 표시 포함 |
| 5. 예매 취소 | 예매번호(`RSV-XXXXXXXX`)로 취소, 좌석 자동 반환 |

### 좌석 등급과 요금
| 등급 | 좌석 | 요금(기본 13,000원 영화 기준) | 수용 인원 |
|---|---|---|---|
| 일반석 | A·B열 | 13,000원 | 1명 |
| 프라임석 | C열 | 15,000원 (+2,000원) | 1명 |
| 커플석 | D열 | 18,000원 (+5,000원) | 2명 |

### 할인 정책 (적용 가능한 것 중 결제 금액이 가장 낮은 정책 1개 자동 적용)
| 정책 | 조건 | 할인 |
|---|---|---|
| 어린이 할인 | 12세 이하 | 50% |
| 경로 할인 | 65세 이상 | 30% |
| 단체 할인 | 인원 4명 이상 (커플석은 2명으로 계산) | 10% |
| 조조 할인 | 12시 이전 상영 | 좌석당 2,000원 |

고객 유형(일반·어린이·경로)은 입력한 **나이로 자동 결정**되므로 임의로 유형을 고를 수 없다.

### 공통
- 이미 예매된 좌석, 존재하지 않는 좌석(`Z9`), 같은 좌석 중복 입력, 숫자가 아닌 입력, 빈 이름, 잘못된 나이는 **한글 오류 메시지**만 보여 주고 메뉴로 돌아간다(프로그램이 꺼지지 않음).
- 여러 좌석 중 하나라도 예매할 수 없으면 **전체 예매가 취소**되어 일부 좌석만 예매되는 일이 없다.

---

## 4. 개발 언어 및 개발 환경

| 항목 | 내용 |
|---|---|
| 언어 | Java 17 이상 (외부 라이브러리 없음) |
| 사용 API | `java.util` (List, Map, LinkedHashMap, Scanner 등), `java.time` (LocalDateTime, DateTimeFormatter) |
| IDE | IntelliJ IDEA |
| JDK | JDK 27 (코드는 Java 17 문법 기준) |
| 협업 | Git, GitHub (Fork & Pull Request로 제출) |
| UI | 콘솔 |

---

## 5. 객체지향 설계 구조

### 4대 원리 적용

| 원리 | 적용 위치 | 설명 |
|---|---|---|
| **은닉성** | `Seat`, `Screening`, `Reservation` | `Seat.reserved`는 `private`이고 상태를 바꾸는 `reserve()`/`cancelReservation()`은 **패키지 전용**이라 같은 패키지의 `Screening`만 호출할 수 있다. 외부에서 좌석을 직접 예매해 중복 검사를 우회할 수 없다. `Screening`의 좌석 맵은 비공개이고 읽기 전용 목록만 돌려주며, `Reservation`의 금액·좌석은 생성 후 바뀌지 않는다(좌석 목록은 `unmodifiableList`). |
| **상속성** | `Seat` → `StandardSeat`/`PrimeSeat`/`CoupleSeat`<br>`DiscountPricingPolicy` → `PercentDiscountPolicy` → `ChildDiscountPolicy`/`SeniorDiscountPolicy`/`GroupDiscountPolicy`<br>`ReservationException` → `SeatAlreadyReservedException`/`InvalidSeatException` | 공통 정보·로직(좌석 코드·예매 상태·요금 계산 흐름·정률 계산)은 부모가, 등급·할인율 같은 차이만 자식이 가진다. |
| **다형성** | `Seat.getExtraCharge()`/`getCapacity()`, `GroupDiscountPolicy.calculateDiscount()`, `BestPricingPolicy`, `Reservation.create()` | `Screening`은 좌석을 `Seat` 타입으로만 다루지만 등급에 따라 추가 요금과 수용 인원이 달라진다. `Reservation`과 `BestPricingPolicy`는 `PricingPolicy` 타입으로만 정책을 다루므로 새 정책이 늘어나도 수정하지 않는다. `GroupDiscountPolicy`는 부모의 정률 계산을 `super`로 재사용하고 적용 조건만 오버라이딩한다. |
| **추상성** | `PricingPolicy`(인터페이스), `Seat`·`DiscountPricingPolicy`·`PercentDiscountPolicy`(추상 클래스) | 무엇을 해야 하는지(규약)와 어떻게 하는지(구현)를 나눈다. `DiscountPricingPolicy`는 템플릿 메소드로 "정가 계산 → 할인액 계산 → 차감" 순서를 고정하고 할인액 계산(`calculateDiscount`)만 하위 클래스에 맡긴다. |

### 클래스 계층도
```
Seat (추상)                         PricingPolicy (인터페이스)
├── StandardSeat   +0원              ├── StandardPricingPolicy        정가
├── PrimeSeat      +2,000원          ├── BestPricingPolicy            후보 중 최저가 정책 선택
└── CoupleSeat     +5,000원, 2인     └── DiscountPricingPolicy (추상) 정가→할인→차감 흐름 고정
                                         ├── MorningDiscountPolicy    좌석당 2,000원
RuntimeException                         └── PercentDiscountPolicy (추상)  정률 계산
└── ReservationException                     ├── ChildDiscountPolicy   50%
    ├── SeatAlreadyReservedException         ├── SeniorDiscountPolicy  30%
    └── InvalidSeatException                 └── GroupDiscountPolicy   10% (4명 이상)
```

### 객체 간 협력 (포함 관계)
- `Screening` → `Movie` 1개, `Seat` 여러 개를 가진다.
- `Reservation` → `Screening`, `Seat` 목록을 가지고, 요금 정책은 `PricingPolicy` 타입으로 받는다.
- `ReservationService` → 상영 목록, 예매 목록(`Map`), 공통 요금 정책 목록(`List<PricingPolicy>`)을 가진다.
- `DiscountPricingPolicy` → 정가 계산용 `PricingPolicy`를 **생성자로 주입**받는다(구체 클래스가 아니라 인터페이스에 의존).

### 예매 실행 흐름
```
ConsoleUI.reserve()                       입력만 담당
 └ CustomerType.fromAge(나이)              나이로 고객 유형 결정
 └ ReservationService.reserve()            할인 후보 = 고객 유형 정책 + 공통 정책(조조, 단체)
    └ Reservation.create()
       ├ Screening.reserveSeats()          전체 검증 후 일괄 확정 (중복·없는 좌석이면 예외)
       ├ Screening.calculateListPrice()    정가 계산 (좌석 등급은 Seat에 위임)
       └ BestPricingPolicy.resolve()       후보 중 결제 금액이 가장 낮은 정책 선택
 └ ReceiptFormatter.format()               영수증 문자열 생성 후 출력
```

### 예외 처리
- 업무 규칙 위반(중복 예매·없는 좌석·이미 취소된 예매 등)은 `ReservationException` 계층으로, 값 검사 실패(빈 이름·잘못된 나이 등)는 `IllegalArgumentException`으로 던진다.
- `ConsoleUI`가 메뉴 루프 안에서 catch하여 메시지만 출력하고 메뉴로 돌아간다. 숫자 입력은 `NumberFormatException`을 잡아 다시 입력받는다.

### 역할 분리
- **domain/policy/reservation**: 좌석 상태, 요금 계산, 예매 규칙만 담당하며 화면 출력을 모른다.
- **ui**: 입력과 출력 형식만 담당하고 규칙은 서비스에 위임한다.

### 설계 개선 내용 (초기 설계 → 최종 설계)
| 구분 | 초기 설계(1~2단계) | 최종 설계 | 이유 |
|---|---|---|---|
| 좌석 상태 변경 | `Seat.reserve()`가 public이라 누구나 호출 가능 | 패키지 전용 + `Screening.reserveSeats()`로 일원화 (전체 검증 후 일괄 확정) | 검증을 우회한 예매를 막고, 일부 좌석만 예매되는 불일치 방지 |
| 예외 | `IllegalStateException`/`IllegalArgumentException` | `ReservationException` 계층 | UI가 업무 예외를 구분해 처리 |
| 출력 책임 | `Screening.printSeatMap()`, `Reservation.printReceipt()`가 도메인에서 직접 출력 | `SeatMapFormatter`, `ReceiptFormatter`(ui 패키지)로 분리 | 단일 책임 원칙: 규칙과 화면 표현 분리 |
| 정가(할인 전 금액) 계산 | (초안) 정가 합산이 `StandardPricingPolicy` 안에만 있어, 정가가 필요한 곳(영수증 정가, 할인 정책)이 이 구체 클래스를 직접 생성해 사용 | 정가 합산을 `Screening.calculateListPrice()` 한 곳으로 통일, `StandardPricingPolicy`는 이를 위임 | 요금 규칙 변경 지점 일원화, 구체 클래스 의존 제거 |
| 요금·할인 | `StandardPricingPolicy`만 존재 | 할인 정책 계층 + `BestPricingPolicy` + 공통 정책 주입 | 정책 추가가 `Main`의 등록 한 줄로 끝남 |
| 할인 정책의 의존성 | (초안) `new StandardPricingPolicy()`를 직접 생성 | 정가 계산 정책을 생성자로 주입 | 의존성 역전(DIP), 정가 계산 방식 교체·테스트 용이 |
| 좌석 등급 차이 | 등급별로 추가 요금만 다름 | `getCapacity()` 추가, 커플석은 2인으로 재정의, 단체 할인이 인원을 용량 합으로 계산 | 하위 클래스가 상수뿐 아니라 실제 동작 차이를 가지도록 함 |
| 고객 유형 | (초안) 메뉴에서 직접 선택 | 나이 입력 → `CustomerType.fromAge()` 자동 결정 | 임의로 할인 유형을 고르는 부정 사용 방지 |

---

## 6. 실제 프로젝트 폴더 구조 및 주요 클래스 설명

```
2026-OOP/Final-Project/A-Class/김밥용김/
├── README.md
├── 김밥용김_최종발표자료.pdf
├── docs/
│   └── uml-class-diagram.png           # 최종 UML 클래스 다이어그램
├── .gitignore
└── src/
    ├── Main.java                       # ★ 프로그램 시작점 (main)
    ├── domain/                         # 영화·좌석·상영
    │   ├── Movie.java
    │   ├── Seat.java                   # 추상 클래스
    │   ├── StandardSeat.java
    │   ├── PrimeSeat.java
    │   ├── CoupleSeat.java
    │   └── Screening.java
    ├── policy/                         # 요금·할인 정책
    │   ├── PricingPolicy.java          # 인터페이스
    │   ├── StandardPricingPolicy.java
    │   ├── DiscountPricingPolicy.java  # 추상 클래스 (템플릿 메소드)
    │   ├── PercentDiscountPolicy.java  # 추상 클래스
    │   ├── ChildDiscountPolicy.java
    │   ├── SeniorDiscountPolicy.java
    │   ├── GroupDiscountPolicy.java
    │   ├── MorningDiscountPolicy.java
    │   ├── BestPricingPolicy.java
    │   └── CustomerType.java           # enum, 나이 → 고객 유형
    ├── reservation/                    # 예매
    │   ├── Reservation.java
    │   └── ReservationService.java
    ├── exception/                      # 업무 예외
    │   ├── ReservationException.java
    │   ├── SeatAlreadyReservedException.java
    │   └── InvalidSeatException.java
    ├── ui/                             # 콘솔 입출력
    │   ├── ConsoleUI.java
    │   ├── SeatMapFormatter.java
    │   └── ReceiptFormatter.java
    └── test/
        └── ReservationScenarioTest.java   # 시나리오 테스트 (24개)
```

### 주요 클래스

| 패키지 | 클래스 | 설명 |
|---|---|---|
| (기본) | `Main` | 공통 할인 정책(조조·단체) 등록, 영화·상영 회차·좌석 생성 후 `ConsoleUI` 실행 |
| `domain` | `Movie` | 제목·상영 시간·기본 요금을 가진 영화 정보. 생성 시 값 검사 |
| | `Seat` | 모든 좌석의 추상 부모. 좌석 코드, 예매 상태(`private`), 등급별 추가 요금(`getExtraCharge`)·수용 인원(`getCapacity`) |
| | `StandardSeat` / `PrimeSeat` / `CoupleSeat` | 일반(+0원) / 프라임(+2,000원) / 커플(+5,000원, 2인) 좌석 |
| | `Screening` | 영화의 한 회차. 좌석 보관, 좌석 조회, 예매(`reserveSeats`)·반환(`releaseSeats`), 정가 계산(`calculateListPrice`) |
| `policy` | `PricingPolicy` | 요금 정책 인터페이스. `calculateTotalPrice`, 정책 이름, 적용 정책 결정(`resolve`) |
| | `StandardPricingPolicy` | 할인 없는 기본 요금 |
| | `DiscountPricingPolicy` | 할인 정책의 공통 흐름(정가 → 할인 → 차감)을 고정한 추상 클래스 |
| | `PercentDiscountPolicy` | 정률 할인 계산을 담당하는 추상 클래스 |
| | `Child`/`Senior`/`Group`/`MorningDiscountPolicy` | 어린이 50% / 경로 30% / 단체 10% / 조조 좌석당 2,000원 |
| | `BestPricingPolicy` | 여러 정책 중 결제 금액이 가장 낮은 정책을 선택 |
| | `CustomerType` | 일반·어린이·경로 enum. 유형별 기본 정책을 가지며 `fromAge()`로 나이에서 결정 |
| `reservation` | `Reservation` | 예매 내역(예매번호·예매자·좌석·정가·할인액·결제액·상태). 생성(`create`)과 취소(`cancel`) |
| | `ReservationService` | 상영·예매 목록 관리, 고객 유형별 할인 후보를 구성해 예매 처리, 예매 조회·취소 |
| `exception` | `ReservationException` 외 2종 | 업무 규칙 위반 예외 계층 |
| `ui` | `ConsoleUI` | 메뉴 루프, 입력 검사, 예외 처리 |
| | `SeatMapFormatter` / `ReceiptFormatter` | 좌석 배치도 / 영수증 문자열 생성 |
| `test` | `ReservationScenarioTest` | 정상·예외 시나리오 24개 확인 |

---

## 7. 프로그램 실행 방법

### IntelliJ IDEA
1. 저장소를 clone(또는 압축 해제)한 뒤 **File → Open**으로 **프로젝트 폴더(README.md와 `src`가 바로 보이는 폴더)** 를 연다. (New Project로 새로 만들면 `untitled` 샘플 코드가 생기므로 사용하지 않는다.)
2. `src` 폴더가 **Sources Root**(파란색 폴더)인지 확인한다. 아니면 `src` 우클릭 → Mark Directory as → Sources Root
3. File → Project Structure → Project에서 SDK를 17 이상으로 지정한다.
4. `src/Main.java`를 열고 `main` 옆 ▶ 를 눌러 실행한다.
5. 테스트는 `src/test/ReservationScenarioTest.java`의 ▶ 로 실행한다.
6. 한글이 깨지면 Run → Edit Configurations → Modify options → Add VM options에 `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8`을 추가한다.

### 명령줄 (Windows PowerShell, 프로젝트 폴더에서)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out Main
java -cp out test.ReservationScenarioTest
```
한글이 깨지면 먼저 `chcp 65001`을 입력한다.

### 명령줄 (macOS / Linux)
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
java -cp out test.ReservationScenarioTest
```

### 사용 예
```
===== 영화 예매 시스템 =====
1. 상영 목록  2. 좌석 조회  3. 예매하기  4. 내 예매 조회  5. 예매 취소  0. 종료
메뉴 선택 > 3
예매할 상영 번호 > 1
예매자 이름 > 홍길동
나이 > 30
고객 유형: 일반
좌석 번호(쉼표로 구분, 예: A1,A2) > A1,A2
예매가 완료되었습니다!
정가      : 26,000원
할인      : -4,000원 (조조 할인(좌석당 2,000원))
총 결제액 : 22,000원
```

---

## 8. 테스트 수행 결과

정상 동작과 예외 상황을 확인하는 시나리오 테스트(`test.ReservationScenarioTest`) 24개 항목을 만들어 실행했고, 콘솔 메뉴를 직접 조작하는 시나리오도 함께 확인했다. 외부 라이브러리 없이 실행되며 실패가 있으면 종료 코드 1을 돌려준다.

| 기능 | 확인 내용 | 예상 결과 | 실제 결과 | 오류 및 수정 내용 |
|---|---|---|---|---|
| 정상 예매 | 일반석 2석, 오후 상영 | 정가 26,000원, 할인 없음 | 통과 | - |
| 중복 예매 방지 | 이미 예매된 좌석 재예매 | `SeatAlreadyReservedException` | 통과 | 초기 설계에서 `Seat.reserve()`가 public이라 검사를 우회할 수 있었음 → 패키지 전용으로 수정 |
| 잘못된 좌석 | 존재하지 않는 좌석(Z9) | `InvalidSeatException` | 통과 | - |
| 같은 요청 내 중복 | `A3,A3` 입력 | 예외, A3 예매되지 않음 | 통과 (2건) | - |
| 일부 실패 시 전체 취소 | 예매된 A1과 빈 A3를 함께 요청 | 전체 실패, A3도 예매되지 않음 | 통과 (2건) | 일부 좌석만 예매될 수 있던 구조 → 전체 검증 후 일괄 확정으로 수정 |
| 조조 할인 | 10시 상영 2석 | 26,000 → 22,000원 | 통과 | - |
| 어린이 할인 | 프라임석 1석 | 15,000 → 7,500원 | 통과 | - |
| 경로 할인 | 커플석 1석 | 18,000 → 12,600원 | 통과 | - |
| 단체 할인 | 4명 / 3명 / 커플석 2개(=4명) | 46,800원 / 할인 없음 / 32,400원 | 통과 (3건) | 좌석 수가 아니라 `getCapacity()` 합(인원)으로 계산하도록 수정 |
| 최적 할인 선택 | 10시 상영 어린이 2석 | 어린이 할인(13,000원) 선택 | 통과 | - |
| 예매 취소 | 취소·재취소·재예매 | 좌석 반환, 재취소 예외, 다시 예매 가능 | 통과 (4건) | - |
| 나이 → 고객 유형 | 12·13·64·65·0세 | 어린이·일반·일반·경로·예외 | 통과 (5건) | 메뉴에서 유형을 직접 고르던 방식 → 나이로 자동 결정 |
| 없는 예매번호 | 존재하지 않는 번호 조회 | `ReservationException` | 통과 | - |

**실행 결과 (일부)**
```
[PASS] 이미 예매된 좌석은 예매 불가
[PASS] 일부 좌석만 이미 예매된 요청은 전체 실패
[PASS] 전체 실패 시 나머지 좌석(A3)도 예매되지 않음
[PASS] 커플석 2개는 4명으로 환산되어 단체 할인: 36,000 -> 32,400
[PASS] 어린이 50%(13,000)가 조조 할인(22,000)보다 유리하므로 어린이 할인 선택

결과: 24개 통과, 0개 실패
```

**콘솔 직접 실행 확인**: 정상 예매, 이미 예매된 좌석, 없는 좌석, 숫자가 아닌 나이 입력, 빈 이름, 범위 밖 나이, 없는 상영 번호, 예매 조회, 취소, 재취소, 없는 예매번호 입력 시 모두 오류 메시지 후 메뉴로 복귀하는 것을 확인했다.

---

## 9. 생성형 AI 활용 및 코드 검토·수정 내역

- **사용 도구:** Claude
- **활용 수준:** 4단계 (바이브코딩 중심으로 프로그램 대부분 구현)
- **활용 방식:** 팀이 정한 4단계 분업(1 데이터 모델링 / 2 예매 로직 / 3 할인 정책 / 4 콘솔·예외 처리)에 따라 각 단계의 코드를 생성하고, 통합한 뒤 설계 약점을 점검·개선하는 데 사용했다.

### 팀원별 활용 내역

**1~2단계 담당: 유혁주 (harry6531)**

| 파일 | 수준 | 주요 활용 내용 | 검토·수정한 내용 |
|---|---|---|---|
| `Movie`, `Seat`, `StandardSeat`, `PrimeSeat`, `CoupleSeat` | 4 | 영화·좌석 도메인 모델과 좌석 등급 상속 구조 초안 생성 | 좌석 코드 검증과 등급별 추가 요금(+0 / +2,000 / +5,000원)을 확인. 통합 단계에서 `Seat`의 상태 변경 메소드(`reserve()`/`cancelReservation()`)를 패키지 전용으로 줄이는 개선안을 검토해 반영 |
| `Screening`, `Reservation` | 4 | 상영 회차의 좌석 관리, 예매·영수증(예매번호, 상태) 로직 초안 생성 | 좌석 예매를 `Screening.reserveSeats()`로 일원화(전체 검증 후 일괄 확정)하고 도메인의 출력 코드를 포맷터로 분리하는 변경을 검토·반영 |
| `PricingPolicy`, `StandardPricingPolicy` | 4 | 요금 정책 인터페이스와 기본 요금 계산 초안 생성 | 할인 정책과 연결되도록 정책 이름(`getName()`)과 적용 정책 결정(`resolve()`) 규약을 추가하는 변경을 검토·반영 |

**3~4단계 담당: 오윤혁 (danmoojiii)**

| 파일 | 수준 | 주요 활용 내용 | 검토·수정한 내용 |
|---|---|---|---|
| `DiscountPricingPolicy`, `PercentDiscountPolicy`, `Child`/`Senior`/`Group`/`MorningDiscountPolicy` | 4 | 할인 정책 계층(템플릿 메소드, 정률·정액·조건부 할인) 설계·생성 | 설계 약점 점검을 요청해, 정책 내부의 `new StandardPricingPolicy()`를 생성자 주입으로 바꾸고 단체 할인을 좌석 수가 아닌 인원(커플석 2인) 기준으로 계산하도록 개선 |
| `BestPricingPolicy`, `CustomerType` | 4 | 최저가 정책 선택, 나이 → 고객 유형 결정 로직 생성 | 고객 유형을 메뉴에서 직접 고르면 할인을 임의로 받을 수 있는 점을 검토해 나이 입력으로 자동 결정하도록 변경, 경계값(12·13·64·65세) 테스트로 확인 |
| `ReservationService` | 4 | 예매 흐름 조율, 공통 정책(조조·단체) 주입 구조 생성 | 공통 정책을 생성자로 주입받아 새 할인을 추가해도 서비스를 수정하지 않는 구조인지 확인 |
| `ConsoleUI`, `SeatMapFormatter`, `ReceiptFormatter` | 4 | 메뉴 루프, 예외 처리, 출력 포맷터 생성 | 숫자가 아닌 입력, 없는 좌석, 중복 좌석, 빈 이름 등 예외 입력 시 오류 메시지 후 메뉴로 돌아오는지 실행해 확인 |
| `ReservationException` 외 2종 | 4 | 예외 계층 생성 | 업무 규칙 위반을 `ReservationException`으로 묶어 UI가 한 번에 처리하는 구조 확인 |
| `ReservationScenarioTest` | 4 | 정상·예외 시나리오 24개 테스트 작성 | 테스트 결과를 8장 표와 대조 |

### 주요 프롬프트

| 단계 | 프롬프트(요약) | 결과 |
|---|---|---|
| 설계·구현 | "요구사항에 맞게 코드를 만들어야 해. 4단계로 나눴어(1 데이터 모델링 / 2 좌석 예매·영수증 / 3 할인 정책·다형성 / 4 콘솔 UI·예외 처리). 바꿀 부분이 있으면 바꿔주고 완성시켜줘. 주제는 영화 예매 시스템이야" | 1~2단계 코드를 기반으로 3~4단계 구현, 설계 개선 |
| 코드 개선 | "코드에 단점이 될 수 있는 부분은 전부 수정해서 최종본 보내줘" | 출력 책임 분리, 의존성 주입, 좌석 용량·나이 기반 유형 결정, 시나리오 테스트 추가 |
| 문서 | "교수님 조건에 맞게 README.md를 작성해줘. 선배들 README도 참고해줘" | 본 README 초안 |
| 발표 | "발표 PDF를 만들어줘. 5분 안에 끝날 수 있게, 설명이 부실하지 않게" | 발표자료 PDF, 발표 대본 |

### AI가 생성한 코드 중 팀에서 검토·수정한 부분
- 1~2단계 `Seat.reserve()`가 `public`이라 `Screening`의 중복 검사를 거치지 않고도 좌석을 예매할 수 있었다 → 패키지 전용으로 바꾸고 모든 예매를 `Screening.reserveSeats()`로 일원화했다. 여러 좌석 중 일부만 예매되는 문제도 "전체 검증 후 일괄 확정"으로 해결했다.
- 도메인 클래스(`Screening`, `Reservation`)가 `System.out`으로 직접 출력하던 구조를 `SeatMapFormatter`, `ReceiptFormatter`로 분리해 규칙과 화면 표현의 책임을 나눴다.
- 할인 정책이 `new StandardPricingPolicy()`를 직접 만들어 구체 클래스에 의존하던 부분을 생성자 주입으로 바꿨다.
- 좌석 등급 하위 클래스가 추가 요금 상수만 다르던 점을 보완하기 위해 `getCapacity()`를 추가하고 커플석을 2인으로 재정의, 단체 할인이 이를 사용하도록 했다.
- 메뉴에서 고객 유형을 직접 고르면 어린이 할인을 임의로 받을 수 있어, 나이를 입력받아 `CustomerType.fromAge()`로 자동 결정하도록 변경했다.
- 정가(할인 전 금액) 계산이 `StandardPricingPolicy` 안에만 있어 필요한 곳마다 이 클래스를 직접 생성해야 했던 것을 `Screening.calculateListPrice()` 한 곳으로 통일했다.

### 팀에서 직접 결정한 객체지향 설계
- **패키지·책임 경계:** 4단계 분업에 맞춰 `domain`(상태·규칙) / `policy`(요금 계산) / `reservation`(흐름 조율) / `ui`(입출력)로 나누고, 도메인은 화면 출력을 모르게 했다.
- **좌석 상태 변경 통로 제한:** 좌석을 예매할 수 있는 경로를 `Screening.reserveSeats()` 하나로 제한해 중복 예매 검사를 우회할 수 없게 했다(은닉성).
- **할인 적용 방식:** 여러 할인을 합산하지 않고 "해당되는 것 중 가장 낮은 결제액 1개"만 적용한다(`BestPricingPolicy`). 정책이 늘어도 다른 클래스를 수정하지 않는 구조(다형성·OCP)에 적합하다고 판단했다.
- **확장 방법:** 새 할인은 `DiscountPricingPolicy` 하위 클래스 작성 + `Main`의 등록 한 줄, 새 좌석 등급은 `Seat` 하위 클래스 하나로 추가한다.
- **고객 유형 결정:** 사용자가 고르지 않고 나이로 결정해 부정 사용을 막는다.

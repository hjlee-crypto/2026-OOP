# 영화관 좌석 예약 및 요금 관리 시스템

## 1. 프로젝트 개요
- **프로젝트명**: 영화관 좌석 예약 및 요금 관리 시스템 (Java Swing GUI + 콘솔)
- **개발 목적**: 객체지향 4대 원리(은닉성·상속성·다형성·추상성)를 실제 업무 구조(예약, 요금, 환불)에 적용
- **주요 기능**
  - 영화 목록 / 상영 시간표 / 좌석 배치도 조회
  - 좌석 예약 (다중 좌석, 관람자별 나이 입력)
  - 요금 계산: 상영관 기본요금 + 좌석 등급 추가요금 − 할인(어린이·청소년·경로·조조)
  - 예약 조회, 예약 취소 및 시간대별 환불
  - **GUI**: 로그인/회원가입 → 포스터 카드 영화 목록 → 상영 시간표 → 좌석 배치도에서 좌석 클릭 → 실시간 요금 → 결제 → 예매 내역/취소
  - **회원 기능**: 회원가입(아이디·비밀번호 규칙 검사), 로그인, 비밀번호는 솔트+SHA-256 해시로 저장
  - 예외 처리: 중복 예약, 잘못된 좌석, 연령 제한, 지난 상영, 취소 불가 시간

### 요금 규칙
| 상영관 | 기본요금 | 좌석 | 추가요금 |
|---|---|---|---|
| 일반관 | 12,000 | 일반석 / 프리미엄석 | 0 / +2,000 |
| IMAX관 | 16,000 | 일반 / 프리미엄 / VIP | 0 / +2,000 / +5,000 |
| 4DX관 | 18,000 | 전 좌석 프리미엄 | +2,000 |

할인(적용 순서대로 누적): 조조(10시 이전) −2,000원 → 심야(21시 이후 시작) −1,000원 → 어린이(12세 이하) 50% / 청소년(13~18세) 20% / 경로(65세 이상) 40%. 최종 금액은 100원 미만 절사.
환불: 상영 60분 전까지 100%, 30분 전까지 50%, 이후 취소 불가.

## 2. 팀 구성
- **팀명**: 02즈 (객체지향프로그래밍[A] · A-Class)
- **팀 대표**: 김재범
- **개발 과정 기록**: 수업 노션 `팀빌딩` → `팀02즈` 페이지에 주차별 진행 기록(10~14주차)을 정리했습니다. (교수자 안내에 따라 GitHub 커밋 이력 대신 노션으로 기록)

| 이름 | 역할(발표 시 설명·검토·수정 담당) | 담당 범위 |
|---|---|---|
| 최호빈 | 도메인·요금·환불 설명 및 검토 | `model`(Seat·Screen·Showtime·Reservation), `pricing`(PriceCalculator·DiscountPolicy·RefundPolicy), `service`(ReservationService), 해당 테스트 |
| 김재범 | 회원·화면·예외 설명 및 검토 | `auth`(User·UserService·UserRepository), `ui.gui`(로그인·가입·영화목록·좌석 배치도·예매), `exception`, 해당 테스트 |

- 두 팀원 모두 프로젝트 전체 구조와 실행 흐름을 설명할 수 있도록 상호 검토한다.
- 구현은 생성형 AI(Claude)를 활용했고(아래 9번), 팀원은 위 범위를 나눠 읽고 실행·수정하며 검토한다.
- 현장 코드 수정 연습: 최호빈 — 할인 정책 추가·환불 규칙 변경 / 김재범 — 좌석 등급 추가·회원 저장 방식 변경

## 3. 개발 환경
- Java 21 (record 사용, 17 이상이면 동작)
- 개발 도구: IntelliJ IDEA (실행 확인: macOS)
- 외부 라이브러리: 없음

## 4. 프로젝트 폴더 구조
```
02즈/
├── src/cinema/
│   ├── exception/   업무 예외 (CinemaException 상속 계층)
│   ├── model/       Seat 계열, Screen 계열, Movie, Showtime, Ticket, Reservation 등 도메인 객체
│   ├── pricing/     DiscountPolicy 계열, PriceCalculator, RefundPolicy 계열
│   ├── service/     ReservationService(예약·취소), CinemaCatalog(영화·상영 관리), SeatRequest
│   ├── auth/        User, UserService(가입·로그인 검증), PasswordHasher, UserRepository(인터페이스), InMemory/File 구현
│   └── ui/          ConsoleApp (콘솔), gui/ (Swing 화면: GuiApp=main, AppRoot, 로그인/가입/영화목록/상세/예매/내역, SeatMapPanel, 포스터 생성)
├── docs/            UML 클래스 다이어그램(uml_domain.png, uml_policy.png), 테스트 실행 결과(test_result.txt)
├── posters/         (선택) 실제 포스터 이미지를 넣는 폴더
├── test/cinema/SelfTest.java   외부 라이브러리 없이 실행하는 기능 테스트
├── run.sh / run.bat  컴파일 + GUI 실행을 한 번에
├── 02즈_최종발표자료.pdf
└── README.md
```

## 5. 실행 방법
```bash
# 컴파일
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name '*.java')

# GUI 실행 (기본)
java -Dfile.encoding=UTF-8 -cp out cinema.ui.gui.GuiApp

# 콘솔 버전 실행
java -Dfile.encoding=UTF-8 -cp out cinema.ui.ConsoleApp

# 기능 테스트 실행
java -Dfile.encoding=UTF-8 -cp out cinema.SelfTest
```
Windows PowerShell: `javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src,test).FullName`

반드시 `02즈` 폴더 안에서 실행해야 합니다. (`run.sh` / `run.bat`으로 컴파일+실행을 한 번에 할 수 있음)

- 회원 정보는 `~/.cinema-reservation/users.txt`에 저장되어 재실행해도 유지됩니다. 예매 내역은 프로그램을 끄면 초기화됩니다.
- 포스터: 기본은 코드로 그린 자동 생성 포스터입니다. 실제 이미지를 쓰려면 `posters/space.png`, `chase`, `moon`, `sea`, `summer`, `mask` 이름(png/jpg)으로 넣으면 자동으로 우선 적용됩니다.

콘솔 사용 흐름 예: `4`(예약하기) → 상영 번호 → 이름 → 좌석 수 → 좌석 번호(예: A1)와 나이 입력 → 영수증 출력.

## 6. OOP 적용 내용

### 은닉성 (캡슐화)
| 클래스 | 적용 | 이유 |
|---|---|---|
| `Seat` | `reserved`를 private으로 두고 `reserve()`/`release()`로만 변경. 이미 예약된 좌석이면 `reserve()`가 예외 발생 | 중복 예약 방지 규칙이 좌석 객체 안에서 항상 지켜지도록 |
| `Reservation` | 취소 시 `cancel()`이 자신의 좌석을 직접 해제, 티켓 목록은 불변 리스트로 반환 | 외부에서 상태를 임의로 바꾸지 못하게 |
| `Ticket`, `Movie` | 모든 필드 final(불변) | 한번 확정된 가격/영화 정보 변조 방지 |

### 상속성
- `Seat` ← `StandardSeat`, `PremiumSeat`, `VipSeat`: 좌석 번호·예약 상태 관리 공통 로직 재사용
- `Screen` ← `NormalScreen`, `ImaxScreen`, `FourDxScreen`: 크기·좌석 생성 공통 로직 재사용 (`createSeatMap()` 템플릿 메소드)
- `RateDiscountPolicy` ← `ChildDiscount`, `TeenDiscount`, `SeniorDiscount`: 정률 할인 계산 공통화
- `CinemaException` ← 8개 업무 예외 (한 번에 catch 가능)

### 다형성
- `Seat[][]`을 `Seat` 타입으로 다루면서 `getSurcharge()`, `getTypeName()`, `getSymbol()`이 실제 좌석 종류에 따라 다르게 동작 (메소드 오버라이딩)
- `PriceCalculator`는 `List<DiscountPolicy>`를 순회하며 구체 클래스를 모른 채 `isApplicable()`/`apply()` 호출
- `ReservationService`는 `RefundPolicy` 인터페이스 타입으로 환불 계산
- `Screen.getBasePrice()`가 상영관마다 다른 값을 반환

### 추상성
- 추상 클래스: `Seat`, `Screen`, `RateDiscountPolicy`
- 인터페이스: `DiscountPolicy`(할인 규약), `RefundPolicy`(환불 규약), `UserRepository`(회원 저장 규약)
- 이유: "좌석/상영관/할인/환불은 이런 일을 할 수 있어야 한다"는 규약만 정하고 세부 규칙은 하위 클래스에 위임

### 회원/GUI 설계
- `UserService`: 입력 검증·중복 확인·인증 담당. 저장 방식은 `UserRepository` 인터페이스에만 의존(DIP) → `InMemoryUserRepository`(테스트) / `FileUserRepository`(상속, 파일 저장)
- `User`: 비밀번호 해시를 private으로 숨기고 `checkPassword()`로만 확인 (은닉성)
- `PosterTheme`: enum 상수마다 `paintScene()`을 다르게 구현해 영화별 포스터를 생성 (다형성)
- `SeatMapPanel`은 클릭 사실만 `Listener`로 알리고, 선택 규칙은 `BookingPanel`이 정함. 요금·예약 확정은 기존 `ReservationService`를 그대로 재사용 → 콘솔/GUI가 같은 업무 코드를 공유

### 확장 방법 (코드 수정 질문 대비)
| 추가하고 싶은 것 | 수정/추가할 곳 |
|---|---|
| 새 좌석 등급(커플석 등) | `Seat` 상속 클래스 추가 + 상영관의 `createSeat()`에서 사용 |
| 새 상영관 종류(스크린X 등) | `Screen` 상속 클래스 추가 (`ConsoleApp`/`CinemaCatalog`에서 생성만) |
| 새 할인(통신사, 심야 등) | `DiscountPolicy` 구현 클래스 추가 후 `ConsoleApp.main`의 목록에 등록 (`PriceCalculator` 수정 불필요) |
| 환불 규칙 변경 | `RefundPolicy` 구현 클래스 교체 (`ReservationService` 수정 불필요) |

### SOLID 관점
- **S**: UI(`ConsoleApp`) / 업무 흐름(`ReservationService`) / 요금(`PriceCalculator`) / 환불(`RefundPolicy`) / 좌석 상태(`Seat`)로 책임 분리
- **O**: 할인·환불·좌석·상영관 추가 시 기존 코드 수정 없이 확장
- **L**: 어떤 `Seat`/`Screen`/`DiscountPolicy` 하위 타입으로 바꿔도 호출 코드가 그대로 동작
- **D**: `ReservationService`가 구체 클래스가 아닌 `RefundPolicy`, `PriceCalculator`(→ `DiscountPolicy`)에 의존, 시계도 `Supplier<LocalDateTime>`으로 주입해 테스트 가능

## 7. 클래스 다이어그램
이미지 버전: `docs/uml_domain.png`(도메인), `docs/uml_policy.png`(정책·서비스·회원·화면)

```mermaid
classDiagram
    class Seat { <<abstract>> -reserved: boolean +reserve() +release() +getSurcharge()* +getTypeName()* +getSymbol()* }
    Seat <|-- StandardSeat
    Seat <|-- PremiumSeat
    Seat <|-- VipSeat

    class Screen { <<abstract>> +createSeatMap() #createSeat()* +getBasePrice()* }
    Screen <|-- NormalScreen
    Screen <|-- ImaxScreen
    Screen <|-- FourDxScreen

    class DiscountPolicy { <<interface>> +isApplicable() +apply() +getName() }
    class RateDiscountPolicy { <<abstract>> -ratePercent +apply() }
    DiscountPolicy <|.. RateDiscountPolicy
    DiscountPolicy <|.. MorningDiscount
    DiscountPolicy <|.. NightDiscount
    RateDiscountPolicy <|-- ChildDiscount
    RateDiscountPolicy <|-- TeenDiscount
    RateDiscountPolicy <|-- SeniorDiscount

    class RefundPolicy { <<interface>> +calculateRefund() }
    RefundPolicy <|.. TimeBasedRefundPolicy

    PriceCalculator o-- DiscountPolicy
    ReservationService --> PriceCalculator
    ReservationService --> RefundPolicy
    ReservationService o-- Reservation
    Reservation *-- Ticket
    Ticket --> Seat
    Showtime --> Movie
    Showtime --> Screen
    Showtime *-- Seat
    Reservation --> Showtime
    UserService --> UserRepository
    UserRepository <|.. InMemoryUserRepository
    InMemoryUserRepository <|-- FileUserRepository
    GuiApp --> AppRoot
    AppRoot --> UserService
    AppRoot --> ReservationService
    ConsoleApp --> ReservationService
    ConsoleApp --> CinemaCatalog
    CinemaCatalog o-- Showtime
```

## 8. 예약 실행 흐름
`ConsoleApp.reserve()` → `ReservationService.reserve()`
→ (검증) 이름/좌석수/시작 전 여부 → 각 좌석마다 `Showtime.getSeat()`(좌석 유효성) → 중복·연령 확인 → `CustomerType.fromAge()` → `PriceCalculator.calculate()`(할인 정책 순회) → `Ticket` 생성
→ 전부 통과하면 `Seat.reserve()` 일괄 확정 → `Reservation` 저장 → 영수증 출력
(하나라도 실패하면 어떤 좌석도 잡지 않음)

## 9. 생성형 AI 활용
- **사용 도구**: Claude (Anthropic)
- **활용 수준**: 4단계 — 바이브코딩 중심으로 프로그램 대부분 구현
- **주요 프롬프트(요약)**
  1. 과제 조건을 첨부하고 "영화관 좌석 예약 및 요금 관리 시스템"을 만들어달라고 요청 → 콘솔 버전, README, 테스트 생성
  2. "GUI로 실행되게, 회원가입·로그인 추가, 영화 포스터, 첨부한 사진처럼 좌석 배치도" 요청 → Swing GUI, auth 패키지, 포스터 생성, 통로 있는 좌석 배치도 생성
- **AI가 생성한 것**: 설계 초안, 도메인·요금·회원·GUI 코드, SelfTest, README 초안, 발표자료 초안
- **확장 사례(AI에게 요청해 추가)**: 새 할인 정책 `NightDiscount`(21시 이후 시작 상영 −1,000원)를 `DiscountPolicy` 구현 클래스 1개 추가 + `GuiApp`/`ConsoleApp` 할인 목록 등록만으로 반영. `PriceCalculator`·`ReservationService`는 수정하지 않음(OCP 확인). 테스트 2개 추가: 아이디 대소문자 테스트 기대값을 실제 설계(소문자 정규화)에 맞게 수정, 어린이 예매 테스트가 15세 영화를 골라 실패 → 전체관람가 상영으로 고정
- **팀에서 검토·수정한 부분**
  - 두 팀원이 각자 AI로 만든 버전을 비교·검토해 최종 버전을 선정함
  - 생성 결과를 보고 GUI·회원가입/로그인·포스터·좌석 배치도 추가를 요청하고 방향을 수정함
  - UML 관계 표기 검토: `Showtime`–`Seat`를 집합(◇)에서 합성(◆)으로 수정 — 좌석은 `Showtime` 생성자에서 `screen.createSeatMap()`으로 만들어지고 그 회차에만 속하기 때문
  - 제출 형식(`Final-Project/A-Class/02즈`)에 맞게 폴더 구조·README 실행 경로 수정
- **팀에서 직접 결정한 내용**: 프로젝트 주제, 과제 조건(OOP 4대 원리·컬렉션·패키지) 적용 방침, GUI·회원 기능·포스터 추가 및 실제 영화관 좌석 배치도 형태를 참고 화면으로 지정. 클래스 구조(상속·인터페이스 설계)는 AI 제안을 팀이 검토하는 방식으로 결정

## 10. 기능 테스트 결과
`SelfTest` 38개 항목 전부 통과 (38 PASS / 0 FAIL) — 요금·예약·취소·환불·연령제한에 회원가입/로그인/중복/비밀번호 규칙/파일 저장 검증 추가

| 기능 | 결과 |
|---|---|
| 요금 계산 (성인/어린이/청소년/경로/조조/IMAX VIP 조합) | 정상 |
| 같은 좌석 중복 예약 거부 | 정상 |
| 연령 제한 영화 미성년 예약 거부 | 정상 |
| 존재하지 않는 좌석, 형식 오류 좌석 거부 | 정상 |
| 다중 좌석 중 일부 실패 시 전체 롤백 | 정상 |
| 취소 후 좌석 해제, 환불 100% / 50% / 취소 불가 | 정상 |
| 이미 취소된 예약·없는 예약 번호 처리 | 정상 |
| 이미 시작한 상영 예약 거부 | 정상 |
| 회원가입·로그인·중복 아이디·잘못된 비밀번호·파일 저장 후 재로그인 | 정상 |
| GUI 화면(로그인~예매~내역) 가상 화면에서 렌더링 확인 | 정상 |
| 콘솔 시나리오(예약→조회→중복 시도 오류 메시지) | 정상 |

**오류 수정 내용**
| 증상 | 원인 | 조치 |
|---|---|---|
| 아이디 대문자 테스트 실패 | 테스트 기대값이 "소문자로 저장" 설계와 달랐음 | 설계에 맞게 기대값 수정 |
| 어린이 예매 테스트 실패 | 테스트가 15세 영화를 골라 연령 제한에 걸림 | 전체관람가 상영으로 고정 |

## 11. 객체지향 설계 개선 내용
| 구분 | 초기 설계 | 최종 설계 | 이유 |
|---|---|---|---|
| 화면 | 콘솔 전용 | 콘솔 + Swing GUI가 같은 ReservationService 공유 | 업무 코드와 화면 분리(SRP) — GUI 추가 시 도메인 코드 수정 없음 |
| 회원 저장 | 회원 기능 없음 | UserRepository 인터페이스 + InMemory/File 구현 | 저장 방식 교체 가능(DIP), 테스트는 메모리 저장소로 |
| 할인 추가 | (할인 정책 4종) | `NightDiscount` 클래스 1개 추가 + 목록 등록 | 기존 요금 계산 코드 수정 없이 확장 가능함을 확인 (OCP) |
| 좌석 배치 | 통로 없는 단순 격자 | Screen이 통로 위치(aisleAfterCols)를 가짐 | 배치 정보는 상영관의 책임 — 상영관마다 통로 구성이 다를 수 있음 |

- 변경 이력은 수업 노션 `팀02즈` 페이지의 주차별 진행 기록에서 확인할 수 있다.

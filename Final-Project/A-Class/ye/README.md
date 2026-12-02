# 🎬 한성 시네마 – 영화관 좌석 예약 및 요금 관리 시스템

## 1. 프로젝트 개요

| 항목 | 내용 |
|---|---|
| 프로젝트명 | 한성 시네마 – 영화관 좌석 예약 및 요금 관리 시스템 |
| 개발 목적 | 영화 선택·좌석 예약·요금 계산을 객체지향 원리(은닉성·상속성·다형성·추상성)로 설계하고, 실제 동작하는 GUI 프로그램으로 구현 |
| 구현 형태 | Java Swing GUI (데스크톱) |

### 주요 기능
1. **좌석 예매**: 상영 회차 선택 → 좌석 배치도에서 좌석 클릭 → 인원(성인/청소년/경로/대학생) 입력 → 요금 확인 → 예매
2. **요금 계산**: 좌석 등급 + 상영 형태 + 시간대 할인 + 관객 유형 할인을 단계별로 적용하고 계산 과정을 화면에 표시
3. **예매 조회·취소**: 예약번호로 조회, 취소하면 좌석이 다시 빈자리로 돌아감
4. **매출 통계**: 총 매출, 영화별 매출·판매 매수, 관객 유형별 판매 매수
5. **관리자 기능**: 영화 등록, 상영 회차 등록
6. **파일 저장**: 프로그램을 껐다 켜도 영화·회차·예약 정보 유지

### 요금 정책
| 단계 | 구분 | 내용 |
|---|---|---|
| ① 좌석 기본 요금 | 일반석 / 프리미엄석(일반관 E·F열) / VIP석(VIP관 E·F열) / 커플석(H열) | 12,000 / 15,000 / 20,000 / 14,000원 |
| ② 상영 형태 추가 요금 | 2D / 3D / IMAX | +0 / +3,000 / +5,000원 |
| ③ 시간대 할인 | 조조(10시 이전) / 점심(12~14시) / 심야(22시 이후) | −4,000 / −1,000 / −2,000원 |
| ④ 관객 유형 할인 | 성인 / 청소년 / 경로 / 대학생 | 없음 / 20% / −5,000원 / 15% |

※ 청소년은 19세 관람가 영화를 예매할 수 없습니다.

---

## 2. 팀 구성

| 이름 | 역할 |
|---|---|
| 이예진 (팀장, GitHub 커밋명: user1) | 모델·요금 정책(`model`, `model/seat`, `model/layout`, `policy`) 검토, 설계 개선 과제 A(좌석 배치 `SeatLayout` 분리, VIP석·VIP관 추가) |
| 최수연 (GitHub: choisuyeon7090-hue) | 서비스·저장·화면(`service`, `repository`, `ui`, `Main`) 검토, 점심 할인(`LunchDiscount`) 추가, 자정을 넘기는 회차 겹침 버그 수정(브랜치·Pull Request) |

**공동 개발 GitHub 저장소**: https://github.com/shadowcipher33-source/cinema-reservation

---

## 3. 개발 환경

| 항목 | 내용 |
|---|---|
| 언어 | Java 17 이상 |
| 개발 도구 | IntelliJ IDEA |
| GUI | Java Swing (JDK 기본 포함) |
| 외부 라이브러리 | 없음 |

---

## 4. 프로젝트 폴더 구조

```
cinema-reservation/
├── README.md
├── docs/
│   ├── class-diagram.md           클래스 다이어그램 (Mermaid)
│   └── AI_LOG.md                  생성형 AI 활용 기록
└── src/
    └── cinema/
        ├── Main.java                  프로그램 시작점, 객체 생성·연결
        ├── exception/
        │   └── CinemaException.java   업무 규칙 위반 예외
        ├── model/                     도메인 객체 (데이터 + 자기 상태 관리)
        │   ├── Movie.java             영화
        │   ├── ScreenType.java        상영 형태(2D/3D/IMAX) enum
        │   ├── Screening.java         상영 회차
        │   ├── SeatMap.java           회차별 좌석 배치도
        │   ├── Ticket.java            표 1장
        │   ├── Reservation.java       예약 1건
        │   ├── layout/                좌석 배치 규칙
        │   │   ├── SeatLayout.java    배치 규칙 인터페이스
        │   │   ├── StandardLayout.java 일반관 배치
        │   │   └── VipLayout.java     VIP관 배치
        │   └── seat/
        │       ├── Seat.java          좌석 추상 클래스
        │       ├── NormalSeat.java
        │       ├── PremiumSeat.java
        │       ├── CoupleSeat.java
        │       └── VipSeat.java
        ├── policy/                    요금 정책
        │   ├── AudienceType.java      관객 유형 인터페이스
        │   ├── Adult.java / Youth.java / Senior.java / Student.java
        │   ├── TimeDiscountPolicy.java 시간대 할인 인터페이스
        │   ├── MorningDiscount.java / LunchDiscount.java / LateNightDiscount.java
        │   └── PriceCalculator.java   요금 계산기
        ├── repository/                데이터 보관·저장
        │   ├── CinemaData.java        전체 데이터 보관함
        │   ├── DataStore.java         저장 방식 인터페이스
        │   ├── FileDataStore.java     파일 저장 (직렬화)
        │   ├── MemoryDataStore.java   메모리 저장 (테스트용)
        │   └── SampleData.java        초기 예시 데이터
        ├── service/                   기능 흐름 담당
        │   ├── CinemaService.java     영화·회차 관리
        │   ├── ReservationService.java 예매·조회·취소
        │   └── SalesService.java      매출 통계 (Stream)
        ├── ui/                        Swing 화면
        │   ├── Refreshable.java       화면 새로고침 인터페이스
        │   ├── MainFrame.java         메인 창(헤더 + 탭 전환)
        │   ├── ReservationPanel.java  예매 화면
        │   ├── LookupPanel.java       조회·취소 화면
        │   ├── SalesPanel.java        매출 통계 화면
        │   ├── AdminPanel.java        관리자 화면
        │   └── design/                화면 디자인 (Apple 스타일)
        │       ├── Theme.java         색·글꼴·공통 스타일
        │       ├── RoundButton.java   둥근 버튼 (JButton 상속)
        │       ├── CardPanel.java     흰색 둥근 카드
        │       ├── SegmentedControl.java 탭 전환 버튼
        │       ├── Stepper.java       인원 조절 (− 0 +)
        │       ├── ScreenView.java    휜 스크린 표시
        │       ├── BarView.java       통계 막대
        │       ├── RoundBorder.java   둥근 입력칸 테두리
        │       ├── FlatComboBoxUI.java 드롭다운 모양
        │       └── ThinScrollBarUI.java 얇은 스크롤바
        └── test/
            └── FeatureTest.java       기능 테스트 (콘솔)
```

---

## 5. 실행 방법

### IntelliJ IDEA
1. `File > New > Project` → Language: **Java**, Build system: **IntelliJ**, JDK: **17 이상**
2. 프로젝트의 `src` 폴더에 이 저장소의 `src/cinema` 폴더를 통째로 복사
3. `src/cinema/Main.java`를 열고 `main()` 옆 ▶ 버튼 클릭
4. 기능 테스트: `src/cinema/test/FeatureTest.java`의 `main()` 실행

### 명령줄
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out cinema.Main               # 프로그램 실행
java -cp out cinema.test.FeatureTest   # 기능 테스트
```

### 참고
- 처음 실행하면 예시 영화 4편, 상영 회차 5개가 자동으로 만들어지고 사용자 홈 폴더의 `cinema-data.dat` 파일에 저장됩니다.
  (Windows: `C:\Users\사용자이름\cinema-data.dat`, Mac: `/Users/사용자이름/cinema-data.dat`)
- 데이터를 처음 상태로 되돌리려면 프로그램을 끄고 `cinema-data.dat` 파일을 삭제한 뒤 다시 실행합니다.

---

## 6. OOP 적용 내용

### 은닉성 (캡슐화)
| 클래스 | 적용 내용 | 설계 이유 |
|---|---|---|
| `Seat` | `reserved` 필드를 private으로 두고 `setReserved()` 대신 `reserve()`/`cancel()`만 제공 | 이미 예약된 좌석을 다시 예약하는 등 잘못된 상태 변경을 메소드 안에서 막기 위해 |
| `Reservation` | `getTickets()`가 읽기 전용 리스트 반환, 생성자에서 리스트 복사 | 예약이 끝난 뒤 밖에서 표를 추가·삭제하지 못하게 |
| `CinemaData` | 리스트를 직접 내주지 않고 `addMovie()`, `removeReservation()` 등 메소드로만 변경 | 데이터 변경 경로를 한곳으로 모으기 위해 |
| `Movie` | 모든 필드 `private final`, 생성자에서 값 검사 | 잘못된 영화(제목 없음, 0분)가 만들어지지 않게 |

### 상속성
| 부모 | 자식 | 설계 이유 |
|---|---|---|
| `Seat` | `NormalSeat`, `PremiumSeat`, `CoupleSeat`, `VipSeat` | 행·번호·예약 상태와 예약/취소 기능은 모든 좌석이 같으므로 부모에서 한 번만 구현하고, 자식은 요금과 이름만 정의 |
| `JPanel` | `ReservationPanel` 등 4개 화면 | Swing 화면 기능을 재사용 |
| `JButton` | `RoundButton` | 클릭 처리는 부모 기능을 그대로 쓰고, 그리는 방법(`paintComponent`)만 오버라이딩해 둥근 모양으로 변경 |

### 다형성
| 위치 | 내용 |
|---|---|
| `PriceCalculator.compute()` | `Seat` 타입으로 `getBasePrice()` 호출 → 실제 좌석 종류에 맞는 요금 |
| `PriceCalculator.compute()` | `AudienceType` 타입으로 `applyDiscount()` 호출 → 성인(그대로)·청소년·대학생(비율)·경로(정액)가 서로 다른 방식으로 할인 |
| `SeatMap` 생성자 | `SeatLayout` 타입으로 `createSeat()` 호출 → 일반관·VIP관이 서로 다른 좌석 배치를 만듦 |
| `ReservationPanel` | `List<AudienceType>`을 받아 유형 수만큼 인원 조절기를 만듦 → 화면은 구체적인 관객 클래스를 모름 |
| `PriceCalculator.compute()` | `List<TimeDiscountPolicy>`를 돌며 해당하는 할인만 적용 |
| `ReservationService.validate()` | `audience.canWatch(movie)` → 청소년만 19세 영화 제한 |
| `SeatMap` | `Seat[][]` 배열에 네 종류 좌석이 섞여 저장 |
| `MainFrame` | `List<Refreshable>`로 탭 종류와 상관없이 `refresh()` 호출 |
| `Main` / `FeatureTest` | `DataStore` 타입에 `FileDataStore` 또는 `MemoryDataStore`를 넣어 사용 |

### 추상성
| 대상 | 종류 | 설계 이유 |
|---|---|---|
| `Seat` | 추상 클래스 | 좌석은 공통 데이터·기능이 있는 is-a 관계이므로 추상 클래스. "그냥 좌석"은 없으므로 객체 생성을 막음 |
| `AudienceType` | 인터페이스 | 관객 유형끼리 공유할 데이터는 없고 "할인한다, 관람 가능 여부를 판단한다"는 약속만 필요 |
| `TimeDiscountPolicy` | 인터페이스 | 새 시간대 할인을 클래스 추가만으로 확장하기 위해 |
| `SeatLayout` | 인터페이스 | 상영관마다 다른 좌석 배치를 SeatMap 수정 없이 추가하기 위해 |
| `DataStore` | 인터페이스 | 저장 방식(파일/메모리)을 바꿔 끼우기 위해 |

### SOLID 원칙
- **단일 책임(SRP)**: 좌석 상태는 `Seat`, 가격은 `PriceCalculator`, 예매 흐름은 `ReservationService`, 통계는 `SalesService`, 화면은 `ui` 패키지
- **개방-폐쇄(OCP)**: 새 좌석/관객 유형/시간대 할인/좌석 배치를 추가해도 `PriceCalculator`, `SeatMap`, `ReservationPanel`은 수정하지 않음
- **리스코프 치환(LSP)**: `Seat` 자리에 어떤 자식 좌석을 넣어도 예약·취소·요금 계산이 똑같이 동작
- **인터페이스 분리(ISP)**: 관객 할인과 시간대 할인을 하나의 큰 인터페이스로 합치지 않고 따로 분리
- **의존 역전(DIP)**: 서비스는 `FileDataStore`가 아닌 `DataStore` 인터페이스에 의존, 실제 객체는 `Main`에서 넣어줌

---

## 7. 생성형 AI 활용

| 항목 | 내용 |
|---|---|
| 사용 도구 | Claude (Anthropic) |
| 활용 수준 | 3단계 – 주요 기능과 클래스 구조 생성에 적극 활용 |
| 주요 활용 내용 | 클래스 구조 제안, 전체 코드 생성, 기능 테스트 코드 생성, 설계 개선(과제 A·B) 코드 작성 지원, 코드 설명 |
| 팀에서 직접 결정한 내용 | Swing GUI 형태, 요금 요소 4가지(좌석 등급·관객 유형·상영 형태·시간대), 부가 기능(조회·취소, 매출 통계, 관리자, 파일 저장) |
| AI 생성 코드 중 검토·수정한 부분 | 담당 폴더별로 코드를 읽고 실행 흐름·설계 이유를 `[검토]` 주석으로 정리, 오래된 주석 수정(`AudienceType` 유형 목록에 대학생 추가), 상영 시간 겹침 버그 발견·수정, 수정 후 매번 `FeatureTest` 전체 통과 확인, 직렬화 클래스에 `serialVersionUID`를 고정해 클래스 수정 후에도 저장 파일이 초기화되지 않도록 개선 |

상세 활용 내역(날짜·작성자·검토 내용)은 [`docs/AI_LOG.md`](docs/AI_LOG.md)에 기록했습니다.

---

## 8. 기능 테스트 결과

`FeatureTest` 실행 결과: **37개 항목 모두 통과**

| 구분 | 테스트 내용 | 결과 |
|---|---|---|
| 요금 계산 | 일반석 2D 성인 12,000원 / 프리미엄 IMAX 성인 20,000원 / 조조 청소년 6,400원 / 점심 성인 11,000원 / 대학생 10,200원 / 심야 커플석 경로 7,000원 | 통과 |
| 좌석 배치 | VIP관 E5는 VIP석, 일반관 E5는 프리미엄석 / VIP석 3D 성인 23,000원 | 통과 |
| 예매 | 예약번호 발급, 좌석 상태 변경, 합계 계산, 잔여 좌석 감소 | 통과 |
| 예외 처리 | 이미 예약된 좌석, 청소년 19세 영화, 좌석 수≠인원 수, 좌석 미선택, 없는 예약번호, 중복 reserve() | 통과 |
| 예외 처리 | 검사 실패 시 일부 좌석만 예약되지 않음 | 통과 |
| 조회·취소 | 소문자 예약번호 조회, 취소 후 좌석 복구, 취소 예약 조회 불가 | 통과 |
| 매출 통계 | 총 매출·판매 매수, 영화별 매출, 관객 유형별 매수 (취소분 제외) | 통과 |
| 관리자 | 영화·회차 등록, 중복 제목·0분 영화 거부, 같은 상영관 시간 겹침 거부, 자정을 넘기는 회차 겹침 거부, 다른 상영관은 같은 시간 허용 | 통과 |
| 파일 저장 | 저장 후 불러오기 시 예약·좌석 상태·예약번호 이어서 발급 | 통과 |

### 오류 수정 내용
| 문제 | 원인 | 수정 |
|---|---|---|
| 14:00(130분) 회차가 있는데 15:00 회차가 등록되어 상영 시간이 겹침 | 시작 시간이 **똑같은지만** 비교함 | `Screening.overlapsWith()`로 시작~종료 구간이 겹치는지 검사, 상영관이 다르면 허용 |
| 22:30 회차가 00:35까지 상영되는데 00:00 회차가 등록됨 | 자정을 넘기는 종료 시간을 계산하지 못함 (시간을 0시부터 몇 분째로만 비교) | 상대 회차를 하루(1440분) 앞뒤로 옮겨서도 겹치는지 검사 |
| 클래스에 필드를 추가하고 다시 실행하면 저장된 예약이 사라지고 예시 데이터로 초기화됨 | `serialVersionUID`를 지정하지 않아 클래스가 바뀌면 컴파일러가 버전 번호를 새로 계산 → 기존 파일을 읽지 못함 | `Serializable`을 구현한 클래스 15개에 `serialVersionUID = 1L` 고정. 필드 추가 후에도 기존 파일을 불러오는 것 확인 |

---

## 9. 객체지향 설계 개선 내용

| 초기 설계 | 최종 설계 | 변경 이유 |
|---|---|---|
| 좌석 배치 규칙이 `SeatMap.createSeat()` 안의 if문에 고정 | `SeatLayout` 인터페이스로 분리 (`StandardLayout`, `VipLayout`), `SeatMap`은 생성자에서 배치를 받음 | VIP석·VIP관을 추가할 때 `SeatMap`을 고치지 않기 위해 (OCP) |
| `ReservationPanel`이 `Adult`·`Youth`·`Senior`를 직접 생성, 인원 조절기 3개 고정 | `Main`에서 `List<AudienceType>`을 넘겨주고 화면은 목록만큼 조절기 생성 | 대학생 할인을 추가할 때 화면을 고치지 않고 `Main`에 한 줄만 추가하기 위해 (OCP, DIP) |
| 상영 시간 겹침을 `CinemaService`가 시작 시간 비교로만 판단 | 겹침 판단을 시간 정보를 가진 `Screening.overlapsWith()`로 이동 | 데이터를 가진 객체가 판단하도록 책임 배치 (정보 전문가), 버그 수정 |
| 화면이 Swing 기본 디자인 | `ui/design` 패키지로 디자인 분리 (`Theme`, `RoundButton` 등) | 화면 로직과 디자인 코드를 분리 (SRP) |

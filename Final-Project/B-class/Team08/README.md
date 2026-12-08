# 영화관 좌석 예약 및 결제 시스템

## 1. 프로젝트 개요
- 프로젝트명: 영화관 좌석 예약 및 결제 시스템 (cinema-seat)
- 개발 목적: 영화 선택부터 좌석 예약, 요금 계산, 결제·환불까지의 흐름을 구현하며 객체지향 4대 원리를 실제 설계에 적용한다.
- 구현 형태: 웹 애플리케이션 (Spring Boot + HTML/JavaScript)

### 주요 기능
- 영화: 목록, 제목·장르·관람등급 검색, 정렬(개봉일·평점·가나다), 상세 정보, 상영 회차 선택
- 좌석: 관람 인원(일반/청소년, 최대 8명) 선택, 좌석 배치도, 같은 행 연속 좌석 예약, 예약 취소
- 요금: 상영관 종류, 평일/주말, 조조/일반, 관람 유형, 좌석 추가요금에 따른 계산
- 결제: 카드·포인트 모의 결제, 예약 취소 시 자동 환불
- 예외 처리: 지난 회차, 청소년 관람불가, 중복 예약, 포인트 부족, 중복 결제

## 2. 팀 구성 및 역할 분담
| 이름 | 담당 파트 | 주요 작업 |
|---|---|---|
| 강수미 | 영화·상영 정보 | 영화 목록·검색(제목·장르·등급)·정렬·상세, 상영관(Theater) 계층과 상영 회차(Screening), 지난 회차·청소년 관람불가 예외 처리, 영화 선택 화면(movies.html), 좌석 파트와의 연결(ScreeningProvider), 최종 통합 제출 |
| 김아린 | 좌석 예약 | 좌석 배치도와 좌석 선택 화면, 관람 인원 선택, 좌석 선택 규칙(SeatSelectionPolicy), 예약·취소 흐름, 예약 상태 관리(Reservation), 영화·요금 파트와의 연결(인터페이스),전체 기능 통합 및 수정, 패키지 순환 의존 정리 |
| 김도연 | 요금 계산·결제 | 요금 계산·결제, 상영 조건별 요금표와 요금 계산(PriceCalculator), 결제·환불 흐름(PaymentService, Payment), 카드·포인트 결제수단(PaymentMethod), 요금·결제 API, 전체 기능 통합 및 GitHub 반영 |

## 3. 개발 환경
- 언어: Java 17
- 프레임워크: Spring Boot 3.3.5
- 빌드 도구: Gradle 8.14.3 (wrapper)
- 개발 도구: IntelliJ IDEA 2026.2.3
- 사용 라이브러리: spring-boot-starter-web, spring-boot-starter-test(JUnit 5)
- 데이터 저장: 메모리 저장소 (DB 없음, 서버를 다시 켜면 초기화)

## 4. 프로젝트 폴더 구조
```
src/main/java/com/team/cinema
├─ CinemaApplication.java      실행 시작점
├─ common                      여러 파트가 함께 쓰는 값 (TheaterType, AudienceType, FareSchedule)
├─ movie                       영화·상영 정보
│  ├─ controller               영화·회차 API
│  ├─ service                  검색, 회차 선택
│  ├─ domain                   Movie, Screening, Theater와 하위 클래스, 각종 enum
│  ├─ filter / sort            검색 조건, 정렬 기준
│  ├─ repository               영화·회차 저장, 샘플 데이터
│  └─ dto / exception
├─ seat                        좌석 예약
│  ├─ controller               좌석·예약 API
│  ├─ service                  예약·취소 흐름, ScreeningProvider, 규칙 등록
│  ├─ domain                   Seat, SeatMap, SeatHold, Reservation, Audience, Charge, 회차 인터페이스
│  ├─ policy                   좌석 선택 규칙
│  ├─ repository               예약 저장
│  └─ dto / exception
└─ payment                     요금·결제
   ├─ controller               요금 조회·결제 API
   ├─ service                  PriceCalculator, PaymentService, ReservationPaymentService
   ├─ method                   결제수단
   ├─ policy                   요금 조건 변환 (FareConditionResolver)
   ├─ domain                   Payment, FareBreakdown 등
   ├─ repository               결제 저장
   └─ config                   객체 등록
src/main/resources/static      movies.html(영화 선택), index.html(좌석 예약·결제)
src/test/java                  자동 테스트
```

### 패키지 의존 방향 (순환 의존 없음)
```
common  ←  seat  ←  movie
              ↑
          payment
```
- `common`: 여러 파트가 함께 쓰는 값. 다른 패키지에 의존하지 않는다.
- `seat`: 결제 파트의 클래스를 알지 못한다. 예약이 알아야 하는 결제 정보는 `seat.domain.Charge` 인터페이스로 받고, 결제 파트의 `Payment`가 이를 구현한다. (의존성 역전)
- `movie`, `payment`: `seat`, `common`만 사용하며 서로를 참조하지 않는다.
- `PackageDependencyTest`가 소스의 import를 읽어 이 방향을 지키는지 자동으로 검사한다.

## 5. 실행 방법
1. JDK 17을 설치한다.
2. IntelliJ에서 cinema-seat 폴더를 Gradle 프로젝트로 연다.
3. Gradle 새로고침 후 CinemaApplication을 실행한다.
4. 브라우저에서 http://localhost:8080 에 접속한다.

터미널(Windows PowerShell)에서 실행할 경우
```
.\gradlew.bat clean test
.\gradlew.bat bootRun
```
macOS/Linux는 `./gradlew clean test`, `./gradlew bootRun`

### API
| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | /api/movies | 영화 검색·정렬 |
| GET | /api/movies/{id} | 영화 상세 |
| GET | /api/movies/{id}/screenings | 상영 회차 목록 |
| GET | /api/movie-options | 검색 선택지 |
| GET | /api/screenings/{id} | 회차 선택 |
| GET | /api/screenings/{id}/seats | 좌석 배치도 |
| POST | /api/reservations | 좌석 예약 |
| GET | /api/reservations/{id} | 예약 조회 |
| DELETE | /api/reservations/{id} | 예약 취소 및 환불 |
| GET | /api/reservations/{id}/fare | 요금 조회 |
| POST | /api/reservations/{id}/payment | 결제 |

## 6. OOP 적용 내용

### 은닉성(캡슐화)
| 적용 클래스 | 내용 | 이유 |
|---|---|---|
| Seat | 상태는 private, reserve()/release()는 같은 패키지만 호출 | 외부에서 좌석 상태를 바꿔 이중 예약하는 것을 방지 |
| SeatHold | 좌석 해제 권한을 Reservation만 사용 | 예약 취소를 거치지 않은 좌석 해제 방지 |
| Reservation | 결제·취소 상태를 스스로 검사 | 중복 결제, 환불 누락 방지 |
| PointWallet | 잔액은 use()/restore()로만 변경 | 잔액이 음수가 되는 것을 방지 |

### 상속성
| 상위 → 하위 | 공통 기능 | 하위 클래스의 역할 |
|---|---|---|
| Seat → StandardSeat, PremiumSeat | 위치, 예약 상태 관리 | 추가요금, 좌석 종류 |
| Theater → NormalTheater, ReclinerTheater, DolbyAtmosTheater, FourDxTheater | 이름, 좌석 배치 생성 도우미 | 상영관 종류, 좌석 배치 |
| ValidatedPaymentMethod → CardPayment, PointPayment | 결제 금액 검사 | 수단별 승인·환불 |

### 다형성
| 호출하는 곳 | 호출 | 실제 동작 |
|---|---|---|
| PaymentService.pay / Payment.cancel | method.pay() / method.refund() | 카드와 포인트가 다르게 처리 |
| SeatMap.reserve | policy.validate() | 최대 좌석 수, 연속 좌석 규칙 |
| Reservation.getTotalSurcharge | seat.getSurcharge() | 일반석 0원, 프리미엄석 3,000원 |
| Screening 생성자 | theater.createSeatMap() | 상영관마다 다른 좌석 배치 |
| MovieSelectionService.search | filter.matches() | 제목, 장르, 등급 필터 |

### 추상성
| 추상 클래스·인터페이스 | 이유 |
|---|---|
| Seat, Theater, ValidatedPaymentMethod | 공통 기능은 두고 달라지는 부분만 하위 클래스가 구현 |
| PaymentMethod | 결제 코드가 결제수단 종류를 몰라도 되게 함 |
| SeatSelectionPolicy, MovieFilter | 새 규칙·필터를 구현 클래스로 추가 |
| ReservableScreening, BookedScreening, FareSchedule | 좌석·결제 파트가 Screening 대신 필요한 기능에만 의존 (DIP, ISP) |
| Charge | 예약이 결제 파트의 Payment 클래스를 몰라도 금액·환불을 다루게 함 (DIP, 순환 의존 제거) |
| ScreeningProvider, ReservationRepository, PaymentRepository, FareConditionResolver | 구현을 바꿔도 사용하는 쪽을 유지 |

## 7. 생성형 AI 활용
- 사용 도구: Claude ,chat gpt
- 활용 수준(0~4단계): 4단계
   - 0: 미사용 / 1: 개념·오류 확인 / 2: 일부 구현 / 3: 주요 기능과 구조 생성에 적극 활용 / 4: 바이브코딩 중심
- 주요 활용 내용: 설계 검토, 오류 분석, 코드 수정(결제수단, 예약 상태, 인터페이스 분리), 테스트 작성
- AI 생성 코드 중 팀에서 검토·수정한 부분

  - 상영관 데이터에 비해 요금 파트에 일반 2D 요금만 등록되어 있는 문제 확인 후, 리클라이너·돌비·4DX 상영관의 요금 적용함.

  - TheaterType, DayType, TimeType, AudienceType 간 순환 의존 문제 확인 후, 공통 Enum을 com.team.cinema.common 패키지로 분리함.

  - 예약 응답 DTO에서 결제 객체에 직접 접근하던 코드를 검토 후, Reservation의 getRefundedAmount()를 사용하도록 수정함.

  - 결제 취소 시 환불만 처리되고 예약 상태는 PAID로 남을 수 있는 문제를 확인 후, 예약 취소와 환불 처리가 함께 이루어지도록 수정함.

  - 팀원 간 코드 통합 과정에서 담당 파트 외의 코드도 검토하고, 패키지 구조와 의존 관계 및 테스트 코드를 함께 점검함.


- 팀에서 직접 결정한 객체지향 설계
   - 좌석·결제 파트는 Screening을 직접 참조하지 않고 인터페이스로 필요한 기능을 받는다.
   - Reservation이 결제 대기·결제 완료·취소 상태를 관리하도록 설계한다.
   - 예약 취소 시 결제 취소(환불)와 좌석 해제가 함께 처리되도록 한다.
   - 좌석 해제 권한을 Reservation 내부에서 관리하여 외부에서 임의로 좌석을 해제할 수 없도록 한다.
   - 카드 및 포인트 결제수단을 추가하고 결제수단별 기능을 분리한다.

## 8. 기능 테스트 결과
자동 테스트: 2026.12.08 / 87개 중 87개 통과 (`./gradlew clean test`)

| 테스트 클래스 | 개수 | 확인하는 내용 |
|---|---|---|
| ReservationServiceTest | 12 | 연속 좌석 예약, 중복 예약, 일부만 예약되지 않음, 최대 좌석 수, 지난 회차, 청소년 관람불가, 회차별 좌석 독립 |
| SeatTest | 3 | 좌석 상태 변경 규칙, 종류별 추가요금 |
| AudienceTest | 5 | 관람 인원 구성과 좌석 수 일치 검사 |
| PaymentIntegrationTest | 12 | 요금 계산, 카드·포인트 결제와 환불, 중복 결제, 상영 시작 후 결제·취소 불가 |
| PriceCalculatorTest | 40 | 요금표 40가지 조합(관람 유형 × 평일/주말 × 조조/일반 × 상영관 5종)의 금액 |
| MovieSelectionServiceTest | 14 | 영화 검색·정렬, 회차 선택, 예외 처리 |
| PackageDependencyTest | 1 | 패키지 의존 방향(순환 없음) |

| 기능 | 확인 내용 | 결과 |
|---|---|---|
| 영화 검색 | 제목·장르·등급 검색, 정렬 | V |
| 잘못된 영화 ID | 안내 메시지 | V |
| 지난 회차 선택 | 선택 불가 | V |
| 좌석 예약 | 인원 수만큼 연속 좌석 예약 | V |
| 청소년 관람불가 | 청소년 포함 시 예약 불가 | V |
| 요금 계산 | 상영 조건별 금액과 좌석 추가요금 | V |
| 카드 결제 | 결제 완료 | V |
| 포인트 결제 | 결제 완료 | V |
| 예약 취소 | 환불, 좌석 해제, 중복 취소 거절 | V |

### 오류 수정 내용
| 문제 | 수정 |
|---|---|
| 결제한 예약을 취소해도 결제가 남음 | 예약 취소 시 자동 환불 |
| 상영 시작 후에도 결제·취소 가능 | 상영 시작 여부 검사 |
| 외부에서 좌석을 해제해 이중 예약 가능 | 해제 권한을 SeatHold와 Reservation으로 제한 |
| 실행 시각에 따라 테스트 실패 | 회차 번호로 조회하도록 변경 |
| Gradle 9와 Spring Boot 3.3의 호환 문제 가능성 | Gradle 8.14.3으로 변경 |

## 9. 객체지향 설계 개선 내용
| 초기 설계 | 최종 설계 | 변경 이유 |
|---|---|---|
| 서비스의 Map이 예약과 결제를 연결 | Reservation이 Payment를 보유하고 상태 관리 | 환불 누락 방지, 책임 명확화 |
| 결제수단 구분 없음 | PaymentMethod 계층 도입 | 수단별 동작을 다형성으로 처리 |
| 좌석·결제 파트가 Screening 직접 참조 | 기능별 인터페이스 3개에 의존 | 결합도 감소 (DIP, ISP) |
| Screening이 요금 타입을 반환 | 주말·조조 여부만 제공, 변환은 결제 파트 | 영화 파트와 요금 규칙 분리 |
| 좌석표와 좌석 상태 변경이 외부에 공개 | 좌석표 은닉, SeatHold로만 해제 | 이중 예약 방지 |
| 영화·좌석·결제 패키지가 서로를 참조(순환 의존) | 공용 값(TheaterType, AudienceType, FareSchedule)을 common으로 이동, Reservation은 Payment 대신 Charge 인터페이스에 의존 | 한 파트의 변경이 다른 파트로 번지지 않게 함, PackageDependencyTest로 방향 고정 |

## 10. 한계 및 개선 방향

| 구분 | 이번 구현 범위 | 향후 확장 방향 |
|---|---|---|
| 관람 유형 | 일반·청소년 두 유형의 요금 규칙에 집중 | 인원을 Map<AudienceType, Integer>로 묶어 우대·경로 등 유형 확장 |
| 결제수단 | 동작이 다른 카드·포인트로 다형성 구조 구성 | ValidatedPaymentMethod를 상속해 간편결제 등 추가, 화면에 할부 선택 제공 |
| 포인트 | 회원 기능 없이 모의 지갑으로 차감·환불 흐름 구현 | 회원 도메인을 추가해 회원별 지갑 관리 |
| 예약 상태 | 결제 대기·완료·취소의 상태 전환 구현 | 결제 대기 시간 제한과 좌석 자동 해제, 예약번호로 결제 이어하기 |
| 데이터 저장 | 설계 검증을 위해 메모리 저장소 사용 | ReservationRepository, PaymentRepository의 DB 구현체로 교체 |

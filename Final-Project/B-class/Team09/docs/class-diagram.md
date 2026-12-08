# 클래스 다이어그램

최종 소스 코드 기준 UML 클래스 다이어그램이다. GitHub에서 이 파일을 열면 그림으로 표시된다 (Mermaid).
클래스가 120개가 넘어 한 장에 그리면 읽을 수 없으므로 영역별로 나눈다.
클래스 이름은 실제 코드와 같고, 멤버는 설명에 필요한 것만 이름으로 표시한다 (타입·매개변수 생략).

표기: `<|--` 상속, `<|..` 인터페이스 구현, `*--` 포함(구성), `o--` 집합, `-->` 연관(필드로 가짐), `..>` 의존(사용)
멤버 앞 기호: `+` public, `-` private, `#` protected, `~` package / 멤버 뒤 기호: `*` 추상 메서드, `$` 정적 멤버

## 0. 전체 계층 구조

```mermaid
flowchart TB
    subgraph UI["ui (Swing 화면)"]
        direction LR
        A["page/search<br/>A: 검색·항공권 선택"]
        B["page/passenger<br/>B: 승객·좌석"]
        C["page/payment<br/>C: 결제·예약 조회"]
        Base["BasePanel · MainFrame · BookingSession · Screen · PageRegistry · AppContext"]
    end
    subgraph SVC["service"]
        S["AuthService · FlightSearchService · BookingService · FareCalculator"]
    end
    subgraph DOM["domain · policy · payment"]
        D["Flight · Seat · Passenger · Itinerary · Booking<br/>CancellationPolicy · BaggagePolicy · PaymentMethod"]
    end
    subgraph REPO["repository · exception · util"]
        R["Repository 인터페이스 · AirlineException · AppClock · Formats"]
    end
    UI --> SVC --> DOM --> REPO
```

- 화면은 서비스를 호출하고, 서비스는 도메인 객체에게 규칙 판단을 맡긴다. 아래 계층은 위 계층(Swing)을 모른다.
- A·B·C 페이지는 서로를 참조하지 않고 `BookingSession`으로만 데이터를 주고받는다.

## 1. 회원 · 항공권 · 좌석 · 승객

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    class User {
        -username
        -password
        +checkPassword()
    }
    class PasswordHasher {
        +hash()
        +matches()
    }
    User ..> PasswordHasher

    class Flight {
        <<abstract>>
        -flightNumber
        -departureTime
        -seats
        +getAdultMinAge()*
        +getInfantFareRate()*
        +getCheckInOpenHours()*
        +requiresPassport()*
        +getCancellationPolicy()*
        +getBaggagePolicy()*
        +isBookable()
    }
    Flight <|-- DomesticFlight
    Flight <|-- InternationalFlight
    Flight --> Route
    Flight --> AircraftType
    Flight "1" *-- "1..*" Seat
    class Route {
        -origin
        -destination
        +isDomestic()
    }
    Route --> Airport

    class Seat {
        <<abstract>>
        -reserved
        +reserve()
        +release()
        +getCabin()*
        +getExtraFee()
        +checkOccupant()
    }
    Seat <|-- EconomySeat
    EconomySeat <|-- ExitRowSeat
    Seat <|-- BusinessSeat
    class ExitRowSeat {
        +MIN_AGE$
        +EXTRA_FEE$
        +getExtraFee()
        +checkOccupant()
    }

    class Passenger {
        <<abstract>>
        -lastName
        -firstName
        -birthDate
        +getType()*
        +getFareRate()*
        +validateAge()*
        +hasSameInfoAs()
    }
    Passenger <|-- AdultPassenger
    Passenger <|-- ChildPassenger
    Passenger <|-- InfantPassenger
    AdultPassenger -- InfantPassenger : 보호자
    class PassengerFactory {
        +create()$
    }
    PassengerFactory ..> Passenger
```

## 2. 여정 · 예약 · 결제 · 규정

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    class Itinerary {
        -outbound
        -inbound
        -cabin
        +oneWay()$
        +roundTrip()$
        +canPair()$
    }
    class Booking {
        -bookingCode
        -status
        +quoteCancellation()
        +cancel()
        +checkIn()
    }
    class BookingSegment {
        -checkedInAt
        +isCheckInOpen()
    }
    Booking --> Itinerary
    Booking "1" *-- "1..2" BookingSegment
    BookingSegment "1" *-- "1..*" Ticket
    Booking --> PaymentMethod

    class PaymentMethod {
        <<interface>>
        +getMaskedInfo()
        +pay()
        +getRefundGuide()
    }
    class AbstractPayment {
        <<abstract>>
        +pay()
        #validate()*
        #approvalPrefix()*
    }
    PaymentMethod <|.. AbstractPayment
    AbstractPayment <|-- CreditCardPayment
    AbstractPayment <|-- BankTransferPayment
    AbstractPayment <|-- SimplePayment

    class CancellationPolicy {
        <<interface>>
        +getFeeRate()
        +getFeeTable()
    }
    class TieredCancellationPolicy {
        <<abstract>>
        +getFeeRate()
        #tiers()*
    }
    CancellationPolicy <|.. TieredCancellationPolicy
    TieredCancellationPolicy <|-- DomesticCancellationPolicy
    TieredCancellationPolicy <|-- InternationalCancellationPolicy
    class BaggagePolicy {
        <<interface>>
        +calculateExtraFee()
    }
    BaggagePolicy <|.. DomesticBaggagePolicy
    BaggagePolicy <|.. InternationalBaggagePolicy
```

## 3. 서비스 · 저장소

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
    class AuthService {
        +signUp()
        +login()
    }
    class FlightSearchService {
        +search()
        +getAdultPrice()
        +findLowestAdultPrice()
    }
    class BookingService {
        +validatePassengers()
        +checkSeat()
        +quoteTotal()
        +createBooking()
        +cancel()
        +checkIn()
    }
    class FareCalculator {
        +calculate()
        ~lastMinuteDiscountRate()$
    }
    FlightSearchService --> FareCalculator
    BookingService --> FareCalculator
    FlightSearchService ..> SearchResult
    AuthService --> UserRepository
    FlightSearchService --> FlightRepository
    BookingService --> BookingRepository
    class UserRepository {
        <<interface>>
    }
    class FlightRepository {
        <<interface>>
    }
    class BookingRepository {
        <<interface>>
    }
    UserRepository <|.. InMemoryUserRepository
    FlightRepository <|.. InMemoryFlightRepository
    BookingRepository <|.. InMemoryBookingRepository
    class AppFactory {
        +create()$
    }
    AppFactory ..> AppServices
    AppServices --> AuthService
    AppServices --> FlightSearchService
    AppServices --> BookingService
```

## 4. 화면 공통 (페이지 틀 · 세션 · 이동)

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    class AppContext {
        <<interface>>
        +getSession()
        +navigate()
    }
    class BasePanel {
        <<abstract>>
        +refresh()
        #onShow()*
        #showError()
    }
    class Screen {
        <<enumeration>>
        SEARCH
        FLIGHT_SELECT
        PASSENGER
        SEAT
        PAYMENT
        CONFIRMATION
        MY_BOOKINGS
        +check()
    }
    class BookingSession {
        +startSearch()
        +selectOutbound()
        +setPassengers()
        +assignSeat()
        +toRequest()
    }
    class PageRegistry {
        +create()$
    }
    AppContext <|.. MainFrame
    JFrame <|-- MainFrame
    MainFrame --> BookingSession
    MainFrame ..> PageRegistry
    MainFrame ..> Screen
    JPanel <|-- BasePanel
    BasePanel --> AppContext
    BasePanel <|-- SearchPage
    BasePanel <|-- FlightSelectPage
    BasePanel <|-- PassengerPage
    BasePanel <|-- SeatPage
    BasePanel <|-- PaymentPage
    BasePanel <|-- ConfirmationPage
    BasePanel <|-- MyBookingsPage
```

## 5. A 파트: 항공권 검색 · 항공권 선택 (`ui/page/search`)

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    class SearchPage {
        -departurePicker
        -returnPicker
        #onShow()
        -search()
    }
    class CalendarPicker {
        +setRange()
        +setAvailability()
        +getSelectedDate()
    }
    class CalendarMonth {
        +cells()$
    }
    class AgeCalculatorDialog {
        +show()$
    }
    class FlightSelectPage {
        #onShow()
        -filterAndSort()
        -goNext()
    }
    class TimeFilter {
        <<enumeration>>
        ALL
        DAWN
        MORNING
        AFTERNOON
        EVENING
        +matches()
    }
    class FlightSort {
        <<enumeration>>
        DEPARTURE
        PRICE_LOW
        PRICE_HIGH
        +comparator()*
    }
    SearchPage *-- CalendarPicker
    CalendarPicker ..> CalendarMonth
    SearchPage ..> AgeCalculatorDialog
    AgeCalculatorDialog ..> Route
    SearchPage ..> FareGuide
    FlightSelectPage ..> FareGuide
    FlightSelectPage ..> TimeFilter
    FlightSelectPage ..> FlightSort
    FlightSelectPage *-- FlightCardRenderer
```

## 6. B 파트: 승객 정보 · 좌석 선택 (`ui/page/passenger`)

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    class PassengerPage {
        -rows
        #onShow()
        -goNext()
    }
    class PassengerRow {
        +toPassenger()
        +fill()
    }
    PassengerPage *-- PassengerRow
    PassengerRow ..> PassengerFactory

    class SeatPage {
        #onShow()
        -handleSeatClick()
        -autoAssignAll()
    }
    class SegmentView {
        -seatMap
        +refresh()
    }
    class SeatMapPanel {
        -seatButtons
        +refresh()
    }
    class SeatButton {
        -seat
        +updateAppearance()
    }
    SeatPage *-- SegmentView
    SegmentView *-- SeatMapPanel
    SeatMapPanel *-- SeatButton
    JPanel <|-- SeatMapPanel
    JButton <|-- SeatButton
    SeatButton --> Seat
    SeatPage ..> BookingService : checkSeat()
```

## 7. C 파트: 결제 · 예약 완료 · 내 예약 (`ui/page/payment`)

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    class PaymentForm {
        <<interface>>
        +getTitle()
        +createPayment()
        +clear()
    }
    class AbstractPaymentForm {
        <<abstract>>
        #addField()
        #addSampleButton()
    }
    PaymentForm <|.. AbstractPaymentForm
    AbstractPaymentForm <|-- CardPaymentForm
    AbstractPaymentForm <|-- BankTransferForm
    AbstractPaymentForm <|-- SimplePaymentForm
    CardPaymentForm ..> CreditCardPayment
    BankTransferForm ..> BankTransferPayment
    SimplePaymentForm ..> SimplePayment

    class PaymentPage {
        -forms
        -selectedForm
        -pay()
        -recalculate()
    }
    PaymentPage o-- PaymentForm
    PaymentPage *-- BaggagePanel
    PaymentPage *-- PriceTablePanel
    PaymentPage ..> RefundPolicyDialog

    class SegmentActions {
        <<interface>>
        +create()
    }
    BookingSummaryPanel ..> SegmentActions
    ConfirmationPage ..> BookingSummaryPanel
    MyBookingsPage ..> BookingSummaryPanel
    MyBookingsPage *-- BookingListPanel
    MyBookingsPage ..> CancelQuoteDialog
    CancelQuoteDialog ..> CancellationPolicy
    RefundPolicyDialog ..> CancellationPolicy
```

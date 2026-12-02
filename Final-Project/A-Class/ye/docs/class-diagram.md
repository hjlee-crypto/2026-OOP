# 클래스 다이어그램

```mermaid
classDiagram
    direction LR

    class Seat {
        <<abstract>>
        -char row
        -int number
        -boolean reserved
        +reserve()
        +cancel()
        +getBasePrice() int*
        +getTypeName() String*
    }
    Seat <|-- NormalSeat
    Seat <|-- PremiumSeat
    Seat <|-- CoupleSeat
    Seat <|-- VipSeat

    class SeatLayout {
        <<interface>>
        +getName() String
        +createSeat(char row, int number) Seat
    }
    SeatLayout <|.. StandardLayout
    SeatLayout <|.. VipLayout

    class AudienceType {
        <<interface>>
        +getName() String
        +applyDiscount(int price) int
        +canWatch(Movie movie) boolean
    }
    AudienceType <|.. Adult
    AudienceType <|.. Youth
    AudienceType <|.. Senior
    AudienceType <|.. Student

    class TimeDiscountPolicy {
        <<interface>>
        +getName() String
        +isApplicable(LocalTime startTime) boolean
        +applyDiscount(int price) int
    }
    TimeDiscountPolicy <|.. MorningDiscount
    TimeDiscountPolicy <|.. LunchDiscount
    TimeDiscountPolicy <|.. LateNightDiscount

    class PriceCalculator {
        -List~TimeDiscountPolicy~ timePolicies
        +calculate(Screening, Seat, AudienceType) int
        +explain(Screening, Seat, AudienceType) String
    }
    PriceCalculator --> TimeDiscountPolicy
    PriceCalculator ..> Seat
    PriceCalculator ..> AudienceType

    class Movie {
        -String title
        -int ageLimit
        -int runningTime
    }
    class ScreenType {
        <<enumeration>>
        TWO_D
        THREE_D
        IMAX
        +getSurcharge() int
    }
    class Screening {
        -int id
        -LocalTime startTime
        -String hallName
        +overlapsWith(String, LocalTime, int) boolean
    }
    class SeatMap {
        -Seat[][] seats
        +findSeat(String code) Seat
        +countAvailable() long
    }
    Screening --> Movie
    Screening --> ScreenType
    Screening *-- SeatMap
    SeatMap *-- Seat
    SeatMap ..> SeatLayout

    class Ticket {
        -int price
    }
    class Reservation {
        -String id
        -List~Ticket~ tickets
        +getTotalPrice() int
        +toReceipt() String
    }
    Reservation --> Screening
    Reservation *-- Ticket
    Ticket --> Seat
    Ticket --> AudienceType

    class DataStore {
        <<interface>>
        +load() CinemaData
        +save(CinemaData data)
    }
    DataStore <|.. FileDataStore
    DataStore <|.. MemoryDataStore

    class CinemaData
    CinemaData o-- Movie
    CinemaData o-- Screening
    CinemaData o-- Reservation

    class ReservationService {
        +createTickets(Screening, List, List) List
        +reserve(Screening, List, List) Reservation
        +cancel(String id) Reservation
    }
    class CinemaService {
        +addMovie(String, int, int) Movie
        +addScreening(Movie, LocalTime, ScreenType, SeatLayout) Screening
    }
    class SalesService {
        +getTotalSales() int
        +getSalesByMovie() Map
    }
    ReservationService --> PriceCalculator
    ReservationService --> DataStore
    ReservationService --> CinemaData
    CinemaService --> DataStore
    CinemaService --> CinemaData
    SalesService --> CinemaData

    class Refreshable {
        <<interface>>
        +refresh()
    }
    Refreshable <|.. ReservationPanel
    Refreshable <|.. LookupPanel
    Refreshable <|.. SalesPanel
    Refreshable <|.. AdminPanel
    ReservationPanel --> ReservationService
    LookupPanel --> ReservationService
    SalesPanel --> SalesService
    AdminPanel --> CinemaService
```

## 관계 기호 읽는 법

| 기호 | 의미 | 예시 |
|---|---|---|
| `<\|--` | 상속 (extends) | NormalSeat → Seat |
| `<\|..` | 인터페이스 구현 (implements) | Youth → AudienceType |
| `*--` | 포함 (부모가 없어지면 같이 없어짐) | Screening이 SeatMap을 가짐 |
| `o--` | 보관 (목록으로 모아 둠) | CinemaData가 Movie 목록을 가짐 |
| `-->` | 필드로 참조 | Ticket이 Seat를 가리킴 |
| `..>` | 메소드 안에서만 사용 | PriceCalculator가 Seat의 요금을 읽음 |

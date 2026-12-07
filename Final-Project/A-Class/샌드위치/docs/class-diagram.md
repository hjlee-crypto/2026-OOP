# 클래스 다이어그램

영역별로 나눈 다이어그램입니다. 각 그림의 Mermaid 원본은 `docs/diagrams/*.mmd`, 발표자료용 이미지는 같은 폴더의 `*.png`입니다.
(GitHub에서는 아래 코드 블록이 그림으로 바로 보입니다.)

**표기법**: `<|--` 상속(extends) · `<|..` 구현(implements) · `*--` 합성(전체가 부분을 소유) · `o--` 집합(전체가 부분을 포함) · `-->` 연관(필드로 참조) · `..>` 의존(잠깐 사용·생성)

## 1. 메뉴와 재료

- `MenuItem` 인터페이스 하나로 단품 샌드위치·세트·사이드를 모두 다룹니다. 장바구니와 주문은 상품 종류를 몰라도 됩니다 (다형성).
- `SetMenu`는 `Sandwich`·`Drink`·`SetSideItem`을 품고, 가격 계산을 그 객체들에게 맡깁니다 (객체 간 협력).
- 재료 5종과 세트 사이드 3종은 각각 추상 클래스(`Ingredient`, `SetSideItem`)를 상속합니다.
- 썹픽은 `SandwichMenu`가 메뉴별로 알고 있습니다.

![메뉴](diagrams/1-menu.png)

```mermaid
classDiagram
    direction TB

    class MenuItem {
        <<interface>>
        +getName() String
        +getPrice() int
        +getDetailLines() List
        +getTicketLines() List
        +validate() void
    }

    class Sandwich {
        -SandwichMenu menu
        -SandwichSize size
        -Map selections
        -Map allOptions
        -boolean toasted
        +addIngredient(Ingredient) void
        +clearIngredients(IngredientType) void
        +isRecommended(Ingredient) boolean
        +getExcludedIngredients(IngredientType) List
        +validate(IngredientType) void
    }

    class SetMenu {
        -Sandwich sandwich
        -Drink drink
        -SetSideItem side
        +getSetType() SetType
        +getSetUpcharge() int
        +getSavedAmount() int
    }

    class SideItem {
        <<abstract>>
        -String name
        -int price
        +getCategoryLabel()* String
    }
    class Drink {
        +int CAN_SET_EXTRA$
        -boolean can
        +isCan() boolean
        +getSetExtra() int
    }
    class SetSideItem {
        <<abstract>>
        +getSetType()* SetType
    }
    class Cookie
    class WedgePotato
    class Chips

    class SetType {
        <<enumeration>>
        COOKIE
        WEDGE
        CHIPS
        +getUpcharge() int
    }

    class SandwichMenu {
        -String name
        -List fillings
        -int price15
        -int price30
        -Map recommendations
        +recommend(IngredientType, String...) SandwichMenu
        +isRecommended(Ingredient) boolean
        +getPrice(SandwichSize) int
    }

    class Ingredient {
        <<abstract>>
        -String name
        -int extraPrice
        +getType()* IngredientType
        +getExtraPrice() int
    }
    class Bread
    class Cheese
    class Topping
    class Vegetable
    class Sauce

    class IngredientType {
        <<enumeration>>
        BREAD
        CHEESE
        TOPPING
        VEGETABLE
        SAUCE
        +getMaxCount() int
        +isRequired() boolean
    }

    class SandwichSize {
        <<enumeration>>
        CM15
        CM30
    }

    MenuItem <|.. Sandwich
    MenuItem <|.. SetMenu
    MenuItem <|.. SideItem
    SideItem <|-- Drink
    SideItem <|-- SetSideItem
    SetSideItem <|-- Cookie
    SetSideItem <|-- WedgePotato
    SetSideItem <|-- Chips

    SetMenu o-- "1" Sandwich
    SetMenu o-- "1" Drink
    SetMenu o-- "1" SetSideItem
    SetSideItem ..> SetType

    Sandwich --> "1" SandwichMenu
    Sandwich --> SandwichSize
    Sandwich o-- "*" Ingredient

    Ingredient <|-- Bread
    Ingredient <|-- Cheese
    Ingredient <|-- Topping
    Ingredient <|-- Vegetable
    Ingredient <|-- Sauce
    Ingredient ..> IngredientType
```

## 2. 장바구니와 주문

- `Order`는 금액 정보를 생성 시점에 확정하고, 상태 변경은 현재 `OrderState` 객체에게 맡깁니다 (State 패턴).
- `AbstractOrderState`가 모든 전이를 "불가"로 기본 구현하고, 각 상태는 허용되는 전이만 오버라이딩합니다.

![주문](diagrams/2-order.png)

```mermaid
classDiagram
    direction TB

    class Cart {
        -List~MenuItem~ items
        +add(MenuItem) void
        +remove(int) MenuItem
        +getTotalPrice() int
    }

    class Order {
        -int id
        -Customer customer
        -List~MenuItem~ items
        -int totalPrice
        -int discountAmount
        -int usedPoints
        -int paidAmount
        -DiningOption diningOption
        -Coupon coupon
        -OrderState state
        +startPreparing() void
        +complete() void
        +cancel() void
        +isOwnedBy(Customer) boolean
    }

    class DiningOption {
        <<enumeration>>
        DINE_IN
        TAKE_OUT
    }

    class OrderState {
        <<interface>>
        +getName() String
        +startPreparing() OrderState
        +complete() OrderState
        +cancel() OrderState
        +isFinished() boolean
    }

    class AbstractOrderState {
        <<abstract>>
        +startPreparing() OrderState
        +complete() OrderState
        +cancel() OrderState
    }

    class ReceivedState {
        +startPreparing() OrderState
        +cancel() OrderState
    }
    class PreparingState {
        +complete() OrderState
    }
    class CompletedState {
        +isFinished() boolean
    }
    class CancelledState {
        +isFinished() boolean
    }

    class MenuItem {
        <<interface>>
    }
    class Customer
    class Coupon
    class DiscountPolicy {
        <<interface>>
    }
    class PaymentMethod {
        <<interface>>
    }

    Cart o-- "*" MenuItem
    Order o-- "1..*" MenuItem
    Order --> "1" Customer
    Order --> DiningOption
    Order --> "0..1" Coupon
    Order --> "1" DiscountPolicy
    Order --> "1" PaymentMethod
    Order *-- "1" OrderState : 현재 상태에게 위임

    OrderState <|.. AbstractOrderState
    AbstractOrderState <|-- ReceivedState
    AbstractOrderState <|-- PreparingState
    AbstractOrderState <|-- CompletedState
    AbstractOrderState <|-- CancelledState
```

## 3. 주문 상태 흐름

![주문 상태](diagrams/3-order-state.png)

```mermaid
stateDiagram-v2
    direction LR
    [*] --> 접수 : 결제 완료 (OrderService.placeOrder)
    접수 --> 제조중 : 매장 startPreparing()
    접수 --> 취소 : 고객 cancel() / 결제·포인트·쿠폰 환불
    제조중 --> 완료 : 매장 complete() / 포인트 적립
    완료 --> [*]
    취소 --> [*]

    note right of 제조중
        cancel() 호출 시
        InvalidOrderStateException
    end note
```

## 4. 사용자 · 할인 · 결제

- `Customer`는 회원·비회원 공통 계약을 정한 추상 클래스이고, `Member`(회원)와 `Guest`(비회원)가 각자 방식으로 지킵니다. 쿠폰 지급은 `Member`에만 있습니다 (LSP, [SOLID 검토](solid-review.md) 참고).
- `User.accept(UserVisitor)`로 사용자 종류별 처리를 하므로, 도메인이 화면을 알 필요가 없습니다 (Visitor 패턴).
- 쿠폰 사용 여부는 `Coupon`, 할인 계산은 `DiscountPolicy`가 맡습니다 (책임 분리).
- 충전은 `Rechargeable`로 분리해서 카드는 충전 기능을 구현하지 않아도 됩니다 (인터페이스 분리 원칙).

![사용자·할인·결제](diagrams/4-user-discount-payment.png)

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -String id
        -String name
        +getRoleLabel()* String
        +accept(UserVisitor~R~)* R
    }

    class Customer {
        <<abstract>>
        -List~PaymentMethod~ paymentMethods
        +isMember()* boolean
        +getGrade()* MembershipGrade
        +canUsePoints()* boolean
        +usePoints(int)* void
        +refundPoints(int)* void
        +earnPoints(int)* int
        +getUsableCoupons()* List
        +ownsCoupon(Coupon)* boolean
        +accept(UserVisitor~R~) R
    }

    class Member {
        -int points
        -int totalSpent
        -MembershipGrade grade
        -List~Coupon~ coupons
        +issueCoupon(Coupon) void
    }

    class Guest {
        +getGrade() MembershipGrade
        +usePoints(int) void
    }

    class StoreStaff {
        +accept(UserVisitor~R~) R
    }

    class UserVisitor~R~ {
        <<interface>>
        +visitCustomer(Customer) R
        +visitStoreStaff(StoreStaff) R
    }

    class MembershipGrade {
        <<enumeration>>
        NONE
        BRONZE
        SILVER
        GOLD
        +calculatePoints(int) int
        +of(int)$ MembershipGrade
    }

    class Coupon {
        -DiscountPolicy policy
        -boolean used
        +isApplicable(int) boolean
        +use() void
        +restore() void
    }

    class DiscountPolicy {
        <<interface>>
        +getName() String
        +isApplicable(int) boolean
        +calculateDiscount(int) int
    }
    class NoDiscount
    class FixedAmountCoupon {
        -int discountAmount
        -int minOrderAmount
    }
    class RateCoupon {
        -int percent
        -int maxDiscount
    }

    class PaymentMethod {
        <<interface>>
        +getName() String
        +getStatus() String
        +pay(int) void
        +refund(int) void
    }
    class Rechargeable {
        <<interface>>
        +charge(int) void
    }
    class CardPayment {
        -int remainingLimit
    }
    class MobilePayment {
        -int balance
    }

    User <|-- Customer
    User <|-- StoreStaff
    Customer <|-- Member
    Customer <|-- Guest
    User ..> UserVisitor : accept()

    Member --> MembershipGrade
    Member o-- "*" Coupon
    Customer o-- "*" PaymentMethod

    Coupon --> "1" DiscountPolicy
    DiscountPolicy <|.. NoDiscount
    DiscountPolicy <|.. FixedAmountCoupon
    DiscountPolicy <|.. RateCoupon

    PaymentMethod <|.. CardPayment
    PaymentMethod <|.. MobilePayment
    Rechargeable <|.. MobilePayment
```

## 5. 전체 협력 구조 (콘솔 · 웹 · 서비스 · 저장소)

- 콘솔(`Main`)과 웹(`WebMain`) 두 화면이 같은 `OrderService`·`MemberService`·저장소를 씁니다.
- `Main`은 로그인한 사용자에게 `ModeFactory`를, `WebServer`는 `SessionFactory`를 보내 사용자 종류에 맞는 화면·세션을 받습니다. 둘 다 같은 `UserVisitor`를 구현합니다.
- 화면(`CustomerMode`, `StoreMode`)은 입력·출력만 담당하고, 주문 규칙은 `OrderService`와 도메인 객체가 처리합니다.
- 서비스는 저장소 **인터페이스**(`OrderRepository`, `UserRepository`)에만 의존하고, 메모리 구현은 `AppContext`가 골라 넣습니다 (DIP).
- `DataStore`가 두 메모리 저장소를 파일 하나에 저장하고 불러옵니다.

![전체 구조](diagrams/5-architecture.png)

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[])$ void
    }

    class AppContext {
        +create(ConsoleInput, DataStore)$ AppContext
        +save() void
    }

    class UserVisitor~R~ {
        <<interface>>
        +visitCustomer(Customer) R
        +visitStoreStaff(StoreStaff) R
    }
    class ModeFactory {
        +visitCustomer(Customer) Mode
        +visitStoreStaff(StoreStaff) Mode
    }
    class Mode {
        <<interface>>
        +run() void
    }
    class CustomerMode {
        -Customer customer
        -Cart cart
        -List~Screen~ screens
    }
    class Screen {
        <<interface>>
        +title() String
        +show() void
    }
    class CheckoutScreen
    class MyOrdersScreen
    class StoreMode {
        -StoreStaff staff
    }
    class ReceiptPrinter
    class KitchenTicketPrinter

    class WebMain {
        +main(String[])$ void
    }
    class WebServer {
        +route(method, path, Route) void
        +startSession(exchange, User) Session
    }
    class SessionFactory {
        +visitCustomer(Customer) Session
        +visitStoreStaff(StoreStaff) Session
    }
    class Session {
        <<abstract>>
        +asCustomer() CustomerSession
        +asStaff() StaffSession
    }
    class CustomerSession {
        -Customer customer
        -Cart cart
    }
    class StaffSession
    class CustomerApi
    class StoreApi

    class OrderService {
        +placeOrder(...) Order
        +cancel(Order, Customer) void
        +startPreparing(Order) void
        +complete(Order) int
    }
    class MemberService {
        +login(String) Optional
        +signUp(String, String) Customer
        +createGuest() Guest
    }
    class OrderRepository {
        <<interface>>
    }
    class UserRepository {
        <<interface>>
    }
    class MemoryOrderRepository
    class MemoryUserRepository
    class DataStore {
        +save(MemoryUserRepository, MemoryOrderRepository) void
        +load() Optional
    }

    Main --> AppContext : 1. 생성·불러오기
    Main ..> ModeFactory : 2. user.accept(factory).run()

    UserVisitor <|.. ModeFactory
    ModeFactory ..> CustomerMode : 생성
    ModeFactory ..> StoreMode : 생성
    Mode <|.. CustomerMode
    Mode <|.. StoreMode
    CustomerMode o-- "*" Screen
    Screen <|.. CheckoutScreen
    Screen <|.. MyOrdersScreen
    CheckoutScreen ..> ReceiptPrinter
    StoreMode ..> KitchenTicketPrinter

    WebMain --> WebServer
    WebServer --> AppContext
    WebServer --> SessionFactory : user.accept(factory)
    UserVisitor <|.. SessionFactory
    SessionFactory ..> Session : 생성
    Session <|-- CustomerSession
    Session <|-- StaffSession
    WebServer *-- CustomerApi
    WebServer *-- StoreApi
    CustomerApi --> OrderService
    StoreApi --> OrderService

    CheckoutScreen --> OrderService
    MyOrdersScreen --> OrderService
    StoreMode --> OrderService
    AppContext *-- OrderService
    AppContext *-- MemberService
    AppContext *-- DataStore

    OrderService --> OrderRepository
    MemberService --> UserRepository
    OrderRepository <|.. MemoryOrderRepository
    UserRepository <|.. MemoryUserRepository
    DataStore ..> MemoryOrderRepository : 파일 저장
    DataStore ..> MemoryUserRepository : 파일 저장
```

## 6. 실행 흐름: 결제하기

발표 질문 "특정 기능을 실행하면 어떤 메소드가 어떤 순서로 호출되나요?"에 대한 답입니다.

![결제 흐름](diagrams/6-place-order-sequence.png)

```mermaid
sequenceDiagram
    autonumber
    actor 고객
    participant UI as CheckoutScreen
    participant OS as OrderService
    participant Cart
    participant CP as Coupon
    participant C as Customer
    participant PM as PaymentMethod
    participant Repo as OrderRepository

    고객->>UI: 결제하기
    UI->>UI: chooseDiningOption() / chooseCoupon() / choosePoints() / choosePayment()
    UI->>OS: placeOrder(customer, cart, dining, coupon, points, payment)
    OS->>C: ownsPaymentMethod(payment)
    OS->>Cart: getTotalPrice()
    Cart-->>OS: total (각 MenuItem.getPrice() 합계)
    OS->>C: ownsCoupon(coupon)
    OS->>CP: isUsed() / isApplicable(total)
    OS->>CP: getPolicy().calculateDiscount(total)
    OS->>C: usePoints(points)
    OS->>PM: pay(amount)
    alt 결제 실패 (잔액·한도 부족)
        PM-->>OS: PaymentException
        OS->>C: refundPoints(points)
        OS-->>UI: PaymentException (쿠폰 미사용, 장바구니 유지)
    else 결제 성공
        OS->>CP: use()
        OS->>Repo: save(new Order(...))  상태 = 접수
        OS->>Cart: clear()
        OS-->>UI: Order
        UI->>UI: context.save()  파일 저장
        UI->>UI: ReceiptPrinter.print(order)
    end
```

# 서브웨이 모바일 주문 앱

## 프로젝트 개요

고객이 원하는 재료로 샌드위치를 주문하고, 매장 직원이 주문 내역을 확인해 제조 상태를 관리하는 프로그램입니다. 재료 선택부터 결제, 제조 완료까지의 주문 흐름을 구현하고, 메뉴·결제·주문 상태의 책임을 객체별로 나누어 객체지향 설계 원리를 적용하는 것이 개발 목적입니다.

### 주요 기능

- **메뉴 선택 및 주문** — 빵·치즈·토핑 등을 선택해 샌드위치를 구성하고, 단품 또는 세트로 장바구니에 담을 수 있습니다.
- **할인 및 모의 결제** — 쿠폰과 포인트를 적용하고, 카드 또는 서브웨이페이로 모의 결제할 수 있습니다.
- **매장 주문 관리** — 직원이 주문 내역을 확인하고, 상태를 접수에서 제조 중, 완료로 변경할 수 있습니다.
- **주문 데이터 저장** — 프로그램을 다시 실행해도 주문 내역, 쿠폰 사용 상태, 잔액을 불러올 수 있습니다.

## 팀 구성 및 역할 분담

| 팀원 | 역할 | 실제 담당 업무 |
|---|---|---|
| 조아림 (2593028) | 프로그램 개발 | 전체 Java 소스코드 작성. 샌드위치 재료 선택, 장바구니·세트 구성, 모의 결제, 고객·매장 화면과 주문 상태 관리 기능 구현 |
| 김태영 (2393015) | 기능 테스트 및 최종 발표 | 프로그램의 주요 기능이 정상적으로 동작하는지 테스트하고, 최종 발표에서 프로젝트 구조와 주요 기능을 설명 및 시연 |

## 개발 환경

| 항목 | 내용 |
|---|---|
| 언어 | Java (Java 17 이상 필요, 개발은 JDK 26) |
| 빌드 | Maven (`pom.xml`) |
| IDE | IntelliJ IDEA |
| 사용 라이브러리 | JUnit 5.10.2 (단위 테스트 전용, `pom.xml`에 등록되어 Maven이 자동 다운로드). 프로그램 실행에는 외부 라이브러리를 쓰지 않음 |
| 테스트 | 단위 테스트 60개 |
| 웹 화면 | JDK 내장 HTTP 서버 + HTML·CSS·JavaScript (외부 라이브러리 없음) |
| 데이터 저장 | Java 직렬화 파일 (`subway-data.dat`) |
| 실행 확인 | Windows PC 2대, 휴대폰 브라우저(같은 와이파이) |

## 실행 방법

화면은 **웹(휴대폰 화면용)**과 **콘솔** 두 가지이며, 같은 도메인·서비스 코드와 같은 저장 파일을 씁니다.

### 1. 설치

- **JDK 17 이상** (개발은 JDK 26). IntelliJ에서는 *File → Project Structure → SDK*에서 JDK를 고르거나 *Download JDK*로 설치할 수 있습니다.
- **IntelliJ IDEA** (Community 버전으로 충분)

### 2. 프로젝트 열기·빌드

1. 압축을 풀고 IntelliJ에서 *File → Open* → **`pom.xml`이 있는 폴더**를 엽니다.
   (압축을 풀며 `subway-order-app\subway-order-app`처럼 폴더가 한 겹 더 생겼다면 안쪽 폴더를 엽니다.)
2. 오른쪽 아래 "Maven 프로젝트로 불러오기"가 뜨면 수락합니다. 안 뜨면 `pom.xml` 우클릭 → *Add as Maven Project*.
   JUnit 등 필요한 파일은 이때 자동으로 받아집니다.
3. 따로 빌드할 필요는 없습니다. 실행 버튼을 누르면 IntelliJ가 컴파일합니다.

### 3. 실행

**웹 버전 (시연 추천)**
1. `src/subway/web/WebMain.java` 열기 → `main` 왼쪽의 ▶ 버튼 → *Run*
2. 브라우저에서 **http://localhost:8080** 접속 (8080번이 이미 사용 중이면 8081, 8082… 순서로 자동 변경되고, 실행 창에 실제 주소가 출력됨)
3. 휴대폰으로 보려면: 컴퓨터와 같은 와이파이에 연결하고, 실행 창에 출력된 `http://192.168.x.x:8080` 주소로 접속
   (Windows 방화벽 허용 창이 뜨면 "개인 네트워크" 허용)
4. 종료: 실행 창에서 Enter (또는 빨간 ■ 버튼)

고객 화면과 매장 화면을 동시에 보려면 브라우저 창을 두 개 띄우거나(하나는 시크릿 창), 컴퓨터는 매장·휴대폰은 고객으로 접속하세요.
웹 버전과 콘솔 버전을 **동시에** 실행하면 저장 파일을 서로 덮어쓰므로 하나씩 실행하세요.

**콘솔 버전**
- `src/subway/Main.java` 실행 → 실행 창에서 번호를 입력해 사용

**터미널로 실행 (IntelliJ 없이, Windows/Mac 공통)** — 프로젝트 폴더에서:
```bash
javac -encoding UTF-8 -d out -sourcepath src src/subway/Main.java src/subway/web/WebMain.java
java -cp out subway.web.WebMain    # 웹 버전
java -cp out subway.Main           # 콘솔 버전
```
Windows에서 한글이 깨지면 실행 전에 `chcp 65001`을 입력하세요.

### 4. 테스트 실행

- IntelliJ: `test` 폴더 우클릭 → *Run 'All Tests'*
- 터미널: `mvn test` (Maven 설치 필요)

### 실행이 안 될 때

| 증상 | 해결 |
|---|---|
| `※ web 폴더를 찾을 수 없습니다` | `pom.xml`이 있는 폴더를 열었는지 확인 |
| `BindException: Address already in use` (이전 버전) | 이미 켜진 서버를 실행 창의 빨간 ■로 끄기 (현재 버전은 다음 포트로 자동 실행) |
| 테스트 실행 시 `ClassCircularityError` (JDK 26 + IntelliJ) | *Run with Coverage*가 아닌 일반 *Run*으로 실행 |
| `저장된 데이터를 읽지 못했습니다` | 오류 아님. 아래 "저장 파일 주의" 참고 |

**테스트 계정**: 고객 `kim`(0P, 10% 쿠폰), `lee`(5,000P, 3,000원·10% 쿠폰) / 매장 `staff`

**데이터 저장**: 주문·결제·충전·상태 변경·로그아웃 때마다 프로젝트 폴더(`pom.xml`이 있는 곳)의 `subway-data.dat`에 저장되고, 다음 실행 때 불러옵니다. 이 파일을 지우면 테스트 계정만 있는 처음 상태로 돌아갑니다.

> **저장 파일 주의 (시연 전 꼭 확인)**
> 저장은 Java 직렬화 방식이라, 코드에서 클래스 구조가 바뀌면(필드 추가·이름 변경 등) 이전에 만든 `subway-data.dat`를 읽지 못합니다.
> 이때 프로그램은 멈추지 않고 콘솔에 `※ 저장된 데이터를 읽지 못했습니다 (InvalidClassException) → 시연용 초기 데이터로 시작합니다.` 같은 안내를 출력한 뒤 처음 상태로 시작합니다. 오류가 아니라 정상 동작입니다.
>
> - **시연 직전**: 프로그램을 모두 끄고 `subway-data.dat`를 지운 뒤 실행하세요. 테스트 계정(`kim`, `lee`, `staff`)만 있는 깨끗한 상태에서 시작합니다.
> - **코드를 새로 받았을 때**(팀원이 수정한 zip 등): 내 컴퓨터의 `subway-data.dat`는 지우고 실행하세요.
> - **팀원끼리 데이터 공유는 하지 않습니다**: `subway-data.dat`는 각자 컴퓨터에서 만들어지는 파일이라 zip·GitHub에 넣지 않습니다 (`.gitignore`에 등록).

## 시연 시나리오

1. `lee` 로그인 → 샌드위치 주문(썹픽 확인) → 세트 변경 → 매장식사/포장 → 쿠폰·포인트 적용 → 서브웨이페이 결제
2. 로그아웃 → `staff` 로그인 → 빌지 확인 → 제조 시작 → 완료 처리 (포인트 적립)
3. 프로그램 종료 후 다시 실행 → `lee` 로그인 → 주문·쿠폰 사용 내역·잔액이 그대로 남아 있음
4. 회원가입 → 신규 가입 쿠폰 지급 확인 / 비회원 주문 → 쿠폰·포인트 없이 카드 결제

예외 처리 시연 거리: 빵 미선택, 토핑 4개 선택, 같은 소스 중복 선택, 서브웨이페이 잔액 부족(포인트·쿠폰 자동 복구), 제조 중 주문 취소, 접수 상태에서 바로 완료 처리, 중복 아이디 가입

## 프로젝트 폴더 구조

```
pom.xml                       Maven 설정 (Java 17, JUnit 5)
README.md                     이 문서
src/subway
├── Main.java                 로그인·회원가입·비회원 → 사용자별 모드 실행
├── AppContext.java           객체 조립(어떤 구현을 쓸지 정하는 곳), 저장 데이터 불러오기
├── DemoData.java             시연용 데이터: 메뉴·가격·썹픽, 테스트 계정 (가격을 바꿀 때 고치는 파일)
├── domain
│   ├── menu                  MenuItem, Sandwich, SandwichMenu(썹픽), SetMenu, SetType, MenuCatalog
│   │                         SideItem → Drink / SetSideItem → Cookie, WedgePotato, Chips
│   │   └── ingredient        Ingredient(추상) → Bread, Cheese, Topping, Vegetable, Sauce
│   ├── user                  User(추상) → Customer(추상) → Member(회원), Guest(비회원) / StoreStaff
│   │                         UserVisitor / MembershipGrade(NONE·브론즈·실버·골드)
│   ├── order                 Cart, Order, DiningOption(매장식사/포장)
│   │   └── state             OrderState → 접수/제조 중/완료/취소 상태 클래스
│   ├── discount              Coupon, DiscountPolicy → NoDiscount, FixedAmountCoupon, RateCoupon
│   └── payment               PaymentMethod → CardPayment, MobilePayment / Rechargeable(충전)
├── service                   OrderService(주문 흐름), MemberService(가입·로그인·비회원)
├── repository                UserRepository, OrderRepository(인터페이스)
│                             → MemoryUserRepository, MemoryOrderRepository / DataStore(파일 저장)
├── exception                 SubwayException과 하위 예외 8종
├── ui                        콘솔 화면: Mode → CustomerMode, StoreMode / ModeFactory / ConsoleInput
│                             Screen → SandwichOrder·SideMenu·Cart·Checkout·MyOrders·MyInfo 화면
│                             ReceiptPrinter, KitchenTicketPrinter
├── web                       웹 화면용 서버: WebMain, WebServer, AuthApi·CustomerApi·StoreApi,
│                             Session → CustomerSession, StaffSession / SessionFactory / JsonViews, Json, FormData
└── util/Money                금액 표시 형식
web                           웹 화면 파일: index.html, app.css, app.js
test/subway                   JUnit 5 테스트 60개
docs                          클래스 다이어그램, SOLID 설계 검토(solid-review.md)
```

## 클래스 다이어그램

영역별 다이어그램 6장과 설명은 [docs/class-diagram.md](docs/class-diagram.md)에 있습니다. 발표자료용 이미지는 `docs/diagrams/*.png`입니다.

| 그림 | 내용 |
|---|---|
| 1. 메뉴와 재료 | `MenuItem` 다형성, 세트 구성, 재료·사이드 상속 구조 |
| 2. 장바구니와 주문 | `Order`와 State 패턴 |
| 3. 주문 상태 흐름 | 접수 → 제조 중 → 완료 / 취소 |
| 4. 사용자·할인·결제 | 회원/비회원 상속, Visitor, 쿠폰·결제 수단 |
| 5. 전체 협력 구조 | UI·서비스·저장소 관계 |
| 6. 결제 실행 흐름 | `placeOrder` 메소드 호출 순서 (시퀀스 다이어그램) |

![전체 구조](docs/diagrams/5-architecture.png)

## OOP 적용 내용

| 원리 | 적용 클래스 | 설계 이유 |
|---|---|---|
| 은닉성 | `Customer`의 포인트·쿠폰·결제 수단, `Sandwich`의 재료 목록, `Coupon`의 사용 여부 | 포인트는 `usePoints()`/`earnPoints()`로만 바뀌어 "1,000P 이상만 사용" 규칙을 우회할 수 없음. 쿠폰은 `use()`로만 사용 처리되어 두 번 쓸 수 없음 |
| 상속성 | `Ingredient` → 재료 5종, `SideItem` → `SetSideItem` → 쿠키·웨지감자·칩, `AbstractOrderState` → 상태 4종, `User` → `Customer` → `Member`·`Guest` | 공통 필드와 기본 동작은 부모에, 다른 부분만 자식에 둠. 회원·비회원은 같은 계약(`Customer`)을 각자 방식으로 지킴 (LSP) |
| 다형성 | `MenuItem`(단품·세트·사이드 + 각자의 빌지 서식), `OrderState`, `User.accept()`, `Member`/`Guest`, `PaymentMethod`, `Screen` | 장바구니는 상품 종류를 몰라도 `getPrice()`만 호출. 주문 서비스는 회원/비회원을, `Main`은 고객/직원을 if문으로 나누지 않음 |
| 추상성 | `Ingredient`, `User`, `SideItem`, `SetSideItem`(추상 클래스) / `MenuItem`, `OrderState`, `DiscountPolicy`, `PaymentMethod`, `Rechargeable`, `UserVisitor`, `Mode`(인터페이스) | "무엇을 해야 하는가"만 정하고 "어떻게"는 구현 클래스에 맡김 |

**주문 상태 (State 패턴)**: `Order.cancel()`은 `state = state.cancel()` 한 줄입니다. 취소가 가능한지는 현재 상태 객체가 판단하고, 불가능하면 `AbstractOrderState`가 예외를 던집니다.

**인터페이스 분리 원칙 (SOLID - I)**: 모든 결제 수단이 충전 기능을 갖는 것은 아니므로, 충전은 `PaymentMethod`가 아닌 별도 인터페이스 `Rechargeable`로 분리했습니다. 카드는 충전 메소드를 억지로 구현하지 않아도 됩니다.

**책임 분리**: 할인 금액 계산은 `DiscountPolicy`, 쿠폰 사용 여부는 `Coupon`, 결제와 롤백 순서는 `OrderService`가 맡습니다. 결제가 실패하면 포인트를 되돌리고, 쿠폰은 결제가 성공한 뒤에만 사용 처리합니다.

## 객체지향 설계 개선 내용

### 1. 도메인이 화면을 알던 구조 → Visitor 패턴으로 분리 (SOLID: 단일 책임·의존성 역전)

| | 개선 전 | 개선 후 |
|---|---|---|
| 화면 선택 | `User.createMode(context)`를 `Customer`·`StoreStaff`가 오버라이딩해 `new CustomerMode(...)`를 직접 생성 | `User.accept(visitor)`가 자기 종류만 알려주고, UI의 `ModeFactory`가 화면을 생성 |
| 도메인 → UI 의존 | `User`, `Customer`, `StoreStaff`가 `subway.ui`, `AppContext`를 import | `domain` 패키지는 `ui`·`service`·`repository`를 전혀 import하지 않음 |
| `Main` 호출 | `user.createMode(context).run()` | `user.accept(new ModeFactory(context)).run()` |

**문제였던 점**: 고객·직원은 "주문 규칙"을 담당하는 도메인 객체인데, "어떤 화면을 띄울지"라는 UI 책임까지 지고 있었습니다(단일 책임 원칙 위반). 핵심 규칙(도메인)이 세부 사항(화면)에 의존하는 방향이라, 콘솔 화면을 GUI로 바꾸면 도메인 클래스까지 고쳐야 했습니다(의존성 역전 원칙 위반).

**바꾼 방법**: 도메인에는 `UserVisitor` 인터페이스만 두고, 화면 선택은 UI 패키지의 `ModeFactory`가 구현합니다. `instanceof`로 사용자 종류를 검사하지 않고 다형성(`accept` 오버라이딩)으로 종류별 처리를 하므로, 새 사용자 종류(예: 관리자)를 추가하면 `UserVisitor`에 메소드가 하나 늘고 구현하지 않은 곳은 컴파일 오류로 바로 드러납니다.

**재발 방지**: `ArchitectureTest`가 `domain` 패키지의 import를 검사해서, 도메인이 다시 화면을 참조하면 테스트가 실패합니다.

### 2. 웹 화면 추가 — 도메인·서비스는 한 줄도 고치지 않음 (SOLID: 개방-폐쇄 원칙)

콘솔에 이어 휴대폰용 웹 화면을 추가하면서 `domain`과 `service` 패키지는 **변경 0줄**입니다. 웹은 `web` 패키지에 새 클래스를 더하기만 했습니다.

| 콘솔 | 웹 | 공통으로 쓰는 것 |
|---|---|---|
| `ModeFactory implements UserVisitor<Mode>` | `SessionFactory implements UserVisitor<Session>` | `User.accept()` |
| `CustomerMode`, `StoreMode` | `CustomerApi`, `StoreApi` | `OrderService`, `MemberService` |
| `ReceiptPrinter`, `KitchenTicketPrinter` | `JsonViews` | `MenuItem.getDetailLines()`, `getTicketLines()` |

- 1번 개선(Visitor 패턴)이 없었다면 `User`에 `createWebSession()` 같은 메소드를 또 넣어야 했습니다. 지금은 visitor 하나를 새로 만들면 됩니다.
- 토핑 개수 초과, 잔액 부족, 제조 중 취소 같은 규칙은 웹에서 다시 만들지 않았습니다. 도메인이 던진 예외 메시지가 그대로 화면에 표시됩니다.
- `Session`도 상태 클래스와 같은 방식입니다. 기본 구현은 "권한 없음(403)"이고, `CustomerSession`·`StaffSession`이 자기에게 허용된 메소드만 오버라이딩합니다.

### 3. SOLID 원칙 전체 점검 (12주차)

코드 전체를 다섯 원칙으로 점검해서 위반 4건을 고쳤습니다. 자세한 개선 전/후 비교와 근거는 **[docs/solid-review.md](docs/solid-review.md)**에 있습니다.

| 원칙 | 발견한 문제 | 개선 |
|---|---|---|
| **S** | `CustomerMode` 한 클래스(약 400줄)가 고객 화면 기능 6가지를 모두 처리 | 화면 6개(`Screen` 구현)로 분리, `CustomerMode`는 71줄 |
| **S** | 메뉴·가격 데이터가 `MenuCatalog`에, 테스트 계정이 `AppContext`에 섞여 있음 | `DemoData`로 분리 |
| **L** | 비회원(`Guest`)이 회원 클래스를 상속하면서 쿠폰 받기를 예외로 거부 | `Customer`(추상) ← `Member`, `Guest`로 재설계. 쿠폰 지급은 `Member`에만 |
| **D** | `OrderService`·`MemberService`가 메모리 저장소 구체 클래스에 의존 | 저장소를 인터페이스로 바꾸고 `Memory...` 구현 분리 |

- 개선 전·후 콘솔 버전에 같은 입력을 넣어 출력이 같음을 확인했습니다 (메뉴 줄 간격만 다름).
- `CustomerContractTest`가 회원·비회원에 같은 검사를 돌려 LSP를 확인하고, `ArchitectureTest`가 서비스의 구체 클래스 의존을 막습니다.

### 예상 질문: "새로운 유형을 추가하려면 어떤 클래스를 수정하나요?"

| 추가할 것 | 할 일 | 수정 필요 없는 곳 |
|---|---|---|
| 새 토핑 (예: 할라피뇨 치즈) | `DemoData.menu()`에 한 줄 추가 | 나머지 전부 |
| 메뉴 썹픽 변경 | `DemoData`의 `.recommend(...)` 수정 (오타는 시작 시 검사) | 화면 코드 |
| 새 세트 (예: 수프 세트) | `SetType`에 상수, `SetSideItem` 하위 클래스(`Soup`) 추가, 메뉴판에 등록 | `SetMenu`, `Cart`, `CustomerMode` |
| 새 할인 (예: 생일 쿠폰) | `DiscountPolicy` 구현 클래스 추가, 회원에게 `Coupon`으로 지급 | `OrderService`, 화면 |
| 새 고객 메뉴 (예: 즐겨찾기) | `Screen` 구현 클래스 추가, `CustomerMode`의 목록에 등록 | 메뉴 출력·번호 처리 코드 |
| 저장 방식 변경 (예: DB) | `OrderRepository`·`UserRepository` 구현 클래스 추가, `AppContext`에서 교체 | `OrderService`, `MemberService` |
| 새 결제 수단 | `PaymentMethod` 구현 (충전되면 `Rechargeable`도 구현) | `OrderService`, 충전 화면 |
| 새 화면 종류 (예: 키오스크 GUI) | `UserVisitor`를 구현한 팩토리와 화면 클래스 추가 | `domain`, `service` 전부 |
| 새 주문 상태 (예: 픽업 대기) | 상태 클래스 추가, 이전 상태의 전이 메소드 하나 수정 | `Order`, `OrderService` |

## 기능 테스트 결과

`test` 폴더의 JUnit 5 테스트 60개 (모두 통과)

### 주요 기능별 테스트 결과

| 테스트 항목 | 예상 결과 | 실제 실행 결과 |
|---|---|---|
| 샌드위치·세트 가격 계산 | 선택한 재료와 세트 구성에 따라 가격이 계산된다. | `SandwichTest`, `SetMenuTest` 통과 |
| 주문 입력 검증 | 빵을 선택하지 않거나 토핑 개수 제한을 넘기면 주문 조건 검증에서 걸러진다. | `SandwichTest` 통과 |
| 결제 실패 처리 | 결제에 실패하면 차감한 포인트를 복구하고 쿠폰은 미사용 상태로 유지한다. | `OrderServiceTest` 통과 |
| 주문 상태 변경 | 접수 → 제조 중 → 완료 순서로 변경되며, 제조 중인 주문의 취소는 제한된다. | `OrderStateTest` 통과 |
| 데이터 저장 및 불러오기 | 저장한 데이터를 다시 불러올 수 있다. | `DataStoreTest` 통과 |
| 웹 주문 및 매장 처리 | 고객이 주문을 접수하면 매장에서 해당 주문을 확인하고 제조 완료까지 처리할 수 있다. | `WebServerTest` 통과 |

### 오류 수정 내용

개발·테스트 중 발견해 고친 오류입니다. (AI가 생성한 코드를 검토하며 고친 내용은 "생성형 AI 활용"에도 정리)

| 발견한 오류 | 원인 | 수정 내용 | 수정 후 확인 |
|---|---|---|---|
| 고객 화면에서 야채를 "뺄 것" 기준으로 고르게 됨 | 요구사항(고객은 넣을 야채 선택, 빌지는 뺄 야채 표시)과 반대로 구현 | 고객은 넣을 야채를 고르고, 빌지는 고르지 않은 야채를 "○○ 제외"로 출력 | `SandwichTest` 빌지 서식 검사 통과 |
| 썹픽 추천 빵 "플랫브레드"를 고를 수 없음 | 빵 선택지 목록에 빠져 있음 | 빵 목록에 추가, 앱 시작 시 썹픽 재료가 메뉴판에 있는지 검사 | `SandwichTest` 썹픽 검사 통과 |
| IntelliJ에서 테스트 컴파일 오류 (`assertDoesNotThrow` 모호) | 같은 이름의 메서드가 오버로딩되어 메서드 참조가 모호함 | 메서드 참조를 람다로 변경 | 전체 테스트 통과 |
| 테스트 실행 시 `ClassCircularityError` | JDK 26과 IntelliJ 실행 도구의 충돌 (코드 문제 아님) | 일반 *Run*으로 실행하도록 안내 | 전체 테스트 통과 |
| 다른 PC에서 웹 버전 실행 시 `web` 폴더를 찾지 못함 | 압축 해제 시 폴더가 한 겹 더 생겨 실행 위치가 달라짐 | 실행 위치와 상관없이 프로젝트 폴더를 찾는 `ProjectPaths` 추가 | 바깥 폴더·다른 위치에서 실행해 정상 동작 |
| 웹 서버를 두 번 실행하면 `BindException`으로 종료 | 8080 포트를 이미 사용 중 | 사용 중이면 다음 포트(8081…)로 실행 | 서버 두 개 동시 실행 확인 |
| 코드 수정 후 이전 저장 데이터를 읽지 못함 | Java 직렬화는 클래스 구조가 바뀌면 이전 파일을 읽을 수 없음 | 멈추지 않고 초기 데이터로 시작하도록 처리, 시연 전 저장 파일 삭제 안내 | `DataStoreTest` 깨진 파일 검사 통과 |

### 테스트 클래스별 검사 내용

| 테스트 클래스 | 확인하는 것 |
|---|---|
| `SandwichTest` | 가격 계산, 토핑 개수 제한, 중복 선택, 빵 필수, 빌지 서식(야채 제외 표시), 썹픽 |
| `SetMenuTest` | 세트 가격, 캔 음료 세트 +100원, 단품·세트 다형성, 세트 빌지 줄 |
| `OrderStateTest` | 접수 → 제조 중 → 완료, 불가능한 상태 변경 |
| `CustomerTest` | 포인트 사용 규칙, 적립·등급 상승, 쿠폰 목록, 비회원 혜택 없음 |
| `CustomerContractTest` | **[LSP]** 회원·비회원에 같은 계약 검사를 그대로 돌림 |
| `CouponTest`, `PaymentTest` | 쿠폰 1회 사용·복구, 할인 조건, 잔액·한도·충전 |
| `OrderServiceTest` | 쿠폰·포인트 주문, 결제 실패 롤백, 취소 환불, 남의 쿠폰·결제 수단·주문 차단 |
| `MemberServiceTest` | 회원가입 검증, 비회원 생성 |
| `DataStoreTest` | 저장 후 불러오기, 파일 없음, 깨진 파일 |
| `ModeFactoryTest` | 회원·비회원·직원별로 올바른 화면 선택 |
| `ArchitectureTest` | `domain`이 화면(콘솔·웹)·서비스·저장소를 참조하지 않는지, **[DIP]** `service`가 저장소 구현 클래스를 참조하지 않는지 |
| `WebServerTest` | 실제 서버를 띄워 주문 → 매장 제조·완료 전체 흐름, 규칙 위반 메시지, 로그인·권한(401/403), 폴더 밖 파일 차단 |
| `JsonTest` | JSON 변환과 폼 데이터 읽기 |

## 생성형 AI 활용

- **사용 도구**: Claude
- **활용 수준**: 4단계
- **주요 활용 내용**: 프로젝트 주제와 기능 범위 검토, Java 코드 작성, 기능 테스트에 활용했습니다.

### 주요 프롬프트

1. **설계**
   - "요즘 서브웨이가 앱으로도 주문이 가능한데, 키오스크가 아닌 앱으로 구현해서 접수·제조중·완료·취소 기능을 구현하면 되겠다" → 고객 모드/매장 모드로 나눈 주제와 주문 상태 구조를 정함
   - "SOLID 원칙을 활용한 객체지향 설계 검토하고 코드 개선해줘" → 원칙별 점검 후 화면 분리, 회원/비회원 구조 재설계, 저장소 인터페이스 도입
2. **구현 또는 테스트**
   - 매장 빌지 서식(주문번호, 매장식사/포장, 빵·치즈·토스팅·소스·야채, 세트 여부)을 직접 정해 주고 "직접 반영해줘" → 매장 모드 빌지 출력 구현
   - "쿠폰, 결제 수단 잔액, 데이터 저장, 회원가입·비회원 주문, 단위 테스트를 하자" → 기능 추가와 JUnit 5 테스트 작성
   - "모바일 애플리케이션이나 웹 형식으로 구현하고 싶은데 추가 구현해줘" → 웹·모바일 화면 추가

### 생성 코드 검토 및 수정

| 검토한 코드 | 검토 결과 | 수정 및 확인 |
|---|---|---|
| `SandwichOrderScreen`(야채 단계), `Sandwich`(빌지 출력) | 생성된 코드는 고객이 **뺄 야채**를 고르게 되어 있어, "고객은 넣을 야채를 고르고 빌지에는 뺀 야채가 나온다"는 요구사항과 반대였음 | 고객은 넣을 야채를 고르고, 빌지는 전체 야채 중 고르지 않은 것을 "○○ 제외"로 출력하도록 수정. `SandwichTest`의 빌지 서식 검사로 확인 |
| `DemoData`(썹픽 데이터) | 메뉴별 추천 재료에 있는 "플랫브레드"가 빵 선택지 목록에 없었음 | 빵 목록에 추가하고, 앱 시작 시 `MenuCatalog.validateRecommendations()`가 썹픽 재료가 메뉴판에 있는지 검사하도록 함 |
| `SandwichTest`, `CustomerContractTest` | IntelliJ에서 실제 JUnit으로 실행하자 `assertDoesNotThrow`에 넘긴 메서드 참조가 모호하다는 컴파일 오류 발생 | 메서드 참조를 람다로 바꾸고 전체 테스트 통과 확인 |
| `WebMain` | 다른 PC에서 압축을 풀자 폴더가 한 겹 더 생겨 `web` 폴더를 못 찾았고, 서버를 두 번 실행하면 8080 포트 충돌로 종료됨 | 프로젝트 폴더를 스스로 찾는 `ProjectPaths` 추가, 포트가 사용 중이면 다음 번호로 실행. 바깥 폴더에서 실행·서버 두 개 동시 실행으로 확인 |

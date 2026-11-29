# 한성쇼핑 — 콘솔 기반 온라인 백화점 상품·주문 관리 프로그램

> `[A]` `[😉민석이와 아이들]`
>
> 공동 개발 GitHub 저장소: https://github.com/kimms3920/2026_OOP_TeamProject

---

## 1. 프로젝트명 및 개발 목적

**프로젝트명:** 한성쇼핑 (온라인 백화점 상품·주문 관리 시스템)

**개발 목적**
- 의류·식품·전자제품을 판매하는 온라인 백화점을 콘솔 프로그램으로 구현한다.
- 구매자는 상품을 둘러보고 장바구니에 담아 여러 결제 수단으로 결제하고, 판매자(관리자)는 상품을 등록·수정·입고·삭제한다.
- 상속, 추상 클래스, 인터페이스, enum, 캡슐화, 예외 처리 같은 **객체지향 원리를 실제 기능에 적용**하는 것을 목표로 한다.

---

## 2. 팀원 구성 및 역할

| 이름 | GitHub ID | 담당 | 주요 개발 내용 |
|---|---|---|---|
| 백승찬 | Bbaeksc | **상품** | `Product`, `ClothingProduct`·`FoodProduct`·`ElectronicsProduct`, `ProductCategory`, `ProductRepository`, |
| 김종학 | Kim3719 | **구매(고객·결제)** | `Customer`, `CustomerRepository`, `MembershipGrade`, `PaymentMethod`와 결제 수단 4종, `PaymentService`, `PaymentReceipt` |
| 김민석 | kimms3920 | **장바구니** | `Cart`, `CartItem`, `CartCheck` |
| 송일모 | riverjunchi | **실행 콘솔** | `AdminConsole`, `MainConsole`, `ConsolePrint`, `ConsoleHelper` |

---

## 3. 주요 기능

### 구매자 (MainConsole → 1. 구매자용)
- **분류별 상품 보기**: 의류 / 식품 / 전자제품 중 고르면 **지금 살 수 있는 상품만** 보여 줌 (재고 0, 유통기한 지난 식품 제외)
- **장바구니**: 상품 담기(같은 상품은 수량 합산), 수량 변경, 삭제, 비우기
- **금액 계산**: 상품 금액 합계 + 분류별 배송비 = 최종 결제 금액
- **결제**: 카드 / 계좌이체 / 상품권 / 포인트 중 선택
  - 결제 금액에 따라 회원 등급(NORMAL → VIP → VVIP) 승급, 등급별 포인트 적립 (1% / 3% / 5%)
  - 포인트로 결제하면 적립·실적에서 제외
- **결제 완료 시 재고 자동 차감**, 결제 직전 품절·유통기한 재확인

### 판매자 (MainConsole → 2. 판매자용)
- 전체 상품 보기 / 이름 검색 / 분류별 보기
- **상품 등록**: 분류를 고르면 입력칸이 분류에 맞게 바뀜 (의류=사이즈, 식품=유통기한, 전자제품=보증기간)
- 상품 수정 (이름 / 원가 / 할인율) → 표시가격 자동 재계산
- 재고 입고, 상품 삭제

### 공통
- 잘못된 입력(음수 가격, 할인율 150, 날짜 형식 오류 등)은 **한글 오류 메시지**만 보여 주고 메뉴로 돌아감 (프로그램이 꺼지지 않음)

---

## 4. 개발 언어 및 개발 환경

| 항목 | 내용 |
|---|---|
| 언어 | Java (Java 8 문법 기준, 외부 라이브러리 없음) |
| 사용 API | `java.util` (List, ArrayList, Map, Scanner 등), `java.time.LocalDate` |
| IDE | IntelliJ IDEA |
| JDK | Oracle OpenJDK 21.0.12 이상 |
| 협업 | Git, GitHub, GitHub Desktop (브랜치별 개발 후 Pull Request로 통합) |
| UI | 콘솔 (ANSI 색상 출력) |

---

## 5. 객체지향 설계 구조

| 원리 | 적용 위치 | 설명 |
|---|---|---|
| **추상 클래스·상속** | `Product` → `ClothingProduct`, `FoodProduct`, `ElectronicsProduct` | 공통 정보(이름·가격·재고)와 검사는 부모가, 분류만의 정보(사이즈·유통기한·보증기간)는 자식이 가짐. `new Product()` 직접 생성 불가 |
| **다형성 (오버라이딩)** | `getDetailInfo()`, `FoodProduct.isSellable()` | 같은 메서드를 불러도 상품 종류에 따라 다른 결과. 식품은 "재고 있음 + 유통기한 안 지남" 조건을 덧붙임 (`super.isSellable()` 활용) |
| **enum 상수별 메서드 구현** | `ProductCategory.create()` | 분류마다 상품 생성 방법이 다름. `category.create(...)` 한 줄로 if 문 없이 알맞은 상품을 만듦. 분류별 이름·배송비·입력칸 이름도 enum에 한 번만 정의 |
| **인터페이스·다형성** | `PaymentMethod` ← 카드·계좌·상품권·포인트 | `PaymentService`는 결제 수단 종류를 몰라도 `pay()`/`refund()`만 부름. 포인트 결제는 `earnsRewards()`, `supportsCustomer()`를 재정의 |
| **캡슐화** | 모든 도메인 클래스 | 필드는 전부 `private`. 값 변경은 검사가 들어 있는 메서드로만. 표시가격은 setter 없이 원가·할인율로 자동 계산, 재고는 `decreaseStock`/`increaseStock`으로만 변경 |
| **포함 관계 (has-a)** | `Cart`→`CartItem`→`Product`, `Product`→`ProductCategory`, `ProductRepository`→`List<Product>` | 상속 대신 필요한 객체를 필드로 가짐 |
| **예외 처리** | 도메인 검사 → 콘솔 catch | 잘못된 값은 `IllegalArgumentException`, 잘못된 상태(재고 부족 등)는 `IllegalStateException` + 한글 메시지. 콘솔은 catch해서 메시지만 출력 |
| **역할 분리** | 도메인 / 콘솔 | 가격 계산·값 검사는 도메인, 콘솔은 입력 → 도메인 호출 → 결과 출력만 담당. 저장소는 하나만 만들어 구매자·판매자 화면이 공유 |

---

## 6. 실제 프로젝트 폴더 구조 및 주요 클래스 설명

```
2026_OOP_TeamProject/
├── README.md
└── src/
    ├── console/                   # 실행 콘솔
    │   ├── MainConsole.java       # ★ 프로그램 시작점 (main)
    │   ├── ConsolePrint.java      # 구매자 화면
    │   ├── AdminConsole.java      # 판매자(관리자) 화면
    │   └── ConsoleHelper.java     # 입력·색상 출력 도구
    ├── domain/
    │   ├── product/               # 상품
    │   │   ├── Product.java
    │   │   ├── ProductCategory.java
    │   │   └── ProductRepository.java
    │   ├── productsub/            # 상품 자식 클래스
    │   │   ├── ClothingProduct.java
    │   │   ├── FoodProduct.java
    │   │   └── ElectronicsProduct.java
    │   ├── cart/                  # 장바구니
    │   │   ├── Cart.java
    │   │   ├── CartItem.java
    │   ├── customer/              # 고객
    │   │   ├── Customer.java
    │   │   ├── CustomerRepository.java
    │   │   └── MembershipGrade.java
    │   └── payment/               # 결제
    │       ├── PaymentMethod.java
    │       ├── CardPayment.java
    │       ├── BankTransferPayment.java
    │       ├── GiftCardPayment.java
    │       ├── PointPayment.java
    │       ├── PaymentService.java
    │       └── PaymentReceipt.java
    └── check/                     # 확인용 테스트 프로그램
        ├── ProductCheck.java
        ├── ClothingCheck.java
        ├── FoodCheck.java
        ├── ElectronicsCheck.java
        ├── RepositoryCheck.java
        ├── CustomerCheck.java
        ├── PaymentCheck.java
        └── CartCheck.java
```

### 주요 클래스

| 패키지 | 클래스 | 설명 |
|---|---|---|
| `console` | `MainConsole` | 시작 메뉴(구매자 / 판매자 / 종료). 저장소를 하나만 만들어 두 화면에 넘김 |
| | `ConsolePrint` / `AdminConsole` | 구매자 화면 / 판매자 화면 |
| `domain.cart` | `Cart`, `CartItem` | 담기·수량 변경·삭제, 상품 금액·배송비·최종 금액 계산, 결제 전 검증과 결제 후 재고 차감 |
| `domain.customer` | `Customer`, `MembershipGrade`, `CustomerRepository` | 고객 포인트·누적 구매액 관리, 구매액에 따른 등급과 적립률 |
| `domain.payment` | `PaymentMethod` 외 4종 | 결제 수단 인터페이스와 카드·계좌·상품권·포인트 구현 |
| | `PaymentService`, `PaymentReceipt` | 결제(적립·실적 반영)와 전체 환불(적립·실적 회수), 결제 영수증 |
| `domain.product` | `Product` | 모든 상품의 추상 부모. 값 검사, 표시가격 자동 계산, 재고 증감, 상품 번호 자동 부여 |
| | `ProductCategory` | 분류 enum(의류·식품·전자제품). 분류 이름·배송비·입력칸 이름을 가지며, 상수마다 `create()`로 알맞은 상품 생성 |
| | `ProductRepository` | 상품 목록 저장소. 등록(`register`), 조회(`getById`, `findByCategory`, `findSellableByCategory`, `findByKeyword`), 삭제 |
| `domain.productsub` | `ClothingProduct` / `FoodProduct` / `ElectronicsProduct` | 사이즈 / 유통기한(지나면 판매 불가) / 보증기간을 가진 상품 |




---

## 7. 프로그램 실행 방법

### IntelliJ IDEA
1. 저장소를 clone한 뒤 IntelliJ로 폴더를 연다.
2. `src` 폴더가 **Sources Root**(파란색 폴더)인지 확인한다. 아니면 `src` 우클릭 → Mark Directory as → Sources Root
3. `src/console/MainConsole.java`를 열고 `main` 옆 ▶ 를 눌러 실행한다.
4. 테스트는 `src/check/` 의 각 파일의 ▶ 로 실행한다.

### 명령줄 (Windows PowerShell, 프로젝트 폴더에서)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out console.MainConsole
```
한글이 깨지면 먼저 `chcp 65001`을 입력한다.

### 명령줄 (macOS / Linux)
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out console.MainConsole
```

### 테스트 실행 예
```powershell
java -cp out check.ProductCheck
java -cp out check.PaymentCheck
java -cp out check.CartCheck
```

---

## 8. 테스트 수행 결과

정상 동작과 예외 상황(잘못된 값이 막히는지)을 확인하는 테스트 프로그램 8개를 만들어 실행했다. 전체 소스는 Java 8 기준(`javac --release 8`)으로 오류 없이 컴파일된다.

| 테스트 | 확인 내용 | 결과 |
|---|---|---|
| `ProductCheck` | 공통 값 검사(이름·가격·할인율·재고·매장), 실패한 상품은 번호를 쓰지 않음, 재고 증감, 재고 부족 | 통과 (예외 9건 정상 차단) |
| `ClothingCheck` | 사이즈 검사, 부모 검사 상속, 다형성 | 통과 (예외 3건 정상 차단) |
| `FoodCheck` | 유통기한 검사, 당일까지 판매·지나면 판매 불가 | 통과 (예외 2건 정상 차단) |
| `ElectronicsCheck` | 보증기간 검사(0개월 허용, 음수 차단), 무료 배송 | 통과 (예외 3건 정상 차단) |
| `RepositoryCheck` | `category.create()`, 조회·추가·삭제, 목록 보호 | 통과 (예외 7건 정상 차단) |
| `CustomerCheck` | 고객 등록·검색, 중복 ID·잘못된 포인트 거부 | 6 / 6 PASS |
| `PaymentCheck` | 결제 수단 4종, 등급 승급·강등, 적립, 잔액 부족, 환불, 중복 환불 거부, 오버플로 예방 | 24 / 24 PASS |
| `CartCheck` | 담기·중복 합산, 재고 초과 차단, 결제 후 재고 차감·장바구니 비움 | 통과 |

**실행 예 (CartCheck 일부)**
```
=== 2. 재고 초과 예외 차단 테스트 ===
[정상 차단] 재고가 부족합니다: 무선 이어폰 (현재 재고 10개, 요청 11개)

=== 3. 결제 완료 및 재고 차감 연동 테스트 ===
결제 후 장바구니 비움 여부: true
결제 후 면 티셔츠 남은 재고(기존 30개): 27개
결제 후 무선 이어폰 남은 재고(기존 10개): 9개
```

---

## 9. 생성형 AI 활용 및 코드 검토·수정 내역

- 사용 도구: Claude, Gemini
- 평균적인 활용 수준: 3단계 (주요 기능과 클래스 구조 생성에 적극 활용)

> ### 상품 담당 (백승찬 / Bbaeksc)

| 파일 | 수준 | 주요 활용 내용 | 직접 검토·수정한 내용 |
|---|---|---|---|
| `Product`, `ProductCategory` | 3 | 필드·검증 설계 초안, `enum` 리팩터링 방법 안내 | 분류 이름·배송비를 `enum`으로 옮기기로 결정하고 `Product` 수정 |
| `ClothingProduct`, `FoodProduct`, `ElectronicsProduct` | 2 | 막힌 부분만 질문 (`super` 호출, 유통기한 판정) | 분류별 고유 값(사이즈·유통기한·보증기간)과 검사 직접 작성 |
| `ProductRepository` | 4 | 저장·삭제·조회 메서드 구성을 AI에게 제안받아 작성 | 판매자 화면용 메서드 추가 (`register()`, `getById()`, `findSellableByCategory()`) |

**AI가 만든 코드에서 직접 찾아 고친 문제**
- 자식 클래스마다 분류 이름·배송비 오버라이딩이 똑같이 반복됨 → 고정값을 `ProductCategory` `enum`으로 옮기고 `Product`가 꺼내 쓰도록 수정
- `findById()`가 없는 번호에 `null`을 돌려줘 콘솔에서 매번 `null` 검사가 필요하고, 상품을 만든 뒤 `add()`를 따로 불러야 해 빠뜨릴 수 있음 → 예외를 던지는 `getById()`와 생성·저장을 한 번에 하는 `register()` 추가
- 분류별 조회(`findByCategory()`)가 품절·유통기한 지난 상품까지 돌려줘 구매자 화면에 그대로 보일 수 있음 → 살 수 있는 상품만 고르는 `findSellableByCategory()` 추가

---

> ### 고객·결제 담당 (김종학 / Kim3719)

| 파일 | 수준 | 주요 활용 내용 | 직접 검토·수정한 내용 |
|---|---|---|---|
| `Customer`, `CustomerRepository` | 3 | 고객 정보 관리, 포인트 적립·사용, 중복 등록 방지 및 예외 처리 코드 구현 | 고객 정보를 별도 객체로 관리하고, 고객 등록·검색을 저장소 클래스로 분리하도록 설계 |
| `MembershipGrade` | 3 | `enum`을 활용한 등급별 적립률 및 자동 승급 로직 구현 | `NORMAL`·`VIP`·`VVIP` 등급과 누적 구매 금액에 따른 승급 기준 설정 |
| `PaymentMethod`, `CardPayment`, `BankTransferPayment`, `PointPayment`, `GiftCardPayment` | 3 | 인터페이스 기반 결제 수단 구현, 잔액·한도 검증 및 결제 실패 처리 | 네 가지 결제 수단을 공통 인터페이스로 관리하도록 설계하고 결제 방식별 필요한 기능 정의 |
| `PaymentService`, `PaymentReceipt` | 3 | 결제 처리 순서, 포인트 적립, 구매 실적 갱신, 결제 결과 기록 구현 | 결제 처리를 별도 클래스로 분리하고, 프로젝트 범위에서 제외한 환불 기능 삭제 |
| `CustomerCheck`, `PaymentCheck` | 4 | 고객 등록·포인트 관리·결제 실패 등 정상 및 예외 상황 테스트 코드 작성 | 환불 관련 테스트 제거, 고객 테스트 6개·결제 테스트 22개 통과 확인 |

**AI가 만든 코드에서 직접 찾아 고친 문제**
- 결제 수단별로 결제 처리 방식을 따로 호출하면 결제 수단이 추가될 때마다 처리 코드를 수정해야 함 → `PaymentMethod` 인터페이스를 적용해 `PaymentService`가 결제 수단과 관계없이 공통 `pay()` 메서드를 호출하도록 구성
- 고객의 포인트를 직접 변경하면 음수 포인트가 발생하거나 보유 포인트보다 많은 금액을 사용할 수 있음 → `Customer`의 포인트 필드를 `private`으로 관리하고, 적립·사용 메서드에서 금액과 잔액을 검증하도록 구성
- 결제 수단별 잔액·한도 부족 상황에서 결제가 잘못 처리될 수 있음 → 결제 전에 사용 가능 금액을 검사하고, 결제 실패 시 잔액과 고객 정보가 변경되지 않도록 예외 처리
- 결제 후 포인트 적립과 구매 실적 변경을 각각 처리하면 누락되거나 중복 적용될 가능성이 있음 → `PaymentService`에서 결제 성공 이후 포인트 적립, 구매 실적 갱신, 멤버십 자동 승급을 일괄 처리하도록 구성
- 주문 관리와 환불 기능이 프로젝트의 최종 구현 범위에서 제외됨 → `PaymentService`의 `refund()`와 각 결제 수단의 환불 메서드, `PaymentReceipt`의 환불 상태, 관련 테스트 코드를 삭제하고 정상 결제 기능 유지

---

> ### 장바구니 담당 (김민석 / kimms3920)

| 파일 | 수준 | 주요 활용 내용 | 직접 검토·수정한 내용 |
|---|---|---|---|
| `CartItem` | 3 | 상품·수량 캡슐화 및 재고 초과 검증 로직을 AI와 함께 설계하고 초안을 받음 | 확정된 `Product`의 `isSellable()`, `getShippingFee()`를 반영해 판매 불가 상품 차단 및 항목별 배송비 조회 로직 직접 보완 |
| `Cart` | 3 | `LinkedHashMap` 기반 중복 상품 수량 합산, 금액·배송비 계산, 2단계 결제 검증(`validateForCheckout()`, `completeCheckout()`) 초안 생성 | UI 출력·결제 승인 코드가 섞이지 않도록 책임을 분리하고, `getItems()`에 읽기 전용 리스트(`unmodifiableList`) 적용 및 예외 메시지 정리 |
| `CartCheck` | 4 | `ProductRepository` 샘플 상품을 연동한 정상 담기·재고 초과·결제 후 재고 차감 테스트 코드 초안 생성 | 실제 `ProductRepository`의 상품 ID·할인가·분류별 배송비와 대조하여 실행 결과 및 경계값 예외 처리 직접 검증 |

**AI가 만든 코드에서 직접 찾아 고친 문제**
- 초기 구현 시 `Product`가 기본 패키지(`src`)에 위치해 패키지 내부에서 `import`가 불가능하던 구조적 오류를 파악하고 `domain.cart`와 `domain.product` 패키지 경로로 통합 정리
- 자바 패키지 명명 규칙에 어긋나던 대문자 패키지명(`Cart`)을 소문자(`cart` → `domain.cart`)로 리팩터링
- 초기 더미 `Product` 기준으로 작성된 `Cart` 코드를 확정된 `Product` 추상 클래스 및 `ProductCategory` 규격(`isSellable()`, `getShippingFee()`)에 맞춰 수정
- `Cart` 내부에 콘솔 출력 메서드(`printCart()`)가 포함되어 UI 담당과 역할이 중복되던 부분을 제거하고, 데이터 반환(`getItems()`, `getFinalPrice()`) 중심으로 분리

---

> ### 실행 콘솔 담당 (송일모 / riverjunchi)

| 파일 | 수준 | 주요 활용 내용 | 직접 검토·수정한 내용 |
|---|---|---|---|
| `ConsolePrint` (구매자 화면) | 3 | 직접 작성한 첫 버전과 화면 설계를 바탕으로 AI에게 코드 초안을 받음, 팀원 `Cart`·`ProductRepository`가 바뀐 뒤 AI와 함께 맞춤 | 첫 버전(ANSI 색상 출력, 메뉴 반복 구조) 직접 작성, 카테고리 → 상품 목록 → 수량 입력 흐름 설계, 카테고리를 실제 분류(의류·식품·전자제품)에 맞추기로 결정, 장바구니 보기·결제 화면 추가 결정, IntelliJ에서 실행하며 동작 확인 |
| `ConsoleHelper` (출력·입력 도구) | 3 | 화면 흐름과 출력 도구를 분리하는 방법을 AI와 비교(Gemini 제안), 코드 초안을 받음 | 중복되던 구분선·숫자 입력 코드를 분리하는 구조로 직접 결정 |
| `MainConsole` (첫 화면) | 3 | 설계한 메뉴 구성으로 AI에게 코드 초안을 받음 | 구매자용/판매자용/종료 첫 화면 설계, 판매자가 추가한 상품이 구매자 화면에 바로 보이는지 확인 |
| `AdminConsole` (판매자 화면) | 3 | 설계한 메뉴·입력 방식으로 AI에게 코드 초안을 받음, 팀원이 추가한 `register()`·`getById()`를 쓰도록 수정 | "이름, 가격, 할인율(선택)" 한 줄 양식 입력 방식 설계, 메뉴를 4개(추가·제거·수정·돌아가기)로 정리 |

**AI 검토로 발견해서 확인·반영한 문제**
- `PaymentMethod`의 잘못된 패키지 경로(`department.domain...`) 때문에 전체 컴파일이 실패하던 문제 수정
- 병합 과정에서 `AdminConsole`이 삭제되어 첫 화면이 컴파일되지 않던 문제를 확인하고 판매자 화면 복구
- 팀원이 새로 만든 `Cart`와 콘솔의 메서드 사용법이 맞지 않던 부분을 새 구조에 맞게 변경 (배송비 포함 결제 금액 반영)
- `.idea/misc.xml`에 남아 있던 merge 충돌 표시를 직접 지워서 IntelliJ 프로젝트 로드 오류 해결

**개발 환경 문제 해결**
- 브랜치를 바꿔도 새 파일이 보이지 않는 문제를 발견 → 원인이 OneDrive에 동기화된 예전 사본이라는 것을 확인하고, 두 컴퓨터 모두 로컬 폴더에 다시 `clone`해서 작업 환경 통일

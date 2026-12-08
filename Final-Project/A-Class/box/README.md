# 쇼핑몰 상품·주문 관리 시스템

- **분반 / 팀:** [A-Class] [box]
- **공동 개발 저장소:** https://github.com/hurrygom2/OOP-Team-Project

## 1. 프로젝트명 및 개발 목적
- **프로젝트명:** 쇼핑몰 상품·주문 관리 시스템
- **개발 목적:** 객체지향 4대 원리(은닉성·상속성·다형성·추상성)를 실제 프로그램 구조에 적용하여, 상품 관리부터 장바구니, 주문·취소까지 동작하는 콘솔 쇼핑몰을 만든다.

## 2. 팀원 구성 및 역할
| 팀원 | 역할 | 담당 파일 | 개발 참여 내역 |
| --- | --- | --- | --- |
| 한영훈 | 상품 영역, 기본 OOP 구조 | `src/product/` 4개 파일 | 상품 추상 클래스·상속 구조 구현, 상품 등록·조회·수정·삭제 구현 (`feature/product` 브랜치, PR #2) |
| 이초원 | 장바구니·주문 영역 | `src/cart/`, `src/order/` 6개 파일 | 장바구니 담기·제거·수량 변경·총액, 주문·재고 차감·취소·복구 구현 (`feature/cart-order` 브랜치, PR #1) |
| 공동 | 통합·테스트·문서 | `Main.java`, `tests/`, `docs/`, `README.md` | 콘솔 메뉴 연결, 테스트, 설계 자료 작성 (`feature/main-menu` 브랜치, PR #3) |

팀원별 커밋 이력은 공동 개발 저장소의 Commits / Pull requests 탭에서 확인할 수 있습니다.

## 3. 주요 기능
- **상품 관리:** 상품 등록, 목록·상세 조회, 정보 수정, 삭제, 일반 상품 / 할인 상품 구분
- **장바구니:** 상품 담기(같은 상품은 수량 합산), 제거, 수량 변경, 총액 계산
- **주문:** 장바구니 상품 주문, 재고 확인 및 차감, 주문 내역 조회, 주문 취소 및 재고 복구
- **오류 처리:** 문자 입력, 없는 번호, 재고 초과, 잘못된 가격·할인율, 중복 취소 등을 메시지로 안내하고 프로그램은 계속 실행

## 4. 개발 언어 및 개발 환경
| 항목 | 내용 |
| --- | --- |
| 언어 | Java 21 |
| 개발 도구 | IntelliJ IDEA |
| 형상 관리 | Git, GitHub (브랜치 + Pull Request) |
| 외부 라이브러리 | 없음 (Java 표준 라이브러리만 사용) |
| 데이터 저장 | `ArrayList` 메모리 저장 (DB, 파일 저장 없음) |
| 화면 | 콘솔 |

## 5. 객체지향 설계 구조
클래스 다이어그램: [docs/class-diagram.md](docs/class-diagram.md) · 상세 설계 자료: [docs/design.md](docs/design.md)

![클래스 관계도](docs/class-diagram.png)

![상속 계층도](docs/inheritance-hierarchy.png)

| 원리 | 적용 위치 | 설계 이유 |
| --- | --- | --- |
| 추상성 | `Product` 추상 클래스의 `getFinalPrice()`, `getTypeName()` | 모든 상품은 판매가가 있지만 계산 방법은 종류마다 다르다. 공통 규약만 정하고 구현은 자식에게 맡긴다. |
| 상속성 | `NormalProduct`, `DiscountProduct` extends `Product` | 이름·가격·재고·재고 관리 기능을 부모에 한 번만 작성하고 재사용한다. `DiscountProduct`는 할인율만 추가한다. |
| 다형성 | `CartItem.getSubtotal()`, `Main.printProductList()`, `DiscountProduct.getDetail()` 오버라이딩 | `Product` 타입으로 다루면 실제 객체에 맞는 가격 계산이 호출된다. 새 상품 종류를 추가해도 장바구니·주문 코드는 바꿀 필요가 없다. |
| 은닉성 | 모든 필드 `private`, `decreaseStock()`/`increaseStock()`, 검사가 있는 setter, 읽기 전용 리스트 반환 | 재고가 음수가 되거나 가격이 0원이 되는 것을 막는다. 잘못된 값이면 바꾸지 않고 `false`를 돌려준다. |

**객체 간 협력**
- `Main`은 입력·출력만 하고 `ProductManager`, `Cart`, `OrderManager`에게 처리를 맡긴다.
- 주문: `OrderManager.placeOrder(cart)` → 모든 상품 재고 확인 → `decreaseStock()` → `OrderItem`·`Order` 생성 → 장바구니 비우기
- 취소: `OrderManager.cancelOrder(id)` → `Order.cancel()` → `OrderItem.restoreStock()` → `Product.increaseStock()`
- 오류 처리는 예외 대신 `boolean`/`null` 반환과 `if` 검사로 한다. 객체는 규칙 검사, Main은 메시지 출력을 맡는다.

## 6. 프로젝트 폴더 구조 및 주요 클래스
```
box/
├── README.md                  프로젝트 설명 (이 문서)
├── box_최종발표자료.pdf        최종 발표 자료 (교수님 필수 8개 항목)
├── .gitignore                 컴파일 결과물·IDE 설정 제외
├── src/
│   ├── Main.java              콘솔 메뉴 출력과 입력 처리 (기능은 아래 객체에 위임)
│   ├── product/
│   │   ├── Product.java           상품 추상 클래스 (공통 필드, 재고 관리, 추상 가격 메소드)
│   │   ├── NormalProduct.java     일반 상품 (판매가 = 정가)
│   │   ├── DiscountProduct.java   할인 상품 (판매가 = 정가에서 할인율 적용)
│   │   └── ProductManager.java    상품 목록 관리 (등록·조회·수정·삭제)
│   ├── cart/
│   │   ├── CartItem.java          장바구니 항목 (상품 + 수량, 소계 계산)
│   │   └── Cart.java              장바구니 (담기·제거·수량 변경·총액)
│   └── order/
│       ├── OrderStatus.java       주문 상태 (주문 완료 / 주문 취소)
│       ├── OrderItem.java         주문 항목 (주문 시점의 이름·가격 저장, 재고 복구)
│       ├── Order.java             주문 1건 (총액 계산, 취소)
│       └── OrderManager.java      주문 생성·조회·취소
├── tests/
│   ├── ShopTest.java          자동 테스트 (41개 항목)
│   ├── test-output.txt        자동 테스트 실행 결과
│   └── test-results.md        자동·콘솔 테스트 결과 정리
└── docs/
    ├── class-diagram.md       UML 클래스 다이어그램 (Mermaid)
    ├── class-diagram.png      클래스 관계도 이미지 (OOP 원리 적용 위치 표시)
    ├── inheritance-hierarchy.png  상품 상속 계층도 이미지
    ├── design.md              클래스 책임, OOP 적용, 실행 흐름, 설계 개선 이력
    └── ai-usage.md            생성형 AI 활용 및 코드 검토·수정 내역
```

## 7. 프로그램 실행 방법
**IntelliJ IDEA**
1. **파일 → 열기**로 이 폴더(`box`)를 연다.
2. **파일 → 프로젝트 구조 → 프로젝트**에서 SDK를 Java 21로 설정한다.
3. 프로젝트 창에서 `src` 폴더 우클릭 → **디렉터리 표시 → 소스 루트** (이미 파란색이면 생략)
4. `src/Main.java`를 열고 `main` 왼쪽의 ▶ → **'Main.main()' 실행**
5. 시연용 상품 4개(볼펜, 노트, 무선 마우스, 키보드)가 등록된 상태로 시작한다.

**터미널 (macOS / Linux / Git Bash, 이 폴더에서)**
```
javac -encoding UTF-8 -d out src/*.java src/*/*.java
java -cp out Main
```

**자동 테스트 실행:** [tests/test-results.md](tests/test-results.md) 참고

## 8. 테스트 수행 결과
- **자동 테스트 (`tests/ShopTest.java`):** 41개 항목 모두 통과 (2026-11-25, Java 21) → [test-output.txt](tests/test-output.txt)
- **콘솔 실행 테스트:** 12개 시나리오 모두 정상 → [test-results.md](tests/test-results.md)

| 기능 | 주요 확인 내용 | 결과 |
| --- | --- | --- |
| 상품 관리 | 일반·할인 가격 계산, 잘못된 가격·할인율 거부, 없는 번호 처리 | 정상 |
| 장바구니 | 수량 합산, 재고 초과 거부, 총액 47,500원 계산, 수량 변경·제거 | 정상 |
| 주문 | 재고 차감, 재고 부족 시 주문 거부(재고·장바구니 유지) | 정상 |
| 주문 취소 | 재고 복구, 중복 취소 거부 | 정상 |
| 잘못된 입력 | 문자·너무 큰 숫자 입력 시 재입력 요청 | 정상 |

## 9. 생성형 AI 활용 및 코드 검토·수정 내역
상세 기록: [docs/ai-usage.md](docs/ai-usage.md)

| 항목 | 내용 |
| --- | --- |
| 사용 도구 | Claude |
| 활용 수준 | 4단계 (전체 코드 초안을 AI로 생성한 뒤 팀이 검토·수정) |
| 주요 활용 내용 | 클래스 구조 검토, 전체 코드 초안 생성, 테스트 코드 작성, 문서 초안 |
| 팀이 직접 결정한 설계 | 주제와 기능 목록, 패키지·클래스 구조, `Product` 추상 클래스와 일반/할인 상품 상속, 가격 계산 오버라이딩, 역할 분담 |
| 검토·수정한 부분 | 수업에서 배우지 않은 `throw`/`try-catch`를 발견하여 `boolean`/`null` 반환 방식으로 변경 요청, 교재(명품 자바 프로그래밍) 범위와 설명 가능성을 기준으로 이 방식을 최종 유지하기로 결정, 담당 영역별로 코드를 나누어 직접 커밋하며 흐름 확인 (자세한 내용은 `docs/ai-usage.md`) |

**주요 프롬프트 (실제로 한 요청 요약)**
1. "우리가 정한 클래스 구조(`Product` 추상 클래스 + 일반/할인 상품, 장바구니, 주문)를 검토하고 구현 순서를 제안해 줘"
2. "시간이 부족하니 프로그램 전체 코드를 먼저 만들어 주고, 기능별로 나눠서 커밋할 수 있게 해 줘"
3. "수업에서 배우지 않은 `throw`, `try-catch`를 빼고, 실패는 `boolean`/`null` 반환과 `if`로 처리하도록 바꿔 줘"
4. "교수님 최종 제출 지침에 맞춰 테스트, 설계 문서, README를 정리해 줘"
5. "팀원 A, B가 각자 브랜치에서 올릴 커밋 순서와 커밋 메시지를 안내해 줘"

## 10. 객체지향 설계 개선 (초기 → 최종)
초기 구조를 검토하면서 발견한 문제와 개선 내용입니다. 자세한 설명: [docs/design.md](docs/design.md) 6절

| 초기 설계 | 최종 설계 | 이유 |
| --- | --- | --- |
| 재고를 setter로만 변경 | `decreaseStock()` / `increaseStock()` 추가 | 재고 검사를 한 곳에 모으기 위해 |
| 주문 상태를 문자열로 관리 | `OrderStatus` enum 추가 | 잘못된 상태 값 방지 |
| `OrderItem`이 `Product`만 참조 | 주문 시점 이름·가격 저장 | 상품 가격이 바뀌어도 과거 주문 금액 유지 |
| 오류를 예외(`throw`)로 처리 | `boolean`/`null` 반환 + `if` 검사 | 수업 범위 안에서 이해·수정 가능, 출력 책임을 Main으로 분리 |
| 숫자 입력을 `try-catch`로 검사 | `isNumber()`로 검사 후 변환 | 예외 없이 잘못된 입력 처리 |
| 주문 시 재고를 하나씩 차감 | 전체 확인 후 한꺼번에 차감 | 일부 상품만 차감되는 문제 방지 |

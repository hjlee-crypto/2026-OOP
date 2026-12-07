# 편의점 POS 시스템

객체지향 프로그래밍 기말 프로젝트입니다. Java로 편의점 판매 흐름을 구현하고, 같은 POS 업무 로직을 콘솔과 로컬 브라우저 화면에서 사용할 수 있도록 구성했습니다.

## 팀 구성

| 팀원 | 기여도 |
|---|---:|
| 2593027 김은성 | 50% |
| 2591026 이석준 | 50% |

## 역할분담
김은성: 핵심로직 개발 및 시스템 통합
- 장바구니관리
- 현금 카드결제 시스템
- 가상카드 승인 서버
- pos서비스 통합
- 프로그램 실행 및 통합 테스트

이석준: 상품 모델링 및 할인판매 기록관리 
- 상품 클래스설계
- 일반 판매제한 상품 구현
- 할인정책
- 판매기록관리
- 개별 기능 테스트

## 클래스별 역할분담
김은성: Cart, PaymentMethod, CashPayment, CardPayment, CardServer, PosService, Main

이석준: Product, GeneralProduct, RestrictedProduct, DiscountPolicy, NoDiscount, PercentDiscount, SaleRecord

## 프로젝트 기능

- 상품 목록 및 바코드 검색
- 장바구니 추가·삭제·초기화, 같은 상품 수량 증가
- 재고 확인 및 할인 가능 상품 10% 할인
- 현금 결제와 거스름돈 계산
- 테스트 카드 잔액을 사용하는 모의 카드 결제
- 성인 확인이 필요한 상품의 판매 제한
- 결제 성공 후 재고 차감과 판매 기록 저장
- 판매 내역과 전체 매출 조회
- 브라우저 POS에서 상품 조회·결제·영수증 인쇄

실제 카드사, 데이터베이스, 영속 저장소에는 연결하지 않습니다. 상품·재고·카드 잔액·판매 내역은 실행 중 메모리에 유지되며 프로그램을 종료하면 초기화됩니다. 브라우저 서버는 로컬 주소 127.0.0.1에서 실행됩니다.

## 개발 환경
- 개발언어: Java
- Java실행환경 : JDK 17 이상 (개발 및 테스트환경: JDK 21)
- 개발 도구: Visual Studio Code
- 실행 환경: macOS 및 Java 지원 환경
- 사용자 인터페이스: 콘솔, 웹UI
- 웹서버: JDK내장 HttpServer
- 형상 관리: Git, GitHub
- 주요 자료구조: ArrayList
- 외부 라이브러리 및 프레임워크: 사용X
- 데이터 저장방식: 프로그램 실행 중 메모리저장 

## 폴더 구조

~~~text
.
├── src/
│   ├── Main.java
│   ├── WebPosApplication.java
│   ├── TestPosService.java
│   ├── product/
│   │   ├── Product.java
│   │   ├── GeneralProduct.java
│   │   └── RestrictedProduct.java
│   ├── cart/Cart.java
│   ├── discount/
│   │   ├── DiscountPolicy.java
│   │   ├── NoDiscount.java
│   │   └── PercentDiscount.java
│   ├── payment/
│   │   ├── PaymentMethod.java
│   │   ├── CashPayment.java
│   │   ├── CardPayment.java
│   │   └── CardServer.java
│   ├── sale/SaleRecord.java
│   └── service/PosService.java
├── web-pos/
│   ├── index.html
│   ├── app.js
│   └── styles.css
└── start_web_pos.command
~~~

- Main: 콘솔 메뉴와 초기 상품 구성
- WebPosApplication: 브라우저 요청을 PosService에 전달하는 로컬 HTTP 서버
- PosService: 상품, 장바구니, 할인, 결제 및 판매 기록을 연결
- TestPosService: 별도 시험 상품을 등록해 주요 서비스 흐름을 확인

## 실행 방법

프로젝트 폴더에서 JDK 17 이상을 사용합니다.

### 전체 소스 컴파일

~~~bash
mkdir -p build
find src -name '*.java' -print0 | xargs -0 javac --release 17 --add-modules jdk.httpserver -encoding UTF-8 -d build
~~~

### 콘솔 POS 실행

~~~bash
java --add-modules jdk.httpserver -cp build Main
~~~

### 브라우저 POS 실행

macOS에서는 실행 파일을 사용합니다.

~~~bash
./start_web_pos.command
~~~

또는 위 컴파일 후 다음과 같이 실행할 수 있습니다.

~~~bash
java --add-modules jdk.httpserver -Dpos.webRoot=web-pos -cp build WebPosApplication
~~~

브라우저에서 http://127.0.0.1:8765 를 엽니다. 포트가 이미 사용 중이면 기존 POS 서버를 종료하거나 다른 포트를 지정합니다.

~~~bash
java --add-modules jdk.httpserver -Dpos.webRoot=web-pos -cp build WebPosApplication --port 8766
~~~

코드를 수정한 경우 실행 중인 서버를 종료한 후 다시 실행해야 변경 내용이 반영됩니다.

## 현재 POS 상품 목록

실행용 카탈로그는 Main.createPosService()에서 등록합니다. 콘솔과 브라우저가 이 메서드를 함께 사용합니다.

| 바코드 | 상품 | 가격 | 초기 재고 | 유형·할인 |
|---|---|---:|---:|---|
| 105 | 삼각김밥 | 1,300원 | 25 | 일반·할인 가능 |
| 106 | 컵라면 | 1,400원 | 40 | 일반·할인 불가 |
| 107 | 생수 | 1,000원 | 50 | 일반·할인 불가 |
| 108 | 도시락 | 4,800원 | 10 | 일반·할인 가능 |
| 109 | 샌드위치 | 2,800원 | 12 | 일반·할인 가능 |
| 110 | 아이스크림 | 1,500원 | 35 | 일반·할인 가능 |
| 111 | 충전케이블 | 8,000원 | 8 | 일반·할인 불가 |
| 112 | 소주 | 2,000원 | 20 | 성인 확인 필요 |
| 113 | 담배 | 4,500원 | 50 | 성인 확인 필요 |
| 114 | 와인 | 15,000원 | 5 | 성인 확인 필요 |

할인 대상 일반 상품에 10% 할인을 적용합니다. 성인 확인 상품은 할인하지 않습니다.

### 테스트 카드

CardServer에 등록된 모의 카드입니다. 실제 결제망과 연결되지 않습니다.

| 카드번호 | 시작 잔액 |
|---|---:|
| 1001 | 8,000원 |
| 1002 | 5,000원 |
| 1003 | 20,000원 |

## 객체지향 설계

### 은닉성

Product의 바코드·상품명·가격·재고, Cart의 목록, CardServer의 카드 정보, PosService의 내부 목록은 private으로 관리합니다. 재고는 Product.decreaseStock()에서 유효 수량을 확인한 뒤 차감합니다. PosService.getProducts()와 getSaleRecords()는 목록 사본을 반환합니다.
외부에서 객체의 내부 데이터를 직접 변경하지 못하도록하여 잘못된 재고 및 잔액 변경을 방지하기위해 은닉성을 적용했습니다.

### 상속성

추상 클래스 Product를 GeneralProduct와 RestrictedProduct가 상속합니다. 공통 상품 정보는 부모 클래스에 두고, 할인 가능 여부와 판매 조건은 각 하위 클래스가 구현합니다.

상품의 공통 기능을 재사용하여 코드 중복을 줄이기위해 상속성을 적용했습니다.

### 다형성

PosService는 PaymentMethod 타입의 결제 객체를 checkout()에서 사용합니다. CashPayment와 CardPayment가 pay()를 각 방식에 맞게 구현합니다. 
할인도 DiscountPolicy 참조로 관리하며 NoDiscount와 PercentDiscount가 서로 다른 계산을 수행합니다. 
Product타입으로 GeneralProduct와 RestrictedProduct객체를 함께 관리하며, canSell 과 isDiscountable을 호출할 때 실제 상품 유형에 따라 서로다른 동작이 실행됩니다.

### 추상성

Product는 추상 클래스로서 isDiscountable()과 canSell()을 하위 클래스가 구현하도록 합니다. PaymentMethod와 DiscountPolicy는 결제·할인 객체가 제공해야 하는 메서드를 인터페이스로 정의합니다.

공통 기능과 세부 구현방식을 분리하고 새로운 상품유형, 결제수단, 할인정책을 추가하기 쉽도록 추상성을 적용했습니다.

### 주요 역할 분리

Cart는 상품 수량과 소계를 관리하고, 할인 클래스는 할인액을 계산하며, 결제 클래스는 결제 승인 여부를 반환합니다. PosService.checkout()은 판매 순서를 조정합니다. 결제가 성공한 후 재고를 차감하고 SaleRecord를 저장합니다.

## 설계 개선 기록

- 장바구니 자료구조를 고정 배열에서 ArrayList로 바꾸어 상품 종류 수 제한을 없앴습니다.
- 같은 바코드 상품을 다시 담으면 새 항목 대신 수량을 증가시킵니다.
- 상품별 할인 가능 여부를 두어 할인 대상 상품의 금액만 계산합니다.
- 카드 결제 요청(CardPayment)과 모의 승인 및 잔액 관리(CardServer)를 분리했습니다.
- PosService가 동일한 CardServer를 보유해 결제 간 잔액 상태를 유지합니다.
- 결제 승인 뒤에 재고 차감과 판매 기록 저장을 수행합니다.
- 콘솔과 브라우저에서 Main.createPosService()를 사용해 상품 구성과 PosService 로직을 공유합니다.

## 테스트 및 실행 확인

전체 Java 소스를 별도 임시 빌드 디렉터리에 컴파일하고 TestPosService를 실행했습니다. 컴파일은 성공했고, 아래 출력과 상태를 확인했습니다.

| 항목 | 확인 결과 |
|---|---|
| 등록·검색 | 시험 상품 4종 등록, 바코드 101에서 콜라 검색 |
| 장바구니·할인 | 콜라 2개와 과자 1개, 소계 5,500원, 할인 400원 |
| 현금 결제 | 결제 5,100원, 거스름돈 4,900원, 결제 후 콜라 18개·과자 29개 |
| 카드 결제 | 카드 1001로 6,000원 결제 성공, 콜라 재고 15개 |
| 잔액 부족 | 다음 4,000원 결제 실패, 재고 15개와 장바구니 2개 유지 |
| 판매 제한 | 성인 확인 전 맥주 결제 거부, 재고 유지 |
| 판매 완료 | 확인 후 맥주 3,000원 결제 성공 |
| 매출 집계 | 성공 거래 3건, 총 14,100원 |

**시험 데이터와 실행 상품은 서로 다릅니다.** TestPosService는 101–104번 콜라·과자·우유·맥주로 독립된 PosService를 구성합니다. 현재 실행 카탈로그 105–114번 10개 상품을 대상으로 작성된 전용 회귀 테스트는 아닙니다. 따라서 위 결과는 TestPosService의 네 상품 시험 데이터에 대한 실행 결과입니다.


## 개발과정에서 발생한 오류 및 수정내용
문제점: 고정배열 상품종류 제한 / 수정: ArrayList를 사용하여 동적으로 상품을 관리하도록 변경함
문제점: ArrayList의 원소 접근 및 수정방식을 혼동함 / 수정: get, set, add, remove를 활용하여 수정
문제점: 카드결제시 서버 객체의 상태유지 문제 검토 / 수정: 기존 CardServer 객체를 생성자로 전달하는 방식으로 설계함
문제점: 장바구니 초기화 시 이전판매 기록에 영향을 줄 가능성이 있었음 / 수정: SaleRecord에 결제당시의 상품 및 금액정보를 별도로 저장함
문제점: 상품목록을 외부에서 직접 변경할 가능성이 있었음 / 수정: ArrayList의 복사본을 반환하도록 수정하였다.

## 생성형 AI 활용

- 활용 수준: 3단계 — 주요 기능과 클래스 구조 설계·구현에 적극 활용
- ChatGPT: Java 구조 및 코드 작성 지원, 오류 분석, 테스트와 브라우저 POS 코드 생성
- Codex: 현재 소스와 과제 기준 대조, 별도 위치 컴파일 및 테스트 실행, README와 PDF 제작

주요 요청은 클래스 역할 설계, ArrayList 전환 검토, 카드 결제 책임 분리, 기존 코드 오류 점검, 통합 테스트, Java 서비스와 연결되는 브라우저 화면 구성 등이었습니다. 제안된 결과는 실제 소스와 대조하고 컴파일·실행 결과를 확인했습니다. 브라우저 POS는 기존 Java 상품과 PosService에 요청을 전달하며 독립 상품 목록이나 결제 규칙을 따로 구현하지 않습니다.

## 현재 구현 범위와 한계

- 브라우저 POS는 로컬 단일 실행을 위한 화면입니다.
- 상품, 재고, 카드 잔액, 판매 기록은 메모리에만 존재합니다.
- 카드 서버는 결제 과정을 보여주는 가상 객체이며 실제 금융기관 서버가 아닙니다.
- WebPosApplication은 로컬 주소에서만 요청을 받습니다.

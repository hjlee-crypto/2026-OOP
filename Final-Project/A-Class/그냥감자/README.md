# 은행 계좌 및 금융상품 관리 시스템

## 1. 프로젝트 개요
- **프로젝트명**: 은행 계좌 및 금융상품 관리 시스템
- **개발 목적**: 객체지향 4대 원칙(추상화·상속·다형성·캡슐화)을 실제로 동작하는 콘솔 프로그램으로 구현하며 체득하는 것을 목표로 합니다. 계좌와 금융상품이라는 현실의 개념을 클래스로 모델링하고, 상품이 추가되어도 기존 코드를 수정하지 않는 확장 가능한 구조(개방-폐쇄 원칙)를 설계·검증합니다.
- **주요 기능**:
  1. 계좌 관리 — 계좌 종류(입출금·예금·적금)별 개설, 계좌번호 자동 발급, 계좌 조회
  2. 입출금 — 입금·출금 처리, 잔액 부족·비정상 금액 예외 처리
  3. 이자 계산 — 계좌 종류별 이자율 적용, 이자 지급(적금은 만기 1회 지급)

## 2. 팀 구성
| 팀원 | 역할 분담 |
|---|---|
| 김민서 | 화면·통합 — Console 입출력 및 입력 검증, Main 메뉴 흐름과 시연 시나리오, README 작성 |
| 유민지 | 모델·도메인 설계 — Account 추상 클래스 및 계좌 종류별 하위 클래스, InterestPolicy 이자 계산 구현 |
| 윤시원 | 서비스·예외 처리 — Bank, AccountRepository, AccountFactory 구현, 예외 계층 설계 |

## 3. 개발 환경
| 항목 | 내용 |
|---|---|
| 언어 / 버전 | Java (JDK 11 이상) |
|  개발 도구  | IntelliJ IDEA (Community Edition 이상), JDK 17 권장 |
| 사용 라이브러리 | 없음 (JDK 표준 라이브러리만 사용 — java.util.Scanner, java.util.List, java.util.Map 등) |

## 4. 프로젝트 폴더 구조
```text
src/
└── com/
    └── bank/
        ├── Main.java
        ├── view/
        │   └── Console.java        # 화면 입출력
        ├── model/          # 계좌 클래스 및 이자 정책
        ├── service/        # 계좌 저장소 및 은행 창구
        └── exception/      # 예외 클래스
```

- 각 디렉터리·파일의 역할:

### 디렉터리 역할

| 디렉터리 | 역할 |
|---|---|
| `src/` | 전체 소스 코드의 루트. 컴파일 대상 경로 |
| `com/bank/` | 프로그램의 최상위 패키지. 진입점(Main)이 위치 |
| `com/bank/model/` | 도메인 모델 계층. 계좌의 상태와 계산 규칙을 담는 클래스 |
| `com/bank/service/` | 저장·관리 계층. 계좌 객체를 보관·검색하고 작업을 조립 |
| `com/bank/view/` | 화면 계층. 콘솔 입출력만 담당하며 계산 로직 없음 |
| `com/bank/exception/` | 예외 계층. 프로그램 전용 예외 타입 정의 |

### 파일 역할

| 파일 | 역할 |
|---|---|
| `Main.java` | 프로그램 진입점. 메뉴 출력·입력 분기·예외 처리만 하고 실제 계산은 각 객체에 위임 |
| `Account.java` | 계좌 추상 클래스. 계좌번호·예금주·잔액·이자율을 private으로 보유하고 입금·출금·이자 지급 절차를 제공. calculateInterest()는 추상 메서드 |
| `CheckingAccount.java` | 입출금 계좌. Account를 상속하고 낮은 이자율의 단리 이자를 구현 |
| `SavingsAccount.java` | 예금 계좌. Account를 상속하고 높은 이자율의 단리 이자를 구현 |
| `InstallmentAccount.java` | 적금 계좌. Account를 상속하고 회차별 예치 가중치를 반영한 이자를 구현. 만기 1회 지급 상품 |
| `InterestPolicy.java` | 이자 계산 인터페이스. calculate()와 isPayableOnce()를 규약으로 정의하고 구현체 3종을 중첩 클래스로 포함 |
| `AccountFactory.java` | 계좌 생성 팩토리. 종류 코드를 받아 해당 계좌 객체를 생성하고 화면 표시용 정보를 함께 제공. 새 상품 추가 시 수정 지점을 이곳으로 한정 |
| `Bank.java` | 은행 창구 역할. 계좌 개설·조회·이자 일괄 계산·계좌번호 발급을 담당하되 실제 계산은 Account와 InterestPolicy에 위임 |
| `AccountRepository.java` | 계좌 저장소. 계좌번호를 키로 계좌 객체를 보관·검색하고 목록 조회 기능 제공 |
| `Console.java` | 화면 입출력. 메뉴·안내 메시지 출력, 사용자 입력을 받아 전달. 금액·개월 수 변환과 형식 검증 담당 |
| `BankException.java` | 프로그램 전용 예외의 공통 부모. Main은 이 타입 하나만 처리 |
| `InsufficientBalanceException.java` | 잔액 부족 시 발생. 계좌번호·요청액·현재 잔액을 담아 안내 |
| `AccountNotFoundException.java` | 존재하지 않는 계좌번호 조회 시 발생 |
| `InvalidAmountException.java` | 금액이 0 이하이거나 형식이 잘못된 경우 발생 |
| `InvalidInputException.java` | 메뉴 번호·계좌 종류 등 입력값이 유효하지 않은 경우 발생 |
| `UnsupportedAccountTypeException.java` | 지원하지 않는 계좌 종류 코드 요청 시 발생 |

## 5. 실행 방법

1. **설치**
   - JDK 11 이상을 설치합니다 (JDK 17 권장).
   - 설치 확인: 터미널에서 `java -version`, `javac -version` 실행 시 버전이 출력되면 정상입니다.
   - 외부 라이브러리를 사용하지 않으므로 추가 설치는 필요 없습니다.

2. **빌드**
   - 프로젝트 루트(`src` 폴더가 있는 위치)에서 아래 명령을 실행합니다.
   - macOS / Linux:
     ```
     javac -encoding UTF-8 -d out -sourcepath src $(find src -name "*.java")
     ```
   - Windows PowerShell:
     ```
     javac -encoding UTF-8 -d out -sourcepath src (Get-ChildItem -Recurse src\*.java).FullName
     ```
   - IntelliJ IDEA 사용 시: `Build` → `Rebuild Project` (단축키 `Ctrl+Shift+F9`)

3. **실행**
   - 빌드 후 아래 명령으로 실행합니다.
     ```
     java -cp out com.bank.Main
     ```
   - IntelliJ IDEA 사용 시: `Main.java`를 열고 `main` 메서드 왼쪽의 실행 버튼(▶) 클릭
   - 실행하면 메뉴가 출력되며, 번호를 입력해 기능을 사용합니다.

4. **필요한 설정**
   - **인코딩**: 소스와 콘솔 모두 UTF-8로 설정해야 한글이 깨지지 않습니다.
     - Windows 콘솔: 실행 전 `chcp 65001` 입력
     - 또는 실행 시 `java -Dfile.encoding=UTF-8 -cp out com.bank.Main`
     - IntelliJ: `Settings` → `Editor` → `File Encodings`에서 Global / Project / Default Encoding을 모두 UTF-8로 설정
   - **소스 루트**: IntelliJ에서 `src` 폴더가 Sources Root(파란색)로 지정되어 있어야 합니다.
   - **JDK 지정**: `File` → `Project Structure` → `Project` → SDK를 JDK 11 이상으로 선택합니다.

## 6. OOP 적용 내용

| 원칙 | 적용 클래스 | 설계 이유 |
|---|---|---|
| 은닉성(캡슐화) | `Account` | 계좌번호·예금주·잔액·이자율을 모두 `private`으로 선언하고 setter를 두지 않았습니다. 잔액 변경은 `deposit()`, `withdraw()`, `applyInterest()` 같은 검증된 메서드를 통해서만 가능하므로 외부에서 잔액을 임의로 조작할 수 없습니다. 거래 기록용 `record()`는 `protected`로 두어 하위 클래스까지만 접근하도록 제한했습니다. |
| 상속성 | `Account` → `CheckingAccount`, `SavingsAccount`, `InstallmentAccount` | 계좌번호·예금주·잔액·이자율 필드와 입금·출금·이자 지급 절차를 상위 클래스 `Account`에 한 번만 구현하고, 하위 클래스는 이를 물려받아 재사용합니다. 하위 클래스는 이자 계산 방식만 각자 구현하므로 중복 코드가 없고, 공통 로직 수정 시 `Account` 한 곳만 고치면 됩니다. |
| 다형성 | `Account` 타입으로 처리되는 `Bank.applyInterestToAll()`, `AccountRepository.findAll()` | `List<Account>`에 서로 다른 세 종류의 계좌를 함께 담고, `for (Account account : accounts) account.applyInterest();` 한 줄로 순회합니다. 실제 실행되는 이자 계산은 각 객체의 타입에 따라 달라지므로(입출금 450원, 예금 108,500원, 적금 97,500원), 상위 타입 하나로 서로 다른 동작을 처리합니다. |
| 추상성 | `Account`(추상 클래스), `InterestPolicy`(인터페이스) | `Account`는 공통 상태와 절차만 정의하고 `calculateInterest()`를 추상 메서드로 선언하여 구체적 계산은 하위 클래스에 위임합니다. 이자 계산 규칙은 `InterestPolicy` 인터페이스로 분리해 `calculate()`와 `isPayableOnce()`라는 규약만 정하고, 실제 계산은 구현체가 담당합니다. 그 결과 새로운 계좌 종류나 이자 규칙을 추가할 때 기존 클래스를 수정하지 않아도 됩니다(개방-폐쇄 원칙). |

## 7. 생성형 AI 활용

| 항목 | 내용 |
|---|---|
| 사용 도구 | Helpy Chat (Elice), ChatGPT (OpenAI) |
| 활용 수준 (0~4단계) | 4단계 — AI가 생성한 코드를 기반으로 프로젝트를 구성하고, 팀이 직접 검토·수정·검증하여 최종 코드를 완성함 |
| 주요 활용 내용 | ① 계좌 클래스 계층 및 이자 계산 인터페이스 구조 초안 생성 ② 입금·출금·이자 계산 메서드 초안 생성 ③ 예외 클래스 계층 초안 생성 ④ 컴파일·실행 오류 원인 분석 ⑤ README 문서 구성 |
| 코드 수정 사항 | ① 기능 범위를 계좌관리·입출금·이자 계산 3개로 축소 (이체·고객관리·거래내역 제거) ② 클래스 35개 → 16개로 통합 ③ 적금 이자 중복 지급을 오버라이딩 방식에서 InterestPolicy.isPayableOnce() 방식으로 변경 ④ 금액 타입을 double에서 long + basis point 정수 연산으로 변경 ⑤ 문자 입력·음수·0원·없는 계좌번호 등 예외 처리 보강 ⑥ record 메서드명 변경 |

## 8. 기능 테스트 결과

| 기능 | 테스트 내용 | 정상 실행 여부 | 오류 수정 내용 |
|---|---|---|---|
| 계좌 개설 | 입출금·예금·적금 3종 계좌를 각각 개설하고 계좌번호가 자동 발급되는지 확인 (C-1005 / S-1006 / I-1007) | 정상 | 지원하지 않는 종류 코드(9) 입력 시 UnsupportedAccountTypeException으로 안내하도록 처리. 빈 예금주명 입력도 차단 |
| 입금 | 입출금 계좌에 500,000원 입금 후 잔액이 700,000원이 되는지 확인 | 정상 | 음수 금액·0원·문자 입력 시 InvalidAmountException / InvalidInputException으로 안내하고 잔액은 변경되지 않도록 처리 |
| 출금 | 700,000원 잔액에서 250,000원 출금 후 잔액 450,000원 확인 | 정상 | 잔액 초과 출금 시 InsufficientBalanceException이 계좌번호·요청액·현재 잔액을 담아 발생하고, 잔액이 그대로 유지되는 것을 확인 |
| 이자 계산 (입출금) | 입출금 계좌에 이자 계산 실행 → 450원 지급 확인 | 정상 | double 연산의 소수점 오차를 없애기 위해 long 원 단위와 basis point 정수 연산(balance * RATE_BP / 10000)으로 변경 |
| 이자 계산 (예금) | 예금 계좌에 이자 계산 실행 → 108,500원 지급 확인 | 정상 | 위와 동일하게 정수 연산으로 통일 |
| 이자 계산 (적금) | 적금 계좌에 이자 계산 실행 → 97,500원 지급 확인 | 정상 | 회차별 예치 가중치 n(n+1)/2 단리를 적용하도록 계산식 수정 |
| 적금 중복 지급 방지 | 적금에 이자 계산을 2회 연속 실행하여 2회차에 0원이 지급되는지 확인 | 정상 | 하위 클래스에서 applyInterest()를 오버라이딩하던 방식을 제거하고, InterestPolicy.isPayableOnce()로 지급 여부를 선언하도록 변경. 지급 절차는 Account.applyInterest() 한 곳에만 존재 |
| 전체 계좌 조회 | 등록된 모든 계좌를 List<Account>로 순회하며 종류·잔액·이자율을 출력하는지 확인 | 정상 | 상위 타입(Account)으로 순회하도록 구현하여 계좌 종류별 분기문 없이 출력되도록 정리 |
| 예외 처리 (없는 계좌) | 존재하지 않는 계좌번호(Z-9999)로 입금·출금 시도 | 정상 | AccountNotFoundException으로 안내하고 프로그램이 종료되지 않도록 Main에서 BankException 일괄 처리 |
| 예외 처리 (잘못된 입력) | 금액에 문자(abc) 입력, 메뉴에 범위 밖 번호 입력 | 정상 | Scanner.nextInt() 사용 시 발생하던 InputMismatchException을 제거하고, 문자열로 입력받아 Console에서 형식 검증하도록 변경 |

## 9. 객체지향 설계 개선 내용

| 구분 | 초기 설계 | 최종 설계 | 변경 이유 |
|---|---|---|---|
| 기능 범위 | 계좌관리·입출금·이체·고객관리·거래내역 조회까지 포함 | 계좌관리·입출금·이자 계산 3개 기능으로 축소 | 과제 평가 기준이 기능 개수가 아니라 설계 적절성과 핵심 기능의 완성도에 있음. 기능을 줄이고 남은 기능의 예외 처리와 검증을 강화하는 방향이 평가에 유리하다고 판단함 |
| 클래스 구조 | 35개 파일 (Service 계층 6개, View 계층 2개, 예외 6종 등) | 16개 파일 (Service 2개, View 1개, 예외 6종) | 위임 호출만 수행하던 AccountService·TransferService·InterestService·AccountNumberGenerator를 Bank로 통합하고, ConsoleView와 InputReader를 Console 하나로 합침. 클래스 수를 줄여 팀 전원이 전체 코드를 설명할 수 있는 범위로 맞춤 |
| 적금 이자 지급 방식 | InstallmentAccount가 applyInterest()를 오버라이딩하여 중복 지급을 차단 | InterestPolicy.isPayableOnce()로 지급 여부를 선언하고, 지급 절차와 플래그는 Account.applyInterest() 한 곳에서 처리 | 오버라이딩 방식은 지급 절차가 상위·하위 클래스 두 곳에 중복되어 규칙 변경 시 양쪽을 함께 고쳐야 했음. 지급 절차를 한 곳으로 모아 중복을 제거하고, 하위 클래스는 이자 계산 방식에만 집중하도록 역할을 분리함 |
| 금액 타입 | double 사용 | long(원 단위) + basis point 정수 연산 | double은 이자 계산에서 부동소수점 오차가 발생할 수 있음. 금액을 원 단위 정수로 다루고 이자율을 basis point(1/10000) 정수로 표현하여 오차 없는 계산을 보장함 |
| 입력 처리 | 모델 클래스가 Scanner를 생성자로 받아 직접 입력받고 출력까지 수행 | Console이 입력·출력을 전담하고, 모델은 계산만 수행 | 모델이 콘솔 입출력에 의존하면 GUI·웹으로 전환할 수 없고 테스트도 어려움. 화면 계층을 분리하여 모델이 순수하게 상태와 계산만 담당하도록 개선함 |
| 예외 처리 | IllegalArgumentException 하나로 통합, 일부 상황은 처리되지 않음 | BankException을 부모로 하는 6종 예외로 세분화 | 잔액 부족·계좌 없음·잘못된 금액·잘못된 입력 등 상황별로 다른 안내가 필요했음. 공통 부모를 두어 Main에서는 BankException 하나만 처리하고, 검증 규칙이 늘어도 catch 절을 수정하지 않도록 함 |
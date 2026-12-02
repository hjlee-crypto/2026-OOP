# 객체지향프로그래밍 팀 프로젝트 README

### 프로젝트 개요

프로젝트명 : 도서관 도서 대출·반납 관리 시스템

개발 목적 : 도서관 도서 대출·반납 관리 시스템을 만들면서 OOP를 실제 클래스 구조와 객체에 적용되도록 하는 연습을 위해 개발.

주요 기능 : 
1) 자료 등록 (도서, 잡지, 참고도서 분류)
2) 자료 검색 (1. 제목 저자로 검색, 2. 대소문자 무시, 3. 부분 일치 검색)
3) 회원 등록 (일반 회원, 학생 회원)
4) 대출 (회원의 도서 연체 여부, 대출 권수, 자료의 대출 여부 상태 검사)
5) 반납 (도서 연체 일수 계산하여 연체료 산출, 자료의 대출 여부 상태 복구)
6) 회원 대출 현황 및 이력 조회 
7) 연체 도서 목록 조회 (예상 연체료 포함하여 조회)
8) 날짜 설정 (시연 때 연체료 산출 등을 위한 기능)


### 팀 구성
팀원 : 2593033 이세준, 2593030 최현성

역할 분담 : 

이세준 (model 패키지, MemberPanel, OverduePanel, LoanTableModel, OverdueTableModel)


최현성 (service, exception, util/SampleDataFactory, MainFrame, BookPanel, AdminPanel, ItemTableModel, Dialogs, Main)


### 개발환경
java : JDK 21

intelliJ IDEA, Git, Github

라이브러리 :

java.time(일자, 일수 계산),

java.util, java.util.stream(자료와 회원 관리 및 검색),

javax.swing, java.awt(ui)

### 프로젝트 폴더 구조
```
src/com/library
├── Main.java        프로그램 시작점 (서비스 생성, 시연 데이터 적재, 메인 창 실행)
├── model            도메인 객체 (자료·회원·대출의 상태와 규칙)
├── service          업무 흐름 (대출·반납 조율, 자료·회원 등록·조회, 날짜 관리)
├── exception        업무 규칙 위반 예외
├── util             시연용 초기 데이터 생성
└── ui               Swing 화면 (업무 로직은 호출만 함)
```

**model 패키지**

| 클래스 | 종류 | 역할 |
|---|---|---|
| Loanable | 인터페이스 | 대출 가능 여부와 대출 기간을 알려 주는 규약 |
| ItemStatus | enum | 자료 상태 (AVAILABLE: 비치 중, ON_LOAN: 대출 중) |
| LibraryItem | 추상 클래스 | 모든 자료의 공통 속성(id, 제목, 저자)과 상태 변경 메소드 |
| Book / Magazine / ReferenceBook | 상속 클래스 | 자료 종류별 대출 기간·연체료 정책 (잡지는 연체료 상한 1,000원) |
| Member | 추상 클래스 | 회원 공통 정보와 대출 목록 관리 (목록은 읽기 전용으로 노출) |
| GeneralMember / StudentMember | 상속 클래스 | 회원 유형별 최대 대출 권수 (일반 5권, 학생 3권) |
| Loan | 일반 클래스 | 한 번의 대출 기록. 반납 예정일, 연체 판정, 연체료 계산 |

**service 패키지**

| 클래스 | 역할 |
|---|---|
| LibraryClock | 시스템 날짜를 한 곳에서 관리 (시연용 날짜 변경 포함) |
| CatalogService | 자료 등록과 검색 (F1, F2) |
| MemberService | 회원 등록과 조회 (F3) |
| LoanService | 대출·반납 흐름 조율, 회원 대출 현황·이력, 연체 목록 (F4~F7) |

**exception 패키지**

| 클래스 | 발생 상황 |
|---|---|
| OverdueMemberException | 연체 중인 자료가 있는 회원이 대출을 시도할 때 |
| LoanLimitExceededException | 회원의 대출 권수가 최대치에 도달했을 때 |
| ItemNotAvailableException | 참고도서를 대출하거나 이미 대출 중인 자료를 대출하려 할 때 |

**util / ui 패키지**

| 클래스 | 역할 |
|---|---|
| SampleDataFactory | 시연용 자료 6종, 회원 2명, 대출·반납 기록 생성 |
| MainFrame | 창과 탭 4개 구성 |
| BookPanel | 자료 검색, 대출, 반납 화면 |
| MemberPanel | 회원 대출 현황과 이력 조회 화면 |
| OverduePanel | 연체 목록과 예상 연체료 화면 |
| AdminPanel | 자료·회원 등록, 시연용 날짜 설정 화면 |
| ItemTableModel / LoanTableModel / OverdueTableModel | 각 표에 보여 줄 데이터 |
| Dialogs | 안내·오류 창 공통 처리 |
| Refreshable | 탭이 선택될 때 화면을 새로고침하는 규약 (MainFrame은 이 인터페이스로만 호출) |

### 실행 방법 설명
1) JDK, intelliJ IDEA 설치 및 저장소 내려받기(git clone https://github.com/churstuv/oop-library-system)
2) File → Project Structure → Project에서 Project SDK를 JDK 21로 설정합니다.
   src 폴더가 소스 루트로 인식되는지 확인. 아니라면 src를 우클릭해 Mark Directory as → Sources Root로 지정.
3) Build → Build Project로 빌드
4) `src/com/library/Main.java` 실행 (Main 클래스의 main 메소드)

### 객체지향 설계 구조
```mermaid
classDiagram
  class Loanable {
    <<interface>>
    +canBeLoaned() boolean
    +getLoanPeriodDays() int
  }
  class LibraryItem {
    <<abstract>>
    -status ItemStatus
    +markOnLoan()
    +markAvailable()
    +calculateLateFee(int) int
  }
  class Book
  class Magazine
  class ReferenceBook
  class Member {
    <<abstract>>
    -activeLoans List~Loan~
    +getMaxLoanCount() int
    +hasOverdue(LocalDate) boolean
    +addLoan(Loan)
    +removeLoan(Loan)
  }
  class GeneralMember
  class StudentMember
  class Loan {
    +isOverdue(LocalDate) boolean
    +calculateFee(LocalDate) int
    +markReturned(LocalDate)
  }
  class LoanService
  class CatalogService
  class MemberService
  class LibraryClock
  class Refreshable {
    <<interface>>
    +refresh()
  }
  class MainFrame
  class BookPanel
  class MemberPanel
  class OverduePanel
  Loanable <|.. LibraryItem
  LibraryItem <|-- Book
  LibraryItem <|-- Magazine
  LibraryItem <|-- ReferenceBook
  Member <|-- GeneralMember
  Member <|-- StudentMember
  Member "1" o-- "*" Loan : activeLoans
  Loan --> LibraryItem
  Loan --> Member
  LoanService --> CatalogService
  LoanService --> MemberService
  LoanService --> LibraryClock
  LoanService o-- "*" Loan
  Refreshable <|.. BookPanel
  Refreshable <|.. MemberPanel
  Refreshable <|.. OverduePanel
  MainFrame --> Refreshable
  BookPanel --> LoanService
  MemberPanel --> LoanService
  OverduePanel --> LoanService
```

**관계 요약**

| 관계 | 의미 |
|---|---|
| LibraryItem → Loanable (구현) | 자료는 대출 규약을 따른다 |
| Book, Magazine, ReferenceBook → LibraryItem (상속) | 자료 종류별 대출 정책 차이 |
| GeneralMember, StudentMember → Member (상속) | 회원 유형별 대출 한도 차이 |
| Member ◇ Loan (집합) | 회원이 현재 대출 목록을 가짐 |
| LoanService → CatalogService, MemberService, LibraryClock (의존) | 자료·회원 조회, 현재 날짜 조회 |
| 화면 패널 → LoanService (의존) | 화면 입력을 업무 흐름에 연결. 서비스는 화면을 참조하지 않음 |
| MainFrame → Refreshable | 패널의 구체 타입을 모르고 새로고침을 요청 |

### OOP 적용 내용과 설계이유 설명

**은닉성** :

1) LibraryItem.status : 자료 상태(비치 중, 대출 중)는 `markOnLoan()`과 `markAvailable()`로만 바꿀 수 있게 함. 처음에는 status를 직접 바꿀 수 있었는데, 이미 대출 중인 책이 또 대출되는 실수가 생길 수 있어서 메소드 안에서 검사하도록 바꿈.
2) LibraryItem.id, title, author : `final`로 선언해 한 번 정하면 바꿀 수 없게 함. 자료 번호가 바뀌면 대출 기록과 맞지 않게 되기 때문임.
3) Member.activeLoans : 대출 목록을 `private`으로 감추고, 밖으로 넘길 때는 `Collections.unmodifiableList`로 감싸서 읽기만 가능하게 함. 대출 목록은 `addLoan()`, `removeLoan()`을 통해서만 바뀜.
4) Loan.returnDate : `markReturned()`로만 반납 처리하게 함. 이미 반납된 대출을 다시 반납하면 `IllegalStateException`이 발생함.
5) LibraryClock의 날짜 : `setToday()`에서 null이 들어오지 못하게 막음. 프로그램 전체의 날짜가 잘못된 값으로 바뀌는 것을 방지하기 위함.

**상속성** : 도서, 잡지, 참고도서는 모두 `LibraryItem`을 상속받음. 제목, 저자, 상태 관리 같은 공통 기능은 부모에 한 번만 작성하고, 대출 기간과 연체료처럼 종류마다 다른 값만 각 클래스에서 정함. 회원도 `Member`를 상속한 `GeneralMember`(최대 5권), `StudentMember`(최대 3권)로 나눔. 같은 코드를 복사해서 여러 번 쓰면 한 곳을 고칠 때 다른 곳도 고쳐야 하므로, 공통 부분을 부모로 올림.

**다형성** :

1) Magazine.calculateLateFee() : 잡지는 연체료가 1,000원을 넘지 않도록 상한이 있어서 부모의 `calculateLateFee()`를 override함. `Loan`은 자료가 잡지인지 확인하지 않고 `calculateFee()`만 호출하면 됨.
2) Member.getMaxLoanCount() : 일반 회원은 5권, 학생은 3권임. `canBorrowMore()`는 한 가지 코드로 두 회원 모두를 검사함.
3) Loan 생성자의 반납 예정일 계산 : `item.getLoanPeriodDays()`를 호출하면 책은 14일, 잡지는 7일 뒤로 자동 계산됨.
4) LoanService.borrow()의 `Loanable loanable = item;` : 실제 객체가 `Book`이든 `ReferenceBook`이든 `canBeLoaned()`를 호출하면 맞는 결과가 나옴.

**추상성** :

1) Loanable (인터페이스) : "대출 가능 여부"와 "대출 기간"을 알려 줘야 한다는 약속임. 대출 서비스는 이 약속만 믿고 자료를 확인하므로, 자료 종류가 늘어나도 서비스 코드는 고치지 않아도 됨.
2) LibraryItem, Member (추상 클래스) : `canBeLoaned()`, `getLateFeePerDay()`, `getMaxLoanCount()` 같은 메소드를 abstract로 선언함. 하위 클래스가 이 값을 정하지 않으면 컴파일 오류가 나도록 해서 빠뜨리는 실수를 막음.

**SOLID 원칙 관점에서 본 설계** :

- 단일 책임 원칙 : 자료 등록·검색은 `CatalogService`, 회원 등록은 `MemberService`, 대출과 반납의 순서는 `LoanService`가 맡음. 한 클래스가 여러 일을 하지 않도록 나눔.
- 개방-폐쇄 원칙 : 새 자료 종류(예: DVD)를 추가할 때 `LibraryItem`을 상속한 클래스만 새로 만들면 됨. `LoanService`와 `Loan`은 고치지 않음.
- 리스코프 치환 원칙 : `LoanService`는 `LibraryItem`으로 자료를 다루는데, 어떤 하위 클래스가 들어와도 같은 방식으로 동작함.
- 인터페이스 분리 원칙 : `Loanable`에는 메소드를 두 개만 넣음. 대출 서비스에 필요하지 않은 기능까지 강요하지 않으려고 함.
- 의존성 역전 원칙 : `LoanService`는 `CatalogService`, `MemberService`, `LibraryClock`을 생성자로 받음(생성자 주입). 그래서 날짜 객체를 바꿔서 시연하거나 테스트하기 쉬움. 다만 인터페이스가 아니라 구체 클래스에 의존하므로 의존성 역전 원칙은 부분적으로만 적용됨.

**아쉬운 점과 개선 방향** :

1) 자료 종류를 구분하는 부분 : `ItemTableModel`은 `instanceof` 분기를 없애고 `LibraryItem.getTypeName()`을 호출하도록 이미 바꿈(커밋 5da4d80). 다만 `AdminPanel`은 자료를 등록할 때 아직 `switch`로 종류를 나누므로, 새 종류가 생기면 선택지와 이 부분을 함께 고쳐야 함.
2) 반납된 대출의 연체료 : 연체료는 반납할 때(`LibraryClock.today()` 기준) 한 번 계산해서 안내만 하고 `Loan`에 저장하지 않음. 그래서 반납이 끝난 뒤에는 이력 화면에서 냈던 연체료를 다시 볼 수 없음. 연체료를 `Loan`의 필드로 남기면 좋을 것 같음.
3) `ReferenceBook`과 `Loanable` : 참고도서는 `Loanable`을 구현하지만 `canBeLoaned()`가 항상 `false`임. 대출 서비스가 먼저 이 값을 확인하므로 지금은 문제가 없지만, 설계를 더 나누면 더 깔끔해질 것 같음.


### 객체지향 설계 개선 내용

초기 설계에서 최종 설계로 오면서 바꾼 부분입니다. 모두 커밋 이력으로 확인할 수 있습니다.

| 대상 | 초기 설계 | 최종 설계 | 변경 이유 | 커밋 |
|---|---|---|---|---|
| `Member` 생성자 | `Member(String, String, List<Loan>)`로 외부에서 대출 목록 리스트를 받음 | `Member(String, String)`, 대출 목록은 내부에서 생성하고 `unmodifiableList`로만 공개 | 외부에서 넘긴 리스트를 통해 대출 목록이 바뀌는 것을 막기 위함 (은닉성) | 02572dd |
| `ItemTableModel` | `instanceof`로 자료 종류 이름을 분기하는 `typeName()` 메소드 | `LibraryItem.getTypeName()` 추상 메소드를 호출 | 새 자료 종류가 생겨도 표 코드를 고치지 않도록 하기 위함 (다형성, 개방-폐쇄 원칙) | 5da4d80 |
| `MainFrame` | `getTabs()`로 탭 객체를 외부에 노출 | `Refreshable` 인터페이스로 `refresh()`만 요청 | 창이 패널의 구체 타입을 몰라도 새로고침할 수 있도록 하기 위함 (추상성) | 5da4d80 |
| `Loan.isOverdue()` | `isReturned() && ...` | `!isReturned() && ...` | 반납된 대출을 연체로 판단하던 오류 수정 | 1a758f3 |

### 생성형 AI 활용
사용 도구 : Claude

활용 수준 : 이세준(1), 최현성(4)

주요 활용 내용 : 설계 검토, 클래스 구현, 오류 및 누락 사항 점검

AI 활용 위치:
- service 패키지 (LoanService, CatalogService, MemberService, LibraryClock)
- exception 패키지 (OverdueMemberException, LoanLimitExceededException, ItemNotAvailableException)
- util/SampleDataFactory (시연 데이터 생성)
- ui 패키지 (MainFrame, BookPanel, AdminPanel, ItemTableModel, Dialogs)
- Main (프로그램 시작점)
- model/Loan.java (dueDate 계산, isOverdue, getOverdueDays)
- model/Member.java (activeLoans 은닉, canBorrowMore, hasOverdue, removeLoan)
- model/Magazine.java (calculateLateFee 상한 처리)


AI 활용 내역 중 팀이 검토하거나 수정한 부분:

| 파일 | AI가 제안한 내용 | 팀 검토·수정 내용 |
|---|---|---|
| model/Loan.java | 날짜 더하기(plusDays), 일수 차이 계산(ChronoUnit.DAYS.between) | 연체 판정 조건을 `isReturned() && ...`에서 `!isReturned() && ...`로 수정 (커밋 1a758f3) |
| model/Member.java | 생성자에서 대출 목록을 내부에서 초기화하고 읽기 전용으로 반환 | 외부에서 대출 목록을 받던 생성자를 제거 (커밋 02572dd) |
| model/Member.java | hasOverdue를 스트림 anyMatch로 변경, canBorrowMore 조건 단축 | 반영 |
| model/Magazine.java | Math.min으로 연체료 상한 처리 | 쉬운 코드를 위해 기존 if문 유지 |
| service, exception, util, ui, Main | 골격 및 구현 (커밋 6e9f0f7) |  |

### 기능 테스트 결과

| 시나리오 | 테스트 | 예상 결과 | 실제 결과 |
|---|---|---|---|
| 1 | '자바' 제목 검색 | B001 표시 | 통과 |
| 2 | G001이 B003 대출 | 반납 예정일 오늘+14일 안내 | 통과 |
| 3 | G001이 참고도서(R001) 대출 시도 | 대출 불가 예외 안내 | 통과 |
| 4 | 연체 중인 S001이 대출 시도 | 연체 차단 예외 안내 | 통과 |
| 5 | 연체 목록 조회 | M001 23일 연체, 예상 연체료 1,000원(상한 적용) | 통과 |
| 6 | S001이 M001 반납 | 연체료 1,000원 안내, 이후 연체 해제 | 통과 |
| 7 | G001 대출 현황·이력 조회 | 현재 대출(B001, B003)과 이력(B002 반납 포함) 표시 | 통과 |
| 8 | 날짜를 15일 뒤로 설정 | B001(4일)·B003(1일) 연체 목록 표시 | 통과 |
| 9 | 날짜를 오늘로 복구 | 원래 날짜로 돌아옴 | 통과 |

시나리오 8은 날짜를 15일 뒤로 설정해야 오늘 대출한 B003도 연체 목록에 나타납니다(반납 예정일 당일은 연체가 아님). 14일 뒤로 설정하면 B001만 나타납니다.

발견해서 수정한 오류
- 대출 연체 판정(Loan.isOverdue)이 반납된 대출을 연체로 판단하고 있었음. 미반납이면서 반납 예정일이 지난 대출을 연체로 판단하도록 수정한 뒤 연체 차단·연체 목록·연체료 시나리오(4~6, 8)가 정상 동작함.

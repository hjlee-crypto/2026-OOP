# 도서관 통합 관리 시스템의 객체지향 구조와 SOLID 분석

이 프로젝트는 JavaFX 화면, 업무 처리, 도메인 객체, 저장소를 분리한 계층 구조다. 객체지향 설계의 핵심 사례는 `Member`의 상속과 다형성, 불변 도메인 객체, 저장소 인터페이스와 생성자 주입이다. SOLID는 특히 책임 분리와 저장소 의존 관계에 적용되어 있다. 다만 모든 계층이 인터페이스로 분리된 것은 아니며, 일부 확장에는 기존 코드 수정이 필요하다.

## 1. 분석 기준과 구현 상태

검증 기준 소스는 `3548da0b94be1872d61d1d4430ca9123d6846797`이다. 문서·발표자료 전용 후속 커밋에서도 운영 코드의 검증 기준은 유지하며, 파일 식별은 [검증 코드 해시](VERIFIED_CODE_SHA256SUMS.txt)를 따른다. 이 문서는 설계 설명이며 교수님의 배점표나 자체 감사 점수를 제시하지 않는다.
회원 수정 API는 updateMember(memberId, name, phone)이며 MemberType.createMember가 구체 회원을 생성한다.
이 문서는 이전 TODO 베이스 분석에서 현재 구현 설명으로 갱신했다.

| 기능 | 실제 상태 |
| --- | --- |
| 도서 | 등록·수정·삭제·검색·대출 가능 여부와 화면 이벤트 구현 |
| 회원 | 등록·수정·검색·대출 이력 조회와 화면 이벤트 구현 |
| 대출·반납 | 참조·중복·한도 검증, 회원 기간 정책 적용, 불변 반납 저장과 화면 연결 구현 |
| 팀룸 | 등록·수정·예약·취소·가능 시간·이력·선택·복사 구현 |
| 저장 | 메모리 저장소 구현. 파일·DB 영속화는 현재 범위 밖 |

실행 명령과 최신 수치는 [README](../README.md#tests)를 따른다. 테스트 통과와 커버리지는 확인한 행동·실행 범위의 근거이며 설계 원칙 전체나 모든 가능한 요구사항 충족을 증명하지 않는다.

## 2. 전체 구조: 어떤 객체가 무엇을 담당하는가

```mermaid
flowchart TD
    Start["Launcher → MainApp"] --> Context["ApplicationContext<br/>공유 저장소와 Service 생성"]
    Start --> Loader["ViewLoader<br/>FXML 로딩과 Controller 생성"]
    Context --> Loader
    View["FXML / CSS<br/>화면 배치와 스타일"] --> Controller["Controller<br/>입력·선택 상태·결과 표시"]
    Loader --> Controller
    Controller --> Service["Service<br/>업무 검증과 저장 순서"]
    Service --> Model["Model<br/>객체 자체의 규칙과 상태 전환"]
    Service --> Repository["Repository 인터페이스<br/>조회·저장 계약"]
    Memory["InMemoryRepository 등<br/>실제 메모리 보관"] -.->|구현| Repository
```

화면을 View와 Controller로 나누고 Model에 도메인 규칙을 둔다는 점에서 MVC 성격이 있다. 여기에 업무를 조합하는 Service와 저장을 추상화한 Repository를 추가한 구조다. MVC와 계층 구조를 함께 사용하며, Spring 같은 DI 프레임워크 없이 Java 생성자로 객체를 조립한다.

| 구역 | 주요 파일·클래스 | 책임 |
| --- | --- | --- |
| 실행 | `Launcher`, `MainApp` | JavaFX 시작, 창·Scene·CSS 구성 |
| 객체 조립 | `ApplicationContext` | 저장소 구현 선택, 같은 저장소를 여러 Service에 주입 |
| 화면 로딩 | `controller/ViewLoader` | FXML 로딩, 필요한 Service를 받은 Controller 생성 |
| 화면 | `resources/fxml/*.fxml`, `resources/css/*.css` | 컨트롤 배치·이벤트 연결·스타일 |
| Controller | `BookController`, `MemberController`, `LoanController`, `RoomReservationController`, `MainController` | 사용자 입력, 화면 상태, Service 호출, 목록 갱신·결과 표시 |
| Service | `BookService`, `MemberService`, `LoanService`, `RoomReservationService` | 여러 객체·저장소를 조합하는 업무 흐름과 검증 |
| Model | `Book`, `Member`, `Loan`, `StudyRoom`, `RoomReservation` 등 | 식별자·데이터·객체 내부 규칙 |
| Repository | `Repository`, `RoomReservationRepository`와 메모리 구현 | 저장·조회·교체·삭제 |
| 보조 객체 | `LoanQueries`, `InputValidation`, `Alerts`, `DevelopmentData` | 공통 대출 조회, 화면 입력 변환, 알림, 개발 샘플 준비 |
| 선택·조회 상태 | `controller.support.RoomTimeRangeSelection`, `model.RoomTimeSlotStatus` | UI와 독립적인 시간 선택 전이, Service가 계산한 슬롯 업무 상태 |

Service는 JavaFX의 `TextField`, `TableView`, `Alert`를 사용하지 않는다. 따라서 화면을 띄우지 않고도 저장소를 주입해 업무 로직을 검증할 수 있다. Controller는 도메인 객체를 읽고 생성하지만 저장소를 직접 조작하지 않는다.

### 객체가 연결되는 실행 순서

1. `Launcher.main`이 JavaFX를 실행한다.
2. `MainApp.start`가 일반 또는 개발 샘플용 `ApplicationContext`를 준비한다.
3. Context가 저장소를 만들거나 생성자로 받고, 이를 Service들에 전달한다.
4. `ViewLoader`가 FXML을 읽으며 `setControllerFactory`로 Controller를 생성한다.
5. Controller 생성자에 Service가 전달되고, FXML 필드 주입 후 `initialize()`가 실행된다.
6. 버튼 이벤트가 Service를 호출하고, 성공 후 목록을 다시 조회해 화면에 표시한다.

Context는 앱 실행마다 만드는 일반 객체다. 전역 `static` 인스턴스를 강제하는 Singleton 패턴은 아니다. 화면 이동 시 Controller는 새로 생성될 수 있지만, 같은 Context의 Service와 저장소를 사용하므로 저장된 데이터는 유지된다.

## 3. 객체지향의 네 가지 핵심 원리

### 3.1 캡슐화: 데이터를 보호하고 유효한 동작을 제공한다

도메인 객체의 필드는 `private final`이고 setter를 제공하지 않는다. 생성자에서 유효성을 검사하고, 상태를 바꾸는 업무는 의미 있는 메서드로 표현한다.

| 사례 | 보호하는 규칙 |
| --- | --- |
| `Book` 생성자 | 필수 문자열과 출판 연도 1~9999 |
| `Member` 생성자 | ID·이름·연락처 필수값, 등록일 null 금지 |
| `Member.canBorrow` | 음수 대출 권수 거부, 하위 유형의 최대 권수 적용 |
| `Loan.returnOn` | 잘못된 반납 날짜·재반납 거부, 같은 ID의 새 반납 객체 반환 |
| `StudyRoom.withUpdatedInfo` | ID 유지, 수용 인원 1명 이상인 새 객체 생성 |
| `RoomReservation.cancel` | 재취소 거부, 같은 ID의 취소 객체 반환 |
| `RoomReservation.overlaps` | 취소 여부·날짜·시간을 고려한 구간 겹침 판정 |

```java
Loan returned = activeLoan.returnOn(returnDate);
// activeLoan 자체는 변경되지 않는다.
// returned를 저장해야 저장소의 최신 상태가 반납 완료로 바뀐다.
```

캡슐화는 `private` 선언만을 의미하지 않는다. 예를 들어 외부에서 `returnDate`를 임의로 대입하는 대신 `returnOn`을 호출하게 하여 반납 규칙을 거치도록 하는 것이 핵심이다.

다만 **객체 한 개의 규칙**과 **다른 객체까지 확인하는 업무 규칙**은 나뉜다. 예약 객체는 시작 시각이 종료보다 빠른지 검사할 수 있지만, 회원이 저장소에 존재하는지나 다른 예약과 중복되는지는 스스로 알지 못한다. 이런 검증은 `RoomReservationService`가 맡는다.

### 3.2 추상화: 필요한 계약을 드러내고 구현을 숨긴다

`Member`는 회원의 공통 정보와 정책 메서드를 추상화한다. 호출자는 학생과 교직원의 내부 구현을 몰라도 대출 한도·기간·유형·정보 수정 기능을 사용할 수 있다.

`Repository<T, ID>`는 데이터를 어디에 저장하는지 숨기고 다음 계약을 제공한다.

```java
public interface Repository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    void save(T entity);
    boolean deleteById(ID id);
}
```

`Repository<Book, String>`은 도서와 문자열 ID를 다루는 같은 제네릭 계약이다. 별도의 `BookRepository` 클래스가 실제로 존재하는 것은 아니다.

추상화는 인터페이스에만 한정되지 않는다. Controller가 `reserveRoom`을 호출하면서 중복 예약 검사와 UUID 생성의 세부 순서를 몰라도 되는 것도 Service가 제공하는 업무 추상화다.

### 3.3 상속: 공통 회원 정보는 공유하고 정책 차이는 구현한다

```mermaid
classDiagram
    class Member {
        <<abstract>>
        -String memberId
        -String name
        -String phone
        -LocalDate registeredAt
        +getMaxLoans() int
        +getLoanDays() int
        +getMemberType() MemberType
        +canBorrow(int currentLoans) boolean
        +withUpdatedInfo(String name, String phone) Member
    }
    class StudentMember {
        +getMaxLoans() int
        +getLoanDays() int
        +withUpdatedInfo(String name, String phone) StudentMember
    }
    class StaffMember {
        +getMaxLoans() int
        +getLoanDays() int
        +withUpdatedInfo(String name, String phone) StaffMember
    }
    Member <|-- StudentMember
    Member <|-- StaffMember
    note for StudentMember "최대 3권 / 14일"
    note for StaffMember "최대 10권 / 30일"
```

학생과 교직원은 모두 회원이라는 관계가 성립하므로 상속이 자연스럽다. 공통 필드와 검증은 부모가 관리하고, 자식은 한도·기간·유형과 자기 유형을 유지하는 수정 객체 생성을 구현한다. 두 자식은 `final`이다.

도서·대출·팀룸을 억지로 같은 부모 아래 묶지는 않았다. 이들은 공통 저장소를 사용할 수 있지만, 저장 방식이 같다는 이유만으로 같은 종류의 도메인 객체가 되는 것은 아니다.

### 3.4 다형성: 같은 호출이 실제 객체의 정책에 따라 동작한다

```java
LocalDate registeredAt = LocalDate.of(2026, 11, 4);
Member student = new StudentMember("s1", "학생", "010", registeredAt);
Member staff = new StaffMember("t1", "교직원", "011", registeredAt);

student.canBorrow(3);  // false: 한도 3권
staff.canBorrow(3);    // true: 한도 10권
student.getLoanDays(); // 14
staff.getLoanDays();   // 30
```

`canBorrow` 자체는 부모의 `final` 메서드다. 그 내부에서 호출하는 `getMaxLoans()`가 실제 객체에 따라 달라진다. 호출하는 쪽에서 `instanceof StudentMember`처럼 유형을 검사할 필요가 없다.

회원 수정도 같은 구조다. `MemberService.updateMember`는 저장된 기존 회원에 `withUpdatedInfo(name, phone)`를 호출한다. 학생은 새 학생 객체를, 교직원은 새 교직원 객체를 반환한다. 호출자는 `Member` 타입으로 처리하면서 ID·등록일·구체 유형·정책을 보존한다. 하위 메서드가 더 구체적인 반환형을 쓰는 것은 공변 반환형이다.

현재 회원 등록은 MemberType.createMember를 호출하고 enum 내부에서 학생·교직원 생성을 선택한다. 이는 생성할 구체 타입을 선택하는 지점이다. 생성 후의 정책 처리까지 모든 곳에 유형 분기를 반복하는 구조와 구분된다.

## 4. 상속 외에도 중요한 객체 관계

### 4.1 객체 합성과 위임

`InMemoryRoomReservationRepository`는 `InMemoryRepository`를 상속하지 않고 내부 `entries` 필드로 보관한다. 기본 저장·조회는 `entries`에 위임하고, 팀룸/날짜별·회원별 조회만 추가한다.

```java
private final Repository<RoomReservation, String> entries =
        new InMemoryRepository<>(RoomReservation::getReservationId);

@Override
public void save(RoomReservation reservation) {
    entries.save(reservation);
}
```

이는 객체 합성으로 기존 기능을 재사용하는 사례다. 단, 내부 구현은 직접 생성하므로 이 위임 대상까지 외부에서 주입할 수 있는 구조는 아니다.

### 4.2 객체 간 연결은 ID로 표현한다

`Loan`은 `Book`·`Member` 객체 자체 대신 `bookId`·`memberId`를 보관한다. `RoomReservation`도 `roomId`·`memberId`를 보관한다. 관계를 찾고 존재를 검증하는 일은 Service와 저장소가 맡는다.

따라서 회원 정보를 새 객체로 교체해도 같은 `memberId`를 유지하면 기존 대출·예약 기록과 연결된다. 반면 메모리 저장소에는 DB 외래 키 같은 자동 제약이 없으므로, ID 참조의 유효성은 업무 계층이 보장해야 한다.

### 4.3 불변 객체와 변경 가능한 저장소

모델은 기존 객체를 수정하지 않지만, 저장소는 같은 ID의 새 객체로 교체한다. `findAll()`은 수정 불가능한 목록 스냅샷을 반환한다. 저장소 교체 후에도 이미 받은 목록이 자동 갱신되지는 않는다.

도메인 객체의 불변성은 `private final`뿐 아니라 필드가 `String`, 날짜·시간, 기본형 등 불변 값으로 구성되어 있다는 점에서도 뒷받침된다. 다만 추상 클래스 `Member`에 향후 하위 클래스를 추가할 때도 이 계약을 지켜야 한다.

시간 선택 객체는 불변 객체가 아니라 **변경 가능한 선택 상태를 은닉한 객체**다. selectedStart/selectedEnd를 외부에 대입시키지 않고 click/clear로만 바꾼다. click의 검증 콜백이 실패하면 종료점을 저장하지 않아 기존 시작점을 보존한다. 최대 대출·예약 시간 같은 업무 정책은 이 객체가 소유하지 않는다.

슬롯 Map은 시간순이며 외부 수정이 불가능한 요청 스냅샷이다. 상태는 Service가 하나의 ZonedDateTime과 예약 목록으로 계산한다. Controller는 PAST/RESERVED를 재판정하지 않고 표시 문구·활성화만 결정한다. 회원 폼의 비활성화는 도메인 검증을 대체하지 않으며 실제 저장값 재표시로 사용자 인식과 상태를 맞춘다.

Controller의 TableView 목록은 표시용 복사본이므로 업무 성공 후 다시 조회해야 한다. 또한 도메인 객체가 불변이어도 저장소의 `LinkedHashMap`이 스레드 안전해지는 것은 아니다.

## 5. SOLID 원칙별 실제 적용과 한계

SOLID는 클래스나 인터페이스의 개수로 판정하는 규칙이 아니다. 변경이 어디로 전파되는지, 호출자가 어떤 계약을 믿을 수 있는지를 기준으로 살펴본다.

| 원칙 | 의미 | 이 코드의 적용 | 한계 |
| --- | --- | --- | --- |
| S — SRP | 클래스가 변경되는 이유를 하나의 책임 중심으로 모은다 | 화면·업무·객체 규칙·저장·조립 분리 | 팀룸 Controller에 여러 화면 책임이 집중 |
| O — OCP | 확장 지점에서 기존 코드를 덜 수정하며 새 동작을 추가한다 | 회원 정책의 오버라이딩, 저장소 구현 교체 | 회원 유형 enum·생성 분기·화면 등록과 고정 예약 정책은 수정 필요 |
| L — LSP | 하위 구현이 상위 계약을 지켜 대체 가능해야 한다 | 두 회원 유형의 공통 계약, 저장소 구현 계약 | 상속 선언만으로 보장되지 않으며 새 구현도 계약 검증 필요 |
| I — ISP | 사용하지 않는 기능에 불필요하게 의존시키지 않는다 | 작은 공통 저장소와 예약 전용 조회 확장 | 읽기만 하는 객체도 CRUD 전체 인터페이스에 의존 |
| D — DIP | 핵심 정책이 구체 저장 방식보다 추상 계약에 의존한다 | Service가 Repository를 생성자로 받음, Clock 주입 | Controller는 구체 Service에 의존, LoanQueries는 내부 생성 |

### 5.1 SRP: 단일 책임 원칙

한 클래스에 메서드가 하나만 있어야 한다는 뜻이 아니다. 같은 이유로 바뀌는 동작을 묶고 다른 이유의 변경은 분리한다는 뜻이다.

- 도서의 필수값·출판 연도 규칙이 바뀌면 `Book`을 수정한다.
- 이력 있는 도서의 삭제 정책이 바뀌면 `BookService`를 수정한다.
- 도서를 파일이나 DB에 저장하게 되면 저장소 구현과 조립 지점을 수정한다.
- 표의 컬럼·입력·안내 방식이 바뀌면 FXML과 Controller를 수정한다.

이처럼 변경 이유가 계층별로 나뉘어 있다. `LoanQueries`가 공통 대출 조회를 모으고, `InputValidation`이 화면 문자열 변환을 분리한 것도 책임 분리에 도움이 된다.

`RoomReservationController`는 선택 전이를 RoomTimeRangeSelection에, 슬롯 업무 상태를 Service.getTimeSlotStates에 위임한다. 화면 이벤트·카드 생성·내역 필터·팀룸 관리·복사는 여전히 한 Controller에 있으므로 여러 UI 변경이 집중되는 한계는 있다. 길이 자체로 위반을 판정하거나 이미 분리된 선택 객체를 다시 분리하자고 제안하지 않는다. 화면이 독립적으로 확장될 때 카드 표시·관리 폼의 분리를 검토할 수 있다.

### 5.2 OCP: 개방·폐쇄 원칙

회원 한도·기간을 사용하는 코드는 `Member.getMaxLoans()`와 `getLoanDays()`를 호출하면 된다. 새로운 회원 하위 타입이 이 계약을 구현하면 정책 소비 코드의 유형 분기를 늘릴 필요가 줄어든다.

저장 방식도 `Repository`를 구현하면 Service의 저장 호출을 유지한 채 교체할 수 있다. 아직 JSON·DB 구현이 존재하는 것은 아니며, 인터페이스와 주입 생성자가 그 확장 지점을 제공한다.

한편 새 회원 유형을 앱 전체에 추가하려면 Member 하위 클래스와 MemberType의 항목·생성 분기를 추가해야 한다. 등록 ComboBox는 MemberType.values()를 사용하므로 새 항목을 자동으로 표시한다. 새 화면은 ViewLoader.createController와 내비게이션에 등록해야 한다. 예약의 운영 시간·슬롯·최대 길이도 RoomReservationService 상수에 고정되어 있다.

따라서 ‘확장을 위해 어떤 파일도 수정할 필요가 없다’고 설명하면 과장이다. 정책을 사용하는 부분에는 확장 지점이 있고, 타입을 등록·생성하는 부분에는 변경 지점이 남아 있다. 실제로 여러 예약 정책이 필요해질 때 정책 객체 분리를 고려할 수 있다.

### 5.3 LSP: 리스코프 치환 원칙

학생·교직원은 모두 `Member`를 사용하는 코드에 전달할 수 있다. 두 유형이 제공하는 한도와 기간이 다른 것은 계약에 허용된 차이다. 다음과 같은 공통 약속을 지키는 것이 중요하다.

- 공통 생성자 검증과 음수 대출 권수 거부를 따른다.
- `withUpdatedInfo`는 원본을 바꾸지 않는다.
- 반환 객체의 ID·등록일·구체 유형·대출 정책을 보존한다.
- `Member` 타입으로 저장·조회·표시·정책 호출이 가능하다.

예를 들어 새로운 하위 회원이 정보 수정 시 ID를 바꾸거나, 유효한 공통 호출에 임의로 `UnsupportedOperationException`을 던지면 호출자의 약속을 깨뜨릴 수 있다.

저장소도 같은 관점으로 봐야 한다. 새 구현은 같은 ID의 `save`가 교체이고, `findAll`이 수정 불가능한 목록 스냅샷이라는 계약을 지켜야 한다. 단순히 메서드 시그니처가 같다고 대체 가능성이 보장되지는 않는다.

ServiceRepositorySubstitutionTest는 저장값을 복사해 새 객체로 반환하는 테스트 저장소에서도 네 Service의 업무 결과를 검증한다. Service 계약은 참조 동일성이 아니라 ID·필드·상태·실패 무변경에 둔다. 원본 불변성 검증의 assertNotSame이나 InMemory 자체의 동일성 검증까지 기계적으로 없애지는 않는다.

LoanService는 Member의 한도·기간과 Loan.returnOn의 계약을 실제 업무에서 사용한다. 새로운 하위 회원도 같은 입력·불변 수정 계약을 지켜야 한다.

### 5.4 ISP: 인터페이스 분리 원칙

공통 저장소는 네 가지 기본 연산만 제공한다. 예약 전용인 `findByRoomAndDate`, `findByMemberId`는 `RoomReservationRepository`에 추가하여 도서·회원 저장소가 예약 기능까지 구현하지 않게 했다.

다만 `LoanQueries`는 조회만 사용하면서 `save`·`deleteById`도 포함한 `Repository<Loan, String>`에 의존한다. 엄격하게 읽기 권한을 분리해야 하는 요구가 생기면 읽기 전용 인터페이스를 둘 수 있다.

현재 규모에서는 작은 CRUD 계약을 공유하는 선택도 합리적이다. 실제로 사용하지 않는 메서드를 억지로 구현하거나 던지는 구현은 현재 저장소에 없다. 따라서 모든 Service와 모델에 인터페이스를 추가해야 ISP를 만족하는 것은 아니다.

### 5.5 DIP: 의존성 역전 원칙

`BookService`는 메모리 구현이 아닌 `Repository<Book, String>`을 받는다.

```java
public BookService(Repository<Book, String> books,
                   Repository<Loan, String> loans) {
    this.books = Objects.requireNonNull(books, "books");
    this.loanQueries = new LoanQueries(loans);
}
```

의존 방향은 `Service → Repository 인터페이스 ← InMemoryRepository`다. Service가 Map의 자료구조나 저장 경로를 알 필요가 없다. 구체 구현을 고르는 `new InMemoryRepository(...)`는 주로 조립 지점인 `ApplicationContext`에 둔다.

생성자로 외부 객체를 받는 기법은 의존성 주입(DI)이고, 핵심 업무가 저장 구현보다 추상 계약에 의존하게 하는 설계가 DIP다. 생성자 주입을 썼다는 이유만으로 모든 의존 관계가 DIP를 만족하는 것은 아니다.

RoomReservationService와 LoanService가 Clock을 받는 것도 좋은 사례다. 실제 시간 대신 `Clock.fixed(...)`를 주입하면 날짜·시간 경계 검증을 재현할 수 있다.

현재의 한계도 있다.

- Controller는 `BookService` 같은 구체 클래스에 의존한다. 대체 Service를 주입할 인터페이스는 없다.
- `BookService`와 `LoanService`는 구체 조회 도우미인 `LoanQueries`를 직접 생성한다. 다만 그 도우미의 저장소 의존성은 인터페이스로 받는다.
- `InMemoryRoomReservationRepository`의 내부 위임 대상은 직접 생성한다.
- 회원 화면과 `MainApp`의 일부 날짜는 `LocalDate.now()`로 읽는다. 시간 주입이 앱 전체에 통일된 것은 아니다.

이 경계를 모두 인터페이스로 바꿀 필요가 있다는 뜻은 아니다. 여러 구현을 교체하거나 테스트 대역이 필요한 지점부터 분리하는 것이 적절하다.

## 6. 실제 업무 흐름으로 구조 이해하기

### 6.1 회원 수정: 다형성과 불변 객체의 협력

~~~mermaid
sequenceDiagram
    participant C as MemberController
    participant S as MemberService
    participant R as Repository
    participant M as 저장된 Member
    C->>S: updateMember(memberId, name, phone)
    S->>R: findById(memberId)
    R-->>S: 기존 회원
    S->>M: withUpdatedInfo(name, phone)
    M-->>S: 기존 유형과 정책을 보존한 새 객체
    S->>R: save(updatedMember)
    S-->>C: 정상 종료
    C->>S: getAllMembers()
    S-->>C: 최신 목록
~~~

Controller는 수정할 이름·연락처와 선택한 회원의 ID를 전달한다.
Service가 저장된 회원의 다형적 수정 메서드를 호출하므로 ID·등록일·구체 유형·정책을 보존한다.
Controller와 Service에서 같은 수정 객체를 중복 생성하던 구조는 제거되었다.
화면도 ID·유형·등록일을 비활성화하며, 성공 후 다시 조회한 회원을 선택·표시하고 실패 후 초안은 유지한다.

### 6.2 팀룸 예약: Model과 Service의 규칙 분담

1. Controller가 입력을 읽고 `reserveRoom(...)`을 호출한다.
2. Service가 회원·팀룸 존재, 날짜, 운영 시간, 30분 단위, 기간, 인원을 검사한다.
3. 같은 팀룸·날짜의 예약에 `RoomReservation.overlaps(...)`를 호출하여 중복을 확인한다.
4. 검증 성공 후 UUID와 새 예약 객체를 만들고 저장한다.
5. Controller가 예약 목록과 시간 카드 상태를 갱신한다.

회원 존재·팀룸 수용 인원·운영 시간처럼 여러 정보가 필요한 규칙은 Service에 있다. `[시작, 종료)` 겹침과 취소 상태 같은 예약 객체 자체의 동작은 Model에 있다. Controller는 선택 객체의 완료 검증 콜백에서 Service.isAvailable을 호출하며 최대 길이 정책을 따로 구현하지 않는다. reserveRoom은 최신 상태를 다시 검증하므로 화면을 거치지 않는 호출도 업무 규칙을 적용받는다.

한 슬롯 요청과 getAvailableStartTimes는 예약 목록을 한 번 읽는다. isPastSlot과 hasOverlap 판정은 Service에 모았으며 실제 지연 시간 개선을 측정했다는 뜻은 아니다. 업무 오류와 시스템 오류를 구분하는 Controller의 로그·안내도 업무 규칙과 별개인 UI 경계 책임이다. 저장 완료 후 갱신 오류는 작업 실패로 오해시키지 않는다.

### 6.3 대출·반납: 모델 정책과 저장 책임의 분리

대출은 도서·회원 존재 → LoanQueries의 소장본 미반납 여부 → 회원 미반납 권수 →
member.canBorrow(count) → member.getLoanDays()로 예정일 계산 → UUID의 새 Loan 저장 순서다.
학생·교직원 분기 없이 실제 객체의 정책을 적용하므로 기존의 다형성이 업무 결과까지 이어진다.

반납은 저장소의 최신 Loan을 조회하고 returnOn을 호출한 뒤 같은 ID의 새 객체를 저장한다.
날짜·재반납 규칙은 Loan이 검사하고, 저장 시점과 참조 조회는 Service가 맡는다.
검증과 객체 생성이 모두 성공한 뒤 save하므로 거부된 요청은 기존 기록을 바꾸지 않는다.

LoanController는 필수 입력·날짜를 변환하고 Service 결과를 표시한다.
대출 목록에서 행을 선택하면 반납 ID가 채워지고, 대출·반납 성공 후 목록을 다시 읽는다.
기본 날짜는 LoanService에 주입한 Clock으로부터 얻는다.

## 7. 테스트가 뒷받침하는 설계와 검증 공백

| 테스트 | 확인할 수 있는 설계 특성 | 해석상 주의점 |
| --- | --- | --- |
| `MemberTest` | 두 유형의 한도·기간·수정 계약과 유효성 | 실제 대출 생성 검증은 아님 |
| `MemberPolymorphismTest` | 공통 Member 참조·저장소 사용, 유형과 정책 보존, 이전 스냅샷 유지 | 수정 객체를 직접 저장하는 사례이며 Service 수정 업무 전체 검증과는 다름 |
| `MemberServiceTest` | 두 유형의 등록·수정·정책 보존·공유 이력·공백 계약 | 새 유형은 같은 계약을 다시 검증해야 함 |
| `BookServiceTest` | 저장소와 LoanQueries를 조합한 도서 업무 | Controller의 ID 변경 차단을 직접 검증하지 않음 |
| LoanTest / LoanServiceTest / LoanUiTest | 모델 반납·실제 저장·회원별 정책·화면 입력과 갱신 | 계층별 테스트가 서로 다른 책임을 검증 |
| `RepositoryTest`, `RoomReservationRepositoryTest` | 저장·교체·목록 스냅샷·예약 조회 | 새로운 저장소 구현에도 같은 계약 검증 필요 |
| `LoanQueriesTest` | 공유 저장소의 최신 대출 상태 조회 | 도서 존재 검증은 Service 책임 |
| RoomReservationServiceContractTest | 저장소·Clock 주입, 등록/수정, 겹침·취소·재예약, 실패 시 보존 | 실제 업무 계약 검증 |
| UiSmokeTest / RoomBaseUiTest | 화면 전환·공유 데이터, 예약·취소 후 목록과 가용성 갱신 | 기능별 UI 검증과 공통 화면 검증을 분리 |
| BookUiTest / MemberUiTest | 실제 CRUD·검색·이력·참조·폼 모드·재진입 | 모든 OS·화면 배율의 수동 검증은 아님 |
| RoomTimeRangeSelectionTest / RoomTimeSlotStatesTest / RoomReservationTimeTest / RoomReservationQueryCountTest | 선택 상태·스냅샷·경계·불변 Map·호출 횟수 | 계산량·전체 응답 시간·동시성 보장은 아님 |
| ServiceRepositorySubstitutionTest / InputContractOrderTest | 참조 동일성에 기대지 않는 업무·검증 순서 | 실제 DB 트랜잭션 검증은 아님 |
| FinalCorrectionRoomPolicyTest / FinalCorrectionBookUiTest | 승인된 취소/정원 경계·스냅샷·이력, 연속 수정·삭제 대상 일치 | 업무 정책 적정성과 실행 커버리지 구분 |
| ControllerErrorUiTest | 예상/예상 밖 오류·원인 로그·저장 완료 경계 및 수정 저장값 재조회 누락 | 예외 조합을 모두 열거한 것은 아님 |

실제 검증 명령은 `.\mvnw.cmd -Pui-smoke clean verify`이며 최신 결과는 README, 날짜별 이력은 AI_USAGE에 기록한다. Model·Repository·Service에서 높은 실행 비율이 나와도 명세의 타당성·OCP·LSP·ISP를 수치만으로 증명하지 않는다.

## 8. 확장할 때의 우선순위

| 작업 | 구조적으로 필요한 이유 |
| --- | --- |
| 팀룸 화면이 더 커지면 카드 표시·관리 폼 분리 검토 | 선택 상태·슬롯 판정 분리는 이미 적용했고, 남은 화면 변경 이유가 실제로 독립적인지 확인 |
| 새 저장소의 null·목록·교체·예외 계약 검증 | 현재 테스트용 복사 저장소의 대체성 검증을 새 구현에 일반화하지 않음 |
| 여러 예약 정책·저장 구현·읽기 권한 요구가 생길 때 해당 추상화 도입 | 실제 변경 요구에 맞춘 OCP·ISP·DIP 강화 |
| 파일·DB 저장을 추가할 때 원자성·동시성·참조 보존 계약 설계 | 현재 단일 스레드 메모리 전제에서 생기는 차이 처리 |

현재 구현은 불변 모델, Member 다형성, 저장소 인터페이스와 생성자 주입을 유지한다.
Service 인터페이스나 정책 클래스를 형식적으로 늘리지 않고 현재 업무에 필요한 경계를 사용한다.

2026-12-07 최종 보완은 기존 구조를 유지한다. 취소의 시간 정책과 정원 변경 후보 필터는 Service에 두고, Model.cancel에는 Clock을 넣지 않는다. 도서의 선택·폼 일치는 Controller 책임이며 저장 후 갱신 실패는 저장 실패와 구별한다. Member 상속·생성 switch·LoanQueries 합성·Repository 주입은 변경하지 않았다. 업무 결과 목록 일부는 전체 상태 비교로 보강하되 원본/예외/InMemory 자체 계약의 참조 검증은 유지한다.

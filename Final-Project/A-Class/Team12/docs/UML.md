# 도서관 통합 관리 시스템 UML

기준: `3548da0b94be1872d61d1d4430ca9123d6846797`의 Java 소스. 문서·발표자료 전용 후속 커밋에서도 운영 코드 검증 기준은 유지합니다. 파일 식별은 [검증 코드 해시](VERIFIED_CODE_SHA256SUMS.txt)를 따릅니다. GitHub에서 Mermaid 다이어그램으로 볼 수 있습니다.
가독성을 위해 생성자, 단순 getter, JavaFX 필드, 보조 클래스와 테스트는 생략했습니다.
주요 Service 업무는 구현되어 있으며 화면 이벤트에 연결됩니다. 다이어그램은 호출 그래프가 아니며, 일부 공개 조회/Model API는 현재 UI에서 직접 호출하지 않습니다.

## 1. 도메인 클래스

```mermaid
classDiagram
    direction LR
    class Book {
        -String bookId
        -String isbn
        -String title
        -String author
        -String publisher
        -int publicationYear
    }
    class Member {
        <<abstract>>
        -String memberId
        -String name
        -String phone
        -LocalDate registeredAt
        +getMaxLoans() int
        +getLoanDays() int
        +getMemberType() MemberType
        +withUpdatedInfo(String name, String phone) Member
        +canBorrow(int currentLoans) boolean
    }
    class StudentMember {
        +getMaxLoans() int
        +getLoanDays() int
        +getMemberType() MemberType
        +withUpdatedInfo(String name, String phone) StudentMember
    }
    class StaffMember {
        +getMaxLoans() int
        +getLoanDays() int
        +getMemberType() MemberType
        +withUpdatedInfo(String name, String phone) StaffMember
    }
    class MemberType {
        <<enumeration>>
        STUDENT
        STAFF
        +createMember(String memberId, String name, String phone, LocalDate registeredAt) Member
    }
    class Loan {
        -String loanId
        -String bookId
        -String memberId
        -LocalDate loanDate
        -LocalDate dueDate
        -LocalDate returnDate
        +isReturned() boolean
        +returnOn(LocalDate returnDate) Loan
        +isOverdue(LocalDate referenceDate) boolean
    }
    class StudyRoom {
        -String roomId
        -String name
        -int capacity
        +withUpdatedInfo(String name, int capacity) StudyRoom
    }
    class RoomReservation {
        -String reservationId
        -String roomId
        -String memberId
        -LocalDate date
        -LocalTime startTime
        -LocalTime endTime
        -int participants
        -boolean cancelled
        +overlaps(LocalDate date, LocalTime startTime, LocalTime endTime) boolean
        +cancel() RoomReservation
    }
    Member <|-- StudentMember
    Member <|-- StaffMember
    Member ..> MemberType : returns
    MemberType ..> StudentMember : creates
    MemberType ..> StaffMember : creates
    note for StudentMember "최대 3권 / 대출 기간 14일"
    note for StaffMember "최대 10권 / 대출 기간 30일"
    note for Loan "returnDate가 null이면 미반납"
```

`<|--`는 상속, `..>`는 타입 사용·생성과 같은 의존입니다. String ID만 저장한 관계를 Java 객체 의존·합성으로 그리지 않았습니다.

| 저장 필드 | 논리적 참조 대상 | 실제 객체 필드 여부 |
| --- | --- | --- |
| Loan.bookId / memberId | Book / Member | 없음, String ID만 저장 |
| RoomReservation.roomId / memberId | StudyRoom / Member | 없음, String ID만 저장 |

회원 한 명과 도서 한 권에는 여러 대출 이력이, 회원 한 명과 팀룸 하나에는 여러 예약 이력이 연결될 수 있습니다.
모델은 불변 객체이므로 수정·반납·취소 메서드는 새 객체를 반환하며 저장은 Service가 담당합니다.

## 2. 화면·Service·저장소 의존 관계

```mermaid
classDiagram
    direction TB
    class ApplicationContext
    class ViewLoader
    class MainController
    class BookController
    class MemberController
    class LoanController
    class RoomReservationController
    class BookService {
        +registerBook(Book book) void
        +updateBook(Book book) void
        +deleteBook(String bookId) void
        +searchBooks(String keyword) List~Book~
        +isAvailable(String bookId) boolean
    }
    class MemberService {
        +registerMember(Member member) void
        +updateMember(String memberId, String name, String phone) void
        +searchMembers(String keyword) List~Member~
        +getLoanHistory(String memberId) List~Loan~
    }
    class LoanService {
        +borrowBook(String bookId, String memberId, LocalDate loanDate) Loan
        +returnBook(String loanId, LocalDate returnDate) Loan
        +getToday() LocalDate
    }
    class RoomReservationService {
        +registerRoom(StudyRoom room) void
        +updateRoom(StudyRoom room) void
        +getMemberReservations(String memberId) List~RoomReservation~
        +isAvailable(String roomId, LocalDate date, LocalTime start, LocalTime end, int participants) boolean
        +getAvailableStartTimes(String roomId, LocalDate date, int durationMinutes, int participants) List~LocalTime~
        +getTimeSlotStates(String roomId, LocalDate date, int participants) Map
        +getUnavailableTimeSlotStates(String roomId, LocalDate date) Map
        +getToday() LocalDate
        +getCurrentTime() LocalTime
        +reserveRoom(String roomId, String memberId, LocalDate date, LocalTime start, LocalTime end, int participants) RoomReservation
        +cancelReservation(String reservationId, String memberId) RoomReservation
    }
    class BookRepository["Repository&lt;Book, String&gt;"]
    class MemberRepository["Repository&lt;Member, String&gt;"]
    class LoanRepository["Repository&lt;Loan, String&gt;"]
    class StudyRoomRepository["Repository&lt;StudyRoom, String&gt;"]
    class RoomReservationRepository {
        <<interface>>
    }
    class LoanQueries {
        +hasActiveLoanForBook(String bookId) boolean
        +hasHistoryForBook(String bookId) boolean
        +countActiveLoansForMember(String memberId) int
    }
    class Clock

    ViewLoader --> ApplicationContext : context
    MainController --> ViewLoader : loader
    ViewLoader ..> MainController : creates
    ViewLoader ..> BookController : creates
    ViewLoader ..> MemberController : creates
    ViewLoader ..> LoanController : creates
    ViewLoader ..> RoomReservationController : creates
    ApplicationContext --> BookService
    ApplicationContext --> MemberService
    ApplicationContext --> LoanService
    ApplicationContext --> RoomReservationService
    BookController --> BookService
    MemberController --> MemberService
    LoanController --> LoanService
    RoomReservationController --> RoomReservationService
    BookService --> BookRepository : books
    BookService *-- LoanQueries : internally created
    MemberService --> MemberRepository : members
    MemberService --> LoanRepository : loans
    LoanService --> BookRepository : books
    LoanService --> MemberRepository : members
    LoanService --> LoanRepository : loans
    LoanService *-- LoanQueries : internally created
    LoanService --> Clock : clock
    LoanQueries --> LoanRepository : loans
    RoomReservationService --> StudyRoomRepository : rooms
    RoomReservationService --> MemberRepository : members
    RoomReservationService --> RoomReservationRepository : reservations
    RoomReservationService --> Clock : clock
```

`-->`는 필드로 보관하는 참조, `..>`는 생성 등 일시적인 의존입니다.
`*--`는 이 코드에서 내부 생성하여 소유하고 외부에 별도로 주입·노출하지 않는 부분 객체를 표시합니다. 단순 호출이나 주입된 공유 저장소는 합성으로 표시하지 않습니다.
`BookRepository` 등의 다이어그램 식별자는 공통 `Repository<T, ID>`의 구체 타입을 구분하기 위한 이름이며,
동일한 이름의 별도 Java 클래스가 존재하는 것은 아닙니다.
ApplicationContext는 같은 종류의 저장소 인스턴스를 여러 Service에 주입합니다.
BookService와 LoanService의 LoanQueries는 각 Service에서 별도로 생성되지만 같은 대출 저장소를 조회합니다.

Service는 입력 참조·중복·한도·예약 규칙을 확인한 뒤 저장합니다.
Controller는 입력 변환과 결과 표시를 담당하며 대출·반납·예약 성공 후 목록을 재조회합니다.

| 화면 리소스 | Controller | 담당 |
| --- | --- | --- |
| `main.fxml` | MainController | 팀장 |
| `book.fxml` | BookController | 팀원 A |
| `member.fxml` | MemberController | 팀원 B |
| `loan.fxml` | LoanController | 팀장 |
| `room.fxml`, `room.css` | RoomReservationController | 팀원 C |

## 3. 저장소 인터페이스와 구현

```mermaid
classDiagram
    direction TB
    class Repository["Repository&lt;T, ID&gt;"] {
        <<interface>>
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +save(T entity) void
        +deleteById(ID id) boolean
    }
    class InMemoryRepository["InMemoryRepository&lt;T, ID&gt;"] {
        -Map entities
        -Function idExtractor
    }
    class RoomReservationRepository {
        <<interface>>
        +findByRoomAndDate(String roomId, LocalDate date) List~RoomReservation~
        +findByMemberId(String memberId) List~RoomReservation~
    }
    class InMemoryRoomReservationRepository
    Repository <|.. InMemoryRepository : implements
    Repository <|-- RoomReservationRepository : extends with RoomReservation and String
    RoomReservationRepository <|.. InMemoryRoomReservationRepository : implements
    InMemoryRoomReservationRepository *-- Repository : internally created entries
    InMemoryRoomReservationRepository ..> InMemoryRepository : creates
```

`<|..`는 인터페이스 구현입니다. RoomReservationRepository는
`Repository<RoomReservation, String>`을 상속합니다.
InMemoryRoomReservationRepository는 내부 entries에 InMemoryRepository를 생성해 기본 저장 동작을 위임합니다.
저장소는 조회 결과를 목록 스냅샷으로 반환하고, 같은 ID의 save는 기존 객체를 교체합니다.

실제 `entities` 필드는 `Map<ID, T>`, `idExtractor`는 `Function<T, ID>`입니다. 두 인수 제네릭은 Mermaid의 쉼표 포함 제네릭 표기 제한을 피하려고 클래스 라벨과 이 설명에 적었습니다. ([Mermaid 공식 클래스 문법](https://mermaid.js.org/syntax/classDiagram))

## 4. 팀룸 선택 객체와 슬롯 상태

```mermaid
classDiagram
    class RoomReservationController {
        -RoomReservationService service
        -RoomTimeRangeSelection selection
        -Map slotStates
        -handleSlotClick(LocalTime clickedTime) void
        -refreshAvailability() boolean
        -handleReserve() void
    }
    class RoomTimeRangeSelection {
        -int slotMinutes
        -LocalTime selectedStart
        -LocalTime selectedEnd
        +click(LocalTime clickedTime, BiConsumer validateRange) Change
        +getStart() LocalTime
        +getEnd() LocalTime
        +isComplete() boolean
        +getDurationMinutes() long
        +isStartSlot(LocalTime time) boolean
        +isEndSlot(LocalTime time) boolean
        +contains(LocalTime time) boolean
        +clear() void
    }
    class RoomTimeSlotStatus {
        <<enumeration>>
        AVAILABLE
        RESERVED
        PAST
        UNAVAILABLE
    }
    class RoomReservationService {
        +getTimeSlotStates(String roomId, LocalDate date, int participants) Map
        +getUnavailableTimeSlotStates(String roomId, LocalDate date) Map
        +isAvailable(String roomId, LocalDate date, LocalTime start, LocalTime end, int participants) boolean
    }
    class BiConsumer {
        <<interface>>
    }
    RoomReservationController *-- RoomTimeRangeSelection : selection
    RoomReservationController --> RoomReservationService : injected service
    RoomReservationController ..> RoomTimeSlotStatus : displays
    RoomReservationService ..> RoomTimeSlotStatus : produces
    RoomTimeRangeSelection ..> BiConsumer : callback parameter only
```

| 타입·클래스 | 실제 패키지 | 역할·생명주기 |
| --- | --- | --- |
| RoomTimeRangeSelection | com.library.controller.support | Controller마다 하나 생성. JavaFX·Service·Repository를 참조하지 않음. STARTED/START_MOVED/COMPLETED는 내부 Change enum |
| RoomTimeSlotStatus | com.library.model | 조회 상태 값. 승인 기능이나 변경 가능한 예약 객체가 아님 |
| BiConsumer | java.util.function | 클릭 요청에 전달한 콜백. 선택 객체에 필드로 저장하지 않음 |
| 슬롯 Map | Map&lt;LocalTime, RoomTimeSlotStatus&gt; | Service가 시간순·불변 요청 스냅샷으로 생성하고 Controller가 참조 |

구간 검증 콜백이 실패하면 selectedEnd를 바꾸지 않습니다. 선택은 첫 클릭에서 시작, 이전 시각 클릭에서 시작점 이동, 두 번째 카드의 끝까지 검증 후 완료, 완료 후 클릭은 새 선택입니다. clear는 양 끝을 비웁니다. 업무 승인·운영 시간·최대 기간·겹침은 Service가 담당합니다.

## 5. 조립·정책 호출·화면 갱신의 의미

- ApplicationContext는 앱마다 생성하는 조립 지점이며 같은 Repository를 여러 Service에 주입합니다. Service 4개를 필드로 보관하지만 모든 협력 객체를 합성 기호로 묶지는 않았습니다.
- ViewLoader는 ApplicationContext를 필드로 참조하고 FXMLControllerFactory에서 새 Controller를 생성합니다. MainController는 같은 ViewLoader를 보관해 화면을 다시 로드합니다. 이 객체 참조 고리는 Service 사이의 순환 의존을 뜻하지 않습니다.
- LoanService는 `member.canBorrow(count)`와 `member.getLoanDays()`를 호출합니다. canBorrow 내부 getMaxLoans와 정보 수정의 withUpdatedInfo는 실제 하위 타입의 구현에 동적 바인딩됩니다. enum의 생성 switch와 업무 정책 다형성은 구분합니다.
- 공유 Repository 참조는 연관 관계입니다. DB 외래 키나 도메인 객체의 생명주기 합성을 구현한 것은 아닙니다. 새 인스턴스로 재구성하는 저장소에서도 동일 ID·상태 계약을 유지해야 합니다.
- 예약 취소의 시작 시각 경계와 정원 검사의 종료 시각 경계는 RoomReservationService에서 요청별 스냅샷으로 판정합니다. RoomReservation.cancel은 시계를 읽지 않는 불변 상태 전이이며, 새 생명주기 enum/정책 클래스는 없습니다.
- 도서 수정 후 목록의 저장 객체를 재선택·표시합니다. 선택 ID와 입력 ID가 다른 삭제는 Controller에서 거부하며, 미선택 직접 ID 삭제는 유지합니다. 클래스 관계·공개 시그니처는 바뀌지 않았습니다.
- 회원 수정 후 저장 객체를 다시 선택·표시하며 ID·유형·등록일은 편집하지 않습니다. 저장 후 화면 갱신 오류는 이미 저장됐다는 의미를 보존해 안내합니다. 이 UI 상태·오류 책임은 도메인 상속 관계가 아닙니다.

나머지 지원 클래스(InputValidation, Alerts, Validation), 실행/샘플 준비와 JavaFX 컨트롤 상세 필드는 가독성을 위해 생략했습니다. [전체 파일 지도](CODE_GUIDE.md)의 클래스와 다이어그램에 생략된 클래스를 혼동하지 않습니다.

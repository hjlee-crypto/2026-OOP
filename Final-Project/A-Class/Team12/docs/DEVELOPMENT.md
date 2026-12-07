# 팀 개발 계약과 협업 규칙

## 현재 통합 상태 — 2026-12-07

검증 기준 소스는 `3548da0b94be1872d61d1d4430ca9123d6846797`입니다. 최종 팀 정보·역할은 [README](../README.md#팀원-정보와-역할), 공개 파일 구성은 [제출 파일 목록](SUBMISSION_FILES.txt)을 따릅니다. 문서·발표자료 전용 커밋은 운영 코드의 검증 기준을 바꾸지 않습니다. 아래 초기 베이스 계획은 당시 기록이며 현재 미완료 작업 목록이 아닙니다.

도서·회원·대출/반납·팀룸의 핵심 업무와 화면 이벤트를 구현했다.
전체 UI 포함 검증은 350개 통과이며 미구현 예외만 기대하는 테스트는 남아 있지 않다.
실행은 [README](../README.md), 코드 흐름은 [CODE_GUIDE](CODE_GUIDE.md),
객체지향 설계 근거는 [OOP_SOLID](OOP_SOLID.md), 관계는 [UML](UML.md)을 따른다.

<a id="current-contracts"></a>

### 현재 공개 업무 API

| Service | API와 계약 |
| --- | --- |
| BookService | registerBook(Book), updateBook(Book), deleteBook(bookId), searchBooks(keyword), isAvailable(bookId) |
| MemberService | registerMember(Member), updateMember(memberId, name, phone), searchMembers(keyword), getLoanHistory(memberId) |
| LoanService | borrowBook(bookId, memberId, loanDate), returnBook(loanId, returnDate), getToday() |
| RoomReservationService | registerRoom, updateRoom, getMemberReservations, getRoomReservations, isAvailable, getAvailableStartTimes, getTimeSlotStates, getUnavailableTimeSlotStates, reserveRoom, cancelReservation, getToday, getCurrentTime |

모든 기존 전체 목록·ID 조회 API도 유지한다.
회원 생성은 MemberType.createMember(memberId, name, phone, registeredAt)를 사용한다.
회원 수정은 저장된 구체 유형의 withUpdatedInfo로 ID·등록일·정책을 보존한다.
LoanService는 Repository 인터페이스와 선택적인 Clock을 생성자로 받는다.

| LoanQueries | 계약 |
| --- | --- |
| hasActiveLoanForBook(bookId) | 해당 소장본의 미반납 존재 여부 |
| hasHistoryForBook(bookId) | 반납 완료 포함 이력 여부 |
| countActiveLoansForMember(memberId) | 다른 회원과 반납 완료 건을 제외한 현재 권수 |

### 대출·반납 계약

- 대출 시 도서·회원 존재, 소장본별 미반납 중복, 회원별 한도를 저장 전에 확인한다.
- Member.canBorrow와 getLoanDays를 사용한다. 학생은 3권·14일, 교직원은 10권·30일이다.
- UUID와 새 Loan을 만든 뒤 저장한다. 검증 실패 시 Loan을 추가하거나 교체하지 않는다.
- 예정일 계산에서 DateTimeException이 발생하면 원인을 보존한 IllegalArgumentException으로 바꾸며 저장하지 않는다.
- 대출·반납 날짜는 입력값을 사용한다. 미래 날짜·등록일 대비 별도의 제한은 추가하지 않는다.
- 반납은 최신 Loan.returnOn을 호출하고 같은 ID의 새 객체를 저장한다. 원본과 이전 스냅샷은 유지된다.
- 반납일은 대출일 이상이어야 한다. 재반납과 잘못된 날짜가 함께 있으면 날짜 검증을 먼저 한다.
- 반납 후 다시 대출할 때 새 대출 ID를 사용하고 기존 이력은 유지한다.

### 팀룸·화면 계약

- 매일 09:00~21:00, 30분 단위, 한 번에 30~180분, 인원 1명~수용 인원이다. 시작·종료의 초·나노초는 0이어야 한다.
- 주입 Clock 기준 과거 날짜·시작 시각을 거부한다. 주말·공휴일 동일 운영, 미래 예약일 상한·회원별 횟수 제한·대출/연체 연동 제한은 없다.
- 같은 팀룸·날짜의 `[시작, 종료)` 겹침은 거부하며 맞닿는 예약은 허용한다. 취소 이력은 남기고 겹침에서는 제외한다. 예약 시작 이전에만 취소 가능하며 정확한 시작부터는 취소를 거부한다. 정원 변경은 종료되지 않은 미취소 예약만 검사하므로 미래·진행 중 인원을 보호하고 정확한 종료부터 과거 이력을 제외한다. 종료 이력의 취소 여부는 바꾸지 않는다. 취소·정원 변경도 요청별 ZonedDateTime 스냅샷을 한 번 읽는다.
- `getTimeSlotStates`는 한 요청에서 ZonedDateTime과 예약 목록을 각각 한 번 읽고, 시간순 불변 Map을 반환한다. 우선순위는 PAST → RESERVED → AVAILABLE/UNAVAILABLE이다.
- `getUnavailableTimeSlotStates`는 잘못된 인원·과거 날짜에서 기존 예약·지난 시간 표시를 보존하는 조회다. 빈 시간은 UNAVAILABLE이며 예약 승인이 아니다.
- `getAvailableStartTimes`도 후보마다 저장소를 읽지 않고 같은 예약·시각 스냅샷을 사용한다. 장기 캐시는 없다. 전체 구간 선택·실제 예약은 각각 Service에서 최신 검증한다.
- `RoomTimeRangeSelection`은 시작·종료·재선택·clear만 관리하고 예약 정책을 복제하지 않는다. 검증 콜백이 실패하면 기존 시작점을 보존한다.
- 도서 수정 성공 후 목록에서 같은 ID의 실제 저장 객체를 재선택하고 입력값을 동기화한다. 삭제 시 선택 ID와 정규화 입력 ID가 다르면 거부한다. 목록 선택이 없으면 직접 ID 삭제 계약을 유지한다.
- 회원을 선택하면 ID·유형·등록일은 비활성화하고 이름·연락처만 수정한다. 성공 후 실제 저장값을 다시 표시하고 `초기화 · 신규 등록`으로 등록 모드로 복귀한다.
- Controller는 업무 오류를 구체적으로 안내하고 예상 밖 RuntimeException은 JDK 로거에 원인·stack trace를 남긴다. 저장 후 갱신 오류는 저장 실패로 안내하지 않는다. 검색처럼 업무 IAE/ISE 계약이 없는 요청은 해당 타입도 시스템 오류로 기록한다.

### 입력·예외·설계 계약

| 상황 | 예외 |
| --- | --- |
| Model 필수 참조, Repository key/entity, LoanService 필수 참조 null | NullPointerException |
| Controller 입력 누락, 공백·잘못된 날짜·없는 참조 ID·예약 업무 요청의 null/인원/시간 오류 | IllegalArgumentException |
| 중복·대출 한도·재반납·재취소·이력 있는 도서 삭제·예약 수용 불가 축소 | IllegalStateException |

Controller는 누락된 입력을 사용자용 IllegalArgumentException으로 설명한다.
Model은 자체 규칙, Repository는 저장·조회, Service는 업무 조합, Controller는 입력·표시를 담당한다.
Service에는 JavaFX를 넣지 않고 다른 Service를 직접 호출하지 않는다.
저장소는 단일 JavaFX 스레드의 메모리 저장 전제이며 파일/DB·인증·통계·연체료·회원 삭제는 범위 밖이다.

| API 경계 | 현재 null·공백 및 정규화 계약 |
| --- | --- |
| Model 문자열 | null=NPE, blank=IAE, strip. ID 대소문자·내부 공백 유지 |
| Repository | null=NPE, ID를 정규화하지 않음. 없는 조회는 empty, 없는 삭제는 false, 같은 ID save는 교체. findAll은 불변 스냅샷 |
| BookService | ID 조회·삭제·가용성은 raw ID를 사용. 조회 blank는 empty, 삭제/가용성 blank는 IAE. 검색 null=NPE, strip 후 빈 검색=전체 |
| MemberService | findById/updateMember ID null=NPE, ID strip. 검색 null/blank=전체, 이력 ID null/blank=IAE. 검색은 ROOT 소문자 부분 일치 |
| LoanService | 필수 ID null=NPE/blank=IAE, strip. 대출일 null=NPE. 반납은 대출 존재 조회 후 Model 날짜 검증 |
| RoomReservationService | getRoomReservations·슬롯 조회의 필수 ID/date null=NPE. 예약·취소·가용성·시작 시각·회원 이력의 requireText 경로 null/blank=IAE. ID strip |
| 숫자·날짜 입력 | Controller는 필수 값과 정수 변환을 안내. Model·Service는 범위·업무 정책을 다시 검증. DatePicker의 실제 날짜값을 전달 |

여러 오류가 함께 있으면 회원 수정은 ID 조회→새 필드 검증, 대출은 ID 필수→날짜 필수→도서→회원→중복→한도→예정일, 예약은 회원→팀룸→날짜→시간·기간·인원→겹침 순서다. 반납은 날짜 검증 후 재반납 여부를 판단한다. 이 차이를 NPE 또는 IAE 하나로 기계적으로 통일하지 않는다.

이 명세는 검증 기준 소스와 프로젝트 문서에서 확인한 과제 범위다. 제출 경로는 `Final-Project/A-Class/Team12/`, 발표자료 파일명은 `Team12_최종발표자료.pdf`다. AI 활용은 교수님 공식 정의의 **4단계: 바이브코딩 중심으로 프로그램 대부분 또는 전체 구현**이며 활용 비율 자체는 감점 대상이 아니다. 공식 단계별 정의와 도구별 실제 역할은 [README](../README.md#ai-활용과-생성-코드-검토)를 따른다.

### 검증 명령

~~~powershell
.\mvnw.cmd clean verify
.\mvnw.cmd -Pui-smoke clean verify
.\mvnw.cmd -Pcoverage clean verify
.\mvnw.cmd '-Pcoverage,ui-smoke' clean verify
.\mvnw.cmd "-Dtest=LoanServiceTest,LoanTest,LoanQueriesTest" test
.\mvnw.cmd -Pui-smoke "-Dtest=LoanUiTest" test
~~~

기본은 237개 통과·UI 메서드 57개 조건부 스킵이다. UI 포함은 파라미터 확장 후 350개 전부 통과한다. 이전 323개 중 과거 예약 정책 테스트 1개는 2026-12-07 승인 정책에 따라 기대와 이름을 변경했고 기존 시나리오는 유지했다. 신규 회귀는 27개다.
BookUiTest·MemberUiTest·LoanUiTest·RoomReservationUiTest·ControllerErrorUiTest와 공통 UI 테스트를 사용한다.
coverage 프로필의 결과·경로·clean 전 보관 방법은 [README](../README.md#tests)를 따른다.
과거 외부 인수 테스트는 공유 소스에 복원하지 않았고 현재 실행 수에 포함하지 않는다.
각 기능은 성공·거부·실패 시 데이터 보존을 검증한다. 태그 제외로 미구현을 숨기지 않는다.

<a id="history"></a>

## 초기 베이스 계획 기록

아래는 기존 10주차 베이스의 담당·일정·개발 절차·이전 API 계획을 보존한 기록이다.
아래의 TODO·미구현 상태와 테스트 개수는 당시 값이며 현재 상태를 뜻하지 않는다.
공통 파일 소유와 PR 협업 규칙은 유지하되, 현재 API·구현 여부·테스트는 위 계약과 README를 기준으로 한다.

실행 환경과 명령은 [README](../README.md), 코드 탐색과 연결 예시는 [CODE_GUIDE](CODE_GUIDE.md)를 참고합니다.
현재 상태는 10주차 베이스를 4인 체제로 확장한 코드입니다. 도서·회원·대출 업무 Service는 기존 TODO를 유지하고,
팀룸 예약도 핵심 Service 업무와 GUI 연결을 TODO로 전환했습니다. 프로젝트명은 **도서관 통합 관리 시스템**입니다.

## 1. 담당 범위와 공통 파일 소유

현재 네 기능은 모두 **기본 조회·표시 + 핵심 업무 TODO**입니다. 이전 팀룸 완성본은 복구용 백업으로 보존했습니다.
제공된 Model/Repository/FXML 골격과 기본 계약 테스트는 공통 초기 자산이며 개인 개발 실적과 구분합니다.
과거 팀룸 완성 기준 테스트 49개는 팀장 전용 외부 자료로 분리했고 팀원 배포본에 포함하지 않습니다.

| 담당 | 기능별 중심 파일 | 직접 구현할 범위와 완료 기준 |
| --- | --- | --- |
| 팀장: 대출·반납 | LoanService, LoanController, loan.fxml, LoanServiceTest, 향후 LoanUiTest | borrowBook/returnBook, 존재·중복·회원 한도·기간 정책·반납 저장, GUI 입력/오류/갱신, 학생/교직원 업무 테스트 |
| 팀장: 전체 통합 | ApplicationContext, ViewLoader, MainApp/MainController, main.fxml, Repository 공통 계약, pom.xml | 저장소 주입·네 기능 연동, PR 검토/병합·충돌 해결, 전체 회귀·실행/배포 준비. 기능 내부 구현은 담당자 책임 |
| 팀원 A: 도서 | BookService, BookController, book.fxml, BookServiceTest, 향후 BookUiTest | 등록·수정·삭제·제목/저자 검색·대출 가능 상태, 입력/GUI 연결·오류/목록 갱신·업무 테스트 |
| 팀원 B: 회원 | MemberService, MemberController, member.fxml, MemberServiceTest, MemberTest/MemberPolymorphismTest, 향후 MemberUiTest | 등록·수정·검색·회원별 대출 이력, 유형/정책 보존·입력/GUI 연결·업무 테스트 |
| 팀원 C: 팀룸 | RoomReservationService, RoomReservationController, room.fxml, room.css, 팀룸 Model/Repository·TODO 계약 테스트 및 직접 추가할 업무/GUI 테스트 | 등록·수정·예약·취소·중복/시간/인원 검증·가능 시간·회원별 이력, 구간 선택·예외/갱신·업무 테스트 |

팀룸도 다른 기능처럼 Service 업무와 GUI 연결을 직접 구현합니다. 모델의 cancel/overlaps와 Repository 조회를 활용하되,
Service의 존재/중복/운영 시간 정책이 이미 완성됐다고 가정하지 않습니다. 회원·도서·대출 모델도 같은 방식으로 제공됩니다.
팀장은 기존 대출 베이스를 유지·개선하며 통계·벌금·알림·인증 같은 부가 기능을 추가로 맡지 않습니다.

| 충돌 가능 공통 파일 | 담당/작업 경계 |
| --- | --- |
| ApplicationContext, ViewLoader, MainController, main.fxml | 팀장만 통합 변경. 기능 담당자는 생성자/API 변경 요청을 PR에 기록 |
| Repository 인터페이스, Member 공통 계약, pom.xml, Wrapper | 팀장과 사전 협의. 버전·공통 계약 변경은 별도 PR |
| UiSmokeTest, support/JavaFxTestSupport | 팀장: 공통 로딩·공유 상태·전체 통합·JavaFX 수명 관리 |
| RoomBaseUiTest, RoomReservationServiceContractTest, 팀룸 Model/Repository 테스트 | 팀원 C: 기본 계약을 출발점으로 자신의 업무/GUI 테스트 작성 |
| BookServiceTest/향후 BookUiTest, MemberServiceTest/향후 MemberUiTest | 해당 도서/회원 담당자. 공통 UiSmokeTest에 기능별 버튼 테스트를 추가하지 않음 |
| DevelopmentData | A:addBooks, B:addMembers, 팀장:addLoans, C:addRooms. 생성/조립부와 참조 ID 변경은 팀장 협의 |
| style.css / room.css | 공통 스타일은 팀장, 팀룸 전용 스타일은 C. 다른 기능의 전용 스타일도 필요할 때 담당 파일로 분리 |

완료 기준은 해당 API의 중복/없는 참조/경계 테스트, GUI 입력→Service→목록 갱신, 실패 시 무변경까지 포함합니다.
A는 같은 ISBN의 별도 소장본과 이력 있는 도서 삭제 거부, B는 ID/등록일/유형 보존과 이력 표시,
팀장은 학생 3권·14일/교직원 10권·30일의 다형적 대출과 중복 반납 거부,
C는 부분 겹침 거부·맞닿음 허용·취소 후 재예약·30~180분 정책을 각각 검증합니다.

### 의존 관계와 예상 부담

| 데이터/계약 | 공유 기능 | 경계 |
| --- | --- | --- |
| Book 저장소 | 도서·대출 | 소장본 bookId 유지. 대출 상태는 Loan에서 계산 |
| Member 저장소 | 회원·대출·팀룸 | 동일 Member를 공유하고 복제하지 않음 |
| Loan 저장소/LoanQueries | 대출·도서 가능 여부/삭제·회원 이력 | 팀장이 계약 관리, 도서/회원 기능은 읽기 조회 활용 |
| StudyRoom/예약 저장소 | 팀룸 | 도서·대출과 독립. Context만 공유 회원을 주입 |

아래는 **업무가 모두 TODO인 현재 베이스에서 출발하는 계획 추정**이며 실측/기여 점수가 아닙니다.
11주차 말에 각자 실제 PR과 소요 시간을 보고 조정합니다. 클래스/줄 수로만 비교하지 않습니다.

| 담당 | 난이도와 주요 부담 | 기능·GUI·테스트 | 통합/자기 PR·검토 | 합계 추정 |
| --- | --- | --- | --- | --- |
| 팀장 | 높음: 대출 정책·여러 저장소 조합 + 별도 통합 | 12~16시간 | 전체 통합 8~12시간 | 20~28시간 |
| A | 중간: 소장본 CRUD·검색·삭제/대출 연동 | 18~22시간 | 자기 PR 2~3시간 | 20~25시간 |
| B | 중간~높음: 다형성·유형 보존·이력 GUI | 18~22시간 | 자기 PR 2~3시간 | 20~25시간 |
| C | 높음: 예약 시간 경계·취소·신규 GUI 연결 | 20~24시간 | 자기 PR 2~3시간 | 22~27시간 |

C에게 공유 UI 인프라 전체 유지까지 추가 배정하지 않습니다. 팀장 전용 인수 테스트를 배포하지 않고 C도 본인의 업무/UI 테스트를 작성합니다.
A/B도 담당 업무 테스트와 GUI 검증을 직접 작성합니다. A↔B, C↔팀장으로 1차 리뷰를 분담하며 자기 기능 결함은 담당자가 수정합니다.
팀장은 공통 API·병합·최종 통합을 맡고 팀원 기능 구현을 대신하지 않습니다. 시간표 격자·반복 예약 같은 추가 범위는 넣지 않습니다.

## 2. 공통 설계 규칙

- ApplicationContext가 엔티티별 Repository를 하나씩 만들고 같은 인스턴스를 공유합니다. 개별 Service/Controller에서 별도 데이터 원본을 만들지 않습니다.
- FXML은 ViewLoader로 로드해 Controller 생성자로 동일 Service를 주입합니다.
- Service에는 JavaFX 요소·Alert·ObservableList를 넣지 않으며 다른 Service를 직접 호출하지 않습니다.
- Controller는 입력 변환과 결과 표시, Model은 자신의 유효성·정책, Repository는 보관, Service는 조회·규칙 적용·저장을 조합합니다.
- 모든 현재 Model은 불변입니다. 일반 정보 수정은 같은 ID의 새 객체를 저장합니다.
- 표준 예외 정책을 사용합니다. 새 예외 계층·파일/DB 저장소·신규 라이브러리는 이번 범위에 없습니다.
- InMemoryRepository는 단일 JavaFX 스레드 전제입니다. 백그라운드 처리·영속화 도입 시 동시성·원자성부터 검토합니다.
- DevelopmentData는 addBooks/addMembers/addLoans/addRooms 메서드로 나눕니다. 각 담당자는 자기 메서드만 수정하고 ID 참조 변경은 협의합니다.
- style.css는 공통 스타일, room.css는 팀룸 전용입니다. room.fxml에서 room.css를 로드하므로 팀룸 스타일 변경은 공통 파일을 건드리지 않습니다.

## 3. Model/API 계약

### 공통 데이터

| 모델 | 필드와 의미 |
| --- | --- |
| Book | String bookId/isbn/title/author/publisher, int publicationYear |
| Member (abstract) | String memberId/name/phone, LocalDate registeredAt |
| StudentMember / StaffMember | 공통 상태는 부모에서 관리, 각각 학생/교직원 정책 제공 |
| MemberType (enum) | STUDENT / STAFF. toString은 학생 / 교직원 표시 |
| Loan | String loanId/bookId/memberId, LocalDate loanDate/dueDate/returnDate |
| StudyRoom | String roomId/name, int capacity. 수용 인원 1명 이상, 불변 정보 수정 |
| RoomReservation | String reservationId/roomId/memberId, LocalDate date, LocalTime startTime/endTime, int participants, boolean cancelled |

필수 문자열은 null/공백을 거부하고 앞뒤 공백을 제거합니다. 연도는 1~9999입니다.
ISBN 체크디지트·전화번호 형식·미래 등록일 제한은 현재 검사하지 않습니다.
날짜는 LocalDate, 팀룸의 시각은 LocalTime이고 ID는 불투명한 String입니다. Book/Member는 현재 ID 입력을 사용합니다.
bookId는 소장본 키이고 ISBN 중복은 허용합니다. Book에 대출 status/available 상태를 저장하지 않습니다.

### 회원

| 공개 메서드 | 현재 동작 |
| --- | --- |
| getMemberId / getName / getPhone / getRegisteredAt | final 공통 getter |
| getMaxLoans() | 학생 3, 교직원 10 |
| getLoanDays() | 학생 14, 교직원 30 |
| getMemberType() | MemberType.STUDENT 또는 MemberType.STAFF |
| canBorrow(int currentLoans) | 한도 미만이면 true, 이상이면 false, 음수는 IllegalArgumentException |
| withUpdatedInfo(String name, String phone) | 검증된 새 이름/연락처의 객체. ID·등록일·구체 클래스·유형·정책 보존, 원본 불변, 저장하지 않음 |

getMaxLoans/getLoanDays/getMemberType/withUpdatedInfo는 부모의 추상 메서드입니다.
StudentMember와 StaffMember 생성자 인수는 memberId/name/phone/registeredAt입니다. 직접 new Member는 불가능합니다.
하위 withUpdatedInfo는 각각 StudentMember/StaffMember를 반환하며 Member 참조로도 호출합니다.

~~~java
Member updated = original.withUpdatedInfo(newName, newPhone);
// 원본과 같은 회원의 새 객체. 저장은 향후 Service에서 처리.
~~~

currentLoans는 회원의 현재 미반납 권수이며 Model이 Repository에서 계산하지 않습니다.
정책·표시·수정에서 instanceof나 회원 유형 문자열 분기를 사용하지 않습니다.
등록 호출자가 ComboBox<MemberType> 선택값으로 구체 객체를 만드는 분기는 허용합니다.
ComboBox는 현재 선택만 제공하며 실제 등록·수정에 연결되지 않았습니다.

### 대출 기록

| 공개 메서드 | 현재 동작 |
| --- | --- |
| isReturned() | returnDate != null |
| isOverdue(LocalDate referenceDate) | 현재 미반납이고 기준일이 예정일보다 늦으면 true. null은 NullPointerException |
| returnOn(LocalDate returnDate) | 날짜 검사와 재반납 거부 후 같은 대출 정보의 새 반납 객체 반환. 원본·Repository 불변 |

예정일과 반납일은 대출일보다 빠를 수 없습니다. 대출일 당일·예정일 이후 반납은 허용합니다.
실제 반납 동작의 null 날짜는 NullPointerException, 대출일 이전은 IllegalArgumentException,
이미 반납된 객체는 IllegalStateException입니다. 잘못된 날짜가 함께 있으면 날짜 검증이 먼저입니다.
날짜 검증 보조 메서드는 Loan 내부 private이며 외부는 생성자/returnOn으로 검증합니다.

기존 Loan 생성자 2개는 유지합니다. 7개 인수 생성자의 null 반납일은 미반납을 뜻합니다.
isOverdue는 과거 상태 복원·지연 반납 이력·연체료를 계산하지 않으며 반납 완료 객체는 false입니다.
불변 원본을 다시 사용하면 여전히 미반납이므로 Service는 최신 기록을 조회하고 반환 객체를 저장해야 합니다.

## 4. Repository와 공통 대출 조회

| Repository 메서드 | 계약 |
| --- | --- |
| findById(id) | 없으면 Optional.empty() |
| findAll() | 삽입 순서의 수정 불가능한 목록 스냅샷 |
| save(entity) | 같은 ID는 교체, 새 ID는 추가 |
| deleteById(id) | 실제 삭제 시 true, 없으면 false |

null 엔티티/ID는 거부합니다. save는 신규 등록의 중복을 판단하지 않습니다.
공통 타입 Repository<Member, String>은 학생과 교직원 객체를 함께 보관합니다.
JSON 등의 구현은 후속 범위이며 Repository 계약과 Context 조립 지점을 사용할 수 있습니다.

| LoanQueries 메서드 | 계약 |
| --- | --- |
| hasActiveLoanForBook(bookId) | 해당 소장본의 미반납 Loan 존재 여부 |
| hasHistoryForBook(bookId) | 반납 완료를 포함한 Loan 이력 존재 여부 |

null/공백 도서 ID는 거부합니다. 도서 존재 자체는 Service에서 확인합니다.
두 Service가 같은 Loan Repository를 읽는 도우미를 사용하며 결과를 별도 상태로 보관하지 않습니다.

## 5. Service API와 업무 TODO

### 팀원 A: BookService

| 메서드 | 기능 상태와 계약 |
| --- | --- |
| getAllBooks / findById | 구현: 목록 스냅샷 / Optional |
| registerBook(Book) | TODO: 중복 bookId 거부, ISBN 중복 허용 |
| updateBook(Book) | TODO: 기존 ID 유지, 없는 도서 거부 |
| deleteBook(bookId) | TODO: 없는 도서 거부. 반납 완료 포함 대출 이력이 있으면 삭제 거부 |
| searchBooks(keyword) | TODO: 제목/저자 부분 일치, 대소문자 무시, 빈 검색어는 전체 |
| isAvailable(bookId) | TODO: 존재 확인 후 !loanQueries.hasActiveLoanForBook(bookId) |

삭제 사전 검사는 loanQueries.hasHistoryForBook을 사용합니다. 미반납 여부와 이력 여부는 다른 규칙입니다.

**도서 수정 계약(아직 Service TODO):** 대출 중이거나 대출 이력이 있어도 제목·저자·출판사·연도·ISBN 등
서지 정보는 수정할 수 있습니다. bookId는 유지하고 기존 Loan의 bookId·날짜·상태는 변경하지 않습니다.
대출 가능 상태는 Loan에서 계산하므로 서지 수정으로 재고/대출 상태를 초기화하지 않습니다.

### 팀원 B: MemberService

| 메서드 | 기능 상태와 계약 |
| --- | --- |
| getAllMembers / findById | 구현: 목록 스냅샷 / Optional |
| registerMember(Member) | TODO: 구체 회원 객체를 공통 타입으로 받아 중복 memberId 거부 |
| updateMember(Member) | TODO: 기존 회원 조회 후 withUpdatedInfo를 사용해 ID·등록일·유형 보존, 없는 회원 거부 |
| searchMembers(keyword) | TODO: 이름/회원 ID 부분 일치, 빈 검색어는 전체 |
| getLoanHistory(memberId) | TODO: 회원 존재 확인, 공유 loans에서 전체 이력 조회 |

공개 인수·반환형은 기존 Service와 같습니다. 회원 유형을 바꾸는 API는 없습니다.
조회·수정 시 withUpdatedInfo를 호출하며 ComboBox 선택으로 기존 회원 유형을 바꾸지 않습니다.
회원별 이력 표시 영역은 팀원 B가 구현하고 공통 UI와 조율합니다.

**회원 수정 계약(아직 Service TODO):** 대출·예약 이력이 있어도 이름·연락처 수정은 허용합니다.
기존 객체의 withUpdatedInfo를 사용해 memberId·등록일·유형·대출 정책을 보존하며 Loan/RoomReservation은 동일 ID를 계속 참조합니다.
회원 유형 변경과 회원 삭제는 현재 요구 범위 밖이며 삭제 API/GUI를 추가하지 않습니다.
추후 회원 삭제를 요구하면 대출·예약의 참조 보존/탈퇴 정책부터 합의합니다. 현재는 삭제 동작이 구현됐다고 주장하지 않습니다.

### 팀장 대출·반납 개발: LoanService

| 메서드 | 기능 상태와 계약 |
| --- | --- |
| getAllLoans / findById | 구현: 목록 스냅샷 / Optional |
| borrowBook(bookId, memberId, loanDate) | TODO: 존재·미반납 중복 검사, 회원의 미반납 권수 조회, canBorrow 적용, UUID 발급, getLoanDays로 예정일, 저장한 Loan 반환 |
| returnBook(loanId, returnDate) | TODO: 대출 존재 확인, loan.returnOn 호출, 반환 객체 저장 후 반환 |

대출 기간은 member.getLoanDays()를 사용합니다. 공통 고정 대출 기간 상수는 없습니다.
중복 대출 조회는 LoanQueries, 권수/기간 판단은 Member, 반납 날짜/재반납 검사는 Loan에 맡깁니다.
Service는 다른 Service를 직접 호출하지 않습니다.

### 팀원 C: 팀룸 예약 (업무 TODO)

| 구성/API | 현재 상태와 구현 계약 |
| --- | --- |
| StudyRoom / RoomReservation | 유지: private final, 생성자 불변식, withUpdatedInfo/cancel/overlaps. 운영 시간·회원 존재·수용 인원과의 비교는 Service 업무 |
| RoomReservationRepository / InMemoryRoomReservationRepository | 유지: 공통 CRUD 저장소 및 팀룸/날짜·회원별 필터, 취소 이력·삽입 순서·불변 스냅샷 |
| getAllRooms / getAllReservations | 구현 유지: 공유 저장소의 전체 목록 |
| getRoomReservations(roomId, date) / getToday() | 구현 유지: 기본 읽기 조회와 주입 Clock 날짜. 새로운 예약 정책을 판단하지 않음 |
| registerRoom(StudyRoom) | TODO: 중복 roomId 거부 후 저장 |
| updateRoom(StudyRoom) | TODO: 기존 ID 유지·없는 팀룸 거부·미취소 예약을 수용하지 못하는 축소 거부 |
| getMemberReservations(memberId) | TODO: 공유 회원 존재 확인 후 취소 포함 전체 이력 |
| isAvailable(roomId, date, start, end, participants) | TODO: 참조/시간/인원 정책 적용 후 미취소 예약과 겹치면 false, 아니면 true |
| getAvailableStartTimes(roomId, date, durationMinutes, participants) | TODO: 이용 시간 전체가 비어 있는 30분 단위 시작 목록, 과거 시각 제외 |
| reserveRoom(roomId, memberId, date, start, end, participants) | TODO: 존재·정책·중복 재검사, UUID 발급·저장·반환, 실패 시 무변경 |
| cancelReservation(reservationId, memberId) | TODO: 회원/예약 존재·예약자 일치 확인, cancel() 객체 저장·반환, 재취소 거부 |

업무 TODO 7개는 지금 입력값과 관계없이 UnsupportedOperationException을 던지고 저장소를 변경하지 않습니다.
현재 정상인 기본 조회와 Model 동작을 제외하고 아래 내용은 **팀원 C가 구현할 명세**입니다.

- 매일 09:00~21:00, 시작·종료 정각/30분(초·나노초 0), 30~180분, 같은 날만 예약.
- 주입 Clock 기준 지난 시작 시각/과거 날짜 거부. 주말·공휴일도 같은 운영 시간, 미래 예약 상한 없음.
- 대표 회원 존재 확인, 인원 1명~팀룸 수용 인원. 동행자 명단은 관리하지 않음.
- 같은 팀룸/날짜에서 `기존 시작 < 새 종료 && 새 시작 < 기존 종료`. 맞닿음 허용, 다른 팀룸/날짜 독립.
- 취소 건은 중복에서 제외하고 이력 유지. 같은 시간 재예약은 새 UUID. 취소 시각 제한 없음.
- 수용 인원 축소는 취소된 예약을 제외하되 미취소 과거 예약도 포함해 검사.
- 학생/교직원 예약 정책은 동일. 회원별 횟수/동시 예약 제한과 대출·연체 연동 제한은 없음.
- 회원 ID 일치는 입력 검증이며 인증을 구현하는 것은 아님. 단일 JavaFX 스레드 전제, 영속화·병렬 예약 원자성은 후속 범위.

RoomReservationController의 현재 initialize는 테이블/팀룸 목록/기본 날짜와 24개 비활성 시간 카드만 표시합니다.
9개 FXML 이벤트는 미구현 안내만 하며 입력 변환·Service 호출·업무 예외 처리·상태 갱신을 하지 않습니다.
팀원 C는 다음 순서로 구현합니다.

1. 등록/수정 입력과 숫자 변환 → Model → Service → 팀룸 목록 갱신.
2. 날짜/인원 조건 → 가능 시간 조회 → 카드 활성/비활성·예약/지난 시간 표시.
3. 첫 카드를 시작, 두 번째 카드를 마지막 30분 구간으로 묶기. 최대 6개(3시간), 중간 예약 건너뛰기 거부.
   같은 카드 두 번은 30분, 완성 후 클릭은 새 선택, 완성 전 더 이른 클릭은 시작점 변경.
4. 선택 완료 후 예약/복사 활성화. 복사는 '예약 확정 전' 선택 정보만 표시하고 실제 저장과 구분.
5. 예약/취소/회원별·전체 내역을 연결하고 성공 후 최신 목록·카드 갱신, 실패 시 오류 표시·무변경 확인.
   다른 회원으로 예약했을 때 이전 회원 필터 때문에 새 기록이 숨지 않도록 처리.

이 흐름은 현재 동작이 아닙니다. C가 구현과 업무/UI 테스트를 직접 작성하고 팀장은 통합 후 별도 외부 검증을 수행합니다.

### 표준 예외 정책

| 상황 | 예외 |
| --- | --- |
| Model·Repository의 필수 참조 null | NullPointerException |
| Model 공백/연도/날짜 오류, 음수 권수, 없는 참조 ID, 예약 시간/인원/예약자 불일치 | IllegalArgumentException |
| 중복 ID·대출·반납·예약, 재취소, 이력 있는 도서 삭제, 기존 예약 인원을 수용 못하는 팀룸 축소 | IllegalStateException |
| 아직 구현하지 않은 업무 Service | UnsupportedOperationException |

Controller 입력 헬퍼는 null/공백·숫자 변환 실패를 사용자용 IllegalArgumentException으로 설명합니다.
Model 검증과 Service 업무 규칙을 대신하지 않습니다. 성공 안내는 실제 저장 완료 후 표시합니다.

## 6. 개발 순서와 일정

1. 본인 API 계약과 담당 테스트를 확인합니다.
2. Service 업무 규칙과 테스트를 구현합니다. 구현한 메서드의 미구현 예외 검증만 실제 동작 검증으로 바꿉니다.
3. Controller 입력 필드와 이벤트를 연결하고 FXML onAction을 맞춥니다.
4. 저장 후 Service 재조회로 테이블을 갱신하고 예외를 안내합니다. 미완료 기능은 계속 안내 상태로 둡니다.
5. 일반 테스트·UI 테스트·수동 화면 확인 후 PR을 리뷰합니다.

| 주차 | 목표 |
| --- | --- |
| 11 | 팀장: LoanService 다형적 정책/반납·테스트 / A: 도서 CRUD·검색 / B: 회원 등록·수정·정책 / C: 팀룸 등록·수정·예약/취소·시간/중복 검증과 테스트. 공통 API 동결 |
| 12 | 네 담당자 각각 Controller·FXML 이벤트·예외/목록 갱신·기능 UI 테스트 구현 및 PR 제출. 팀장은 주 후반 공통 연결 1차 통합 |
| 13 | A 도서 → B 회원 → 팀장 대출·반납 → C 팀룸 예약·취소·회원별 내역 시나리오 통합. 담당자는 자기 결함 수정, 팀장은 충돌·주입·공통 계약 확인 |
| 14 | 전반: 담당별 오류/경계 검증. 후반: 최종 통합 마감, 전체 verify·UI 회귀·IntelliJ/JDK 21 실행·시연 점검, 기능 추가 중단 |
| 15 | 최종 실행 환경·문서·발표 확인, 안정된 develop → main PR 검토 후 시연 |

통합 때 같은 ISBN의 다른 소장본 대출, 한도/기간 차이, 중복 대출·반납, 이력 있는 도서 삭제 거부를 확인합니다.
예약은 같은 회원을 재사용하되 대출/연체 상태와 독립적으로 동작하는지 확인합니다.

### 팀장의 통합 작업 순서

1. 담당자가 자기 브랜치에서 기능·GUI·테스트를 끝내고 변경 API·결과·남은 TODO를 PR에 기록합니다.
2. 팀장은 공통 API와 Member/Loan 저장소 공유를 확인하고, A/B/C는 분담한 1차 기능 리뷰를 수행합니다.
3. 회원/도서 PR, 대출 PR, 팀룸 PR을 의존 순서대로 한 건씩 develop에 통합합니다. 팀룸은 회원 저장소 계약 확정 후 독립적으로 통합할 수 있습니다.
4. 충돌 시 양쪽 담당자와 의도를 확인합니다. 공통 조립·FXML 라우팅 충돌은 팀장이 해결하고 기능 내부 오류는 해당 담당자가 수정합니다.
5. 병합마다 일반 테스트와 현재 베이스 UI를 확인하고, 구현한 기능의 테스트를 `-Dtest`로 선택 실행합니다. 전체 완성 뒤 `-Pui-smoke clean verify`와 팀장 외부 검증을 구분해 기록합니다.
6. 회원 정보 수정 후 대출/예약 참조 유지, 예약 취소 후 도서/대출 불변, 화면 재진입 후 최신 목록을 검증합니다.
7. 14주차 후반에 최종 빌드와 실행 환경·문서·샘플을 확인하고 15주차에 main PR을 검토합니다. 현재 JAR만으로 의존성 포함 배포가 되지는 않습니다.

최종 보고서는 **팀장의 대출·반납 개발 결과**와 **팀장의 통합·검증 결과**를 별도 항목으로 작성합니다.

## 7. Git 협업

develop에서 각 기능 브랜치를 만들고 develop 대상 PR로 리뷰·검증 후 병합합니다.
main은 안정된 통합 결과를 공유하는 브랜치이며, main 반영은 별도 리뷰 후 진행합니다.
팀장은 feature/loan, 팀원 A는 feature/book, 팀원 B는 feature/member, 팀원 C는 feature/room-reservation을 사용합니다.
팀장 공통 연결부 조정은 필요할 때 integration/four-features 브랜치와 별도 PR로 기능 구현과 구분합니다.
각자 자기 클론에서 작업하며 target/과 IDE 환경 파일을 커밋하지 않습니다. Wrapper는 함께 공유합니다.
공통 베이스의 공유 기준은 develop입니다. main에는 베이스를 직접 커밋하지 않습니다.
아래 명령은 팀원의 일반 협업 절차입니다. 팀원은 개인 기능 브랜치에서 Commit/Push하고 develop 대상 PR을 제출합니다.
이번 베이스 통합은 사용자가 팀장 작업으로 develop Commit·일반 Push를 명시적으로 요청한 별도 작업이며,
검증 결과와 실제 게시 여부는 AI_USAGE의 최신 기록과 Git 로그로 구분합니다.

### 데스크탑에서 공통 베이스 받기

처음 받는 컴퓨터는 README의 develop 클론 명령을 사용합니다. 이미 클론한 컴퓨터는 현재 변경 내용을 먼저 확인합니다.

~~~powershell
git status --short --branch
git fetch origin
git switch develop
git pull --ff-only origin develop
~~~

베이스를 받은 뒤 각 팀원은 자기 클론의 정리된 작업 폴더에서 기능 브랜치를 만듭니다.

~~~powershell
git fetch origin
git switch develop
git pull --ff-only origin develop
git switch -c feature/book
~~~

위 feature/book은 팀원 A 예시입니다. 첫 Commit을 만든 뒤 `git push -u origin feature/book`으로 원격에 올립니다.
IntelliJ의 Commit/Push/PR 절차는 [시작 가이드 6~8절](INTELLIJ_GITHUB_GUIDE.md#branch)을 따릅니다.
PR에는 기능·화면 연결 범위, 실제 테스트, 남은 TODO와 공통 API 영향을 적습니다.
네 기능의 담당 업무를 구현할 때 해당 메서드의 TODO 예외 검증을 실제 업무 검증으로 전환하고 근거를 PR에 기록합니다.
이번 베이스는 네 Service의 미구현 예외 계약을 제공하고 상세한 팀룸 완성 기준 테스트는 공유 소스에 넣지 않습니다.
MemberPolymorphismTest의 회귀 검증 2개는 이번 개편 시작 전부터 존재한 로컬 변경이며 유지했습니다.
이는 회원 Service 구현이나 회원 담당자의 신규 기여를 뜻하지 않습니다. 공통 파일은 팀장이 취합합니다.
자기 브랜치에서 최신 develop을 반영해 충돌을 해결하고 재검증한 뒤 PR을 갱신하며 공유 브랜치 강제 push는 피합니다.
develop 병합 전 전체 테스트와 리뷰를 진행합니다. 안정된 통합 결과를 main에 반영할 때도 별도 PR과 리뷰를 사용합니다.
원격 보호 규칙이 있으면 해당 PR 절차를 따릅니다.
현재 저장소에는 .github/workflows 자동 테스트 파일이 없으므로 테스트 명령은 로컬 실행 기준입니다.

## 8. 기능별 테스트 실행과 팀장 전용 검증 분리

| 선택 | 범위 | 현재 결과 |
| --- | --- | --- |
| `clean verify` | 공유 Model/Repository·조회·TODO 계약, UI 조건부 | 84개 중 80개 통과·UI 4개 건너뜀 |
| `-Pui-smoke test` | 공유 기본 검증 + UiSmokeTest/RoomBaseUiTest | 84개 모두 실행, 현재 베이스 화면과 안내/무변경 검증 |
| `-Dtest=클래스들` | 명시한 기능만 선택 | 도서 2개, 회원 25개, 대출 18개, 팀룸 7개. 정확한 명령은 README |
| 팀장 전용 외부 검증 | 분리한 40+2+7개 인수 사례 | 공유 소스·기본 실행에 없음. 통합 후 별도의 비공개 작업 사본에서 사용 |

공유 소스는 16개 테스트 클래스/84개 사례입니다. 과거 팀룸 완성 기준 49개는 태그로 숨긴 것이 아니라
프로젝트 밖으로 분리했습니다. 이 수를 성공·실패·건너뜀·현재 태그 제외 개수에 합산하지 않습니다.
Maven 태그 제외 속성은 기존 값(implementation)을 유지하지만 해당 태그의 공유 테스트는 현재 없습니다.

일괄 활성화하던 implementation-tests 프로필은 제거했습니다. 각 담당자는 README의 `-Dtest`로 자기 기능만 실행합니다.
구현한 메서드의 todo-contract 검증은 실제 성공/오류/무변경 업무 테스트로 전환하고 GUI 테스트도 직접 작성합니다.
추후 완성 테스트에 implementation 태그를 사용한다면 자신의 클래스들을 `-Dtest`에 명시한 뒤
`-Dexcluded.test.tags=todo-contract`로 그 선택 범위에서만 활성화할 수 있습니다. 이를 전체 기능의 완료 증거로 대신하지 않습니다.

팀장 전용 테스트를 공유 src/test에 복원하지 않습니다. 완성 프로젝트의 별도 외부 작업 사본에서만 적용하고,
그 사본은 .git/원격 연결 없이 관리합니다. 기본 계약·자기 기능 검증·전체 통합 결과를 PR/최종 보고에서 구분합니다.
베이스 샘플은 Repository에 직접 준비하는 fixture이며 TODO Service를 우회해 운영 기능을 제공하는 경로가 아닙니다.
IDE 전체 JUnit 실행과 Maven 필터가 다를 수 있으므로 README의 Maven 명령을 기준으로 검증합니다.

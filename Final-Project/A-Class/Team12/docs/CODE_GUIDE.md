# 도서관 통합 관리 시스템 코드 구조와 업무 흐름

검증 기준 소스: `3548da0b94be1872d61d1d4430ca9123d6846797`(2026-12-07). 네 핵심 기능의 Service와 화면 이벤트가 연결되어 있습니다. 파일별 식별은 [검증 코드 해시](VERIFIED_CODE_SHA256SUMS.txt), 실행·최종 브랜치 안내는 [README](../README.md#환경과-실행)을 따릅니다. 문서·발표자료 전용 후속 커밋은 운영 코드의 검증 기준을 바꾸지 않습니다.
실행 명령은 [README](../README.md), 공개 API·예외는 [DEVELOPMENT](DEVELOPMENT.md),
설계 평가는 [OOP_SOLID](OOP_SOLID.md), 관계 그림은 [UML](UML.md)을 참고합니다.

## 1. 파일 지도

| 경로·클래스 | 책임 |
| --- | --- |
| Launcher / MainApp | JavaFX 시작, Context·Scene·창 구성 |
| ApplicationContext | 같은 저장소를 여러 Service에 주입하는 조립 지점 |
| config/DevelopmentData | 명시적인 dev 실행에서만 샘플 저장소 준비 |
| controller/ViewLoader | FXML 로딩, 생성자 주입으로 Controller 생성 |
| controller/MainController | 사이드바 전환 |
| controller/BookController | 도서 입력·선택·업무 호출·목록 갱신 |
| controller/MemberController | 회원 유형 선택·정보 수정·검색·대출 이력 표시 |
| controller/LoanController | 대출·반납 입력 검증과 호출, 선택 기록 ID·결과 표시 |
| controller/RoomReservationController | 팀룸 관리·시간 선택·예약·취소·이력·복사 |
| controller/support/InputValidation | 필수 문자열·날짜·출판 연도 입력 변환 |
| controller/support/Alerts | 공통 JavaFX 메시지 창 |
| controller/support/RoomTimeRangeSelection | JavaFX와 독립적인 시작·종료·재선택·초기화 상태, 외부 구간 검증 콜백 |
| service/BookService | 도서 CRUD·검색·대출 상태·이력 있는 도서 삭제 거부 |
| service/MemberService | 회원 등록·수정·검색·대출 이력 |
| service/LoanService | 참조·중복·한도 확인, 회원 정책 적용, 대출·반납 저장 |
| service/RoomReservationService | 운영 시간·기간·인원·겹침 검사와 예약 업무 |
| repository/Repository | findById, findAll, save, deleteById 계약 |
| repository/InMemoryRepository | LinkedHashMap 기반 저장·교체·스냅샷 |
| repository/RoomReservationRepository | 공통 CRUD에 팀룸/날짜·회원별 조회 추가 |
| repository/InMemoryRoomReservationRepository | 공통 저장소 합성과 예약별 조회 |
| repository/LoanQueries | 미반납 여부·전체 이력 여부·회원 미반납 권수 조회 |
| model/Member / StudentMember / StaffMember | 공통 회원 정보와 유형별 대출 정책 |
| model/MemberType | 유형 표시와 새 구체 회원 생성 |
| model/Book / Loan / StudyRoom / RoomReservation | 불변 도메인 정보와 자체 규칙 |
| model/Validation | Model 내부 필수 문자열 검증 |
| model/RoomTimeSlotStatus | PAST·RESERVED·AVAILABLE·UNAVAILABLE의 조회 상태 enum |
| resources/fxml/*.fxml | 화면 배치·fx:id·이벤트 연결 |
| resources/css/style.css / room.css | 공통·팀룸 스타일 |
| test/java/com/library | Model·Repository·업무·UI 회귀 테스트 |

src가 원본이고 target은 빌드 결과입니다. target/classes의 FXML·클래스를 직접 수정하지 않습니다.

## 2. 실행과 주입

~~~mermaid
flowchart TD
    L[Launcher.main] --> M[MainApp.start]
    M --> C[ApplicationContext]
    M --> V[ViewLoader]
    C --> V
    V --> F[main.fxml / MainController]
    F --> P[기능 FXML / Controller]
    P --> S[생성자로 받은 Service]
    S --> R[주입받은 Repository]
~~~

Context는 앱마다 생성하는 일반 객체이며 전역 Singleton이 아닙니다.
도서·회원·대출·팀룸 저장소를 만들거나 외부에서 받아 Service들에 공유합니다.
ViewLoader의 FXMLLoader controller factory가 각 Controller에 필요한 Service를 전달합니다.
화면 이동 시 Controller는 새로 만들지만 같은 저장소를 사용합니다.

생성자에서는 Service만 받으며 FXML 필드는 주입 후 initialize에서 사용합니다.
주입할 fx:id는 @FXML 필드 이름·타입과 일치해야 하고 onAction은 핸들러 이름과 일치해야 합니다. 모든 fx:id에 Java 필드가 필요한 것은 아닙니다. 예를 들어 memberView는 FXML의 화면 식별자로 남기고 Controller 필드는 두지 않습니다.

## 3. 계층별 규칙

~~~mermaid
flowchart LR
    U[사용자 입력] --> C[Controller: 변환·표시]
    C --> S[Service: 업무 조합]
    S --> M[Model: 자체 규칙]
    S --> R[Repository: 저장·조회]
~~~

- Model은 JavaFX나 저장소를 모르며 생성자와 의미 있는 메서드로 유효성을 보장합니다.
- Service는 JavaFX·ObservableList·Alert를 사용하지 않고 다른 Service를 직접 호출하지 않습니다.
- Controller는 저장소를 직접 변경하지 않습니다.
- Repository.save는 같은 ID를 교체하므로 업무 중복 검사는 Service가 먼저 합니다.
- 목록은 수정 불가능한 스냅샷이며 화면 표시용 ObservableList도 자동 갱신되지 않습니다.

Loan.returnOn과 RoomReservation.cancel은 원본을 바꾸지 않고 같은 ID의 새 객체를 반환합니다.
저장소의 최신 상태를 바꾸려면 Service가 반환 객체를 save해야 합니다.
Book에는 available 상태를 중복 저장하지 않고 LoanQueries에서 Loan 기록을 읽습니다.

## 4. 회원 다형성

~~~java
Member student = new StudentMember("s1", "학생", "010", registeredAt);
Member staff = new StaffMember("t1", "교직원", "011", registeredAt);
student.canBorrow(3);  // false
staff.canBorrow(3);    // true
student.getLoanDays(); // 14
staff.getLoanDays();   // 30
~~~

Member.canBorrow는 하위 객체의 getMaxLoans를 호출합니다.
실제 대출에서도 유형 문자열·instanceof 분기 없이 같은 Member API를 사용합니다.
MemberType.createMember는 등록 시 생성할 구체 타입을 고르는 지점입니다.

회원 수정은 updateMember(memberId, name, phone)으로 요청합니다.
Service가 저장된 회원을 찾고 withUpdatedInfo를 호출하므로 ID·등록일·구체 유형·정책을 보존합니다.
화면은 선택 중 ID·유형·등록일과 등록 버튼을 비활성화하고 이름·연락처만 받습니다. 성공 후 재조회한 같은 ID의 회원을 다시 선택·표시하고, 실패한 입력은 보존합니다. `초기화 · 신규 등록`이나 선택 해제로 등록 모드로 돌아갑니다.

## 5. 실제 업무 흐름

| 기능 | 실행 순서 |
| --- | --- |
| 도서 등록 | 입력 변환 → Book 생성 → 중복 ID 확인 → 저장 → 목록 갱신 |
| 도서 수정 | 선택 ID 변경 거부 → 수정 Book 생성 → 존재 확인 → 같은 ID 교체 → 목록의 저장 객체 재선택·폼 동기화 |
| 도서 삭제 | 선택이 있으면 입력 ID 일치 확인 → 존재 확인 → 반납 완료 포함 Loan 이력 확인 → 이력이 없을 때 삭제. 미선택 직접 ID 삭제 유지 |
| 회원 등록 | 유형 선택 → MemberType.createMember → 중복 검사 → 저장 |
| 회원 수정 | ID·이름·연락처 전달 → 저장된 Member의 withUpdatedInfo → 저장 |
| 회원 이력 | 회원 존재 확인 → 공유 Loan 저장소에서 반납 여부와 무관하게 조회 |
| 대출 | 도서·회원 존재 → 소장본 미반납 중복 → 회원의 현재 권수·canBorrow → getLoanDays → 새 Loan 저장 |
| 반납 | 최신 Loan 조회 → returnOn → 같은 ID의 반납 객체 저장 |

LoanService의 ID는 Service가 UUID로 발급합니다.
한도에는 반납 완료 기록과 다른 회원의 대출을 포함하지 않습니다.
반납은 대출일 당일·예정일 이후도 허용하고 대출일 이전·재반납을 거부합니다.
필수값·업무 검증과 새 객체 생성이 끝난 뒤에 저장하므로 검증 실패 시 기존 데이터가 보존됩니다.

LoanController는 날짜 기본값을 service.getToday에서 받고, 선택한 행의 대출 ID를 반납 폼에 채웁니다.
대출·반납 성공 후 표를 다시 조회합니다. 업무 검증 실패 시 성공 안내나 목록 교체를 하지 않습니다.
Clock 주입 생성자는 기본 날짜를 테스트에서 고정할 수 있게 합니다.
예정일 계산의 DateTimeException은 원인을 보존한 IAE로 변환하며 저장 전에 거부합니다. 위의 실패 무변경은 업무 검증 실패를 뜻합니다. 저장 성공 후 표 갱신만 실패하면 데이터는 변경된 상태이므로 별도 갱신 안내를 표시합니다.

## 6. 팀룸 예약 흐름

1. 팀룸·날짜·인원으로 `getTimeSlotStates`를 요청해 운영 시간 전체의 상태 Map을 받습니다.
2. 클릭 전이는 `RoomTimeRangeSelection.click`이 관리하고, 구간 완료 전 검증 콜백에서 Service.isAvailable이 전체 기간·인원·겹침 정책을 확인합니다.
3. 예약 버튼에서 회원 존재와 가용성을 다시 확인한 뒤 새 예약을 저장합니다.
4. 성공 후 전체 이력으로 전환하고 목록과 시간 카드를 갱신합니다.
5. 선택 기록을 예약자 ID로 취소할 때 시작 전인지 Service에서 확인합니다. 정확한 시작부터는 거부하며, 허용되면 같은 ID의 취소 객체로 교체하고 시간을 다시 열어 줍니다.

Service가 09:00~21:00, 30분 단위, 최대 180분, 지난 시각·수용 인원 초과를 검사합니다.
Controller에서 최대 기간을 별도로 판정하지 않고 Service 검증을 사용합니다.
겹침은 existingStart < newEnd && newStart < existingEnd이며 맞닿는 구간은 허용합니다.
취소 기록은 이력에 남지만 겹침에서는 제외됩니다. 정원 변경은 종료 시각이 요청 스냅샷보다 뒤인 미취소 예약만 검사합니다. 정확한 종료부터 정원 검사에서 제외하되 종료 이력을 취소 처리하지 않습니다. 두 변경 요청은 각자 시계를 한 번만 읽습니다.
복사는 확정 전 선택 정보만 클립보드에 넣으며 저장하지 않습니다.
운영 시간·기간 상수의 변경은 Service의 검증과 안내에 함께 반영됩니다.

`RoomTimeRangeSelection`은 선택 시간만 은닉하고 Service·Repository·JavaFX를 참조하지 않습니다. 검증 실패 시 종료점을 확정하지 않습니다. Controller는 중복 시작/종료 필드를 두지 않고 선택 객체를 읽어 강조 표시를 만듭니다.

한 슬롯 조회는 `ZonedDateTime.now(clock)` 한 번과 `findByRoomAndDate` 한 번의 스냅샷으로 계산합니다. 상태 우선순위는 PAST → RESERVED → AVAILABLE 또는 UNAVAILABLE입니다. 날짜·인원 오류의 대체 조회는 기존 지난 시간·예약을 표시하고 나머지를 비활성화합니다. 결과는 시각 순서의 불변 Map이며 장기 캐시는 없습니다. 기존 getAvailableStartTimes도 예약 목록을 후보별로 반복 조회하지 않습니다.

Controller는 상태를 문구·활성화로 바꿉니다. 시스템 조회 오류라면 오래된 가용 상태와 선택을 비활성화하며, 예약·취소 후에는 최신 조회로 갱신합니다. 실제 예약 확정은 새 시각·예약 목록을 사용하므로 오래된 조회가 승인을 대신하지 않습니다.

## 7. 테스트와 오류 추적

| 테스트 | 검증 |
| --- | --- |
| FinalCorrectionRoomPolicyTest / FinalCorrectionBookUiTest | 시작·종료 경계/스냅샷/이력 보존, 도서 연속 수정·삭제 대상 일치·실패 보존 |
| BookServiceTest | CRUD·검색·소장본 구분·삭제와 대출 기록 연동 |
| MemberServiceTest / MemberTest / MemberPolymorphismTest | 회원 업무·정책·유형·불변 수정·저장소 스냅샷 |
| LoanServiceTest / LoanTest / LoanQueriesTest | 유형별 실제 대출·한도·참조·중복·반납·조회 |
| RoomReservationModelTest / RoomReservationRepositoryTest / RoomReservationServiceContractTest | 예약 모델·조회·등록/수정·겹침·취소·재예약·실패 시 무변경 |
| UiSmokeTest | 공통 화면 전환·공유 데이터 표시 |
| LoanUiTest | 대출·반납 입력·예정일·실패·재진입 후 기록 유지 |
| RoomBaseUiTest | 팀룸 목록·예약/취소 후 표와 카드 갱신 |
| BookUiTest / MemberUiTest | 도서·회원 업무, ID·유형 보존·검색·이력·실패 무변경·재진입 |
| RoomReservationTimeTest / RoomTimeSlotStatesTest / RoomReservationQueryCountTest | 자정·슬롯 경계·불변 Map·조회 횟수·요청 스냅샷 |
| RoomTimeRangeSelectionTest / RoomReservationUiTest | 선택 상태 전이·잘못된 구간·실제 예약 재검증·카드·조회 회귀 |
| ServiceRepositorySubstitutionTest | 같은 데이터를 새 인스턴스로 반환하는 저장소에서 네 Service의 업무 결과 |
| RoomReservationBoundaryContractTest / InputContractOrderTest | 시간·인원·null ID·동시 오류의 검증 순서·실패 데이터 보존 |
| ControllerErrorUiTest | 업무/시스템 오류·원인 로그·저장 완료와 화면 갱신 실패 구분 |

UI 클래스는 JavaFxTestSupport의 같은 JavaFX 런타임을 사용하며 ui-smoke 프로필에서 실행됩니다.
현재 공유 테스트에는 미구현 예외만 기대하는 TODO 계약이 없습니다.
전체 실행 수와 명령은 README, 실제 검증 이력은 AI_USAGE에 있습니다.

예상 업무 오류만 구체적인 검증 메시지를 표시합니다. 그 밖의 RuntimeException은 각 Controller의 JDK Logger에 고정 작업명과 Throwable을 기록하고 내부 메시지를 UI에 붙이지 않습니다. NPE를 일괄 입력 오류로 바꾸지 않으며, 저장 후 갱신 실패는 이미 저장됐다는 의미를 보존합니다. Service의 실제 예외 계약은 [현재 개발 계약](DEVELOPMENT.md#current-contracts)과 대조합니다.

| 증상 | 확인 지점 |
| --- | --- |
| FXML 로딩 실패 | fx:controller, fx:id, onAction과 예외의 Caused by |
| @FXML 필드 null | 이름·타입·주입 시점 |
| 저장 후 목록이 그대로 | 성공 후 Service 재조회와 표시 리스트 교체 |
| 화면 간 데이터 차이 | 같은 Context·저장소를 사용했는지 |
| 목록 수정 예외 | findAll이 수정 불가능한 스냅샷인지 |
| 종료 후 데이터 없음 | 메모리 저장소의 현재 동작 |

개발 순서는 Model 계약 → Repository → Service → 업무 테스트 → Controller/FXML → UI 테스트 → 전체 회귀입니다.

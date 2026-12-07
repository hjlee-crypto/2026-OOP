# 도서관 통합 관리 시스템

**A-Class · Team12 · 최종 발표: 2026년 12월 9일**

도서 관리, 회원 관리, 대출·반납, 팀룸 예약을 제공하는 JavaFX 데스크톱 프로그램입니다.
불변 모델, 회원 정책 다형성, Repository 인터페이스와 생성자 주입으로 화면·업무·저장 책임을 분리합니다.
개발 목적은 도서관의 네 업무를 한 프로그램에서 연동하고, 객체지향 원리로 책임과 정책을 분리하는 것입니다.

제출 위치는 교수님 저장소의 `Final-Project/A-Class/Team12/`이며 발표자료 파일명은 `Team12_최종발표자료.pdf`입니다. **운영 코드의 검증 기준 소스 커밋은 `3548da0b94be1872d61d1d4430ca9123d6846797`(축약 `3548da0`)**입니다. 이후 문서·발표자료 전용 커밋이 추가되어도 이 검증 기준은 유지합니다. 소스·문서 구성은 [제출 파일 목록](docs/SUBMISSION_FILES.txt), 검증 파일 식별은 [코드 SHA-256 목록](docs/VERIFIED_CODE_SHA256SUMS.txt)을 참고합니다.

## 팀원 정보와 역할

| 구분 | 이름 | 담당 |
| --- | --- | --- |
| 팀장 | 홍성우 | 공통 베이스, 대출·반납, 통합 및 품질 개선 |
| 팀원 A | 김이규 | 도서 관리 |
| 팀원 B | 유봉석 | 회원 관리 |
| 팀원 C | 박상빈 | 팀룸 예약 |

이름·역할은 팀장이 제공한 최종 정보입니다. 공개 제출본에서는 개인정보 보호를 위해 학번을 생략했습니다. 기능 개발과 후속 통합·품질 개선을 구분하며 실제 커밋 작성자와 PR 기록은 아래 개발 이력에 보존합니다.

## 문서 안내

| 문서 | 내용 |
| --- | --- |
| [IntelliJ·GitHub 시작 가이드](docs/INTELLIJ_GITHUB_GUIDE.md) | Clone, JDK/Wrapper, 실행 구성, 브랜치·Commit·Push·PR |
| [개발 계약](docs/DEVELOPMENT.md) | 현재 API·예외·협업 계약과 초기 계획 기록 |
| [코드 안내](docs/CODE_GUIDE.md) | 파일 지도, 객체 조립과 실제 업무 흐름 |
| [OOP·SOLID 분석](docs/OOP_SOLID.md) | 원칙별 코드 사례와 설계 한계 |
| [UML](docs/UML.md) | 도메인·Service·저장소 관계 |
| [AI 활용 기록](docs/AI_USAGE.md) | 변경 근거와 실제 검증 이력 |
| [제출 파일 목록](docs/SUBMISSION_FILES.txt) | 공개 소스·문서의 전체 상대 경로 |

## 프로젝트 폴더 구조

```text
Team12/
├── README.md
├── pom.xml
├── mvnw / mvnw.cmd
├── .mvn/wrapper/maven-wrapper.properties
├── .gitattributes / .gitignore
├── src/
│   ├── main/
│   │   ├── java/com/library/
│   │   │   ├── Launcher.java / MainApp.java / ApplicationContext.java
│   │   │   ├── model/          # 불변 도메인과 회원 정책
│   │   │   ├── repository/     # 저장 계약과 메모리 구현
│   │   │   ├── service/        # 네 기능의 업무 규칙
│   │   │   ├── controller/     # 화면 이벤트와 입력 처리
│   │   │   └── config/         # 개발 샘플
│   │   └── resources/          # fxml/와 css/
│   └── test/java/com/library/  # 일반·UI 테스트와 support/
├── docs/                      # 설계·개발·AI·제출 문서
└── Team12_최종발표자료.pdf       # 제출 발표자료
```

## 최종 보완 정책 — 2026-12-07

팀룸 예약은 시작 시각 이전에만 취소할 수 있으며 정확한 시작부터는 취소할 수 없습니다. 정원 변경은 종료되지 않은 미취소 예약의 인원을 보호합니다. 정확한 종료부터는 정원 검사에서 제외하되 원래 이력을 보존합니다.

도서 수정 성공 후 저장된 도서를 다시 선택하고 폼을 동기화해 연속 수정할 수 있습니다. 삭제는 선택 행과 입력 ID가 다르면 거부하며, 선택이 없으면 기존 직접 ID 삭제를 사용할 수 있습니다. 대출 이력이 있는 도서의 삭제 제한은 유지합니다.

## 환경과 실행

JDK 21과 실제 창을 표시할 데스크톱 환경이 필요합니다. 개발 도구는 IntelliJ IDEA와 Visual Studio Code입니다.

| 항목 | 버전·용도 |
| --- | --- |
| Java | JDK 21, 컴파일 release 21 |
| JavaFX Controls / FXML | 21.0.13, 데스크톱 GUI |
| Maven Wrapper / Maven | Wrapper 3.3.4 / Maven 3.9.16 |
| JUnit Jupiter | 5.13.4, 일반·UI 자동 테스트 |
| JaCoCo | 0.8.16, coverage 프로필에서 계측 |
| Maven 플러그인 | Compiler 3.14.1, Surefire 3.5.4, JavaFX 0.0.8 |

Maven·JavaFX SDK를 별도로 설치할 필요는 없습니다. 최초 의존성 다운로드에는 인터넷이 필요합니다.
IDE의 Project SDK와 Maven 실행 JDK도 21로 맞춥니다.

교수님 저장소를 받은 경우 다음 경로에서 설치 확인·빌드·실행합니다. 아래 첫 명령은 교수님 저장소 루트 기준입니다.

~~~powershell
Set-Location Final-Project/A-Class/Team12
java -version
.\mvnw.cmd -version
.\mvnw.cmd clean verify
.\mvnw.cmd javafx:run
~~~

팀 개발 저장소의 최종 소스 브랜치는 `final/team12-submission`입니다. **아래 Clone 절차는 해당 브랜치가 원격에 게시된 뒤 사용하는 안내**이며 게시 완료를 뜻하지 않습니다. 기본 브랜치나 과거 공통 개발 브랜치 `develop`을 최종 제출 버전으로 대신 사용하지 않습니다.

~~~powershell
git clone --branch final/team12-submission --single-branch https://github.com/Eafia11/oop-team-project.git
Set-Location oop-team-project
git merge-base --is-ancestor 3548da0b94be1872d61d1d4430ca9123d6846797 HEAD
if ($LASTEXITCODE -ne 0) { throw "검증 기준 소스 커밋이 포함되지 않은 버전입니다." }
git diff --exit-code 3548da0b94be1872d61d1d4430ca9123d6846797 HEAD -- src pom.xml mvnw mvnw.cmd .mvn/wrapper/maven-wrapper.properties
if ($LASTEXITCODE -ne 0) { throw "검증 기준과 코드·리소스·빌드 파일이 다릅니다." }
java -version
.\mvnw.cmd -version
.\mvnw.cmd clean verify
.\mvnw.cmd javafx:run
~~~

위 확인은 문서·발표자료가 추가된 버전에서도 검증 기준 소스가 포함되고 코드가 같은지 검사합니다. 교수님 저장소에 복사한 제출본은 Git 이력이 별도이므로 그 폴더에서는 위 조상 검사 대신 코드 파일을 대조하고 앞의 빌드·실행 명령을 사용합니다.

기존 팀 저장소 사본을 갱신할 때도 원격에 최종 브랜치가 게시된 것을 먼저 확인합니다. 로컬 변경은 보존하고 아래 명령으로 갱신한 뒤 위 소스 확인을 수행합니다.

~~~powershell
git status --short
git fetch origin
git switch final/team12-submission
git pull --ff-only origin final/team12-submission
~~~

모든 명령은 pom.xml이 있는 프로젝트 루트 기준입니다.
JAVA_HOME을 지정했다면 JDK 21을 가리키는지 확인합니다.
사용자 홈의 .m2에 쓸 수 없는 환경에서는 MAVEN_USER_HOME과 -Dmaven.repo.local을 쓰기 가능한 경로로 지정할 수 있습니다.
IntelliJ 설정과 실행 구성은 [시작 가이드](docs/INTELLIJ_GITHUB_GUIDE.md#run)를 참고합니다.

앱 진입점은 Launcher이며 MainApp이 창과 Scene을 준비합니다.
왼쪽 메뉴로 네 화면을 전환합니다. 일반 실행은 빈 메모리 저장소에서 시작하며,
앱을 종료하면 데이터가 사라집니다. 현재 JAR은 의존성을 합친 배포 패키지가 아니므로 javafx:run으로 실행합니다.

### 개발 샘플로 실행

~~~powershell
.\mvnw.cmd -Pdev javafx:run
~~~

창 제목에 [개발 샘플]이 붙습니다. 도서 5권, 회원 3명(학생 2명·교직원 1명),
대출 2건(미반납·반납 완료), 팀룸 2개(4명·8명)를 준비하며 초기 예약은 없습니다.
샘플은 Repository에 직접 넣는 화면 확인용 fixture이며 실제 업무 검증은 테스트에서 수행합니다.

시연 예: DEV-B002를 학생 DEV-M001에게 대출하면 예정일은 대출일 + 14일입니다.
대출 기록을 선택하면 반납 ID가 채워집니다. 반납 후 같은 소장본을 다시 대출할 수 있습니다.
팀룸은 미래 날짜를 고르고 시작·마지막 시간 카드를 눌러 구간을 선택한 뒤 회원 ID로 예약합니다.
복사는 확정 전 선택 정보만 복사하며, 예약 저장은 예약 버튼으로 수행합니다.

macOS/Linux에서는 같은 인수를 mvnw.cmd 대신 sh ./mvnw에 전달합니다.

~~~sh
sh ./mvnw javafx:run
sh ./mvnw -Pdev javafx:run
sh ./mvnw clean verify
~~~

## 현재 기능과 정책

| 기능 | 현재 동작 |
| --- | --- |
| 도서 | 등록·수정·삭제·제목/저자 검색·대출 가능 여부 |
| 회원 | 학생/교직원 등록·이름/연락처 수정·이름/ID 검색·전체 대출 이력 |
| 대출 | 참조 존재·미반납 중복·회원 한도 검사, UUID 생성, 회원 정책에 따른 예정일 계산·저장 |
| 반납 | 최신 Loan 조회·불변 반납 객체 저장, 잘못된 날짜·재반납 거부 |
| 팀룸 | 등록·수정·예약·취소·회원별 내역·가능 시간·구간 선택·정보 복사 |
| 공통 | 화면 전환, 공유 저장소, 성공/오류 안내와 목록 갱신 |

- 학생: 미반납 최대 3권, 대출 기간 14일. 교직원: 최대 10권, 30일.
- 같은 ISBN의 소장본은 bookId로 구분합니다. 미반납 대출은 소장본마다 최대 한 건입니다.
- 반납 완료를 포함한 대출 이력이 있는 도서는 삭제할 수 없습니다.
- 회원 ID·등록일·유형은 수정하지 않습니다. 이름·연락처를 바꿔도 대출·예약의 ID 참조는 유지됩니다.
- 회원을 선택하면 ID·유형·등록일과 등록 버튼은 비활성화됩니다. 수정 성공 후 저장값을 표시하고, `초기화 · 신규 등록`으로 선택을 해제해 새 회원을 등록합니다.
- 팀룸: 09:00~21:00, 30분 단위, 1회 30~180분, 인원 1명~수용 인원.
- 같은 팀룸·날짜의 [시작, 종료) 구간 겹침은 거부하며 맞닿는 구간과 취소 후 재예약은 허용합니다.
- 대출·반납은 입력한 날짜를 사용합니다. 반납일은 대출일 이상이어야 하며 예정일 이후도 허용합니다.
- 모든 저장소는 단일 JavaFX 스레드 사용 전제입니다.

팀룸 선택 상태는 JavaFX와 독립적인 `RoomTimeRangeSelection`, 슬롯 업무 상태는 `RoomTimeSlotStatus`로 표현합니다. Service는 한 요청의 시각과 예약 목록을 각각 한 번 읽어 시간순 불변 슬롯 Map을 만들고 실제 예약 시 최신 상태를 다시 검증합니다. 잘못된 인원 입력에서도 지난 시간과 기존 예약 표시는 유지됩니다.

예상 업무 오류는 구체적으로 안내합니다. 예상 밖 오류는 JDK 로거에 원인과 stack trace를 남기고 화면에는 일반 안내를 표시합니다. 저장은 완료됐으나 화면 갱신이 실패한 경우에는 저장 실패로 안내하지 않습니다.

파일/DB 저장, 회원 삭제·유형 변경, 인증·통계·연체료는 현재 범위 밖입니다.

## 객체지향 4대 원리의 적용과 설계 이유

| 원리 | 실제 적용 클래스·메서드 | 설계 이유 |
| --- | --- | --- |
| 캡슐화 | `Book`, `Member`, `Loan`, `StudyRoom`, `RoomReservation`의 비공개 불변 필드와 생성자 검증. `Loan.returnOn`, `RoomReservation.cancel` | 무효 상태 생성을 막고, 반납·취소 시 규칙을 거친 새 객체를 반환해 원본과 이력을 보호 |
| 추상화 | `Repository<T, ID>`, `RoomReservationRepository`, 추상 클래스 `Member` | Service가 저장 방식의 세부 구현을 몰라도 계약으로 업무를 처리. 공통 회원 정보와 정책 API를 명시 |
| 상속 | `StudentMember extends Member`, `StaffMember extends Member` | ID·이름·연락처·등록일과 공통 검증은 부모에 두고 유형별 정책을 자식에 배치 |
| 다형성 | `LoanService.borrowBook` → `Member.canBorrow`·`getLoanDays`, `MemberService.updateMember` → `withUpdatedInfo` | 공통 `Member` 참조로 학생 3권·14일 / 교직원 10권·30일을 적용하고, 수정 후에도 구체 유형·정책 유지 |

`ApplicationContext`가 공유 Repository와 Service를 조립하고 `ViewLoader`가 Controller에 생성자로 주입합니다. 화면은 입력·표시에, Service는 참조·중복·한도 등 객체 사이의 규칙에 집중합니다. `MemberType.createMember`에는 유형 생성 분기가 남아 있어 모든 확장이 기존 코드 수정 없이 가능한 설계라고 주장하지 않습니다. 상세 근거는 [OOP·SOLID](docs/OOP_SOLID.md), 클래스 관계는 [UML](docs/UML.md)에 있습니다.

## 초기 설계에서 최종 설계로의 변경

| 초기 상태·확인된 문제 | 최종 설계·동작 | 변경 이유 |
| --- | --- | --- |
| 도서·회원·대출 중심 공통 베이스, 업무 Service와 화면 연결은 TODO | 팀룸을 포함한 4인 담당 구조와 네 기능의 업무·화면·테스트 완성 | 팀 범위 확장과 기능별 책임 분담 |
| 초기 고정 대출 기간 가정과 공통 회원 설계 | `Member` 상속 정책과 불변 수정 계약, 실제 `LoanService`에서 한도·기간 다형성 적용 | 학생·교직원의 차이를 업무 흐름에 반영 |
| 화면의 시간 선택 상태와 JavaFX 이벤트 결합 | `RoomTimeRangeSelection` 분리, `RoomTimeSlotStatus`로 슬롯 상태 표현 | 선택 전이 독립 검증과 상태 표시 일관성 |
| 시간·예약 조회의 반복과 화면 표시 시점 차이 | 주입 `Clock`, 요청별 시각·예약 스냅샷, 확정 시 최신 상태 재검증 | 시간 경계 재현과 예약 충돌 검증 |
| 도서 저장 후 선택 해제로 연속 수정 불가, 선택 행과 다른 ID가 삭제될 수 있음 | 저장 객체 재선택·폼 동기화, 선택/입력 ID 불일치 거부 | 화면 선택과 실제 저장·삭제 대상 일치 |
| 진행·종료 예약 취소 가능, 과거 예약이 정원 축소를 막음 | 시작 이전만 취소, 종료되지 않은 미취소 예약만 정원 보호 | 예약 진행과 과거 이력의 정책 구분 |
| 저장 후 화면 갱신 오류가 저장 실패처럼 안내될 위험 | 저장 완료와 화면 갱신 실패를 구분하고 내부 원인을 로그에 기록 | 중복 실행 방지와 정확한 결과 안내 |

초기 불변 모델·저장소 추상화·생성자 주입은 유지했습니다. 날짜별 변경·검토 과정은 [AI_USAGE](docs/AI_USAGE.md), 당시 협업 계획은 [DEVELOPMENT의 초기 기록](docs/DEVELOPMENT.md#history)에 보존했습니다.

<a id="tests"></a>

## 테스트와 빌드

~~~powershell
.\mvnw.cmd clean verify
.\mvnw.cmd -Pui-smoke clean verify
.\mvnw.cmd -Pcoverage clean verify
.\mvnw.cmd '-Pcoverage,ui-smoke' clean verify
~~~

최종 검증 결과(2026-12-07, Windows·JDK 21, 보존된 실행 기록):

| 실행 | 전체 | 통과 | 실패·오류 | 스킵 |
| --- | ---: | ---: | --- | ---: |
| 기본 / coverage 기본 | 294 | 237 | 0 / 0 | 57 |
| UI / coverage UI | 350 | 350 | 0 / 0 | 0 |

기본 실행은 UI 메서드 57개를 조건부로 건너뜁니다. UI 포함 실행에서는 파라미터 사례가 펼쳐져 UI 113개와 일반 237개가 실행됩니다. `ui-smoke`도 실제 FXML·Controller·Service·공유 저장소를 사용해 도서·회원 CRUD, 대출·반납, 예약·취소, 화면 재진입, 오류와 저장 결과를 검증합니다. 성공 수만으로 모든 입력이나 모든 OS의 정상 동작을 보장하지 않습니다.

Surefire 결과는 `target/surefire-reports/`에 생성됩니다. JaCoCo 0.8.16은 별도 coverage 프로필에서만 동작하며 HTML/XML/exec를 `target/coverage/ui-false/` 또는 `ui-true/`에 생성합니다. HTML은 각 폴더의 `report/index.html`, XML은 `report/jacoco.xml`입니다. 두 실행을 비교할 때는 **다음 clean 전에 결과를 프로젝트 밖으로 복사**합니다. 경로가 달라도 clean은 target 전체를 지웁니다.

UI 포함 전체 커버리지는 Instruction 97.57%, Line 98.55%, Branch 92.88%, Method 99.30%, Class 96.77%입니다. Model·Repository·Service 라인·분기는 100%이며, 기본 실행 전체 라인은 41.82%, 분기는 56.99%입니다.

| UI 포함 지표 | 실행 / 전체 원시 카운터 |
| --- | --- |
| INSTRUCTION | 5341 / 5474 |
| LINE | 1289 / 1308 |
| BRANCH | 352 / 379 |
| METHOD | 284 / 286 |
| CLASS | 30 / 31 |

기본 결과와 UI 결과는 별개입니다. 임의의 통과 비율이나 클래스 제외 설정은 없고 수치는 코드 품질 점수가 아닙니다.

기본·UI·coverage·coverage+UI **네 가지 Maven 실행이 모두 성공**했고, 제출 후보 파일만 있는 깨끗한 복사본에서도 네 가지 실행을 재현했습니다. 독립 AI 재검증에서도 동일 후보를 확인했습니다. 이번 제출 문서 정리에서는 빌드를 다시 실행하지 않고 보존된 로그·Surefire·JaCoCo와 코드 파일 해시를 대조했습니다.

### 기능별 정상·예외 검증과 오류 수정

| 기능 | 정상 검증 | 예외·경계 검증 | 수정 내용·결과 |
| --- | --- | --- | --- |
| 도서 | 등록·검색·수정·삭제, 연속 수정과 저장값 표시 | 중복 ID, 잘못된 값, 대출 이력 도서 삭제, 선택/입력 ID 불일치 | 저장 후 재선택과 삭제 대상 검증 보완. `BookServiceTest`, `BookUiTest`, `FinalCorrectionBookUiTest` 통과 |
| 회원 | 학생/교직원 등록·검색·정보 수정·대출 이력 | 중복/없는 ID, 공백 입력, 수정 실패 시 원본 보존 | 예외 계약과 입력 정규화·폼 상태 보완. `MemberServiceTest`, `MemberPolymorphismTest`, `MemberUiTest` 등 통과 |
| 대출·반납 | 유형별 한도·기간, 예정일, 반납·재대출 | 없는 도서/회원, 중복 대출·한도 초과, 잘못된 반납일·재반납·날짜 오버플로 | 다형적 정책·최신 대출 상태 확인·실패 시 미저장. `LoanServiceTest`, `LoanUiTest` 등 통과 |
| 팀룸 | 구간 선택·예약·취소·재예약·회원별 내역 | 겹침·운영 시간·30분 단위·기간·인원, 시작 시각 취소 거부, 종료 시각 정원 검사 제외 | 선택 상태 분리, 요청별 조회, 취소·정원 정책 보완. `RoomReservation*Test`, `RoomTime*Test`, `FinalCorrectionRoomPolicyTest` 등 통과 |
| 공통 UI | 화면 재진입과 공유 저장 결과 | 예상 밖 오류, 저장 후 갱신 실패, 내부 오류 메시지 비노출 | 저장/갱신 안내 분리와 원인 로그 보존. `ControllerErrorUiTest` 등 통과 |

### 수동 GUI 검증

**2026년 12월 7일 개발 샘플 모드에서 수동 GUI 검증을 수행**했습니다. 다음 결과는 팀장이 이번 제출 정리 요청에서 제공한 완료 내역입니다. 자동 테스트 및 앱 기동 확인과 구분해 기록합니다.

| 확인 시나리오 | 결과 |
| --- | --- |
| 도서 수정, 선택 도서와 삭제 입력 대상 불일치 거부 | 정상 확인 |
| 회원 수정 | 정상 확인 |
| 학생·교직원 대출 기간, 중복 대출 거부, 반납 | 정상 확인 |
| 팀룸 시간 선택·예약·취소 | 정상 확인 |

확인한 수동 시나리오에서 이상을 발견하지 않았습니다. 그 밖의 모든 입력·OS·해상도나 실제 발표 시간 리허설까지 확인했다는 의미는 아닙니다.

과거 기록: **2026-12-02** UI 포함 검증에서는 총 122개가 실패·오류·건너뜀 없이 통과했고 당시 기본 실행의 UI 스킵은 6개였습니다. 과거 외부 인수 테스트는 현재 실행 수에 포함하지 않습니다. 자세한 개발 이력은 [AI_USAGE](docs/AI_USAGE.md)에 날짜별로 보존합니다.

<a id="feature-tests"></a>

### 담당 기능만 독립적으로 검증

~~~powershell
# 도서 Service
.\mvnw.cmd "-Dtest=BookServiceTest" test
# 회원 Service·모델·다형성
.\mvnw.cmd "-Dtest=MemberServiceTest,MemberTest,MemberPolymorphismTest" test
# 대출·반납 Service·모델·공통 조회
.\mvnw.cmd "-Dtest=LoanServiceTest,LoanTest,LoanQueriesTest" test
# 팀룸 Model·Repository·업무
.\mvnw.cmd "-Dtest=RoomReservationModelTest,RoomReservationRepositoryTest,RoomReservationServiceContractTest" test
# 실제 기능별 UI
.\mvnw.cmd -Pui-smoke "-Dtest=BookUiTest,MemberUiTest" test
.\mvnw.cmd -Pui-smoke "-Dtest=LoanUiTest" test
.\mvnw.cmd -Pui-smoke "-Dtest=RoomReservationUiTest" test
~~~

기능 선택은 Surefire의 -Dtest를 사용합니다. 선택 실행도 전체 테스트 소스의 컴파일은 필요합니다.
기존 implementation 태그 제외 설정은 유지하지만 현재 공유 테스트에는 implementation·todo-contract 태그가 없습니다.
성공·오류·실패 시 데이터 보존을 검증하고, 태그 제외만으로 기능 완성을 판단하지 않습니다.

## AI 활용과 생성 코드 검토

**본 프로젝트의 AI 활용 수준: 4단계 — 바이브코딩 중심으로 프로그램 대부분 또는 전체 구현.** 교수님의 공식 정의에 따라 사용자 최종 확인으로 확정했습니다. **AI 활용 비율 자체는 감점 대상이 아닙니다.**

| 교수님 공식 수준 | 정의 |
| --- | --- |
| 0단계 | 생성형 AI를 사용하지 않고 직접 개발 |
| 1단계 | 개념 이해, 오류 확인, 코드 설명 등에 활용 |
| 2단계 | 일부 클래스·메소드·기능 구현에 활용 |
| 3단계 | 주요 기능과 클래스 구조 생성에 적극 활용 |
| 4단계 | 바이브코딩 중심으로 프로그램 대부분 또는 전체 구현 |

| 사용 도구 | 활용 범위 |
| --- | --- |
| ChatGPT | 설계 검토, 개선 계획 수립, 프롬프트 구성 |
| OpenAI Codex | 코드 구현, 리팩터링, 테스트, 문서 작성 및 교차 검증 |
| Claude | 독립 코드 감사, 최종 독립 재검증 및 발표자료 제작 |
| Claude Code | 문서 검토 및 최종 제출 패키지 검수 |

주요 프롬프트는 [AI_USAGE](docs/AI_USAGE.md)에 남은 요청의 **요약**입니다. 프롬프트 전문을 그대로 인용한 것으로 표시하지 않습니다.

| 요청 요약 | 검토·수정 과정 |
| --- | --- |
| 공통 모델과 Repository 계약을 유지하면서 담당 기능과 화면을 구현 | 기존 API·호출자를 확인하고 회원 정책·불변 상태·참조 보존 테스트로 검증 |
| 기존 테스트를 보존하고 경계·예외·저장 실패를 점검 | 독립 감사와 교차 재현으로 문제를 확인하고, 승인 범위에서 수정 후 회귀 검증 |
| 최종 보완은 예약 취소·정원 정책, 도서 연속 수정·삭제 대상, 테스트 단언에 한정 | 수정 전 실패 재현 후 수정, 전체 350개와 커버리지 및 깨끗한 복사본 빌드 확인 |
| 최종 제출 문서만 정리하고 운영 코드·테스트·Git 이력을 보존 | 검증 기준 소스와 해시 대조, AI 기록·실행 안내·공개 파일 목록 정정 |

AI 제안을 그대로 정답으로 취급하지 않았습니다. Codex 검토 후 Claude 독립 감사, 실제 재현과 교차 검토, 사용자 범위 승인, 수정 후 자동·독립 재검증을 수행했습니다. 수동 GUI 검증은 위에 별도로 기록했습니다. 팀원 전원의 모든 코드 줄 직접 검토나 직접 타이핑 비율은 확인 자료가 없어 주장하지 않습니다. AI 자체 평가 점수는 교수님의 공식 평가 점수로 사용하지 않습니다.

### 팀장·팀이 직접 결정한 설계와 검증 범위

다음은 사용자가 제공한 팀장 또는 팀의 실제 결정 내용입니다. AI의 제안·생성 과정과 구분해 기록합니다.

| 직접 결정한 내용 | 적용 이유·범위 |
| --- | --- |
| 계층별 책임 분리를 중심으로 설계 | Controller는 입력·표시, Service는 업무 규칙, Model은 상태·불변식, Repository는 저장 계약을 담당 |
| 불필요한 상속·인터페이스 증가 지양 | 회원 정책처럼 실제 차이가 있는 곳에 상속을 적용하고, 모든 Service에 형식적인 인터페이스나 공통 부모를 추가하지 않음 |
| 실제 결함과 설계 선호 구분 | 도서 연속 수정·삭제 대상 불일치는 재현 결함으로 수정하고, 추가 UI 분리 등 설계 개선 선호는 제출 차단 결함과 구분 |
| 팀룸 업무 정책 변경 승인 | 예약 시작 이전에만 취소하고, 종료되지 않은 미취소 예약의 인원을 정원 변경 시 보호하는 정책으로 확정 |
| 수정 범위와 검증 방식 결정 | 승인 범위의 보완 후 회귀·경계·UI 테스트, 독립 감사·교차 검증, 깨끗한 복사본 빌드 재현과 수동 GUI 확인을 구분해 수행 |

이 의사결정 기록이 팀원 전원의 전체 코드 검토나 동일한 검증 활동 수행을 뜻하지는 않습니다.

## 팀 GitHub 개발 이력

개발 저장소: [Eafia11/oop-team-project](https://github.com/Eafia11/oop-team-project). 아래 PR 번호·병합 커밋·작성자 정보는 로컬 Git의 실제 병합 이력으로 확인했습니다. PR 본문·리뷰·승인 여부를 새로 확인했다는 의미는 아닙니다.

| 담당 기능 | 실제 PR | 병합 커밋 | 포함된 기능 커밋·작성자 |
| --- | --- | --- | --- |
| 팀룸 | [#1](https://github.com/Eafia11/oop-team-project/pull/1) | `0b926bc` | `6d09fd9`, `825c554` · 박상빈 |
| 도서 | [#2](https://github.com/Eafia11/oop-team-project/pull/2) | `d3763c3` | `945037e` · 김이규 |
| 회원 | [#3](https://github.com/Eafia11/oop-team-project/pull/3) | `6c7a15a` | `1b9b5fe` · rbs02 |
| 팀룸 보완 | [#4](https://github.com/Eafia11/oop-team-project/pull/4) | `4d194b2` | `ebda8da` · 박상빈 |
| 팀룸 검증 보완 | [#5](https://github.com/Eafia11/oop-team-project/pull/5) | `d3c194c` | `1a906e0` · 박상빈 |
| 회원 보완 | [#6](https://github.com/Eafia11/oop-team-project/pull/6) | `895889f` | `dee40bd`, `4f60680` · rbs02 |
| 도서 ID 보호 | [#7](https://github.com/Eafia11/oop-team-project/pull/7) | `53fad40` | `1f77d34` · 김이규 |

팀장 담당 공통 베이스와 후속 통합·검증·대출 구현 기록은 `19c42b0`, `0dbf53c`, `aec12e6`, `decddaf`, `2f2bdaf`(작성자 mille) 등에 남아 있습니다. 공개 문서의 Git author 표기에서는 개인정보 보호를 위해 학번 부분만 생략했으며 이름·실제 PR 번호·커밋 해시는 유지했습니다. 회원 담당 역할은 유봉석이며 Git 작성자 표기는 원본 `rbs02`를 유지합니다. 이후 품질 개선을 과거 기능 PR의 단독 기여로 소급하지 않습니다. 기존 커밋·PR 이력은 Private 공동 개발 저장소에 보존하며, **최종 운영 코드 검증 기준은 `3548da0`**입니다. 문서·발표자료의 후속 커밋과 운영 코드의 검증 기준 해시를 구분합니다.

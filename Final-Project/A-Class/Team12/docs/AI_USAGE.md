# AI 활용·검토·검증 기록

자동 명령 실행과 AI 코드 검토는 사람이 직접 확인한 사항과 구분합니다.
확인되지 않은 과거 활동·사람 검토·실행하지 않은 테스트는 완료로 기록하지 않습니다.
최신 API 계약은 [DEVELOPMENT](DEVELOPMENT.md), 현재 구조는 [CODE_GUIDE](CODE_GUIDE.md)를 기준으로 합니다.
최신 안내는 아래 확정 정보와 **18번 문서 정정 기록**, README·DEVELOPMENT의 계약을 따릅니다. 2~17번의 TODO·테스트 수·수동 검증 미실행·Git 상태는 개발 당시 이력이며 현재 최종 버전을 뜻하지 않습니다. 개인 로컬 경로는 비식별화했고 비공개 검증 원본은 보존합니다.

## 확정된 AI 활용 수준과 도구

**본 프로젝트는 교수님 공식 정의의 4단계: 바이브코딩 중심으로 프로그램 대부분 또는 전체 구현**입니다. 사용자 최종 확인으로 확정했으며 **AI 활용 비율 자체는 감점 대상이 아닙니다.**

| 교수님 공식 수준 | 정의 |
| --- | --- |
| 0단계 | 생성형 AI를 사용하지 않고 직접 개발 |
| 1단계 | 개념 이해, 오류 확인, 코드 설명 등에 활용 |
| 2단계 | 일부 클래스·메소드·기능 구현에 활용 |
| 3단계 | 주요 기능과 클래스 구조 생성에 적극 활용 |
| 4단계 | 바이브코딩 중심으로 프로그램 대부분 또는 전체 구현 |

| 실제 사용 도구 | 역할 |
| --- | --- |
| ChatGPT | 설계 검토, 개선 계획 수립, 프롬프트 구성 |
| OpenAI Codex | 코드 구현, 리팩터링, 테스트, 문서 작성 및 교차 검증 |
| Claude | 독립 코드 감사, 최종 독립 재검증 및 발표자료 제작 |
| Claude Code | 문서 검토 및 최종 제출 패키지 검수 |

팀장·팀이 직접 결정한 책임 분리, 불필요한 추상화 억제, 결함과 설계 선호의 구분, 팀룸 정책 승인, 수정·검증 범위는 [README의 의사결정 기록](../README.md#팀장팀이-직접-결정한-설계와-검증-범위)에 정리했습니다. 이는 팀원 전원의 전체 코드 검토를 뜻하지 않습니다.

운영 코드 검증 기준은 `3548da0b94be1872d61d1d4430ca9123d6846797`이며 문서·발표자료 전용 후속 커밋과 구분합니다. 아래 프롬프트·요청 기록은 별도로 원문임을 명시한 부분 외에는 작업 요약입니다. AI 자체 평가 점수는 교수님의 공식 평가 점수로 사용하지 않습니다.

## 1. 기록 양식

새 작업마다 아래 양식을 복사합니다. 빈 양식은 완료 기록이 아닙니다.

~~~text
작업 날짜 / 시간대:
요청 내용:
사용한 AI 도구 / 기록자:
읽고 확인한 코드와 자료:
발견한 설계 문제:
AI 제안 / 반영 여부 / 이유:
실제로 수정한 파일과 내용:
수정 전후 객체지향 설계 차이:
실행한 명령 / 성공·실패·건너뜀 / 근거:
실행하지 못한 검증 / 이유:
남은 TODO:
사람이 직접 확인한 사항 / 확인자 / 날짜:
~~~

## 2. 이전에 확인된 작업 기록

아래는 통합 전 문서에 있던 확인 가능한 기록을 옮긴 것입니다. 이번 작업에서 같은 명령을 다시 실행했다는 의미는 아닙니다.
날짜는 모두 2026-11-04, Asia/Seoul 기준이며 사용 도구/기록자는 OpenAI Codex입니다.

### 공통 베이스 구성

- ServiceContractTest의 검증을 BookServiceTest·MemberServiceTest·LoanServiceTest로 분리했습니다.
- UiSmokeTest의 업무 버튼 무동작·특정 안내 문구 의존성을 제거하고 팀장 공통 테스트로 두었습니다.
- 개발용 5권/3명/2건, 공통 LoanQueries·입력 검증·Alert·Launcher·기준일 연체 판단을 준비했습니다.
- 이력 있는 도서 삭제 거부 계약, main+기능 브랜치+PR, 12주차 첫 통합/13주차 MVP를 문서화했습니다.
- 당시 일반 검증은 44개 통과·UI 2개 건너뜀, UI 포함 검증은 46개 통과로 기록되어 있습니다.
- 당시 일반/개발 GUI 실행과 창 종료 후 Maven 성공을 확인했습니다.

### 회원 상속과 Loan 도메인 동작

- 추상 Member, StudentMember/StaffMember와 3권·14일 / 10권·30일 정책을 구성했습니다.
- Loan의 불변 반납 동작, 공통 타입 저장소와 학생/교직원 혼합 표시를 검증했습니다.
- Member 직접 생성부와 공통 14일 가정을 구체 회원·다형적 기간으로 이관했습니다.
- 초안의 중복/누락된 닫는 괄호를 첫 컴파일 전에 바로잡았습니다.
- 테스트 케이스 비교 스크립트의 중첩 JSON 배열로 인한 누락 오판정을 수정하고 기존 46개 보존을 확인했습니다.
- 당시 clean verify는 65개 통과·UI 2개 건너뜀, dev+ui-smoke verify는 67개 전체 통과, 신규 21개였습니다.
- 당시 일반/개발 GUI와 Maven exit code 0을 확인했습니다.
- 사람의 직접 검토 완료 사실은 보고받지 않았으며 체크 항목은 미확인 상태였습니다.

## 3. 2026-11-04 — 베이스 코드 최종 공통 설계 점검

### 요청과 수행 범위

- 사용 도구/기록자: OpenAI Codex.
- 회원 유형 조회·불변 정보 수정·유형 UI를 준비하고 보조 메서드와 미사용 상수를 정리합니다.
- 현재 API 계약·실제 코드·기능 상태를 일치시키고 네 역할의 문서로 통합합니다.
- 실제 업무 Service, 파일/DB 저장소, 사용자 정의 예외, 대규모 UI, 신규 라이브러리는 제외합니다.
- Git commit/push/merge는 실행하지 않습니다.

### 실제 확인 과정

1. 루트와 docs의 Markdown, Model·Service·Controller·FXML·JUnit 소스를 읽고 사용처를 검색했습니다.
2. 소스와 문서를 저장소 밖 임시 스냅샷에 보관하고 기존 보고서의 67개 케이스명 목록을 확보했습니다.
   이것은 기존 보고서를 읽은 것이며 이번 수정 직전 테스트를 새로 실행했다고 기록하지 않습니다.
3. 날짜 보조 메서드 외부 참조는 LoanTest, 고정 대출 기간 상수 참조는 LoanServiceTest뿐임을 확인했습니다.
4. 구현과 테스트 후 기존 67개 클래스명·케이스명이 모두 남고 신규 6개가 통과함을 비교했습니다.
5. 문서별 중요한 정보를 아래 통합 지도에 대응시키고, 통합본·참조 링크를 확인한 뒤 중복 문서를 정리합니다.

### 발견한 문제·제안·반영 근거

| 확인된 문제 | AI 제안과 실제 반영 | 이유 |
| --- | --- | --- |
| Member가 유형 표시와 자기 유형을 보존하는 수정 동작을 제공하지 않음 | getMemberType, withUpdatedInfo를 추상 계약으로 정의하고 두 자식에서 구현 | 표시/수정 호출부의 instanceof 제거, 불변 공통 규칙 보존 |
| 회원 화면에서 유형을 선택·표시할 수 없음 | ComboBox<MemberType>, 유형 컬럼과 getMemberType 바인딩 | 정책 타입과 UI 입력의 일관성. 업무 저장은 미연결 유지 |
| 유형 문자열 오타·표시 이름과 정책 분리 필요 | 작은 MemberType enum과 표시용 toString | STUDENT/STAFF를 공통 선택 값으로 사용. 한도/기간은 여전히 Member가 제공 |
| Loan 날짜 보조 메서드가 테스트 때문에 공개됨 | production 호출은 Loan 내부뿐임을 확인하고 private화, 테스트를 생성자/returnOn 경계로 이관 | 외부 공개 범위를 줄이며 같은 유효/무효 날짜와 원본 보존 검증 유지 |
| 고정 기간 상수가 실행 코드에서 사용되지 않고 테스트만 참조 | 상수 제거, 해당 검증을 학생/교직원 getLoanDays 검사로 이관 | 다형적 기간 계약을 실제 기준으로 사용 |
| 문서가 현재 설명·변경 이력·API를 중복해 일부 정보가 낡음 | README·DEVELOPMENT·CODE_GUIDE·AI_USAGE로 역할 분리 | 현재 상태는 가이드/계약, 이력과 판단 근거는 이 기록에 보관 |
| 담당 명칭이 번호/일반 역할명으로 혼재 | 팀장·팀원 A·팀원 B로 통일 | 소유 파일과 테스트 책임을 명확히 함 |

withUpdatedInfo는 ID·등록일·구체 클래스·MemberType·대출 정책을 보존합니다.
null/공백 입력 검증은 새 자식 생성자를 통해 부모 검증을 재사용합니다. 저장과 실제 회원 수정 Service는 수행하지 않습니다.
날짜 검증 이관 시 유효/무효 반납일은 생성자와 returnOn, null 반납 동작은 returnOn으로 확인합니다.
기존 테스트 케이스를 삭제하거나 테스트를 건너뛰어 통과시키지 않았습니다.

### 반영하지 않은 대안과 이유

| 대안 | 반영하지 않은 이유 |
| --- | --- |
| 회원 유형을 임의의 String으로 반환 | 선택/표시에 사용할 값의 오타를 막고 계약을 명시하기 위해 enum 선택 |
| 정보 수정 시 instanceof/유형 분기로 새 객체 생성 | 각 객체의 withUpdatedInfo가 구체 유형을 보존하므로 불필요 |
| 회원 유형 ComboBox를 실제 등록/수정 Service에 즉시 연결 | 업무 구현은 11주차 담당 범위이며 이번은 선택·표시 기반만 구성 |
| 기존 상수/보조 메서드 검증을 이유 없이 삭제 | 필요한 행동 검증을 공개 도메인 API로 옮겨 보존 |
| 새 예외 계층·파일/DB 저장소·공통 인터페이스의 추가 세분화 | 현재 요구를 넘는 추상화와 기능 확장은 범위에서 제외 |

### 실제 수정 파일

Java 코드의 기준 경로는 src/main/java/com/library/, 테스트는 src/test/java/com/library/입니다.

| 파일 | 주요 내용 |
| --- | --- |
| model/Member.java | 유형 조회·불변 정보 수정 추상 계약 |
| model/StudentMember.java | 학생 유형과 같은 학생 객체로 정보 수정 |
| model/StaffMember.java | 교직원 유형과 같은 교직원 객체로 정보 수정 |
| model/MemberType.java | 표시와 ComboBox의 공통 enum |
| model/Loan.java | 날짜 보조 메서드 private화 |
| service/LoanService.java | 미사용 기간 상수 제거, 담당 명칭 통일 |
| service/MemberService.java | withUpdatedInfo를 사용하는 수정 TODO와 담당 명칭 |
| controller/MemberController.java | 유형 ComboBox/컬럼 초기화와 수정 안내 |
| src/main/resources/fxml/member.fxml | 기존 스타일의 유형 선택 입력과 컬럼 |
| controller/BookController.java, controller/LoanController.java | 담당 명칭만 정리 |
| MemberTest.java | 학생/교직원 각각 유형·성공 수정·실패 수정 6개 케이스 |
| UiSmokeTest.java | 기존 2개 케이스에 ComboBox 선택·초기값·유형 표시 검증 보강 |
| LoanTest.java | 내부 보조 호출을 공개 동작 검증으로 이관, 기존 케이스 유지 |
| LoanServiceTest.java | 고정 상수 검증을 두 회원 정책으로 이관 |
| MemberServiceTest.java | 팀원 B 소유 명칭 |
| README.md, docs/DEVELOPMENT.md | 역할별 개요/환경/계약/담당/협업으로 재구성 |
| docs/CODE_GUIDE.md | 구조·관계·코드 예시·파이프라인·SOLID·오류 추적 통합 |
| docs/AI_USAGE.md | 확인된 이전 기록과 이번 판단·검증 통합 |

ApplicationContext·ViewLoader·Repository·pom.xml·CSS와 업무 Service 본문은 그대로입니다.

### 문서 통합과 정보 보존 지도

| 통합 전 문서 | 현재 보관 위치 |
| --- | --- |
| BASE_CODE_GUIDE.md | CODE_GUIDE: 현재 구조·모델·화면·실행 흐름·객체지향 리뷰 |
| PIPELINE_GUIDE.md | CODE_GUIDE: 상세 파일 지도·FXML/Controller 순서·입력/테이블·기능 연결 예시·문법/오류 추적. DEVELOPMENT: API·Git·일정. README: 실행 |
| OOP_CHANGELOG.md | CODE_GUIDE: 객체지향 원리·상속/불변성. DEVELOPMENT: 현재 API 계약. AI_USAGE: 확인된 역사와 검증 |
| BASE_CODE_REVIEW.md | CODE_GUIDE/DEVELOPMENT: 공통 저장소·조회·삭제/예외 규칙. AI_USAGE 이전 기록: 테스트 분리와 과거 검증 |

당시 통합 전 전체 파일은 임시 스냅샷과 비교했습니다. 해당 임시 자료는 저장소에 포함되지 않으므로
다른 개발 PC에서도 접근할 수 있다고 가정하지 않습니다. 최종 저장소 문서는 README와 docs의 세 파일을 중심으로 합니다.
네 가이드에 동일한 긴 설명을 복제하지 않고 관련 문서 링크로 연결합니다.

### 객체지향 설계 전후와 남은 개선점

| 관점 | 점검 전 | 점검 후 |
| --- | --- | --- |
| 캡슐화 | 날짜 검증 보조 메서드 공개 | 생성자/returnOn에 의해 적용되는 내부 검증, 공개 동작 중심 테스트 |
| 상속 | 공통 회원 정보와 대출 정책 | 같은 계층에서 유형과 자기 유형 보존 수정을 제공 |
| 다형성 | 한도·기간 호출 | 유형 표시·불변 수정에도 동일 Member 호출 사용 |
| 추상화 | Member/Repository 계약 | 회원 업무에 필요한 계약을 확장, UI는 enum 선택 값을 사용 |
| SOLID | 계층과 Repository 주입 | SRP·LSP·DIP 경계 유지. OCP는 정책 확장을 돕지만 새 유형의 enum/등록 UI는 조정 필요 |

실제 업무 중복·참조·삭제·한도 처리, 최신 객체 조회/저장, 동시성·원자성은 후속 Service 개발에서 검증합니다.
공통 인터페이스 분리는 실제 저장소 요구가 생겼을 때 검토하며 현재 TODO를 완료로 표시하지 않습니다.

### 실제 테스트·빌드·실행 결과

| 실제 수행 명령/비교 | 결과 |
| --- | --- |
| .\mvnw.cmd -B -ntp clean verify | 총 73개: 통과 71, 실패/오류 0, UI 건너뜀 2. JAR 빌드 성공 |
| .\mvnw.cmd -B -ntp -Pui-smoke test | 총 73개: 통과 73, 실패/오류/건너뜀 0 |
| 기존 보고서와 케이스명 비교 | 기존 67개 모두 보존, 신규 6개 확인 |
| UI 검증 | 도서/회원/대출 전환, 두 회원 유형 표시, ComboBox 목록·기본값·선택, 기존 객체 유형 보존 |
| .\mvnw.cmd -B -ntp -Pdev javafx:run | 개발 샘플 창 제목·창 표시 확인, 닫은 뒤 BUILD SUCCESS와 exit code 0 |
| 최종 문서·링크 검사 | 루트/docs의 Markdown 4개 확인, 모든 로컬 문서 링크 정상, git diff --check 통과 |
| 작업 전 스냅샷과 파일 비교 | Context·ViewLoader·Repository·pom.xml·CSS 및 업무 Service 본문을 유지하고 실제 수정 목록 확인 |

UI 프로필을 실행할 수 있는 데스크톱 환경이어서 환경상 생략한 요청 검증은 없습니다.
업무 Service 미구현 상태는 기존 계약 테스트로 확인하며 실제 대출/회원 저장 성공으로 보고하지 않습니다.
개발 실행의 창 표시와 UI 프로필의 화면 전환은 서로 다른 검증입니다.
모든 내용은 Codex 자동 검증이며 사람의 수동 확인을 뜻하지 않습니다.

### 남은 TODO와 사람 검토

- 팀장: 실제 대출·반납, 공통 통합·테스트.
- 팀원 A: 실제 도서 등록·수정·삭제·검색·대출 가능 여부.
- 팀원 B: 실제 회원 등록·수정·검색·회원별 이력과 입력/선택 행 연결.
- 파일/DB 저장·통계·연체료 등은 후속 범위.

아래는 사람 검토용 빈 기록란입니다. 확인되지 않은 항목을 자동으로 체크하지 않습니다.

- [ ] Member 유형·정책·불변 정보 수정 API를 직접 읽고 확인함.
- [ ] 날짜 검증 캡슐화와 공개 동작 테스트 이관을 직접 검토함.
- [ ] 회원 유형 선택·표시와 미구현 업무의 구분을 직접 실행해 확인함.
- [ ] 테스트 결과와 11~13주차 담당 API·일정을 팀원과 확인함.

확인자: 미기록. 확인 날짜: 미기록. Git commit/push/merge는 이번 작업에서 수행하지 않았습니다.

## 4. 2026-11-05 — develop 브랜치로 데스크탑 작업 준비

- 사용자 요청: 베이스 코드를 커밋·원격 공유하되 main이 아닌 develop 브랜치 사용.
- 도구/기록자: OpenAI Codex. 원격 fetch 후 main의 로컬/원격 기준 커밋이 같음을 확인하고 develop을 생성했습니다.
- 소스 기능은 변경하지 않았습니다. README에 데스크탑 클론·업데이트 명령을 넣고 DEVELOPMENT의 기능 브랜치/PR 기준을 develop으로 안내했습니다.
- 실제 검증: `.\mvnw.cmd -B -ntp -Pui-smoke clean verify` — 73개 통과, 실패·오류·건너뜀 0, JAR 빌드 성공.
- 커밋 전 대상 파일과 제외 규칙을 확인합니다. target과 IDE 환경 파일은 공유 대상에서 제외합니다.
- 원격 공유 대상은 origin/develop입니다. main 반영이나 merge는 요청 범위가 아닙니다.
- 이 기록은 커밋 전 검증 기록이며 게시 결과는 Git 커밋 로그와 원격 develop 참조로 확인합니다. 사람 검토 완료를 뜻하지 않습니다.

## 5. 2026-11-05 — 개발 PC에서 공통 베이스 재점검

### 분석과 범위

- 시간대: Asia/Seoul. 사용 도구/기록자: OpenAI Codex.
- 시작 브랜치: develop, 기준 커밋: 19c42b0. 시작 시 작업 트리 변경 없음.
- README와 docs의 Markdown 3개, pom.xml, Wrapper, 전체 Java 패키지·FXML·CSS,
  테스트 12개 클래스와 TODO를 확인했습니다.
- 요청된 7개 설계 변경은 시작 시 이미 반영되어 있었습니다. Member의 getMemberType/withUpdatedInfo,
  두 하위 클래스 구현, 회원 ComboBox/유형 컬럼, 다형적 표시, Loan의 private 날짜 검증을 확인했고
  DEFAULT_LOAN_DAYS는 없었습니다. 실행 코드에 불필요한 instanceof 분기도 없었습니다.
- 사용자 기억의 67개는 이전 단계 기록입니다. 저장소의 후속 기록은 유형·불변 수정 검증 6개를
  더한 73개입니다. 이번에는 이 기록을 새 실행 결과와 구분하고 추가 회귀 검증 2개를 작성했습니다.
- 문서는 이미 README/DEVELOPMENT/CODE_GUIDE/AI_USAGE로 통합되어 있어 삭제할 중복 문서는 없었습니다.

### 실제 변경과 판단

| 파일 | 변경 내용과 이유 |
| --- | --- |
| src/test/java/com/library/MemberPolymorphismTest.java | 학생·교직원 각각 수정 객체의 저장소 교체, Service 재조회, 기존 스냅샷·원본 보존, 유형·정책 보존 검증 추가 |
| README.md | Java 명령을 찾지 못할 때의 JDK 21 세션 설정과 제한된 캐시 경로 안내 |
| docs/DEVELOPMENT.md | develop 공유 기준을 유지하고 협업 명령 예시와 이번 작업의 commit/push/merge 금지를 구분 |
| docs/CODE_GUIDE.md | 새 회귀 검증의 범위와 미구현 Service 업무 검증과의 차이 설명 |
| docs/AI_USAGE.md | 다른 PC에서 과거 임시 스냅샷에 접근할 수 있다는 표현 수정, 이번 분석·검증 기록 추가 |

기존 공통 설계와 Service API를 유지했습니다. 운영 Java 코드·FXML·pom.xml 변경은 필요하지 않았습니다.
기존 테스트와 검증 조건을 삭제하거나 약화하지 않았습니다. 새 테스트는 Repository에 직접 저장하며
미구현 MemberService.updateMember가 완성되었다는 뜻은 아닙니다.
캡슐화(private final·내부 날짜 검증), 상속(Member 공통 정보), 다형성(유형·정책·불변 수정),
추상화(Member·Repository 계약)는 기존 구현을 유지하고 저장소 경계의 회귀 검증을 보강했습니다.

### 이번 환경에서 실제 실행한 검증

처음에는 java 명령을 찾지 못하고 사용자 홈 .m2 생성이 제한되어 Wrapper 실행이 실패했습니다.
기본 네트워크 제한으로 JDK 다운로드도 실패했으나, 허용된 실행으로 공식 Adoptium JDK 21을
임시 폴더에 내려받아 사용했습니다. Temurin 21.0.13+9, Maven Wrapper 3.9.16을 사용했고
시스템 JAVA_HOME/PATH와 저장소 빌드 설정은 바꾸지 않았습니다.

검증 PowerShell 세션의 JAVA_HOME/PATH만 지정하고 다음 캐시 경로를 사용했습니다.

~~~powershell
$taskTools = Join-Path $env:TEMP 'oop-team-project-validation'
$env:MAVEN_USER_HOME = Join-Path $taskTools 'm2'
.\mvnw.cmd -B -ntp "-Dmaven.repo.local=$taskTools\m2\repository" clean verify
.\mvnw.cmd -B -ntp "-Dmaven.repo.local=$taskTools\m2\repository" -Pui-smoke test
.\mvnw.cmd -B -ntp "-Dmaven.repo.local=$taskTools\m2\repository" -Pdev javafx:run
~~~

| 검증 | 실제 결과 |
| --- | --- |
| clean verify | 총 75개, 통과 73, UI 건너뜀 2, 실패/오류 0. JAR 빌드 성공, 종료 코드 0 |
| ui-smoke test | 75개 전체 통과, 실패/오류/건너뜀 0, 종료 코드 0 |
| UI 검증 범위 | 실제 창·CSS·3개 화면 전환·학생/교직원 유형 컬럼·ComboBox 기본값과 선택·기존 객체 유형 보존 |
| dev javafx:run | 직접 실행은 BUILD SUCCESS·종료 코드 0. 이어 자동 창 확인에서 개발 샘플 제목과 창 핸들을 확인하고 CloseMainWindow로 닫은 뒤 Maven BUILD SUCCESS 확인 |
| 정적 검사 | pom.xml과 FXML 4개 XML 파싱, 문서 4개 로컬 링크, git diff --check 통과 |

개발 창의 첫 실행은 프로세스 조회 전에 종료되어 제목을 확인하지 못했습니다. 두 번째 실행에서는
제목을 확인했습니다. 보조 PowerShell의 종료 코드 조회가 null이라 보조 스크립트는 실패를 보고했지만,
Maven 로그는 BUILD SUCCESS였습니다. 이는 Maven 실패와 구분합니다.
UI 테스트는 unnamed module 관련 JavaFX 경고를 출력했으나 두 UI 테스트 모두 통과했습니다.
개발 샘플의 5권/3명/2건과 참조·기간은 DevelopmentDataTest에서 검증했습니다.
테스트 XML 보고서는 target/surefire-reports/에 있으며 일반 실행 보고서는 임시 폴더 reports-normal에 보관했습니다.
임시 JDK·캐시는 검증용으로만 사용했으므로 새 터미널과 IDE의 JDK 설정은 별도로 필요합니다.

### 남은 TODO와 11주차 준비

- 팀장: LoanService 대출·반납, LoanController/loan.fxml 연결과 공통 통합 검증.
- 팀원 A: BookService 등록·수정·삭제·검색·대출 가능 여부, 도서 화면 연결과 업무 테스트.
- 팀원 B: MemberService 등록·수정·검색·회원별 이력, 회원 화면 입력·행 선택·이력 표시와 업무 테스트.
- 세 담당자의 API·저장소 공유·모델 정책·화면 골격·담당 테스트는 준비되어 있습니다.
  Service 업무 규칙과 UI 연결은 계속 TODO입니다. 파일/DB 저장소·새 예외 계층·추가 기능은 구현하지 않았습니다.
- commit/push/merge와 원격 갱신은 수행하지 않았으며 develop에서 로컬 변경만 남깁니다.
- 사람 검토: 미기록. 위 결과는 자동 검증이며 사람의 직접 실행·검토 완료를 뜻하지 않습니다.

## 6. 2026-11-05 — 데스크톱 Java 개발 환경 설치

- 사용자 요청에 따라 검증된 Temurin JDK 21.0.13+9를 사용자 프로그램 폴더
  `%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk-21.0.13+9`에 배치했습니다.
- 사용자 JAVA_HOME과 PATH에 JDK를 등록했고 java/javac 21.0.13 실행을 확인했습니다.
  임시 JDK에 의존하지 않도록 구성했습니다.
- VS Code Extension Pack for Java와 언어 지원·디버거·테스트·Maven 확장을 설치했습니다.
- 기존 VS Code 사용자 설정을 보존하면서 JavaSE-21 런타임 경로와 Maven Wrapper 사용을 추가했습니다.
  설정 전 원본은 검증용 임시 폴더에 백업했습니다.
- 영구 JDK와 기본 사용자 .m2 캐시로 `.\mvnw.cmd -version`을 확인했습니다.
  Maven 3.9.16과 영구 JDK 경로가 출력됐습니다.
- 같은 환경에서 `.\mvnw.cmd -B -ntp -Pui-smoke verify` 실행:
  75개 전체 통과, 실패/오류/건너뜀 0, JAR 빌드 성공, 종료 코드 0.
- Maven/JavaFX 별도 전역 설치는 필요하지 않아 프로젝트 Wrapper와 pom.xml을 유지했습니다.
  기존 VS Code 프로세스는 이전 환경 변수를 가질 수 있으므로 모든 VS Code 창을 닫고
  다시 실행한 뒤 새 터미널을 열어 사용합니다. Git commit/push/merge는 수행하지 않았습니다.

## 7. 2026-11-08 — 4인 체제·팀룸 예약으로 확장

### 기존 코드 분석과 확정 범위

- 사용 도구/기록자: OpenAI Codex. 날짜 기준: Asia/Seoul.
- 프로젝트 전체 Java·FXML·CSS·Maven 설정·테스트와 Markdown 4개를 분석했습니다.
- 기존 구조는 model → repository/service → controller/FXML이며 ApplicationContext와 ViewLoader에서 생성자 주입을 합니다.
- Book·Member·Loan은 불변입니다. Member 상속·한도/기간/유형·불변 수정 다형성,
  Repository 인터페이스·메모리 스냅샷, Loan의 날짜·연체·불변 반납이 이미 구현되어 있었습니다.
- A~C는 전체/ID 조회와 GUI 골격이 구현되어 있고 등록·수정·삭제·검색·대출·반납 Service는 TODO였습니다.
  기존 서비스 테스트는 미구현 예외를 검증하므로 업무 기능 완성에 대한 회귀 테스트라고 주장하지 않습니다.
- 사용자가 확인한 범위: **기존 A~C 베이스와 테스트 유지, 이번에는 D 구현·4인 협업 구조에 집중**.
- 시작 전부터 README·DEVELOPMENT·CODE_GUIDE·AI_USAGE와 MemberPolymorphismTest에 로컬 변경이 있었습니다.
  문서 변경을 보존해 추가 수정했고 MemberPolymorphismTest는 이번에 수정하지 않았습니다.
- 기준 실행은 67개가 아닌 총 75개(통과 73, UI 건너뜀 2, 실패/오류 0)였습니다. 기존 75개 테스트를 유지했습니다.

### 신규 파일 11개

아래 경로는 저장소 루트 기준입니다.

| 파일 | 역할 |
| --- | --- |
| src/main/java/com/library/model/StudyRoom.java | 팀룸 ID·이름·수용 인원, 검증·불변 수정 |
| src/main/java/com/library/model/RoomReservation.java | 예약·취소 상태, 불변 취소와 반개방 시간 구간 겹침 |
| src/main/java/com/library/repository/RoomReservationRepository.java | 공통 저장소 + 팀룸/날짜·회원별 조회 계약 |
| src/main/java/com/library/repository/InMemoryRoomReservationRepository.java | 기존 저장소 합성·스냅샷·취소 이력 보존 |
| src/main/java/com/library/service/RoomReservationService.java | 팀룸 등록·수정, 시간/인원·참조·중복 검증, 예약·취소·가능 시간·이력 |
| src/main/java/com/library/controller/RoomReservationController.java | 입력 변환·서비스 호출·테이블/가능 시각 갱신·결과 표시 |
| src/main/resources/fxml/room.fxml | 단순 날짜·팀룸·이용 시간·시작 시각 선택과 내역, 접이식 팀룸 관리 |
| src/test/java/com/library/RoomReservationModelTest.java | 모델 유효성·불변성·취소·시간 경계 |
| src/test/java/com/library/RoomReservationRepositoryTest.java | 이력 필터·최신 교체·스냅샷·null 계약 |
| src/test/java/com/library/RoomReservationServiceTest.java | 예약 정책·중복·취소·인원·참조·시간·가능 시각·팀룸 수정 |
| src/test/java/com/library/RoomReservationIntegrationTest.java | 회원 공유·도서/대출 독립·Context 격리 |

### 수정 파일 13개

| 파일 | 변경 내용 |
| --- | --- |
| pom.xml | 표시용 name만 도서관 통합 관리 시스템으로 변경 |
| src/main/java/com/library/MainApp.java | 창 제목 변경 |
| src/main/java/com/library/ApplicationContext.java | 공유 Member와 새 팀룸/예약 저장소 조립. 기존 무인수·3인수 생성자 유지, 5인수 주입 추가 |
| src/main/java/com/library/controller/ViewLoader.java | 예약 Controller 생성자 주입 |
| src/main/java/com/library/controller/MainController.java | 네 번째 화면 전환·선택 표시 |
| src/main/resources/fxml/main.fxml | 프로젝트명·4인 안내·팀룸 메뉴 |
| src/main/java/com/library/config/DevelopmentData.java | 기존 샘플 유지, 팀룸 4명/8명 2개 추가 |
| src/test/java/com/library/DevelopmentDataTest.java | 팀룸 샘플과 일반 Context 격리 검증 추가 |
| src/test/java/com/library/UiSmokeTest.java | 기존 테스트 유지·4개 메뉴로 확장, 팀룸 GUI 통합 테스트 2개 추가 |
| README.md | 개요·4개 기능 상태·실행/시연·정책·UI 테스트 안내 |
| docs/DEVELOPMENT.md | 4인 담당/완료 기준·API·정책·부담/일정·의존 관계·Git/통합 절차 |
| docs/CODE_GUIDE.md | 파일 지도·저장소 관계·예약 흐름·객체지향 근거·테스트 지도 |
| docs/AI_USAGE.md | 이번 분석·변경·실제 검증·한계 기록 추가. 이전 기록 유지 |

Java 21, JavaFX 21.0.13, Maven Wrapper 3.9.16, JUnit 5.13.4와 플러그인/의존성 버전은 유지했습니다.
GitHub 원격 연결·IntelliJ 실행 구성·Wrapper 설정은 변경하지 않았습니다.

### 팀룸 동작과 객체지향 근거

매일 09:00~21:00, 30분 단위, 1회 30~180분, 인원 1명~수용 인원입니다.
현재 시각 이전 시작을 거부하고 Clock 주입으로 테스트 날짜를 고정합니다.
같은 팀룸/날짜에서 `existingStart < newEnd && newStart < existingEnd`를 적용하므로
맞닿는 예약은 허용합니다. 취소는 같은 ID의 새 객체로 교체하고 이력을 보존하며 이후 중복 검사에서 제외합니다.
회원별 조회와 예약자 ID 일치 취소, 존재하지 않는 회원/팀룸/예약 거부도 구현했습니다.
팀룸 수용 인원 수정은 기존 미취소 예약을 수용하지 못하는 축소를 거부합니다.
미래 예약 상한·회원별 횟수/동시 예약 제한은 없고 주말/공휴일에도 같은 정책입니다.
지난 예약 취소는 허용하며 미취소 과거 예약도 수용 인원 축소 검사에 포함하는 보수적인 정책입니다.

| 객체지향 원리 | 코드 근거 |
| --- | --- |
| 캡슐화 | private final 필드, 생성자 검증, StudyRoom.withUpdatedInfo·RoomReservation.cancel·Loan.returnOn의 불변 상태 전환 |
| 상속 | 기존 Member → StudentMember/StaffMember의 공통 정보·검증·canBorrow 재사용 |
| 추상화 | Repository/RoomReservationRepository 계약, GUI 없이 업무를 검증하는 Service 계층 |
| 다형성 | 기존 Member.canBorrow → 하위 getMaxLoans, Member 참조의 getLoanDays/getMemberType/withUpdatedInfo와 회원 화면 유형 표시 유지 |

대출 정책의 Service 적용은 기존 TODO입니다. D를 위해 의미 없는 회원/예약 상속은 추가하지 않았습니다.
RoomReservationService는 동일 Member 저장소를 재사용하고 Book/Loan/다른 Service에 의존하지 않습니다.

### 역할·난이도·팀장 업무 구분

팀장은 **대출·반납 개발**에서 기존 LoanService/LoanController/loan.fxml과 정책을 완성하고,
별도의 **통합 업무**에서 공통 API·저장소 주입·메뉴·PR/충돌·전체 테스트·최종 실행/배포 준비를 맡습니다.
A는 도서 CRUD·검색·재고/대출 가능 상태, B는 회원 CRUD 중 등록/수정/조회·유형·입력 검증·이력,
C는 팀룸·예약/취소·시간 중복·GUI·테스트를 독립적으로 소유합니다. 회원 삭제는 기존 요구 범위에 없습니다.
각 담당자의 주요 클래스·완료 기준·기능 의존 관계와 주차별 계획은 DEVELOPMENT에 명시했습니다.

예상 총 부담은 팀장 20~28시간(기능 12~16 + 통합 8~12), A/B 각 20~25시간,
C 22~27시간입니다. 이는 실측이 아닌 계획 추정입니다. 팀장은 부가 기능을 추가하지 않고,
각 담당자는 기능/GUI/테스트와 자기 결함 수정을 맡습니다. 1차 리뷰를 나누고 11주차 말에 추정을 조정합니다.
기능별 브랜치와 develop 대상 PR, 12주차 첫 통합·13주차 전체 흐름·14주차 후반 최종 통합·15주차 발표를 계획했습니다.

### 실제 테스트·빌드·실행 결과

Temurin 21.0.13+9와 Maven 3.9.16을 사용했습니다. 모든 명령은 저장소 루트에서 실행했습니다.

| 명령/검증 | 통과 | 실패 | 오류 | 건너뜀 | 결과 |
| --- | --- | --- | --- | --- | --- |
| 변경 전 `.\mvnw.cmd test` | 73 | 0 | 0 | 2 | 총 75, BUILD SUCCESS |
| 최종 `.\mvnw.cmd -B -ntp clean verify` | 118 | 0 | 0 | 4 | 총 122, JAR 빌드 성공, 종료 코드 0 |
| 최종 `.\mvnw.cmd -B -ntp -Pui-smoke verify` | 122 | 0 | 0 | 0 | JAR 검증 성공, 종료 코드 0 |
| `.\mvnw.cmd -B -ntp -Pdev javafx:run` | 해당 없음 | 0 | 0 | 0 | 새 제목의 개발 샘플 창 표시 확인·닫기 후 BUILD SUCCESS, 종료 코드 0 |

추가 테스트는 단위/서비스/저장소/통합 45개와 GUI 2개로 총 47개입니다.
정상·동일/부분/포함 겹침 거부·양쪽 맞닿음 허용·취소 및 재예약·없는 참조·잘못된 시간/인원,
예약 가능 시간 조회·과거 시각·수용 인원 변경·불변 이력·회원 공유·도서/대출 독립을 검증했습니다.
기존 도서·회원·대출·반납 모델/조회/TODO 계약 검증도 유지했습니다.
GUI에서는 실제 창·CSS·4개 화면과 팀룸 등록/수정·예약/취소/재예약·회원별 내역·오류·화면 재진입을 검증했습니다.

중간 UI 실행에서 새 테스트 2개가 ScrollPane skin 구성 전 lookup하여 null 오류를 냈습니다.
화면 전환 후 applyCss/layout을 실행하고 접이식 영역의 애니메이션을 꺼 테스트를 수정했으며 재실행은 모두 통과했습니다.
첫 dev 실행 보조 스크립트는 창과 Maven BUILD SUCCESS를 확인했지만 Process.ExitCode가 null이어서 실패를 보고했습니다.
이후 직접 Maven 세션으로 다시 실행해 창 제목과 실제 종료 코드 0을 확인했습니다. 앱 실패와 구분합니다.
JavaFX는 기존 unnamed module 경고를 출력하지만 모든 UI 검증은 통과했습니다.

일반 테스트 XML은 target/reports-normal/, 최종 UI 포함 XML은 target/surefire-reports/에 보관했습니다.
이 산출물은 다음 clean에서 삭제되며 커밋 대상이 아닙니다. IntelliJ를 직접 열어 시연한 것은 아니며 기존 JDK/Maven 안내를 유지합니다.
마지막 정적 검증에서 pom.xml·FXML 5개 XML 파싱, Markdown 로컬 링크 14개, `git diff --check`가 통과했습니다.
두 보고서 디렉터리의 XML 합계도 각각 총 122/건너뜀 4, 총 122/건너뜀 0과 실패·오류 0을 확인했습니다.

### 남은 문제·실행·협업 주의

- 기존 A~C 업무는 합의대로 TODO입니다. 테스트 통과가 등록·대출·반납 GUI 완성을 뜻하지 않습니다.
- 일반 실행에는 회원이 없으므로 현재 예약 시연은 `-Pdev javafx:run`, DEV-M001~003과 DEV-R001~002를 사용합니다.
- 메모리 저장은 앱 종료 시 초기화됩니다. 로그인/권한 인증·파일/DB·병렬 예약 원자성은 구현 범위 밖입니다.
- 실사용 확장 시 영속화·원자적 예약 검증/저장·인증·날짜별 운영 정책을 검토합니다.
- 팀원은 기능별 브랜치에서 테스트/GUI를 함께 PR로 제출하고 공통 API 변경을 팀장과 사전 협의합니다.
- 현재 로컬 수정만 수행했고 commit/push/merge·원격 보호 규칙 변경은 하지 않았습니다.
- 사람의 직접 검토/기능 인수는 미기록입니다. 이번 결과는 자동 구현·검증 결과입니다.

## 8. 2026-11-08 — 참고 이미지에 맞춘 팀룸 카드 UI

- 사용자 제공 화면을 기준으로 날짜/팀룸을 상단에 두고 시작 시각을 4열 카드로 표시했습니다.
- 흰 배경·얇은 테두리·둥근 모서리, 초록 예약 가능 안내·회색 비활성·파란 선택 상태·검은 복사 버튼을 적용했습니다.
- 기존 30분 단위/최대 3시간 정책을 유지합니다. 09:00~20:30의 24개 카드를 스크롤로 확인할 수 있습니다.
- 카드의 가능 여부는 기존 getAvailableStartTimes 결과를 사용하고, 겹침은 예약 완료,
  마감 시간 초과는 운영 종료, 그 외 지난 시작 시각은 지난 시간으로 구분합니다.
- ToggleGroup으로 단일 선택하며 날짜·팀룸·이용 시간·인원을 바꾸면 선택 해제·자동 갱신합니다.
  유효한 선택 전에는 복사/예약 버튼을 비활성화합니다. 새로고침과 예약 직전 서비스 검증도 유지합니다.
- 복사는 날짜·팀룸·시간·인원만 담고 '예약 확정 전'임을 명시합니다. 실제 예약은 회원 ID 옆 버튼으로 처리합니다.
  기존 회원별 조회·취소·내역을 유지하고 팀룸 관리 접이식 영역은 하단으로 옮겼습니다.
- 수정: RoomReservationController.java, room.fxml, css/style.css, UiSmokeTest.java와
  README.md, DEVELOPMENT.md, CODE_GUIDE.md, AI_USAGE.md. Service/Model/Repository·버전·의존성은 변경하지 않았습니다.
- 기존 D GUI 검증을 카드 선택 방식으로 갱신하고 UI 테스트 1개를 추가했습니다.
  예약 겹침/운영 종료 상태, 단일 선택, 조건 변경 시 해제, 다른 팀룸 독립,
  복사 내용·복사만으로 예약이 생성되지 않음을 확인합니다. 테스트 전 클립보드는 종료 시 복원합니다.
- 실제 검증: `.\mvnw.cmd -B -ntp clean verify` — 총 123, 통과 118, 건너뜀 5, 실패/오류 0, JAR 성공.
- 실제 검증: `.\mvnw.cmd -B -ntp -Pui-smoke verify` — 123개 모두 통과, 실패/오류/건너뜀 0, BUILD SUCCESS.
- 현재 앱 장면만 캡처한 target/room-ui-preview.png를 생성해 육안 확인했습니다. 개인 데스크톱 화면은 캡처하지 않았습니다.
  일반 결과는 target/reports-normal/, UI 포함 결과는 target/surefire-reports/에 있으며 모두 clean 시 삭제되는 산출물입니다.
- 기존 JavaFX unnamed module 경고가 있고 테스트는 통과했습니다. commit/push/merge는 수행하지 않았습니다.

## 9. 2026-11-08 — 시작·마지막 카드로 최대 3시간 연속 선택

- 사용자 요청: 숙박 날짜 선택처럼 시작 카드와 뒤의 카드를 눌러 중간 구간을 함께 선택.
- 이용 시간 드롭다운과 ToggleGroup의 단일 선택을 제거하고 selectedStart/selectedEnd로 연속 구간을 관리합니다.
  각 카드는 30분의 시작~종료를 표시하며, 첫 클릭은 시작, 두 번째 클릭은 마지막 카드까지 포함하는 선택입니다.
- 예: 09:00~09:30 → 11:30~12:00 선택 시 09:00~12:00(180분), 카드 6개가 함께 강조됩니다.
  양 끝은 시작/마지막 표시와 테두리를 구분합니다. 같은 카드 두 번 클릭은 30분입니다.
- 최대 3시간을 넘거나 중간에 다른 예약이 있는 구간은 거부하고 시작점만 유지합니다.
  전체 구간은 기존 Service.isAvailable로 검증하며 예약 확정 시 기존 reserveRoom도 재검증합니다.
- 시작·마지막이 모두 정해진 뒤에만 복사/예약이 활성화됩니다. 복사·요약·실제 저장에 동일 종료 시각을 사용합니다.
- 완성 후 새 클릭은 새 시작점, 완성 전 더 이른 카드 클릭은 시작점 변경입니다. 선택 초기화 버튼을 추가했습니다.
  날짜·팀룸·인원 변경과 새로고침·예약/취소 후에는 양 끝과 중간 강조를 초기화합니다.
- 수정 파일: RoomReservationController.java, room.fxml, css/style.css, UiSmokeTest.java,
  README.md, DEVELOPMENT.md, CODE_GUIDE.md, AI_USAGE.md. Model/Service/Repository·의존성 버전은 유지합니다.
- UI 테스트 2개를 추가하고 기존 카드/예약·취소·복사 검증을 구간 선택 방식으로 갱신했습니다.
  3시간 허용·초과 거부·중간 예약 거부·선택 재시작·초기화·동일 카드 30분·21시 종료·맞닿는 예약,
  실제 저장 시각·조건 변경 시 초기화·선택만으로 예약 미생성을 검증했습니다.
- 실제 `.\mvnw.cmd -B -ntp -Pui-smoke test`: **125개 통과, 실패/오류/건너뜀 0**, BUILD SUCCESS.
  상세 결과는 target/surefire-reports/에 있습니다. 일반 실행에서 UI 테스트는 7개가 조건부로 건너뛰어집니다.
- 통과한 테스트를 반복하지 않고 `.\mvnw.cmd -B -ntp -DskipTests package`로 갱신된 JAR 빌드 성공을 확인했습니다.
  이 package 명령은 테스트를 재실행하지 않았으며 테스트 성공 근거는 위 test 명령입니다.
- target/room-range-ui-preview.png에서 실제 앱의 3시간 선택 렌더링을 확인했습니다. 참고용 산출물이며 clean 시 삭제됩니다.
- 기존 JavaFX unnamed module 경고는 유지됩니다. commit/push/merge는 수행하지 않았습니다.

## 10. 2026-11-08 — 교차검증 보고서 대조·후속 보완

첨부 교차검증 보고서를 현재 작업 트리와 대조했습니다. 앞서 사용자가 선택한
'도서·회원·대출 베이스 유지, 팀룸 구현' 범위와 이후 카드/구간 UI 요청을 유지했습니다.
과거 기록의 기능 문자 표기는 당시 원문으로 보존하고 현행 README/DEVELOPMENT/CODE_GUIDE는 기능 이름을 사용합니다.

### 지적별 처리

| 지적 | 처리와 근거 |
| --- | --- |
| C1: 팀룸만 완성·기여 불균형 | 기존 기능을 되돌리지 않고 완성본 유지 + 역할 재정의 방침. 제공 코드와 개인 실적 구분, 팀원 C의 잔여 업무·일정 재산정. 현재 잔여량 차이를 인정하고 실제 PR로 개인 기여 평가 |
| M1: 기능 문자/담당자 C 충돌 | 현행 문서는 도서/회원/대출/팀룸으로 표기. 팀원 A/B/C는 사람의 역할에만 사용 |
| M2: 미정 정책 | 대출 중 도서는 bookId·Loan을 유지한 서지 수정 허용, 이력 있는 회원은 ID·등록일·유형을 유지한 이름/연락처 수정 허용으로 후속 계약 명시. 회원 삭제는 요구 범위 밖, API 미추가 |
| M3: 업무 다형성 적용 | LoanService의 canBorrow/getLoanDays 적용을 11주차 최우선으로 지정. 기존 TODO 계약을 유지하며 지금 완료됐다고 주장하지 않음 |
| M4: 공통 파일 충돌 | 팀룸 UI 5개를 RoomUiTest로 이동, 공통 UiSmokeTest 2개 유지. 공유 JavaFX 실행 지원 분리. 샘플은 기능별 private 메서드, 팀룸 CSS는 room.css로 분리 |
| L1: Controller 직접 예약 필터 | Service.getRoomReservations 추가. 존재/날짜 검증 및 저장소 조회를 Service에 모으고 화면은 결과 사용 |
| L2: 화면/Service 시간 기준 차이 | Service.getToday 추가, DatePicker도 주입 Clock 기준 사용. 고정 시계의 서울 자정 경계를 UI에서 검증 |
| L3: 다른 회원 예약이 내역에서 안 보임 | 실패 재현 후 수정. 회원별 보기에서 예약하면 새 예약자의 필터로 이동, 전체 보기에서는 전체 유지 |
| L4: 기존 테스트 유지 표현 | 미구현 Service 계약 유지와 기존 MemberPolymorphismTest 추가 2개 보존을 구분. 이 2개는 팀룸 개편 전 로컬 변경 |
| L5: IntelliJ 안내 부족 | Maven 프로젝트 가져오기·JDK/Wrapper/Runner·Maven 실행 구성·Launcher/--dev 경로 추가. 실제 IntelliJ 조작은 미실행으로 명시 |
| L6: 미커밋 변경 | 로컬 변경·검증만 수행. 권장 절차를 실제 commit/push/merge 실행 요청으로 취급하지 않음 |

기여의 균등성은 코드나 문서 수정만으로 확정할 수 없습니다. 팀원 C의 기존 전체 신규 개발 20~24시간 추정을
인수·개선 6~9시간 + UI 환경 지원 3~5시간 + 자기 PR/리뷰 2~3시간으로 바꿨습니다.
다른 담당자의 구현을 대신하지 않고 실제 개선 PR·재현/지원 결과를 평가하도록 명시했습니다.

보고서의 HEAD 기준선 73개는 보고서 작성자가 스크래치 사본에서 실행한 결과입니다. 이번에 재실행했다고 주장하지 않습니다.
이전 작업 시작 당시의 75개는 MemberPolymorphismTest의 로컬 추가 2개를 포함한 작업 트리 기준이므로 구분해야 합니다.

### 변경 파일

- 추가: src/test/java/com/library/RoomUiTest.java, src/test/java/com/library/support/JavaFxTestSupport.java,
  src/main/resources/css/room.css.
- 수정: RoomReservationService.java, RoomReservationController.java, config/DevelopmentData.java,
  fxml/room.fxml, css/style.css, RoomReservationServiceTest.java, UiSmokeTest.java,
  README.md, DEVELOPMENT.md, CODE_GUIDE.md, AI_USAGE.md.
- 기존 도서·회원·대출 Service/모델·테스트와 의존성 버전은 변경하지 않았습니다.

JavaFxTestSupport는 JUnit 루트 Store에서 Toolkit을 공유하고 AutoCloseable로 전체 테스트 뒤 종료합니다.
기능별 테스트마다 JavaFX를 재시작하거나 다른 클래스 실행 전에 종료하지 않습니다.
UiSmokeTest 2개는 팀장, RoomUiTest 7개는 팀원 C 소유입니다. 후자는 기존 이동 5개 + 새 회귀 2개입니다.
총 테스트 클래스는 17개이며 실행 지원 클래스는 개수에서 제외합니다.

### 실제 검증

| 실행 | 통과 | 실패 | 오류 | 건너뜀 | 결과 |
| --- | --- | --- | --- | --- | --- |
| 수정 전 UiSmokeTest#reservationByAnotherMemberRemainsVisibleAfterMemberHistoryFilter | 0 | 0 | 1 | 0 | 저장 1건/표시 0건 재현. FX FutureTask가 assertion을 ExecutionException으로 전달 |
| 최종 `.\mvnw.cmd -B -ntp clean verify` | 120 | 0 | 0 | 9 | 총 129, JAR 빌드 성공, 종료 코드 0 |
| 최종 `.\mvnw.cmd -B -ntp -Pui-smoke verify` | 129 | 0 | 0 | 0 | 기존 기능·새 회귀·분리한 UI 두 클래스 모두 통과, 종료 코드 0 |

팀룸/날짜별 조회의 취소 이력·스냅샷·잘못된 참조와 주입 시계 날짜에 대한 Service 테스트 2개,
다른 회원 예약 표시와 화면 날짜 기준에 대한 UI 테스트 2개를 추가했습니다. 기존 테스트는 삭제하지 않고 소유 위치를 분리했습니다.
중간 실행에서 새 테스트 지원의 deprecated CloseableResource 경고가 나서 같은 JUnit 5.13.4의 AutoCloseable로 수정했습니다.
최종 빌드에는 이 새 경고가 없고 기존 JavaFX unnamed module 경고만 남습니다.
일반 XML은 target/reports-normal/, UI 포함 XML은 target/surefire-reports/에 있습니다.

남은 업무: 도서·회원·대출 Service 및 GUI 업무는 기존 TODO입니다. 추가 수정 정책도 후속 구현 계약입니다.
개인 기여도는 실제 팀원 PR로 확인해야 하며 IntelliJ/다른 DPI·해상도 수동 점검은 별도로 남습니다.
commit/push/merge와 원격 갱신은 수행하지 않았습니다.

## 11. 2026-11-08 — 최종 TODO 베이스 정비

### 목적 변경과 안전 조치

사용자의 새 명시적 요청에 따라 이전 '팀룸 완성본 유지' 방침을 종료하고,
네 핵심 기능 모두 학생이 업무 Service·GUI를 직접 구현하는 최종 TODO 베이스로 맞췄습니다.
이번 목표는 완성 프로그램이 아닙니다. 과거 7~10번 기록은 당시 결과이며 현행 기능 상태로 해석하지 않습니다.

- 시작 브랜치: develop. HEAD: 19c42b0396b0e67b2db182f2dde47538583ac9cf.
- 미커밋/미추적 소스와 문서가 있었으므로 커밋·브랜치 생성·reset·stash·push·merge를 하지 않았습니다.
- 수정 전 소스 65개를 저장소 밖 비공개 백업의 `todo-base-20261108-125001/working-tree`에 복사했습니다.
- 같은 백업 폴더에 inventory.json(SHA256), git-status-before.txt, git-origin-state.txt,
  tracked-before.patch, staged-before.patch, RESTORE.txt를 저장했습니다. 65개 파일 모두 원본/복사본 해시가 일치했습니다.
- .git과 target/캐시는 복사하지 않았습니다. 미추적 파일도 working-tree에 보존했으므로 Git 패치만으로 누락되는 완성본이 없습니다.
- 복구는 먼저 최신 작업을 별도 보호한 뒤 필요한 파일만 상대 경로에 맞춰 복사합니다. 이후 작업을 통째로 덮어쓰는 자동 복구는 하지 않습니다.
- 최종 차이는 같은 백업 폴더의 changes-after.json 및 todo-base 스냅샷으로 비교할 수 있습니다.

### 수정 전후 구조와 유지 사항

수정 전은 도서/회원/대출 업무 TODO + 팀룸 업무/GUI 완성 구조였습니다.
수정 후도 동일한 model/repository/service/controller/FXML 계층과 4개 메뉴를 사용하지만,
네 Service의 핵심 업무 및 GUI 연결이 모두 TODO입니다. 화면 로딩·공유 저장소·기본 목록은 실행 가능합니다.

- 유지: 모든 Model, Member 상속 계층/정책, Repository 인터페이스·InMemory 구현,
  ApplicationContext·ViewLoader·MainController·main.fxml, 공통 유효성 도구, JavaFX 실행 진입점.
- 유지: StudyRoom.withUpdatedInfo, RoomReservation.cancel/overlaps의 모델 동작·불변식.
  이 기능 제공과 Service의 참조/운영 시간/인원/중복 정책 적용을 구분합니다.
- RoomReservationService 공개 생성자/API의 시그니처를 유지했습니다.
  getAllRooms/getAllReservations/getRoomReservations/getToday는 기본 조회로 남겼습니다.
- TODO 7개: registerRoom, updateRoom, getMemberReservations, isAvailable,
  getAvailableStartTimes, reserveRoom, cancelReservation. 모두 UnsupportedOperationException이며 저장소를 변경하지 않습니다.
- RoomReservationController는 열·목록·기본 날짜·24개 비활성 카드만 표시합니다.
  등록/수정·가능 시간·예약/취소·회원별/전체 내역·초기화/복사 이벤트는 미구현 안내만 합니다.
  입력 변환·Service 연결·비즈니스 예외 처리·선택/목록 갱신은 팀원 C TODO입니다.
- 09:00~21:00, 30분 단위, 30~180분, 인접 허용과 기존 정책을 코드 주석/DEVELOPMENT에 보존했습니다.
  이전 Service 정책 검증/업무 구현을 베이스 소스에 남겨 두지 않았습니다.
- DevelopmentData.addRooms는 다른 기능의 fixture처럼 Repository에 직접 저장합니다. TODO 업무를 앱 시작 때 호출하지 않습니다.
- LoanService TODO는 Member.canBorrow/getLoanDays의 실제 다형적 업무 적용과 학생/교직원 검증을 명시합니다.
- Maven은 태그 제외 속성·implementation-tests 프로필만 추가했습니다. Java 21/JavaFX 21.0.13/
  Maven Wrapper 3.9.16/JUnit 5.13.4와 의존성/플러그인 버전은 유지했습니다.

### 테스트 보존·분리

- 기존 테스트는 삭제하지 않았습니다. RoomReservationServiceTest(40), RoomReservationIntegrationTest(2),
  RoomUiTest(7)의 49개 인수 사례를 implementation 태그로 기본 선택에서 제외했습니다.
- 이 세 파일의 기존 assertion 행 76/10/104줄이 백업과 같음을 비교했습니다.
  Service 테스트의 준비 데이터는 Repository에 직접 넣도록 바꿔 TODO 등록에 의한 생성자 실패를 피했습니다.
- 미래 완성 프로필은 implementation을 활성화하고, 완성과 모순되는 todo-contract 검증을 제외합니다.
- 기존 도서/회원/대출 미구현 테스트에는 todo-contract 태그만 붙이고 검증 조건은 유지했습니다.
- 새 RoomReservationServiceContractTest 2개: 공유 읽기·Clock/스냅샷 + 업무 TODO 예외/무변경.
- 새 RoomBaseUiTest 2개: 주입 목록 표시 + TODO 버튼 9개의 안내/무변경. 후자는 todo-contract입니다.
- 소스 전체는 19개 테스트 클래스/133개 사례, 기본 선택 84개 + 별도 미래 선택 49개입니다.
  태그 제외는 JUnit의 조건부 건너뜀 수에 합산하지 않습니다.
- 기본 UI 선택은 UiSmokeTest 2개 + RoomBaseUiTest 2개입니다. 기능 UI와 공통 JavaFX 수명 관리는 이미 분리돼 있습니다.
- 전체 기능 개발 후 `-Pimplementation-tests,ui-smoke clean verify`를 사용합니다.
  도서/회원/대출의 업무 테스트도 각 담당자가 작성해야 하며 팀룸 인수 검증만으로 모든 기능 완성을 주장하지 않습니다.

### 실제 실행 결과

| 실행 | 통과 | 실패 | 오류 | 조건부 건너뜀 | 태그 제외/범위 |
| --- | --- | --- | --- | --- | --- |
| 최종 `.\mvnw.cmd -B -ntp clean verify` | 80 | 0 | 0 | 4 | 기본 선택 84, 미래 49 제외. 컴파일/JAR 성공, 종료 코드 0 |
| 최종 `.\mvnw.cmd -B -ntp -Pui-smoke verify` | 84 | 0 | 0 | 0 | 현재 베이스 검증 전부 성공, 미래 49 제외. 종료 코드 0 |
| `-Pimplementation-tests -Dtest=RoomReservationServiceTest#savesValidReservationAndGeneratesUniqueIds test` | 0 | 0 | 1 | 0 | 미래 사례 1개만 선택. reserveRoom의 UOE로 의도된 실패, 종료 코드 1 |
| `.\mvnw.cmd -B -ntp -Pdev javafx:run` | 해당 없음 | 0 | 0 | 해당 없음 | 개발 샘플 제목 창 표시 확인, 이번 실행 창만 닫은 뒤 BUILD SUCCESS/종료 코드 0 |

미래 사례 49개 전부를 이번 TODO 코드에서 실행한 것은 아닙니다. 선택한 1개로 활성화 경로와 미완성 실패를 확인했습니다.
다른 미래 사례는 현재 통과했다고 주장하지 않습니다. 이 1개의 XML은 백업 폴더 validation-future-probe/에 보관했습니다.
일반 결과는 target/reports-normal/, 기본 UI 포함 결과는 target/surefire-reports/에 있습니다.
모든 UI 메뉴 접근·기본 데이터 표시·팀룸 골격·미구현 버튼 무변경은 실제 JavaFX UI 테스트로 확인했습니다.
개발 앱 직접 실행은 시작 창과 정상 종료를 확인했으며, 직접 모든 메뉴를 클릭했다고 주장하지 않습니다.
IntelliJ 자체 조작·다른 DPI/해상도 점검은 수행하지 않았습니다.
기존 JavaFX unnamed module 경고는 남지만 UI 검증은 통과합니다.

### 변경 파일과 담당 범위

- 운영 코드: RoomReservationService.java, RoomReservationController.java, config/DevelopmentData.java,
  fxml/room.fxml, LoanService.java(TODO 명세 주석).
- 빌드/태그: pom.xml, BookServiceTest.java, MemberServiceTest.java, LoanServiceTest.java,
  RoomReservationServiceTest.java, RoomReservationIntegrationTest.java, RoomUiTest.java.
- 신규 테스트: RoomReservationServiceContractTest.java, RoomBaseUiTest.java.
- 문서: README.md, DEVELOPMENT.md, CODE_GUIDE.md, AI_USAGE.md.
- 공통 Model/Repository·주입/메뉴·Wrapper·기존 MemberPolymorphismTest 22개 보호 파일은 원본 해시와 동일합니다.

팀장은 대출 기능과 전체 통합을 별도 담당하고 A/B/C는 각각 도서/회원/팀룸의 Service·GUI·테스트를 직접 완성합니다.
기능별 클래스·공통 파일 소유·PR 기준·완료 조건·11~15주차 일정은 DEVELOPMENT에 명시했습니다.
계획 추정은 팀장 기능 12~16시간 + 통합 8~12시간, A/B 각각 20~25시간, C 22~27시간입니다.
이는 동등 점수 보장이 아닌 초기 추정이며 11주차 말 실제 PR/소요 시간을 보고 조정합니다.
팀장에게 부가 기능을 더하지 않고 담당자가 자기 기능 결함·GUI 테스트를 책임집니다.

### 최종 판단과 남은 사항

현재 프로젝트는 네 학생이 핵심 기능을 직접 구현할 수 있는 실행 가능한 TODO 베이스입니다.
캡슐화·상속·Repository 추상화·회원 정책의 다형적 모델 설계는 유지했습니다.
업무 수준 다형성은 LoanService 구현에서 완성해야 하며 현재 구현됐다고 평가하지 않습니다.
기본 검증 성공은 완성된 도서관 프로그램이라는 뜻이 아닙니다. 저장은 메모리이며 인증/병렬 예약/영속화는 범위 밖입니다.
미래 인수 테스트는 C에게 제공된 기준이며 본인의 구현/추가 검증과 다른 담당자의 신규 업무 테스트가 필요합니다.
Git 브랜치/HEAD/인덱스를 변경하지 않았고 기존 사용자 변경을 임의로 커밋하지 않았습니다.
다음 단계는 팀장이 로컬 변경/차이를 검토해 베이스 공유 여부를 결정하고, 각자 기능 브랜치·develop 대상 PR로 개발하는 것입니다.

최종 정적 검사: pom.xml/FXML 5개 XML 파싱·스타일 참조·Markdown 로컬 링크 16개·git diff --check 통과.
팀룸 Service 공개 생성자/메서드 13개 시그니처도 수정 전과 일치했습니다. 이번 작업 차이는 16개 수정·2개 추가·삭제 0입니다.

## 12. 2026-11-08 — 팀장 전용 검증 자료 외부 분리·기능별 실행 정리

### 실제 보관·분리

사용자의 후속 요청에 따라 팀룸 상세 완성 검증을 공유 베이스에서 분리했습니다.
기존 Model/Repository/TODO 계약·공통 UI 테스트는 보존했으며 업무 로직은 구현하지 않았습니다.

| 공유 소스에서 외부로 분리한 파일 | 보존 사례 |
| --- | --- |
| src/test/java/com/library/RoomReservationServiceTest.java | 40 |
| src/test/java/com/library/RoomReservationIntegrationTest.java | 2 |
| src/test/java/com/library/RoomUiTest.java | 7 |

세 파일은 삭제 전에 프로젝트 밖 팀장 전용 로컬 보관소에 복사하고 SHA256을 대조했습니다.
분리 직전 전체 소스 67개도 별도 스냅샷으로 저장했습니다. 보관소의 실제 경로는 팀장에게 최종 보고하고 공유 문서에는 상세 경로를 남기지 않습니다.
원본 테스트 내용은 편집하지 않았고 manifest·복구/검증 안내를 보관소에 함께 저장했습니다.
새 보관소는 ACL 상속을 차단하고 현재 Windows mille 계정과 SYSTEM만 허용함을 확인했습니다.
이는 로컬 DACL 제한이며 관리자 권한·시스템 백업·외부 동기화까지 차단하는 보장은 아닙니다.

기존 완성 코드 백업은 저장소 밖 비공개 백업의 `todo-base-20261108-125001/working-tree`에 실제 존재합니다.
inventory의 65개 SHA256이 일치했고 완성 RoomReservationService/Controller/room.fxml도 확인했습니다.
이전 백업의 파일과 권한은 변경하지 않았습니다. 다만 CodexSandboxUsers 그룹에 읽기 권한이 있어
**모든 과거 사본까지 엄격히 비공개라고 보장할 수 없습니다.** 새 보관소의 접근 제한과 구분합니다.

세 테스트는 src/test에서 분리했고 clean verify로 이전 target/test-classes 산출물도 제거했습니다.
공유 소스는 이제 16개 테스트 클래스/84개 사례입니다. 이전 기본 실행도 49개를 태그 제외했으므로 활성 검증 84개는 줄지 않았습니다.
이 49개는 현재 공유 소스의 성공/실패/건너뜀/태그 제외 개수에 포함하지 않습니다.
.gitignore에는 /leader-tests/와 /.leader-private/를 예방적으로 추가했습니다. 실제 보관 위치는 프로젝트 밖이며 공유 src/test에 복원하지 않습니다.

### Git 이력 확인 범위

- 시작/종료 로컬 develop HEAD: 19c42b0396b0e67b2db182f2dde47538583ac9cf. 기존 미커밋 변경을 유지했습니다.
- 세 파일은 로컬 인덱스에서 추적되지 않았으며 도달 가능한 전체 refs 및 reflog의 해당 경로 이력에서 발견되지 않았습니다.
- 저장소는 shallow 사본이 아닙니다. ls-remote로 확인한 원격 heads는 main/develop이고 tags는 없었습니다.
- 조회 시점 원격 develop은 002918326066576ff83c76ab33db6a632ab1c6ab으로 로컬보다 앞서 있었습니다.
  해당 객체만 --no-tags --no-write-fetch-head로 받아 이력을 검사했고 브랜치/원격 추적 참조를 갱신하거나 pull/merge하지 않았습니다.
- 원격 최신 main/develop의 해당 경로 이력과 최신 트리에도 세 파일은 없었습니다.
- 따라서 확인한 공유 heads/로컬 도달 가능 이력에는 해당 테스트가 남아 있지 않았습니다.
  삭제된 원격 ref·다른 fork/PR·서버 캐시·도달 불가능 객체까지 전부 없다고 단정하지 않습니다.
- commit·push·강제 push·이력 재작성은 하지 않았습니다. 새 베이스를 원격에 게시한 작업도 아닙니다.

### 설정·명칭·문서 변경

- implementation-tests의 일괄 활성화 프로필을 제거하고 추가 기능 프로필은 만들지 않았습니다.
- 기존 excluded.test.tags 속성과 Surefire 설정은 향후 태그 사용을 위해 유지하되 현재 공유 implementation 태그 테스트는 없습니다.
- 기능별로 -Dtest에 자신의 클래스만 지정합니다. 추후 implementation 태그를 사용한 자기 완성 테스트는
  명시적 -Dtest 범위 + -Dexcluded.test.tags=todo-contract로 실행할 수 있습니다. 다른 기능을 자동 활성화하지 않습니다.
- README에 현재 실행 가능한 도서/회원/대출/팀룸 명령과 GUI 선택 방법을 작성했습니다.
- LoanService, LoanController, MemberServiceTest는 팀장 명칭 주석만 변경했습니다.
  AI_USAGE 과거 기록의 역할 단어도 팀장으로 정규화하고 실제 활동·날짜·테스트 결과는 유지했습니다.
- 나머지 운영 코드·FXML·Model/Repository·TODO 구조·공통 테스트는 분리 직전 스냅샷과 바이트가 같음을 비교했습니다.
- 수정 파일: .gitignore, pom.xml, README.md, docs/DEVELOPMENT.md, docs/CODE_GUIDE.md, docs/AI_USAGE.md,
  src/main/java/com/library/service/LoanService.java, src/main/java/com/library/controller/LoanController.java,
  src/test/java/com/library/MemberServiceTest.java. 외부 분리 3개 파일은 위 표와 같습니다.
- Java/JavaFX/Maven/JUnit·의존성/플러그인 버전은 유지했습니다.

### 직접 실행한 검증

| 검증 | 통과 | 실패 | 오류 | 건너뜀 |
| --- | --- | --- | --- | --- |
| clean verify (전체 기본/JAR) | 80 | 0 | 0 | 4 |
| -Pui-smoke verify (전체 기본/UI/JAR) | 84 | 0 | 0 | 0 |
| -Dtest=BookServiceTest | 2 | 0 | 0 | 0 |
| -Dtest=MemberServiceTest,MemberTest,MemberPolymorphismTest | 25 | 0 | 0 | 0 |
| -Dtest=LoanServiceTest,LoanTest,LoanQueriesTest | 18 | 0 | 0 | 0 |
| -Dtest=RoomReservationModelTest,RoomReservationRepositoryTest,RoomReservationServiceContractTest | 7 | 0 | 0 | 0 |

모든 명령은 Maven Wrapper로 test 또는 verify 단계를 실제 실행했고 종료 코드 0이었습니다.
정확한 명령은 README에 있습니다. 일반/XML은 target/reports-normal/, 최종 UI는 target/surefire-reports/,
기능별 선택 결과는 target/reports-feature-book/member/loan/room/에 나눠 보관했습니다.
실제 JavaFX UI 테스트가 창·네 메뉴·기본 목록·TODO 안내/무변경을 확인했습니다.
이번에는 별도 javafx:run 시연·IntelliJ 조작·다른 DPI 검증을 반복하지 않았습니다.
분리한 49개는 이번 TODO 상태에서 실행하거나 통과했다고 주장하지 않습니다.

남은 사항: 기존 외부 완성본 백업의 넓은 읽기 권한은 그대로입니다. 새 보관소의 제한을 모든 사본에 일반화하지 않습니다.
실제 업무·GUI·업무 테스트는 네 담당자가 직접 구현하고 팀장은 외부 검증 작업 사본으로 통합을 점검해야 합니다.
원격 develop의 문서 변경은 현재 작업에 병합하지 않았으므로 게시 전 미커밋 변경을 보호한 상태에서 비교·통합이 필요합니다.

최종 정적 검증: XML 6개·스타일 참조·문서 로컬 링크 16개·git diff --check 통과. 이번 작업 차이는 9개 수정·3개 외부 분리입니다.

## 원격 이력. 2026-11-05 — 온보딩 가이드 추가와 문서 일관성 정리

- 도구/기록자: 커밋 f626d82·297fc4d의 INTELLIJ_GITHUB_GUIDE 추가·보완 작성 도구는 이 기록에서 확인하지 못했습니다. 이후 문서 점검·수정은 Claude Code(Claude Opus 5.5)입니다.
- 사용자 요청: 전체 md 점검 후 발견 사항 전부 수정, 역할명 "프로젝트 관리자"를 "팀장"으로 변경.
- 역할명: README·DEVELOPMENT·CODE_GUIDE·INTELLIJ_GITHUB_GUIDE·이 문서의 현재 안내를 팀장·팀원 A·팀원 B로 통일했습니다. 3절 표의 "프로젝트 관리자·팀원 A·팀원 B로 통일"은 당시 결정 기록이므로 그대로 둡니다.
- README: 개인 PC 절대 경로를 제거하고 각자 Clone한 루트 기준으로 안내했습니다. macOS/Linux 명령을 별도 절로 분리하고 -Pdev 예시를 추가했습니다.
- CODE_GUIDE: 파일 구조의 docs 목록에 INTELLIJ_GITHUB_GUIDE.md를 추가했습니다.
- DEVELOPMENT: 브랜치 생성 직후 Push하던 예시를 첫 Commit 후 Push로 바꿔 시작 가이드 7.3절과 맞췄습니다.
- INTELLIJ_GITHUB_GUIDE: 11.1의 초대 수락 조건을 2.4절과 맞추고 11.3의 중복 항목을 쓰기 권한 확인으로 정리했습니다.
- Java 소스 주석의 "프로젝트 관리자" 표기(LoanService·LoanController·UiSmokeTest·MemberServiceTest)도 사용자 추가 요청에 따라 "팀장"으로 바꿨습니다. 주석만 변경했고 코드 동작은 바뀌지 않습니다.
- 실제 검증: 로컬 Markdown 링크 존재 확인, git diff --check, `.\mvnw.cmd -B -ntp clean verify`. 사람 검토 완료를 뜻하지 않습니다.

## 13. 2026-11-08 — 원격 develop 통합·백업 보호·게시 전 검증

### 요청과 보호

사용자가 미커밋 작업을 보호한 원격 통합, 지정 검증 두 개, 정상 통과 시 develop Commit·일반 Push를 명시적으로 요청했습니다.
이번 작업은 팀원의 일반 기능 브랜치/PR 규칙을 바꾼 것이 아니라 팀장에게 승인된 베이스 통합 작업입니다.

- 시작 HEAD는 19c42b0396b0e67b2db182f2dde47538583ac9cf, 브랜치는 develop이었습니다.
- 추적/미추적 소스 64개와 ignored 개인 파일 5개(target 제외)를 외부 비공개 폴더에 복사하고 SHA256을 검증했습니다.
  작업 트리/인덱스 패치, 변경 목록, HEAD와 ACL 변경 전 자료도 함께 보존했습니다. 실제 경로는 팀장에게 별도 보고합니다.
- git fetch origin 결과 origin/develop은 002918326066576ff83c76ab33db6a632ab1c6ab으로 정확히 4개 커밋 앞섰습니다.
- 미추적 파일을 포함한 stash를 만들고 원격을 --ff-only로 반영한 뒤 stash apply로 로컬 코드를 복구했습니다.
  새 백업과 stash를 검증/게시가 끝나기 전까지 보관합니다. 개인 ignored 파일은 게시 대상이 아닙니다.

### 충돌 분석과 통합

충돌은 README, AI_USAGE, CODE_GUIDE, DEVELOPMENT, LoanService, UiSmokeTest의 6개 파일에 발생했습니다.
예상한 문서/주석/공통 테스트 범위였으며 양쪽 의도를 다음처럼 결합했습니다.

- README는 원격의 Clone 루트 기준 안내·온보딩 링크·macOS/Linux 구분과 로컬 4인 TODO 설명·기능별 테스트를 함께 유지했습니다.
- 원격의 INTELLIJ_GITHUB_GUIDE.md를 보존하고 팀원 C·팀룸 샘플·현재 UI 4개를 반영했습니다.
  IntelliJ 설정은 상세 가이드로 모으고 README에는 해당 절 링크를 남겼습니다. 로컬의 Maven 실행 구성·Launcher/--dev 안내도 상세 가이드에 보존했습니다.
- DEVELOPMENT는 4인 역할·공통 파일 소유·TODO 정책·테스트 분리를 유지했습니다.
  원격의 '브랜치 생성 → 첫 Commit → Push → PR' 순서를 반영했습니다.
- CODE_GUIDE는 신규 팀룸 파일/기본 테스트와 원격 온보딩 문서 목록을 모두 유지했습니다.
- 양쪽 AI 활용 기록을 삭제하지 않았습니다. 같은 5절 번호가 겹친 원격의 온보딩 작성 이력은 '원격 이력' 절로 별도 보존했습니다.
- MainApp은 원격처럼 main 메서드를 두지 않고 Launcher를 유일한 일반 main 진입점으로 사용합니다.
  로컬의 새 프로젝트명과 개발 샘플·공유 Context 구성은 유지했습니다.
- LoanService에 'bookId별 미반납 Loan은 하나' 규칙을 복원하고, Member.canBorrow/getLoanDays 및 별도 통합 업무 명세를 함께 유지했습니다.
- LoanController/MemberServiceTest의 원격 역할명 정규화를 유지했고 UiSmokeTest는 로컬의 공통 JavaFX 지원과 4개 메뉴 검증을 보존했습니다.
- 팀룸 Java/FXML/CSS/Model·Repository·기본 계약 테스트/공통 UI 지원 13개 신규 파일을 게시 대상에 포함했습니다.
  팀장 전용 완성 인수 테스트 3개(49사례), 이전 완성본, 백업/캐시/개인 IDE 설정은 포함하지 않습니다.
- 업무 Service는 계속 TODO이며 새로운 완성 업무를 추가하지 않았습니다. 버전·의존성·Wrapper도 유지했습니다.

### 백업 접근 권한

이전 12절에서 남겼던 넓은 백업 읽기 권한을 이번 명시적 보호 요청에 따라 정리했습니다.
기존 백업 루트와 팀장 로컬 보관 루트의 406개 파일/폴더를 검사해 현재 계정과 SYSTEM만 허용하는 DACL로 제한했습니다.
기존 완성본 65개와 팀장 전용 테스트 3개의 내용 해시는 유지됐고 삭제하지 않았습니다.
초기 Set-Acl은 SeSecurityPrivilege 요구 오류가 나서, 소유자/SACL을 재기록하지 않는 DACL 전용 방식으로 처리하고 전체를 재검증했습니다.
이 조치는 로컬 접근 제어이며 관리자 권한 획득·시스템 백업·다른 위치의 미확인 사본까지 차단하는 보장은 아닙니다.

### 직접 실행한 최종 검증

| 명령 | 통과 | 실패 | 오류 | 건너뜀 | 결과 |
| --- | --- | --- | --- | --- | --- |
| .\mvnw.cmd -B clean verify | 80 | 0 | 0 | 4 | 컴파일·JAR 성공, 종료 코드 0 |
| .\mvnw.cmd -B -Pui-smoke verify | 84 | 0 | 0 | 0 | 실제 창·4개 메뉴·목록·TODO 무변경 성공, 종료 코드 0 |
| .\mvnw.cmd -B -Pdev javafx:run | 해당 없음 | 0 | 0 | 해당 없음 | Launcher 경로로 새 개발 샘플 제목 창 확인·이번 실행 창만 닫은 뒤 BUILD SUCCESS, 종료 코드 0 |

일반 XML은 target/reports-normal/, UI 포함 XML은 target/surefire-reports/에 있습니다. 미래 49개는 공유 소스에 없으며 실행하지 않았습니다.
기존 JavaFX unnamed module 경고는 있고 두 검증은 통과했습니다. IntelliJ를 직접 조작하거나 다른 DPI를 점검한 것은 아닙니다.

### Commit·Push 기록 범위

이 본문은 게시 직전의 실제 통합·검증 기록입니다. 원격 변경 여부를 다시 확인하고 일반 Commit·Push를 수행하도록 요청받았습니다.
Git 작성자 설정이 없으므로 최근 원격/로컬 커밋과 동일한 작성자를 이번 커밋 명령에만 지정하며 전역 설정은 바꾸지 않습니다.
실제 커밋 해시·게시 성공 여부·최종 Git 상태는 Git 로그/원격 develop 참조와 최종 응답으로 확인합니다.
새 원격 변경 또는 일반 Push 거부가 있으면 강제 Push/이력 재작성 없이 중지하고 보고합니다.

게시 전 정적 검증: XML 6개·로컬 링크 69개·문서 앵커 32개·git diff --cached --check 통과.
인덱스 65개 파일에 신규 팀룸/공통 지원 13개를 포함했고, 팀장 전용 테스트·백업·빌드 산출물은 제외했음을 확인했습니다.

## 14. 2026-12-02 — 대출·반납 완성과 OOP·SOLID 역할 분리

- 도구/기록자: OpenAI Codex. 사용자는 남은 미구현 부분을 OOP·SOLID 원칙에 맞게 완성하도록 요청했다.
- 시작 코드: develop의 decddaf. 원격과 동일하며 작업 트리는 깨끗했다.
- LoanService의 borrowBook/returnBook 미구현 예외를 실제 업무로 교체했다.
  도서·회원 존재, 소장본별 미반납 중복, 회원 한도를 확인한 뒤 UUID·예정일을 포함한 Loan을 저장한다.
- 한도·기간은 Member.canBorrow/getLoanDays, 반납 날짜·재반납은 Loan.returnOn에 위임한다.
  객체 생성과 검증이 성공한 뒤 save하므로 거부된 요청은 기존 대출 기록을 변경하지 않는다.
- LoanQueries에 회원 미반납 권수 조회를 추가했다. 공유 Repository 인터페이스를 계속 사용한다.
- LoanController에 필수 입력·날짜, 대출·반납 핸들러, 선택 기록 ID와 성공 후 표 갱신을 연결했다.
  Clock을 주입할 수 있는 LoanService 생성자로 화면 기본 날짜를 테스트할 수 있다.
- 팀룸 Controller의 최대 기간 중복 검사를 제거하고 Service에 위임했다.
  정책 오류 문구도 Service 상수로 구성하고 UI 테스트에서 최대 기간 거부를 검증한다.
- 대출 화면과 팀룸·회원 화면의 오래된 미구현 문구, 모델·샘플·테스트의 오래된 주석을 정리했다.
- README·CODE_GUIDE·OOP_SOLID·UML을 현재 구현과 API에 맞췄다.
  DEVELOPMENT의 초기 담당·일정·계획은 역사 기록으로 보존하고 상단에 현재 계약을 추가했다.
- LoanServiceTest를 실제 정상·거부·무변경 테스트로 바꾸고 LoanQueriesTest·LoanUiTest를 추가/확장했다.
  두 회원 유형의 한도·기간, 같은 ISBN의 다른 소장본, 반납 후 재대출, 정보 수정 후 참조·정책 보존을 검증한다.
- 실제 실행: .\mvnw.cmd -Pui-smoke "-Dtest=LoanServiceTest,LoanQueriesTest,LoanUiTest" test
  — 20개 통과, 실패·오류·건너뜀 0.
- 실제 전체 실행: .\mvnw.cmd -Pui-smoke clean verify
  — 122개 통과, 실패·오류·건너뜀 0, JAR 생성 성공.
- 소스에는 업무 미구현 예외와 todo-contract 태그가 남아 있지 않다.
  과거 외부 인수 테스트는 복원하지 않았으며, 실제 IntelliJ 조작·별도 수동 시연을 완료했다고 주장하지 않는다.
- 파일/DB 저장·인증·회원 삭제·통계·연체료는 현재 범위 밖이다.
  팀룸 Controller의 추가 화면 책임 분리는 이후 확장 과제로 OOP_SOLID에 남겼다.

## 15. 2026-12-06 — 당시 구현·문서 대조와 제출 재현성 점검

- 도구/기록자: OpenAI Codex. 사용자는 앞선 안정성·선택 상태/슬롯·테스트·UI 일관성 개선 완료를 승인하고, 이번에는 문서화·검증·최종 재감사만 요청했다.
- 이 절은 최종 소스 커밋 생성 전의 개발 이력이다. 확정된 운영 코드 검증 기준은 상단의 `3548da0`을 따른다.
- 작업 전 프로젝트 파일 86개를 별도 경로에 복사하고 SHA-256, 누적 diff와 기존 보고서 해시를 보관했다. 이번에는 운영 Java·테스트·FXML·CSS·pom·Wrapper를 수정하지 않았다.
- 승인된 기존 구현에는 요청별 시각 스냅샷·회원 ID/검색어 strip·예정일 예외 변환, RoomTimeRangeSelection·RoomTimeSlotStatus·예약 목록 일괄 조회, coverage 프로필·저장소 대체성·도서/회원 UI 테스트, JDK 오류 기록·회원 폼 모드·저장 후 갱신 안내가 포함된다. 이는 이번 문서 작업에서 새로 개발한 것으로 기록하지 않는다.
- README와 docs 전체를 실제 소스에 대조했다. 현재 기능·API·null 계약·테스트/coverage 명령을 갱신하고, 온보딩의 사라진 핸들러·TODO 안내·절 번호·문서 앵커를 바로잡았다. DEVELOPMENT의 초기 계획과 이 문서의 이전 기록은 유지했다.
- UML은 ID만 저장한 논리적 참조와 Java 객체 의존을 구분하고, 선택 객체·슬롯 상태·실제 보유/생성/콜백 관계를 추가했다. 쉼표 포함 제네릭 표기의 Mermaid 제약도 설명했다.
- 이번 작업 시작 시 네 가지 클린 검증을 실제 실행했다. 기본/coverage 기본: 268개 중 219개 통과·49개 UI 메서드 조건부 스킵, UI/coverage UI: 323개 전부 통과. 실패·오류 0, 각 Maven 종료 코드 0.
- UI 포함 커버리지: Instruction 97.42%, Line 98.53%, Branch 92.49%, Method 99.29%, Class 96.77%. 기본 라인 41.78%·분기 57.37%와 혼합하지 않는다. Model·Repository·Service 라인/분기는 100%이지만 모든 입력·설계 원칙의 증명은 아니다.
- `.\mvnw.cmd javafx:run`과 `.\mvnw.cmd -Pdev javafx:run`을 각각 별도 실제 프로세스로 실행했다. 해당 자식 프로세스의 창 제목·표시를 확인하고 그 창에만 WM_CLOSE를 보내 정상 종료했다. 두 실행 모두 Maven 종료 코드 0이었다.
- 자동 UI 테스트의 실제 FXML/업무 흐름과 별도 프로세스의 기동/종료 확인을 구분한다. 사람의 수동 마우스 시연, IntelliJ 자체 조작, 다른 OS/화면 배율 검증을 수행했다고 기록하지 않는다.
- 당시 재현성 점검에서는 최종 제출을 위한 Git 작업을 수행하지 않았다. 최종 소스 식별·취득 방법은 README를 따른다.
- 이 자동 검증을 교수님의 공식 평가나 사람의 직접 코드 검토, 외부 독립 감사 결과로 대신하지 않는다.

## 16. 2026-12-07 — 독립 감사 후 승인된 최종 소규모 보완

- 도구/기록자: OpenAI Codex. 사용자는 Codex 자체 감사·Claude 독립 감사·교차 검증을 검토하고 F1 예약 정책 변경, F2 도서 연속 수정, F3 삭제 대상 일치, F9 선별 테스트 보완을 승인했다.
- 작업 전 86개 파일이 기존 전체 manifest와 일치했다. 기존 보고서·증거 5,184개 파일의 해시와 작업 전 전체 스냅샷을 보관했다. 동일성 확인과 이번 실제 테스트 실행을 구분했다.
- 수정 전 네 가지 클린 빌드를 실제 실행했다. 기본/coverage 기본은 268개 중 219개 통과·49개 조건부 스킵, UI/coverage UI는 323개 전부 통과했다.
- 새 정상 기대 회귀 26개를 먼저 실행해 문제를 재현했다. 최초 새 테스트 import 누락에 의한 컴파일 오류는 고친 뒤 재실행했으며, 수정 전 유효 실행은 5개 통과·13개 실패·8개 오류였다. UI assertion이 FX 실행 래퍼를 통과하며 오류로 집계된 사례를 실제 시스템 장애와 혼동하지 않는다.
- RoomReservationService는 취소 시 시작이 현재 스냅샷보다 뒤인지 확인하고, 정원 검사에서는 종료가 현재보다 뒤인 미취소 예약만 포함한다. 정확한 시작부터 취소 거부, 정확한 종료부터 정원 검사 제외. 회원/소유권/재취소의 기존 선행 검증과 이력 보존은 유지한다.
- BookController는 수정 성공 후 갱신 목록의 동일 ID 객체를 재선택·표시한다. 선택 ID와 입력 ID가 다른 삭제를 거부하고 미선택 직접 ID 삭제는 유지한다. 저장 완료와 갱신 실패를 나누는 오류 경계는 보존했다.
- 운영 변경은 위 두 클래스뿐이다. Member 상속·생성 switch·equals/hashCode 부재·LoanQueries·Context Clock 조립·ID 및 대출 날짜 계약·화면 구조·Maven 설정은 변경하지 않았다.
- 업무 결과 목록 assertion 31곳을 전체 상태·순서 비교로 보강했다. 명시적 원본/예외/불변 상태 객체/InMemory 자체 계약의 동일성 검증은 유지했다. 이미 기간 배열 검증으로 보장되는 파생 날짜 단언 2개와 조회 실측의 진단 출력 3개만 정리했다.
- 기존 323개 중 과거 예약 정책 시나리오 1개는 승인 정책에 맞춰 이름과 기대를 바꾸고 이력 무변경 검증을 보강했다. 기존 시나리오 삭제 없이 신규 27개를 추가했다. 수정 후 네 가지 클린 빌드: 기본/coverage 기본 294개 중 237개 통과·57개 UI 메서드 조건부 스킵, UI/coverage UI 350개 전부 통과. 실패·오류 0.
- UI 포함 JaCoCo 원시 카운터: Instruction 5341/5474(97.57%), Line 1289/1308(98.55%), Branch 352/379(92.88%), Method 284/286(99.30%), Class 30/31(96.77%). 운영 코드 삭제로 분모를 줄인 개선은 없으며 커버리지·테스트 개수가 품질 점수는 아니다.
- 일반·개발 모드를 각각 별도 실제 프로세스로 기동해 예상 창 표시를 확인하고 해당 프로세스 트리의 창에만 WM_CLOSE를 보내 정상 종료했다. 두 Maven 종료 코드는 0이었다. 사람의 수동 마우스/키보드 시연·다른 OS·DPI 검증은 수행했다고 기록하지 않는다.
- 문서의 현재 계약·수치만 갱신하고 DEVELOPMENT 초기 기록과 이 문서 1~15번 기록 본문, 과거 감사·실행 증거는 보존한다. 깨끗한 제출 후보의 파일 해시와 복사본 재현 결과는 최종 산출물의 실행 증거로 구분한다. 커밋·스테이징·푸시·머지·PR·원격 브랜치 변경은 수행하지 않는다.

## 17. 2026-12-07 — 최종 제출 문서 정리와 사용자 확인

- 사용 도구/기록자: OpenAI Codex. 운영 Java·FXML·CSS·기존/신규 테스트·빌드 파일은 수정하지 않는다. 이번 변경은 제출 문서와 `.gitignore`에 한정한다.
- 사용자가 최종 팀 정보, A-Class/Team12, 12월 9일 발표일, IntelliJ IDEA·Visual Studio Code, 제출 경로와 PDF 이름, README 필수 항목을 제공했다. 실명·학번·역할은 README 최종 표에 반영하고 기존 Git 작성자 표기는 바꾸지 않는다.
- **AI 활용 수준은 4단계로 확정했다.** 후보 검토 후 사용자가 ‘4단계로 확정’이라고 최종 확인했다. 교수님의 공식 정의에 따른 의미는 ‘바이브코딩 중심으로 프로그램 대부분 또는 전체 구현’이며 활용 비율 자체는 감점 대상이 아니다.
- 사용자가 **2026-12-07 개발 샘플 모드 수동 GUI 검증 완료**를 보고했다. 도서 수정·삭제 대상 불일치 거부, 회원 수정, 학생·교직원 대출 기간·중복 대출 거부·반납, 팀룸 시간 선택·예약·취소를 확인했고 해당 시나리오에서 이상 미발견이다. 이번 문서 정리에서 GUI를 다시 조작했다는 의미가 아니다. 16번 및 과거 보고서의 수동 미실행 표기는 당시 기록으로 보존한다.
- 이 절은 소스 커밋 생성 전 문서 정리 기록이다. 확정된 소스 버전은 상단의 `3548da0`이며 과거 브랜치·작업 상태로 최종 버전을 식별하지 않는다.
- 최종 검증 후보 매니페스트와 현재 파일 **88/88 SHA-256 일치**를 확인했다. 원본 ZIP·운영 소스·테스트·검증 증거는 보존한다. 제출용 문서 7개와 제외 규칙만 정리하고 파일 목록·코드 해시·제출 점검 문서 3개를 추가한다.
- 보존된 최종/깨끗한 복사본의 각 4종 빌드 결과와 JaCoCo 원시 XML을 재확인했다. UI 350개, 실패·오류·스킵 0, 라인 1289/1308(98.55%), 분기 352/379(92.88%)이다. 이번 작업에서는 Maven·자동 테스트·앱을 새로 실행하지 않는다.
- 과거 문서의 실제 사용자 절대 경로 2곳은 저장소 밖 백업의 상대 식별자로 비식별화했다. 내용과 판단 이력을 유지하며 비공개 원본은 수정하지 않는다. IntelliJ 예시의 개인 폴더 경로도 상대 경로로 바꾼다.
- 로컬 제외 규칙만 있던 비공개 자료에 공유 `.gitignore` 보호를 추가하고 IDE 확장 산출물도 제외한다. 테스트/코드 삭제·리팩터링·스테이징·커밋·푸시·머지·Fork·PR 생성은 수행하지 않는다.
- 당시 작성한 내부 제출 계획은 이후 독립 검수에 따라 공개 문서에서 제외하고 비공개로 보존했다. 최신 공개 파일 구성은 [제출 파일 목록](SUBMISSION_FILES.txt)을 따른다.

## 18. 2026-12-07 — 독립 제출 검수 후 문서 정정

- 도구/기록자: OpenAI Codex. 사용자 제공 공식 AI 수준 정의와 실제 도구별 역할을 반영했다. 4단계 확정과 AI 활용 비율 자체는 감점 대상이 아니라는 기준을 README와 이 문서에 통일했다.
- ChatGPT의 설계 검토·계획·프롬프트 구성, Codex의 구현·리팩터링·테스트·문서·교차 검증, Claude의 독립 감사·재검증·발표자료, Claude Code의 문서·제출 패키지 검수를 구분했다. 팀장·팀의 직접 설계 결정은 README 별도 표에 기록했다.
- 운영 코드 검증 기준을 `3548da0b94be1872d61d1d4430ca9123d6846797`, 최종 소스 브랜치를 `final/team12-submission`으로 명시했다. 취득 명령은 이 브랜치가 원격에 게시된 뒤 적용하는 조건으로 안내한다. 문서·발표자료 전용 후속 커밋은 검증 소스 해시를 바꾸지 않는다.
- 내부 제출 계획을 공개 문서에서 제외하고 원문을 비공개로 보존했다. 공개 상대 경로만 담은 파일 목록은 재현·누락 확인용으로 유지하며 실제 파일 구성을 반영했다. 공개 문서에는 내부 계획으로 가는 링크를 남기지 않았다.
- Claude Code의 별도 제출 검수 기록에서 기준 커밋 추출본의 네 가지 Maven 빌드 성공과 UI 포함 350개 통과를 확인했다. 이번 정정 작업에서는 운영 코드·테스트·리소스·빌드 파일을 수정하거나 빌드·앱을 새로 실행하지 않았다.
- 문서 정정 후 79개 기존 파일 해시, 기준 소스와의 코드 차이 없음, README 9항목, AI 기록·링크·공개 파일 목록과 문서 diff를 확인했다. 비공개 검증 원본과 기존 Git 이력은 보존한다. 이 기록은 교수님의 공식 점수나 팀원 전원의 직접 코드 검토 완료를 뜻하지 않는다.

# 도서관 도서 대출·반납 관리 시스템 (Library Management System)

객체지향프로그래밍(OOP)의 4대 핵심 원리(은닉성, 상속성, 다형성, 추상성)와 SOLID 설계 원칙을 실제 도메인 설계에 적용하여 구현한 콘솔 기반 도서관 대출·반납 관리 시스템입니다.

---

## 1. 프로젝트 개요

- 프로젝트명: 도서관 도서 대출·반납 관리 시스템 (Library Management System)
- 개발 목적
  - 데이터 중심의 절차적 코딩 방식에서 벗어나 객체 간의 협력과 책임 분리를 중심으로 한 객체지향 설계 구현
  - 새로운 회원 등급이나 연체료 정책이 추가되어도 기존 서비스 코드를 수정하지 않고 확장 가능한 구조(OCP, DIP 등 SOLID 원칙 준수) 설계
- 주요 기능
  - 도서 관리: 도서 등록, 삭제(대출 중 삭제 방지), 전체 조회, 다중 조건 검색(제목, 저자, ISBN, 카테고리, 통합 검색)
  - 회원 관리: 일반 및 프리미엄 등급별 회원 등록, 삭제(대출 중 삭제 방지), 전체 조회
  - 대출 및 반납 관리: 등급별 대출 한도 및 기간 차등 적용, 연체자 추가 대출 차단, 반납 처리 및 연체일 자동 산출
  - 연체료 정책 관리: 회원 등급별 연체료 정책(일반, 프리미엄 상한제) 전략 패턴 기반 자동 계산
  - 조회 기능: 회원별 대출 현황, 연체 목록(예상 연체료 포함), 전체 대출 기록 조회
  - 단위 테스트: 외부 라이브러리 없이 순수 Java로 구현한 테스트 실행기(TestRunner)를 통한 핵심 기능 및 경계값 검증

---

## 2. 팀 구성 및 역할 분담

| 이름 | 담당 역할 및 개발 참여 내역 |
| :--- | :--- |
| 이한울 | 팀장, 전체 아키텍처 설계 및 핵심 도메인·서비스·테스트 코드 구현 총괄 |
| 최소이 | GitHub 저장소 관리, 코드 통합 및 README.md 문서화 |
| 이윤서 | 최종 발표, GitHub 관리 및 시연·코드 검증 |
| 김채원 | UML·설계 구조 시각화 및 최종 발표 PPT 제작 |

- 개발 및 제출 방식: 팀원별 역할 분담 후 로컬 환경에서 개발·통합 및 테스트 검증을 완료했으며, 교수자 저장소 Fork 및 Pull Request 방식으로 최종 제출합니다.

---

## 3. 개발 환경

- 개발 언어: Java (JDK 17 이상 / JDK 21·26 호환)
- 개발 도구 (IDE): IntelliJ IDEA
- 사용 라이브러리: 없음 (Java Standard Edition 표준 API 및 순수 Java 자체 테스트 도구 활용)

---

## 4. 실제 프로젝트 폴더 구조 및 주요 클래스 설명

```text
├── README.md
├── docs/
│   ├── uml-class-diagram.png       # UML 클래스 다이어그램 이미지
│   └── uml-class-diagram.dot       # Graphviz UML 다이어그램 원본 파일
└── src/
    └── com/
        └── library/
            ├── Main.java                       # 애플리케이션 진입점 및 의존성 조립
            ├── config/
            │   └── DataInitializer.java        # 시연용 초기 도서(8권)·회원(3명)·대출(2건) 데이터 생성
            ├── domain/
            │   ├── Book.java                   # 도서 엔티티 (Loanable 구현, 상태 캡슐화)
            │   ├── BookStatus.java             # 도서 상태 Enum (대출 가능 / 대출 중)
            │   ├── Category.java               # 도서 카테고리 Enum (소설, 과학, 역사, IT, 기타)
            │   ├── Loan.java                   # 대출 기록 엔티티 (반납예정일 및 연체일 계산)
            │   ├── Loanable.java               # 대출 가능 대상 행위 정의 인터페이스
            │   ├── Member.java                 # 회원 추상 클래스 (등급별 규칙 추상화)
            │   ├── MemberGrade.java            # 회원 등급 Enum 및 다형성 객체 생성기(MemberCreator)
            │   ├── PremiumMember.java          # 프리미엄 회원 클래스 (최대 5권, 30일)
            │   └── RegularMember.java          # 일반 회원 클래스 (최대 3권, 14일)
            ├── exception/
            │   ├── LibraryException.java       # 시스템 커스텀 예외 최상위 부모 클래스
            │   ├── BookAlreadyBorrowedException.java
            │   ├── BookInUseException.java
            │   ├── BookNotFoundException.java
            │   ├── InvalidReturnException.java
            │   ├── LoanLimitExceededException.java
            │   ├── MemberNotFoundException.java
            │   └── OverdueMemberException.java
            ├── policy/
            │   ├── LateFeePolicy.java          # 연체료 계산 정책 함수형 인터페이스 (전략 패턴)
            │   ├── DefaultLateFeePolicy.java   # 일반 회원 연체료 정책 (일 100원)
            │   ├── PremiumLateFeePolicy.java   # 프리미엄 회원 연체료 정책 (일 50원, 상한 2,000원)
            │   └── LateFeePolicyFactory.java   # 등급별 연체료 정책 매핑 팩토리
            ├── repository/
            │   ├── Repository.java             # 제네릭 저장소 인터페이스 <T, ID>
            │   ├── InMemoryRepository.java     # Map 기반 제네릭 메모리 저장소 구현체
            │   ├── BookRepository.java         # 도서 저장소
            │   ├── MemberRepository.java       # 회원 저장소
            │   ├── LoanQueryRepository.java    # 대출 전용 조회 인터페이스 (DIP)
            │   └── LoanRepository.java         # 대출 저장소 구현체
            ├── service/
            │   ├── Searchable.java             # 키워드 검색 추상화 인터페이스
            │   ├── BookService.java            # 도서 등록·삭제·검색 비즈니스 로직
            │   ├── MemberService.java          # 회원 등록·삭제·조회 비즈니스 로직
            │   ├── LoanService.java            # 대출·반납 흐름 제어 및 연체료 산출 로직
            │   └── ReturnResult.java           # 반납 처리 결과 불변 레코드(record)
            ├── ui/
            │   ├── ConsoleUI.java              # 콘솔 메뉴 흐름 제어 및 예외 일괄 처리
            │   ├── InputHandler.java           # 사용자 입력 검증 및 재입력 처리
            │   └── OutputFormatter.java        # 한글 폭을 고려한 콘솔 표 형식 출력 담당
            └── test/
                ├── Assert.java                 # 단위 테스트 단언(Assertion) 유틸리티
                ├── TestRunner.java             # 전체 테스트 스위트 실행기 (main 실행 가능)
                ├── BookServiceTest.java        # 도서 서비스 기능 및 예외 테스트 (8개)
                ├── MemberServiceTest.java      # 회원 등급별 객체 생성 및 삭제 제약 테스트 (4개)
                ├── LoanServiceTest.java        # 대출·반납·한도·연체 차단 테스트 (9개)
                └── LateFeeTest.java            # 연체일 경계값 및 등급별 연체료 상한 테스트 (7개)

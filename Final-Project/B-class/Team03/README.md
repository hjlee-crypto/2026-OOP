# 프로젝트 개요

-----

## 프로젝트 명

-----

영상 플랫폼 시스템

## 개발 목적

-----

영상 플랫폼을 바탕으로 그 구조를 객체지향적으로 구현해보고자 함.
ECB 패턴을 적용하고 다양한 JAVA의 문법을 활용하여, 객체지향의 장점과 특징, 설계의 중요성에 대한 학습과 이해를 위함.

## 주요 기능

-----

1. 로그인/로그아웃/계정 생성/계정 삭제 등의 계정 상호작용
2. 영상 시청/정보 확인 등의 영상 상호작용
3. 채널, 채널 구독 등의 채널 상호작용
4. 로그 기록

# 역할 분담

-----

ECB 패턴을 바탕으로 각각 Entity, Control, Boundary로 역할을 나눔.

### Entity: 김진효

ECB 패턴에서 Entity 영역을 담당하였으며, 영상 플랫폼 시스템에서 사용되는 데이터의 구조와 객체 간의 관계를 설계하고 구현하였다. 사용자 계정, 영상, 채널, 구독 및 로그 등의 데이터를 객체 단위로 관리하고, Controller에서 필요한 데이터를 활용할 수 있도록 설계하였다.

- `Account`: 사용자 계정 및 구독 정보 관리
- `Video`: 영상 정보, 태그, 조회수 및 소속 채널 관리
- `Channel`: 채널 정보, 소유자 및 영상 목록 관리
- `Subscription`: 구독 사용자, 대상 채널 및 구독 시간 관리
- `Log`: 사용자 행동의 종류, 내용 및 발생 시간 기록

### Control: 허준민

ECB 패턴에서 Control 영역을 담당하였으며, Boundary <-> Entity 간의 데이터 통신과 연결을 처리하는 Control을 설계하고 구축했다. 캡슐화를 위해 Server을 통해 platform 객체를 생성하고 platform 객체를 통해 데이터를 주고 받을 수 있게끔 설계했다.
Control의 구조는 크게 아래 4개로 나눌 수 있다.

- `Server`: platform에 연결하기 위한 클래스
- `Platform`: Boundary에서 요청하는 작업을 FunctionManager에 분배하는 클래스
- `FunctionManager`: AccountManager, VideoManager과 같은 동작을 처리하는 클래스들의 집합
- `DataManager`: Entity와 Control을 연결하는 클래스

### Boundary (사용자 인터페이스): 현준환

ECB 패턴에서 Boundary 영역을 담당하였으며, 사용자와 Controller 사이의 상호작용을 처리하는 인터페이스를 구현하였다. Java 콘솔 환경을 기반으로 사용자 입력, 메뉴 이동, 기능 요청 및 실행 결과 출력을 담당하도록 설계하였다.

- 홈 화면 및 하위 메뉴 관리
- 로그인, 로그아웃, 계정 가입 및 계정 삭제
- 영상 검색 및 검색 결과 출력
- 영상 선택, 재생 요청 및 채널 이동
- 채널 정보 확인 및 구독
- 이전 화면으로 돌아가기
- 잘못된 사용자 입력 및 예외 상황 처리

# 개발 환경

-----

Java: Java 21.0.12

# 프로젝트 폴더 구조

-----

ECB패턴으로 크게 3개의 폴더 구조로 나뉩니다.

Entities / Controllers / Boundary

## Entities
- Account
- Channel
- Interfaces
- Log
- Subscription
- Video

## Controllers
- AccountManager
- ChannelManager
- VideoManager
- DataManager
- Platform
- Server

## Boundary
- Account
- ControllerAdapter
- Home
- Main
- Menu
- SearchResult
- UIController
- Video

# 실행 방법

-----

Boundary 패키지의 Main.java를 실행시킵니다.
실행에 필요한 초기 데이터는 실행 이후 자동으로 생성됩니다.

# OOP 적용 내용

-----

## Boundary (사용자 인터페이스)

### ① 캡슐화 (Encapsulation)

클래스 내부의 변수와 외부에서 직접 호출할 필요가 없는 메서드에 `private` 접근 제어자를 사용하였다. 또한 `final`을 활용하여 객체 참조가 임의로 변경되는 것을 방지하였다.

`SearchResult` 클래스에서는 검색 결과에 대한 데이터를 외부에서 직접 수정하지 못하도록 하고, Getter 메서드를 통해 필요한 정보만 가져올 수 있도록 설계하였다.

이를 통해 클래스 내부 데이터의 안정성을 확보하고 불필요한 외부 접근을 제한하였다.

### ② 상속 (Inheritance)

공통적인 사용자 입출력 기능을 `Menu` 추상 클래스에 정의하고, `Home`, `Account`, `Video` 클래스가 이를 상속받도록 구현하였다.

사용자 입력, 메뉴 선택, 잘못된 입력에 대한 안내 및 실행 결과 출력 등의 공통 기능을 재사용하여 코드의 중복을 줄이고 유지보수성을 향상시켰다.

### ③ 추상화 (Abstraction)

`Menu` 추상 클래스에 `showMenu()` 추상 메서드를 정의하여 각 화면이 공통적인 메뉴 실행 구조를 가지도록 설계하였다.

또한 `UiController` 인터페이스에 로그인, 회원가입, 영상 검색, 채널 구독 등의 기능 호출 규칙을 정의하였다. 실제 기능의 처리 과정은 Controller에 위임하여 Boundary가 내부 구현 방식에 의존하지 않도록 하였다.

### ④ 다형성 (Polymorphism)

`Home`, `Account`, `Video` 클래스에서 `showMenu()` 메서드를 오버라이딩하여 각 클래스의 목적에 맞는 메뉴를 출력하도록 구현하였다.

또한 `Home` 클래스에서 `Account`와 `Video` 객체를 부모 클래스인 `Menu` 타입으로 관리하고, `ControllerAdapter` 객체를 `UiController` 인터페이스 타입으로 사용하였다.

이를 통해 동일한 타입과 메서드를 사용하면서도 실제 객체에 따라 서로 다른 기능이 실행되도록 설계하였다.

## Controller

### 1. 패키지 구성

| 패키지 | 주요 클래스 / 인터페이스 | 역할 |
|---|---|---|
| `Controllers.Platform` | `CommonPlatform`, `MainPlatform` | Boundary가 사용하는 단일 진입점(퍼사드). 요청을 각 Manager에 위임 |
| `Controllers.Server` | `CommonServer`, `MainServer` | 서버 연결, 객체 생성 및 조립 |
| `Controllers.AccountManager` | `CommonAccountManager`, `OurAccountManager`, `GoogleAccountManager` | 로그인·로그아웃, 자체 계정 생성·삭제·비밀번호 변경 |
| `Controllers.VideoManager` | `CommonVideoManager`, `MainVideoManager` | 영상 검색·조회·재생·업로드 |
| `Controllers.ChannelManager` | `CommonChannelManager`, `MainChannelManager` | 채널 조회, 구독·구독 취소 |
| `Controllers.DataManager` | `CommonDataManager` 및 `Account`/`Video`/`Channel`/`Subscription`/`Log` DataManager | 메모리 데이터 저장·검색 |
| `Controllers` (인터페이스) | `AccountLoginable`, `AccountInteractable`, `VideoInteractable`, `ChannelInteractable`, `LogPrintable` | 역할별 기능 규약 |

---

### 2. OOP 4대 원칙 적용

#### 2.1 캡슐화 (Encapsulation)

- `MainPlatform`의 의존 객체 필드를 `private final`로 선언해 외부 변경을 막음
- 생성자에서 `Objects.requireNonNull`로 필수 의존 객체를 검증
- 비밀번호 해시·검증 메서드를 `OurAccountManager` 내부에 `private`으로 숨김
- `CommonDataManager.getData()`는 내부 리스트 대신 **복사본**을 반환해 원본 데이터를 보호
- 비밀번호 처리
    - `PBKDF2WithHmacSHA256` + 무작위 솔트로 해시 저장
    - `MessageDigest.isEqual()`로 고정 시간 비교
    - 사용 후 `clearPassword()`로 평문 비밀번호 제거

#### 2.2 추상화 (Abstraction)

- 역할별 인터페이스로 "무엇을 하는가"만 공개
    - `AccountLoginable`: 로그인·로그아웃
    - `AccountInteractable`: 자체 계정 생성·삭제·비밀번호 변경
    - `VideoInteractable`: 영상 검색·재생·업로드
    - `ChannelInteractable`: 채널 조회·구독
- `Common*` 추상 클래스로 Manager·Server·DataManager의 공통 구조를 정의
- `MainPlatform`이 퍼사드 역할을 맡아, Boundary는 내부 Manager 구조를 몰라도 기능을 사용할 수 있음

#### 2.3 상속 (Inheritance)

- `Common*` → `Main*` / `Our*` / `Google*` 구조로 공통 로직을 상위 클래스에 두고 하위 클래스에서 구체화

  ```
  CommonAccountManager ─┬─ OurAccountManager
                        └─ GoogleAccountManager
  CommonVideoManager ──── MainVideoManager
  CommonChannelManager ── MainChannelManager
  CommonDataManager<T> ─┬─ AccountDataManager / VideoDataManager / ChannelDataManager
                        └─ SubscriptionDataManager / LogDataManager
  CommonServer ────────── MainServer
  CommonPlatform ──────── MainPlatform
  ```
- 제네릭(`CommonDataManager<T>`, `CommonPlatform<A, V>`)으로 타입별 중복 코드를 줄임

#### 2.4 다형성 (Polymorphism)

- **오버라이딩**
    - `logIn()`, `isPlatformAccount()`: 계정 종류(자체 / Google)별로 다르게 구현
    - `LogPrintable.print()`: 클래스별 로그 출력 방식 재정의 가능
- **오버로딩**
    - `search(String keyword)`: 키워드 검색
    - `search(List<String> tags)`: 태그 검색
- **함수형 인터페이스 활용**
    - DataManager의 검색 메서드가 `Predicate<T>`를 받아 조건만 바꿔 재사용

---

### 3. SOLID 원칙 적용

| 원칙 | 적용 내용 |
|---|---|
| **SRP** (단일 책임) | Platform은 위임, Server는 연결, Manager는 계정·영상·채널 기능, DataManager는 저장으로 책임을 나눔 |
| **OCP** (개방-폐쇄) | `Common*` 추상 클래스와 `print()` 재정의 지점으로 새 구현체를 추가할 수 있는 구조 |
| **LSP** (리스코프 치환) | 하위 Manager들이 상위 클래스의 메서드 규약을 유지 |
| **ISP** (인터페이스 분리) | 로그인(`AccountLoginable`)과 계정 관리(`AccountInteractable`)를 분리해, 필요한 기능만 구현 |
| **DIP** (의존성 역전) | `MainPlatform`이 구체 클래스를 직접 생성하지 않고 생성자 주입으로 추상 타입을 받음 |

## Entity

### 1. OOP 4대 원칙 적용

#### 1.1 캡슐화 (Encapsulation)

각 Entity 클래스의 속성에 `private` 접근 제어자를 사용하여 외부에서 데이터에 직접 접근하거나 수정하는 것을 제한하였다. 또한 변경할 필요가 없는 속성에는 `final`을 사용하였다.

`Video` 클래스에서는 조회수를 외부에서 직접 변경하는 대신 지정된 메서드를 통해 관리하도록 하였으며, Getter 메서드를 통해 필요한 정보를 제공하도록 설계하였다.

이를 통해 데이터에 대한 불필요한 외부 접근을 제한하고 객체 내부 데이터의 안정성을 높이고자 하였다.

#### 1.2 상속 (Inheritance)

계정, 영상 및 로그의 공통적인 속성과 기능을 상위 클래스에 정의하고, 각 유형에 따라 하위 클래스를 구성하였다.

- `Account`: `OurAccount`, `GoogleAccount`
- `Video`: `NormalVideo`, `ShortsVideo`
- `Log`: `LoginLog`, `SearchLog`, `SubscriptionLog`

각 하위 클래스는 상위 클래스의 공통 속성과 기능을 상속받고, 유형에 따라 필요한 기능을 구현하도록 설계하였다.

이를 통해 동일한 속성과 메서드의 반복적인 작성을 줄이고 코드의 재사용성을 향상시켰다.

#### 1.3 추상화 (Abstraction)

`Account`, `Video`, `Log`를 추상 클래스로 구성하여 각 유형에서 공통적으로 사용하는 속성과 기능을 정의하였다.

또한 클래스 간 공통 기능의 규칙을 정의하기 위해 다음과 같은 인터페이스를 사용하였다.

- `Identifiable`: 객체의 고유 식별 정보 제공
- `Searchable`: 검색 기능에 필요한 공통 규칙 정의
- `Timestamped`: 시간 정보 제공

추상 클래스와 인터페이스를 통해 공통적인 기능과 세부 구현을 구분하고, 각 클래스의 역할에 필요한 기능을 구현하도록 설계하였다.

#### 1.4 다형성 (Polymorphism)

상위 클래스에서 정의한 메서드를 하위 클래스에서 오버라이딩하여 각 객체의 유형에 맞는 기능을 수행하도록 구현하였다.

또한 일반 영상과 쇼츠 영상을 `Video` 타입으로, 서로 다른 계정 유형을 `Account` 타입으로 관리할 수 있도록 설계하였다.

이를 통해 서로 다른 유형의 객체를 공통된 타입으로 처리할 수 있으며, 새로운 객체 유형을 추가할 때 기존 구조의 변경을 최소화할 수 있도록 하였다.

---

### 2. Entity 설계 구조

| Entity | 주요 역할 |
|---|---|
| `Account` | 사용자 계정 및 구독 정보 관리 |
| `Video` | 영상 정보, 태그, 조회수 및 소속 채널 관리 |
| `Channel` | 채널 정보, 소유자 및 영상 목록 관리 |
| `Subscription` | 구독 사용자, 대상 채널 및 구독 시간 관리 |
| `Log` | 사용자 행동의 종류, 내용 및 발생 시간 기록 |

#### 2.1 상속 구조

공통적인 속성과 기능을 상위 클래스에서 관리하고, 객체의 유형에 따른 세부 구현을 하위 클래스에서 담당하도록 구성하였다.

```text
Account
 ├── OurAccount
 └── GoogleAccount

Video
 ├── NormalVideo
 └── ShortsVideo

Log
 ├── LoginLog
 ├── SearchLog
 └── SubscriptionLog
```

#### 2.2 인터페이스 구조

여러 Entity에서 공통적으로 사용하는 기능을 인터페이스로 분리하였다.

- `Identifiable`: 객체 식별 정보 제공
- `Searchable`: 검색 관련 기능의 공통 규칙 정의
- `Timestamped`: 시간 정보 제공

이를 통해 각 Entity가 필요한 기능을 선택적으로 구현할 수 있도록 하였다.

---

### 3. 객체 간 연관 관계

초기에는 사용자 ID와 채널 ID 등의 식별 정보를 중심으로 객체 간의 관계를 구성하였으나, 이후 다른 Entity 객체를 직접 참조하는 방식으로 개선하였다.

| 참조하는 객체 | 참조 대상 | 역할 |
|---|---|---|
| `Account` | `Subscription` | 사용자의 구독 정보 관리 |
| `Subscription` | `Account`, `Channel` | 구독 사용자 및 대상 채널 참조 |
| `Channel` | `Account` | 채널 소유자 참조 |
| `Channel` | `Video` | 채널의 영상 목록 관리 |
| `Video` | `Channel` | 영상의 소속 채널 참조 |
| `Log` | `Account` | 행동을 수행한 사용자 참조 |

이를 통해 객체 간의 관계를 명확하게 표현하고, 식별 정보를 이용한 별도의 조회 과정 없이 연관된 객체의 데이터에 접근할 수 있도록 설계하였다.

# 객체지향 설계 개선 내용

------

### 1. 객체지향 설계 개선 내용

#### ① 클래스별 책임 분리

초기에는 하나의 사용자 인터페이스 클래스에서 계정 관리, 영상 검색 및 메뉴 관리를 처리하는 구조였으나, 각 기능의 책임을 명확하게 구분하기 위해 `Home`, `Account`, `Video` 클래스로 분리하였다.

이를 통해 특정 기능을 수정할 때 다른 기능에 미치는 영향을 줄이고 코드의 가독성과 유지보수성을 향상시켰다.

#### ② 공통 기능의 재사용

각 메뉴에서 반복적으로 사용되는 사용자 입력 및 출력 기능을 `Menu` 추상 클래스로 통합하였다. 하나의 `Scanner` 객체를 여러 메뉴에서 공유하도록 변경하여 불필요한 객체 생성과 코드 중복을 줄였다.

#### ③ Boundary와 Controller의 의존성 개선

`UiController` 인터페이스와 `ControllerAdapter` 클래스를 활용하여 사용자 인터페이스가 Controller의 구체적인 구현 클래스에 직접 의존하지 않도록 개선하였다.

Controller의 API가 변경되었을 때 기존 Controller와 Entity를 수정하는 대신 Boundary의 연결 부분을 수정하도록 설계하여 팀원 간 코드의 호환성을 유지하고 결합도를 낮추었다.

#### ④ ECB 패턴을 고려한 객체 생성 방식 개선

초기에는 `MainPlatform` 객체를 직접 생성하는 방식을 사용하였으나, ECB 패턴의 역할 분리를 고려하여 `MainServer`의 `connect()` 메서드와 `getConnectedPlatform()` 메서드를 통해 플랫폼 객체를 가져오는 방식으로 변경하였다.

이를 통해 Boundary에서 플랫폼의 생성 과정에 직접 관여하지 않도록 하고, Controller 내부의 객체 생성 책임을 유지하였다.

#### ⑤ 검색 결과 객체의 분리

검색 결과를 화면에 출력하기 위한 `SearchResult` 클래스를 별도로 구성하였다. 영상과 채널의 종류, 고유 ID, 제목 및 채널 정보를 관리하도록 설계하여 실제 Entity와 사용자 인터페이스의 데이터 표현을 분리하였다.

#### ⑥ 사용자 편의성 및 안정성 개선

메뉴별 돌아가기 기능, 잘못된 메뉴 입력 처리, 필수 입력값 검사, 계정 삭제 전 확인, 로그인 상태 확인 및 중복 구독 안내를 추가하였다.

또한 기능의 실행 결과를 `Status` 열거형으로 구분하여 성공, 실패, 로그인 필요 등의 상태에 따라 일관된 메시지를 출력하도록 개선하였다.

#### ⑦ Entity 클래스별 속성 및 기능 구체화

초기에는 영상 플랫폼의 목표 구현 기능을 바탕으로 `Account`, `Video`, `Channel`, `Subscription`, `Log`의 기본 속성과 메서드를 설계하였다.

이후 각 클래스의 역할과 책임을 구체화하고, 객체별로 관리해야 하는 데이터와 기능을 구분하여 보다 체계적인 구조로 개선하였다.

#### ⑧ 객체 참조를 통한 연관 관계 개선

초기 설계에서는 사용자 ID와 채널 ID 등의 식별 정보를 중심으로 객체 간의 관계를 구성하였다.

이후 다른 Entity 객체를 직접 참조하는 방식으로 개선하여 계정, 구독, 채널, 영상 및 로그 사이의 연관 관계를 명확하게 표현하였다.

이를 통해 관련 객체의 데이터에 직접 접근할 수 있도록 하였으며, 객체 간 관계를 보다 직관적으로 관리할 수 있도록 개선하였다.

#### ⑨ 상속을 활용한 공통 기능 통합

초기에 하나의 클래스로 구성하였던 계정, 영상 및 로그를 각각의 유형에 따라 하위 클래스로 구분하였다.

공통적인 속성과 메서드는 상위 클래스에서 관리하고, 유형별로 필요한 기능은 하위 클래스에서 구현하도록 변경하였다.

이를 통해 코드의 중복을 줄이고 새로운 유형의 객체를 추가할 수 있는 구조를 마련하였다.

#### ⑩ 인터페이스를 활용한 공통 기능 정의

객체 식별, 검색 및 시간 정보와 같이 여러 클래스에서 사용되는 기능을 인터페이스로 분리하였다.

각 클래스가 자신의 역할에 필요한 인터페이스를 구현하도록 설계하여 공통 기능에 대한 일관성을 유지하면서도 클래스별 특성에 맞게 구현할 수 있도록 개선하였다.

#### ⑪ 불필요한 속성 및 메서드 정리

초기 구현 과정에서 작성된 속성과 메서드를 프로젝트의 목표 구현 기능과 비교하여 검토하였다.

실제 영상 플랫폼에서 요구하는 기능을 중심으로 불필요한 기능을 정리하고, 각 Entity 클래스가 담당하는 역할에 집중하도록 개선하였다.

### 2. 설계 개선 결과

객체지향프로그래밍의 4대 원리를 적용하여 클래스별 책임을 명확하게 구분하고, 코드의 재사용성, 확장성 및 유지보수성을 향상시켰다.

또한 ECB 패턴을 기반으로 Boundary, Controller, Entity의 역할을 분리하고, 확정된 Controller API에 맞추어 사용자 인터페이스를 연결함으로써 팀원 간의 코드 호환성을 확보할 수 있도록 설계하였다.

특히 Entity에서는 객체 참조를 활용하여 계정, 영상, 채널, 구독 및 로그 사이의 관계를 명확하게 표현하였으며, 상속과 인터페이스를 통해 공통 기능을 체계적으로 관리할 수 있도록 하였다.

이를 통해 데이터 구조와 객체 간의 관계를 체계적으로 구성하고, 향후 새로운 계정이나 영상 유형이 추가되더라도 기존 구조의 변경을 최소화할 수 있도록 설계하였다.

# 기능 테스트 결과

-----

목표한 핵심 기능의 구현을 성공했고, ShortsVideo, NormalVideo 모두 이용 가능하도록 구현하는 데에 성공함으로써 확장성을 보여주었다.

또한 ECB 패턴을 적용했고 각 패턴 내에서도 책임이 적절히 분리되어 기능의 수정이 발생해도 적은 유지보수로 기능을 수정할 수 있다.

# 생성형 AI 활용

-----

### Entity

#### 활용 도구 및 수준

활용 도구: ChatGPT

활용 수준: 4단계 (바이브코딩 중심으로 프로그램 대부분 또는 전체 구현)

#### 주요 활용 사례

생성형 AI를 활용하여 ECB 패턴에서 Entity의 역할을 파악하고, 프로젝트의 목표 구현 기능을 바탕으로 클래스별 기본 구조와 Java 코드를 작성하였다.

- Entity 클래스의 속성 및 메서드 설계
- 객체지향프로그래밍 4대 원리 적용
- 추상 클래스 및 인터페이스 설계
- 클래스 간 연관 관계 및 객체 참조 구현
- 코드 검토 및 설계 개선

#### 직접 검토 및 수정

AI가 생성한 코드를 프로젝트의 목표 구현 기능과 비교하고, 각 클래스의 속성과 메서드가 실제로 필요한 기능인지 검토하였다.

특히 계정, 영상 및 로그 클래스의 구현 과정에서 불필요한 기능을 확인하고 정리하였으며, 클래스 간의 관계와 객체지향 원칙이 적절하게 반영되었는지 검토하였다.

AI가 생성한 코드를 그대로 사용하는 것이 아니라 프로젝트의 요구사항과 Entity의 역할을 기준으로 반복적인 검토 및 수정 과정을 진행하였다.

### Control

활용 도구: ChatGPT(코드 작성), Gemini(코드 문서화), Claude(코드 작성, 개선 사항)

활용 수준: 3

주요 활용 사례 및 생성 코드 수정 내용: 각 자식 클래스의 일부 구체적인 메소드 구현, DataManager 전반의 작성, 변경 사항에 대한 오류 검증

### Boundary
#### 생성형 AI 활용 도구 및 수준

- 활용 도구: ChatGPT
- 활용 수준: 3단계
- 활용 목적: 객체지향 설계, 코드 생성 및 수정, 오류 해결, Controller API 연동

#### 주요 활용 사례

- Home, Account, Video 클래스를 중심으로 사용자 인터페이스 구조 설계
- 캡슐화, 상속, 추상화, 다형성을 적용한 Java 코드 생성
- 사용자 입력, 메뉴 관리 및 돌아가기 기능 구현
- 로그인, 회원가입, 계정 삭제, 영상 검색 및 채널 구독 기능 구현
- Controller와 Boundary 사이의 API 연결 및 호환성 문제 분석
- 컴파일 오류의 원인 분석 및 해결 방법 확인

#### 생성 코드 수정 내용

- 하나의 사용자 인터페이스 클래스에 집중되어 있던 기능을 Home, Account, Video 클래스로 분리하였다.
- 반복되는 사용자 입출력 기능을 Menu 추상 클래스로 통합하여 상속을 통한 코드 재사용이 가능하도록 개선하였다.
- MainPlatform 객체를 직접 생성하던 방식을 Server의 connect()와 getConnectedPlatform()을 이용하는 방식으로 변경하였다.
- 기존 Controller와 Entity의 호환성을 유지하기 위해 확정된 API에 맞춰 UiController와 ControllerAdapter를 수정하였다.
- 임시 DemoController를 제거하고 실제 Controller를 사용하도록 변경하였다.
- 회원가입 시 닉네임 입력을 추가하고, 영상 및 채널 ID를 구분하여 실제 검색 및 구독 기능과 연결하였다.

#### 생성형 AI 활용 결과

프로그램의 전체적인 기능과 메뉴 구조는 직접 기획하였으며, 생성형 AI를 활용하여 객체지향적인 클래스 구조와 Java 코드를 구현하였다. 이후 팀원들과의 협의를 통해 기존 Controller 및 Entity의 구조를 유지하도록 코드를 수정하고, 실제 API에 맞는 사용자 인터페이스를 구성하였다.
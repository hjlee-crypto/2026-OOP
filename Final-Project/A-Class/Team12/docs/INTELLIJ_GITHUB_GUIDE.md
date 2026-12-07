# IntelliJ IDEA와 GitHub 협업 시작 가이드 (Windows)

이 문서는 GitHub를 처음 사용하는 팀원이 IntelliJ에서 프로젝트를 Clone하고 실행한 뒤, 코드 흐름을 익히고 개인 작업을 올려 검토를 요청하는 과정을 안내합니다.

운영 코드 검증 기준은 `3548da0b94be1872d61d1d4430ca9123d6846797`, 최종 소스 브랜치는 `final/team12-submission`입니다. 최종 버전 취득·실행은 [README](../README.md#환경과-실행)를 따릅니다. 원격 Clone·Checkout 안내는 최종 브랜치가 게시된 뒤 적용하며 게시 완료를 뜻하지 않습니다. 개인 브랜치·develop·PR 관련 절은 개발 당시 협업 예시이며 최종 제출 버전 선택과 구분합니다.

**첫 학습 목표는 IntelliJ에서 프로젝트를 Clone하고 JavaFX 화면을 실행하는 것입니다.** 실행을 확인한 뒤에는 [CODE_GUIDE](CODE_GUIDE.md)를 따라 실행 파이프라인을 읽습니다. 초기 단계에서는 기능 구현이나 PR 생성·Merge까지 완료할 필요가 없습니다. 6~8절의 협업 절차는 이후 연습 또는 실제 개발 때 진행합니다.

마지막 체크리스트는 본인이 직접 해 본 뒤 완료한 항목만 표시해 주세요.

프로젝트 규칙은 [README](../README.md)와 [DEVELOPMENT](DEVELOPMENT.md)를 기준으로 합니다. IntelliJ 버전과 언어 설정에 따라 메뉴 이름이나 위치가 다를 수 있어 영어 메뉴명을 함께 적었습니다. 메뉴가 보이지 않으면 `Ctrl+Shift+A`를 누르고 영어 작업명을 검색해 주세요.

## 최소 경로 요약

처음이라면 [사전 준비](#prepare)를 마친 뒤 **1~3단계의 Clone·실행을 먼저** 진행합니다. 이어서 [실행 파이프라인 학습](#learn-pipeline)과 [학습 체크리스트](#learning-checklist)를 확인합니다. 4~6단계는 이후 협업 연습 또는 실제 기능 개발을 위한 절차입니다.

1. [Clone](#clone): IntelliJ에 GitHub 계정을 연결하고 팀 저장소를 내려받습니다.
2. [최종 소스 확인](#checkout-final): 원격 게시 후 `final/team12-submission`을 선택하고 README의 검증 기준 소스 확인을 수행합니다.
3. [환경 설정](#configure) 후 [실행](#run): JDK 21과 Maven을 확인하고 `.\mvnw.cmd javafx:run`을 실행합니다.
4. [개인 브랜치 생성](#branch): A는 `feature/book`, B는 `feature/member`, C는 `feature/room-reservation`으로 전환합니다. 팀장은 `feature/loan`을 사용합니다.
5. [Commit / Push](#upload): 변경을 확인하고 Commit한 뒤 본인 기능 브랜치로 Push합니다.
6. [PR 생성](#pr): `base: develop`, `compare: 본인 기능 브랜치`로 팀장에게 검토를 요청합니다. 연습 PR은 `[연습]`을 붙이고 [연습 후 종료 절차](#practice-pr)를 따릅니다.

## 목차

1. [프로젝트 환경과 기본 용어](#overview)
2. [사전 준비](#prepare)
3. [IntelliJ와 GitHub 연결 및 Clone](#clone)
4. [Maven과 JDK 21 설정](#configure)
5. [프로젝트 실행과 테스트](#run) · [실행 파이프라인 학습](#learn-pipeline)
6. [개인 작업 브랜치 생성](#branch)
7. [코드 수정, Commit, Push](#upload)
8. [GitHub에서 Pull Request 생성](#pr) · [연습 PR 종료](#practice-pr)
9. [작업을 이어갈 때의 순서와 주의사항](#rules)
10. [자주 발생하는 오류](#troubleshoot)
11. [팀원 확인 체크리스트](#checklist) · [코드 흐름 학습](#learning-checklist)

<a id="overview"></a>

## 1. 프로젝트 환경과 기본 용어

| 항목 | 이 프로젝트의 설정 |
| --- | --- |
| GitHub 저장소 | [Eafia11/oop-team-project](https://github.com/Eafia11/oop-team-project) |
| Java | JDK 21 (`maven.compiler.release=21`) |
| JavaFX | 21.0.13, Maven에서 다운로드 |
| Maven | Maven Wrapper가 3.9.16 사용 |
| 테스트 | JUnit Jupiter 5.13.4 (JUnit 5) |
| JavaFX 실행 플러그인 | `javafx-maven-plugin` 0.0.8 |
| 선택적 커버리지 | JaCoCo 0.8.16, `coverage` 프로필 |
| 실행 진입점 | `com.library.Launcher` |
| 공통 개발 브랜치 | `develop` |
| 최종 소스 브랜치 | `final/team12-submission` — 원격 게시 후 취득 |
| 운영 코드 검증 기준 | `3548da0b94be1872d61d1d4430ca9123d6846797` |

버전은 [pom.xml](../pom.xml)과 [Wrapper 설정](../.mvn/wrapper/maven-wrapper.properties)에서 확인할 수 있습니다. Maven이나 JavaFX SDK를 따로 설치할 필요는 없습니다. 처음 실행할 때는 다운로드를 위한 인터넷 연결이 필요합니다.

| 담당자 | 작업 브랜치 | 담당 범위 |
| --- | --- | --- |
| 팀장 | `feature/loan` | 대출·반납 및 전체 프로젝트 통합 |
| 팀원 A | `feature/book` | 도서 관리 |
| 팀원 B | `feature/member` | 회원 관리 |
| 팀원 C | `feature/room-reservation` | 팀룸 예약 관리 |

| 용어 | 쉬운 설명 |
| --- | --- |
| Git / GitHub | Git은 변경 이력을 관리하는 도구이고, GitHub는 코드를 온라인으로 공유하는 서비스입니다. |
| Clone | GitHub의 저장소를 내 컴퓨터에 처음 내려받습니다. |
| 브랜치 / Checkout | 브랜치는 작업을 나누는 이름이고, Checkout은 사용할 브랜치로 전환하는 동작입니다. |
| `origin` | Clone한 GitHub 저장소를 가리키는 기본 이름입니다. |
| Fetch | 원격 브랜치의 최신 정보를 가져옵니다. 현재 작업 파일에는 합치지 않습니다. |
| Pull | 원격의 변경을 현재 로컬 브랜치에 반영합니다. |
| Commit | 선택한 변경을 내 컴퓨터의 Git 이력에 기록합니다. |
| Push | 내 Commit을 GitHub의 해당 브랜치에 올립니다. |
| Pull Request (PR) | 내 브랜치의 변경을 공통 브랜치에 합쳐 달라고 검토를 요청합니다. |
| Merge | 검토한 변경을 대상 브랜치에 합칩니다. |

개발 당시 협업 흐름은 **Clone → develop 확인 → 환경 설정 및 실행 → 코드 흐름 학습 → 개인 브랜치 → 수정 → Commit → Push → develop 대상 PR → 팀장 검토 및 Merge**였습니다. 최종 제출본을 실행하려는 독자는 아래 최종 소스 선택 안내를 따릅니다.

<a id="prepare"></a>

## 2. 사전 준비

### 2.1 IntelliJ IDEA 설치 및 확인

**IntelliJ에서 진행합니다.**

1. [JetBrains 공식 다운로드](https://www.jetbrains.com/idea/download/)에서 Windows용 IntelliJ IDEA를 설치합니다.
2. 실행 후 **Help → About**에서 버전을 확인합니다. Java 21을 지원하는 버전을 사용해 주세요.
3. **File → Settings → Plugins → Installed**에서 `Git`, `GitHub`, `Maven` 관련 기본 플러그인이 비활성화되어 있지 않은지 확인합니다. 처음부터 별도 JavaFX 플러그인을 설치할 필요는 없습니다.

### 2.2 Git 설치 및 IntelliJ에서 경로 확인

1. [Git for Windows 공식 다운로드](https://git-scm.com/downloads/win)에서 Git을 설치합니다. 설치 과정에서 명령줄에서도 Git을 사용할 수 있는 PATH 옵션을 선택합니다.
2. 설치 후 IntelliJ와 열려 있던 Terminal을 다시 엽니다.
3. **File → Settings (`Ctrl+Alt+S`) → Version Control → Git**으로 이동합니다.
4. **Path to Git executable**에서 찾아보기 버튼으로 설치된 실제 `git.exe`를 선택합니다.
5. **Test** 버튼을 눌러 Git 버전이 표시되는지 확인한 뒤 **OK**를 누릅니다. ([JetBrains Git 설정 안내](https://www.jetbrains.com/help/idea/settings-version-control-git.html))

**Terminal에서 확인합니다.** Windows PowerShell 또는 IntelliJ Terminal에서 실행할 수 있습니다.

```powershell
git --version
```

버전이 나오면 설치 확인이 된 것입니다. 오류가 나오면 10.1절을 확인합니다.

### 2.3 JDK 21 준비

JDK는 Java 코드를 컴파일하고 실행하는 도구입니다. IntelliJ 자체가 실행된다고 프로젝트용 JDK 21까지 준비된 것은 아닙니다.

**설치 방법을 하나 선택합니다.**

- [Adoptium 공식 사이트](https://adoptium.net/temurin/releases/?version=21)에서 Windows 및 컴퓨터 CPU에 맞는 JDK 21을 설치합니다. JRE가 아닌 **JDK**를 선택합니다.
- 또는 Clone 후 4.2절의 **Download JDK**에서 버전 **21**을 선택해 내려받습니다.

설치 경로를 기억해 주세요. `bin` 폴더의 상위 폴더가 JDK 홈입니다. Project SDK 설정과 Terminal에서 사용하는 Java는 각각 확인해야 합니다. ([JetBrains JDK 설정 안내](https://www.jetbrains.com/help/idea/sdk.html))

### 2.4 GitHub 계정과 저장소 접근 권한 확인

**브라우저에서 진행합니다.**

1. [GitHub](https://github.com/) 계정을 준비하고 이메일 인증을 완료합니다.
2. 팀장에게 본인의 GitHub 사용자명을 전달합니다.
3. 팀장이 보낸 협업자 초대를 GitHub 알림이나 이메일에서 확인하고 수락합니다.
4. 본인 계정으로 로그인한 상태에서 [프로젝트 저장소](https://github.com/Eafia11/oop-team-project)를 엽니다.
5. 코드와 브랜치 목록이 보이는지 확인합니다. **공개 저장소는 읽을 수 있어도 Push 권한은 없을 수 있으므로**, 이후 Push를 진행하기 전에는 팀장에게 개인 기능 브랜치에 Push할 협업자 쓰기 권한을 받았는지 확인합니다.

이 문서는 팀원이 같은 저장소에 개인 브랜치를 올리는 방식을 사용합니다. 별도 저장소를 만들거나 Fork할 필요는 없습니다. Clone·실행 학습에는 저장소 읽기 권한이 필요하고, 쓰기 권한은 이후 Push 연습이나 실제 기능 개발 전에 확인하면 됩니다.

<a id="clone"></a>

## 3. IntelliJ와 GitHub 연결 및 Clone

### 3.1 GitHub 로그인

**IntelliJ 메뉴로 진행합니다.**

1. **File → Settings → Version Control → GitHub**를 엽니다. 프로젝트를 열기 전에는 시작 화면의 **Customize → All Settings**에서 설정을 열 수 있습니다.
2. **+ (Add) → Log In via GitHub**를 선택합니다.
3. 열린 브라우저에서 초대를 수락한 본인 계정인지 확인하고 JetBrains 인증을 승인합니다.
4. IntelliJ 설정에 본인 계정이 나타나면 **OK**를 누릅니다.

비밀번호나 토큰을 코드·Commit 메시지·채팅에 붙여 넣지 마세요. 브라우저 로그인 절차를 우선 사용합니다. ([JetBrains GitHub 계정 연결 안내](https://www.jetbrains.com/help/idea/set-up-a-github-account.html))

### 3.2 기존 저장소 Clone

**IntelliJ 메뉴로 진행합니다.**

1. 시작 화면에서 **Clone Repository** 또는 **Get from VCS**를 누릅니다. 프로젝트가 열려 있으면 **File → New → Project from Version Control**, **Git → Clone**, 또는 **VCS → Get from Version Control**을 사용합니다.
2. **Repository URL** 입력 화면에서 다음 주소를 입력합니다.

   ```text
   https://github.com/Eafia11/oop-team-project.git
   ```

3. **Directory**에 내 컴퓨터에서 사용할 새 프로젝트 폴더를 지정합니다. 폴더 이름은 예를 들어 `oop-team-project`로 정합니다.
4. **Clone**을 누르고 완료될 때까지 기다립니다. 프로젝트 열기 확인이 나오면 엽니다. 본인이 확인한 팀 저장소가 맞다면 **Trust Project**를 선택합니다.

이미 Clone한 폴더가 있다면 **File → Open**으로 그 폴더를 열어 주세요. 같은 폴더에 다시 Clone하거나 ZIP으로 받은 소스에 새 Git 저장소를 만들지 않습니다. ([JetBrains Clone 안내](https://www.jetbrains.com/help/idea/set-up-a-git-repository.html))

<a id="checkout-develop"></a>
<a id="checkout-final"></a>

### 3.3 최종 소스 브랜치로 전환

Clone 직후 기본 브랜치가 열리면 최종 소스 브랜치를 별도로 선택합니다. 다음 절차는 `final/team12-submission`이 원격에 게시된 뒤 사용합니다. 브랜치가 없으면 `develop`이나 기본 브랜치를 최종 버전으로 대신 선택하지 않습니다.

README의 `git clone --branch final/team12-submission --single-branch ...`은 최종 브랜치를 지정하는 명령입니다. IntelliJ에서 기본 설정으로 Clone한 경우에는 아래 절차로 최종 브랜치를 선택합니다.

**IntelliJ 메뉴로 진행합니다.**

1. **Git → Fetch**를 선택합니다.
2. 창 위쪽의 현재 브랜치 이름을 클릭합니다. 버전에 따라 오른쪽 아래에 표시되기도 합니다.
3. **Local Branches**에 `final/team12-submission`이 있으면 해당 브랜치의 **Checkout**을 선택합니다.
4. 로컬에 없으면 **Remote Branches → origin/final/team12-submission → Checkout**을 선택합니다. 로컬 이름은 `final/team12-submission`을 사용합니다.
5. 현재 브랜치 표시가 **final/team12-submission**인지 확인합니다.

`origin/final/team12-submission`은 원격 브랜치 정보이고 `final/team12-submission`은 로컬 브랜치입니다. 브랜치 메뉴 안내는 [JetBrains 공식 문서](https://www.jetbrains.com/help/idea/manage-branches.html)를 참고할 수 있습니다.

**Terminal 확인 명령입니다.** IntelliJ 하단 **Terminal (`Alt+F12`)**에서 실행합니다.

```powershell
git branch --show-current
git status --short --branch
```

첫 명령은 `final/team12-submission`이 나와야 합니다. 두 번째는 변경 파일이 있는지 확인합니다. README의 조상·코드 차이 검사로 `3548da0`이 포함되고 운영 코드가 동일한지도 확인합니다. 문서·발표자료 전용 커밋 때문에 HEAD가 기준 소스 해시와 달라도 코드 검사 결과는 같아야 합니다. 변경 파일이 있다면 Pull·추가 브랜치 전환 전에 9절을 읽어 주세요.

<a id="configure"></a>

## 4. Maven과 JDK 21 설정

### 4.1 Maven 프로젝트로 인식시키기

**IntelliJ 메뉴로 진행합니다.**

1. Project 창에 프로젝트 루트의 `pom.xml`, `mvnw.cmd`, `src`, `.mvn`이 있는지 확인합니다. 숨김 폴더인 `.mvn`은 보기 설정에 따라 보이지 않을 수 있습니다.
2. 자동으로 Maven을 불러오지 않으면 `pom.xml`을 오른쪽 클릭하고 **Add as Maven Project**를 선택합니다.
3. 해당 메뉴가 없으면 **File → Open → 프로젝트의 pom.xml → Open as Project**로 엽니다.
4. **View → Tool Windows → Maven**에서 `library-management-system` 프로젝트가 나타나는지 확인합니다.
5. Maven 창에서 **Reload All Maven Projects**를 누르고 동기화와 의존성 다운로드를 기다립니다. **Sync All Maven Projects**로 표시되는 버전에서는 해당 동기화 버튼을 사용합니다.

`src`나 `docs` 폴더만 열면 프로젝트 설정을 제대로 읽지 못할 수 있습니다. `pom.xml`이 있는 최상위 폴더를 기준으로 엽니다. ([JetBrains 기존 Maven 프로젝트 열기 안내](https://www.jetbrains.com/help/idea/maven-support.html))

### 4.2 Project SDK 설정

**IntelliJ 메뉴로 진행합니다.**

1. **File → Project Structure (`Ctrl+Alt+Shift+S`) → Project Settings → Project**를 엽니다.
2. **SDK / Project SDK**를 설치한 **JDK 21**로 지정합니다.
3. 목록에 없다면 **Add SDK → JDK / Add JDK from disk**로 JDK 홈 폴더를 지정하거나, **Download JDK → Version: 21 → Download**를 선택합니다.
4. **Language level**은 **SDK default (21)** 또는 **21**을 선택합니다. Preview 버전은 선택하지 않습니다.
5. **Modules → Dependencies → Module SDK**가 **Project SDK** 또는 JDK 21인지 확인하고 **Apply → OK**를 누릅니다. ([JetBrains SDK 설정 안내](https://www.jetbrains.com/help/idea/sdk.html))

### 4.3 Maven 실행 JDK와 Import JDK 설정

**IntelliJ 메뉴로 진행합니다.**

1. **File → Settings → Build, Execution, Deployment → Build Tools → Maven**을 엽니다.
2. **Maven home path**는 프로젝트의 **Maven Wrapper / Use Maven wrapper**를 선택합니다. 프로젝트가 지정한 Maven 3.9.16을 사용하기 위한 설정입니다.
3. 하위 **Runner → JRE**를 **Project JDK (21)** 또는 설치한 **JDK 21**로 지정합니다.
4. 하위 **Importing → JDK for importer**도 **Project JDK (21)** 또는 **JDK 21**로 지정합니다.
5. **Apply → OK** 후 Maven 프로젝트를 다시 동기화합니다.

이 설정은 IDE에서 Maven 작업을 실행하거나 불러올 때 사용합니다. Terminal의 Wrapper 실행 환경도 다음 절에서 확인합니다. ([JetBrains Maven Runner](https://www.jetbrains.com/help/idea/maven-runner.html), [Maven Importing](https://www.jetbrains.com/help/idea/maven-importing.html))

### 4.4 Terminal의 Java와 Wrapper 확인

**IntelliJ Terminal에서 진행합니다.** **View → Tool Windows → Terminal** 또는 `Alt+F12`로 열고 PowerShell을 사용합니다. 다른 셸이라면 Terminal의 새 탭 선택 메뉴에서 PowerShell을 선택합니다.

현재 위치는 **본인이 Clone한 프로젝트 루트**여야 합니다. IntelliJ Terminal은 보통 프로젝트 루트에서 열리므로 먼저 아래 명령으로 확인합니다. `Test-Path`가 `True`이면 `Set-Location` 없이 버전 확인을 이어가면 됩니다. `docs` 안에서는 실행하지 않습니다.

```powershell
Get-Location
Test-Path .\pom.xml
```

`False`이면 본인이 Clone한 폴더로 이동한 뒤 다시 확인합니다. 아래는 Clone 폴더의 상위 디렉터리에서 실행하는 상대 경로 예시입니다. 실제로 지정한 폴더 이름에 맞춥니다.

```powershell
Set-Location .\oop-team-project
Test-Path .\pom.xml
```

프로젝트 루트가 확인되면 버전을 확인합니다.

```powershell
java -version
javac -version
.\mvnw.cmd -version
```

`Test-Path`는 `True`, Java와 javac는 **21**, 마지막 출력은 **Apache Maven 3.9.16 / Java version: 21**인지 확인합니다. 처음에는 Wrapper가 Maven을 내려받느라 시간이 걸릴 수 있습니다.

다른 Java 버전이 나오면 Windows 시작 메뉴에서 **환경 변수**를 검색하여 **시스템 환경 변수 편집 → 환경 변수**를 엽니다. `JAVA_HOME`은 JDK 21 홈 폴더(`bin` 제외)를 가리키게 하고, `Path`에서 `%JAVA_HOME%\bin`이 이전 Java 경로보다 먼저 적용되도록 확인합니다. 기존 Path 전체를 지우지 마세요. IntelliJ와 Terminal을 다시 열어 위 버전을 재확인합니다.

IntelliJ에서 내려받은 JDK를 사용할 때는 **Project Structure → SDKs → JDK home path**에서 실제 경로를 확인할 수 있습니다. IDE의 SDK를 바꾼 뒤에도 Terminal이 다른 Java를 쓸 수 있으므로 **Wrapper의 `-version` 결과까지** 확인해 주세요.

<a id="run"></a>

## 5. 프로젝트 실행과 테스트

아래 명령은 모두 **IntelliJ Terminal의 PowerShell에서, `pom.xml`이 있는 루트에서** 실행합니다. 한 명령을 마친 뒤 다음 명령을 실행합니다. 앱 실행 중에는 창을 닫아 실행을 끝낸 뒤 테스트를 진행합니다.

### 5.1 일반 실행

```powershell
.\mvnw.cmd javafx:run
```

처음 도서 관리 화면이 뜨고 왼쪽 메뉴에서 회원·대출·팀룸까지 네 화면으로 이동하는지 확인합니다. 일반 실행은 빈 메모리 저장소에서 시작하므로 **목록이 비어 있어도 정상**입니다. 창을 닫으면 앱이 종료되고, 메모리 데이터도 사라집니다.

반복 실행할 구성을 저장하려면 **Run → Edit Configurations → + → Maven**에서 Working directory를 프로젝트 루트,
Command line을 `-Pdev javafx:run`, JRE를 JDK 21로 지정합니다. 빈 데이터 실행은 `javafx:run`만 입력합니다.

### 5.2 개발용 샘플 실행

```powershell
.\mvnw.cmd -Pdev javafx:run
```

창 제목에 **[개발 샘플]**이 붙고 도서 5권, 회원 3명(학생 2명·교직원 1명), 대출 2건, 팀룸 2개(4명/8명)를 확인할 수 있습니다. `dev` 프로필이 실행 인수 `--dev`를 전달합니다. 샘플은 화면 확인용이며 일반 실행이나 테스트에 자동으로 들어가지 않습니다.

현재 도서·회원·대출·반납·팀룸 업무 Service와 버튼 연결은 구현되어 있습니다. 팀룸 카드의 비활성화는 지난 시간·기존 예약·잘못된 인원·날짜·조회 실패 상태에 따른 결과일 수 있습니다. 회원 선택 중 ID·유형·등록일은 변경할 수 없으며 `초기화 · 신규 등록`으로 새 등록 모드로 돌아갑니다. 구체 정책은 [현재 계약](DEVELOPMENT.md#current-contracts)에서 확인합니다.

### 5.3 일반 테스트와 빌드

```powershell
.\mvnw.cmd clean verify
```

컴파일, 일반 테스트, JAR 빌드를 진행합니다. 현재 결과는 237개 통과·57개 UI 메서드 조건부 스킵입니다. 일반 테스트 결과만으로 UI 테스트까지 성공했다고 기록하지 않습니다.

### 5.4 UI 포함 테스트

```powershell
.\mvnw.cmd -Pui-smoke clean verify
```

`ui-smoke` 프로필이 `ui.tests=true`를 설정하여 일반 테스트와 함께 UI 테스트를 활성화합니다. 실제 창을 표시할 수 있는 데스크톱 환경이 필요합니다. 네 화면 전환, 도서·회원 등록/수정/검색, 대출·반납, 팀룸 예약/취소, 오류와 참조·상태 보존을 확인합니다. 현재 파라미터 확장 결과 350개가 모두 통과하며 스킵은 0입니다. 실행 중 테스트 창이 나타났다 사라질 수 있습니다. 기능별 선택은 [README의 실행 명령](../README.md#feature-tests)을 사용합니다.

최종 **BUILD SUCCESS / BUILD FAILURE**와 테스트의 실패(`Failures`), 오류(`Errors`), 건너뜀(`Skipped`)을 확인합니다. 상세 보고서는 실행 후 로컬 `target/surefire-reports/`에 생성됩니다. PR에는 직접 실행한 명령과 실제 결과만 적고, 실행하지 못한 항목은 이유와 함께 미실행으로 적습니다.

커버리지가 필요할 때만 다음 별도 프로필을 사용합니다. 기본/UI 테스트 설정은 유지됩니다.

```powershell
.\mvnw.cmd -Pcoverage clean verify
.\mvnw.cmd '-Pcoverage,ui-smoke' clean verify
```

결과 경로와 최신 수치는 [README](../README.md#tests)를 따릅니다. clean이 target 전체를 지우므로 실행별 보고서를 먼저 외부로 보관합니다. 커버리지 비율은 테스트 행동 계약이나 전체 코드 품질을 대신하지 않습니다.

### 5.5 Launcher와 MainApp의 차이

| 파일 | 역할 |
| --- | --- |
| [Launcher.java](../src/main/java/com/library/Launcher.java) | 일반 Java `main` 메서드가 있으며 `Application.launch(MainApp.class, args)`로 JavaFX를 시작합니다. Maven 실행 진입점입니다. |
| [MainApp.java](../src/main/java/com/library/MainApp.java) | JavaFX `Application`을 상속하고 창, Scene, CSS와 공통 Context를 구성합니다. 별도 `main` 메서드는 없습니다. |

처음에는 **Terminal의 `javafx:run` 명령으로 실행해 주세요.** 초록색 Run 버튼으로 실행 구성을 만들 경우 진입점은 `Launcher`이며 JDK 21과 Maven 의존성이 필요합니다. `MainApp` 직접 실행이나 잘못된 classpath 실행에서 JavaFX 런타임 오류가 나면 먼저 Wrapper 방식으로 실행을 확인합니다.
Application 실행 구성은 Main class를 `com.library.Launcher`, classpath를 현재 Maven 모듈, JRE를 21로 둡니다.
개발 샘플은 Program arguments에 `--dev`를 지정합니다. JavaFX 실행이 어려우면 위 Maven 구성을 사용합니다.

현재 JAR은 의존성을 함께 넣은 배포용 실행 패키지가 아닙니다. `target`의 JAR을 더블클릭하는 방식으로 실행하지 않습니다. 오류를 없애기 위해 `pom.xml`의 진입점이나 임의의 JavaFX SDK 경로를 바꾸기 전에 팀장과 확인해 주세요.

<a id="learn-pipeline"></a>

### 5.6 실행 파이프라인 따라 읽기

실행을 확인했다면 [CODE_GUIDE](CODE_GUIDE.md)의 **2절(실행과 주입) → 3절(계층별 규칙) → 4절(회원 다형성) → 5~6절(실제 업무·팀룸 흐름) → 7절(테스트와 오류 추적)**을 읽으며 IntelliJ에서 해당 파일을 찾아봅니다.

탐색 순서는 **Launcher → MainApp → ApplicationContext → ViewLoader → main.fxml/MainController → 담당 FXML/Controller → 담당 Service → Model/Repository**입니다. `ApplicationContext`가 공유 Repository와 Service를 조립하고, `ViewLoader`가 Controller 생성자에 Service를 전달하는 연결을 확인합니다. FXML의 `fx:id`, `onAction`이 Controller의 `@FXML` 필드·메서드에 연결되는지도 살펴봅니다.

목록 조회의 **Controller → Service → Repository → 화면 표시**를 먼저 따라가세요. 등록·수정·대출·예약은 **Controller → Service → Model/Repository** 흐름을 사용합니다. 실제 핸들러는 도서 handleRegisterBook/handleUpdateBook, 회원 handleRegister/handleUpdate, 대출 handleBorrow/handleReturn, 팀룸 handleReserve/handleCancel 등이며 FXML onAction과 대조할 수 있습니다. 팀룸 선택 객체와 슬롯 상태 API는 CODE_GUIDE 6절에서 확인합니다.

담당 Service는 A의 [BookService.java](../src/main/java/com/library/service/BookService.java), B의 [MemberService.java](../src/main/java/com/library/service/MemberService.java), C의 [RoomReservationService.java](../src/main/java/com/library/service/RoomReservationService.java), 팀장의 [LoanService.java](../src/main/java/com/library/service/LoanService.java)입니다. Find in Files (`Ctrl+Shift+F`)로 실제 메서드·호출자를 찾습니다. 과거 DEVELOPMENT 계획·AI_USAGE 기록의 TODO 문구를 현재 미구현 위치로 해석하지 않습니다. 이 단계에서는 코드를 수정하지 않고 [학습 체크리스트](#learning-checklist)로 이해한 내용을 확인합니다.

<a id="branch"></a>

## 6. 개인 작업 브랜치 생성

### 6.1 최신 develop 가져오기

처음 기능 브랜치를 만들기 전에 진행합니다. 이미 같은 이름의 개인 브랜치가 있다면 새로 만들지 말고 6.3절을 확인합니다.

**IntelliJ 메뉴로 진행합니다.**

1. **Commit 창 (`Alt+0`)**에서 미커밋 변경이 없는지 확인합니다. 변경이 있다면 먼저 9절의 보관 방법을 확인합니다.
2. **Git → Fetch**를 선택합니다.
3. 브랜치 메뉴에서 **develop → Checkout**을 선택하고 현재 브랜치가 `develop`인지 확인합니다.
4. **Git → Pull**에서 원격을 **origin**, 가져올 브랜치를 **develop**으로 선택합니다.
5. **Modify options → --ff-only**를 선택한 뒤 **Pull**을 누릅니다. 이 옵션은 로컬 이력이 갈라져 있으면 자동으로 합치지 않고 멈추게 합니다.
6. 옵션을 찾기 어렵다면 아래 Terminal 명령으로 대신 진행합니다. `fast-forward` 관련 거부가 나오면 억지로 진행하지 말고 팀장에게 상태를 보여 주세요.

**같은 작업을 하는 Terminal 대안입니다.** 위 메뉴 작업과 중복해서 실행할 필요는 없습니다.

```powershell
git status --short --branch
git fetch origin
git switch develop
git pull --ff-only origin develop
```

첫 명령에서 수정 파일이 나오면 뒤 명령을 바로 실행하지 말고 먼저 작업을 보관합니다. **현재 브랜치가 개인 브랜치일 때 `develop`을 Pull하면 그 변경이 현재 개인 브랜치로 들어오므로, 브랜치 전환을 먼저 확인합니다.** ([JetBrains Fetch·Pull 안내](https://www.jetbrains.com/help/idea/sync-with-a-remote-repository.html))

### 6.2 담당 브랜치 만들기

**IntelliJ 메뉴로 진행합니다.**

1. 현재 브랜치가 최신 `develop`인지 확인합니다.
2. 현재 브랜치 이름 클릭 → **New Branch**를 선택합니다.
3. 팀원 A는 **feature/book**, 팀원 B는 **feature/member**, 팀원 C는 **feature/room-reservation**을 입력합니다. 팀장은 **feature/loan**을 사용합니다.
4. **Checkout branch**를 선택하고 **Create**를 누릅니다. 버전에 따라 **Create and Checkout**으로 표시됩니다.
5. 현재 브랜치 표시가 본인의 브랜치로 바뀌었는지 확인합니다.

**Terminal 대안입니다.** 본인에 해당하는 한 줄만 실행합니다.

팀원 A:

```powershell
git switch -c feature/book
```

팀원 B:

```powershell
git switch -c feature/member
```

팀원 C:

```powershell
git switch -c feature/room-reservation
```

확인 명령:

```powershell
git branch --show-current
```

이 단계에서는 내 컴퓨터에 브랜치가 만들어집니다. GitHub에는 나중에 Push해야 나타납니다. ([JetBrains 브랜치 생성 안내](https://www.jetbrains.com/help/idea/manage-branches.html))

### 6.3 같은 이름의 브랜치가 이미 있는 경우

**Git → Fetch** 후 브랜치 메뉴를 확인합니다. 본인의 로컬 브랜치가 있으면 그 브랜치를 **Checkout**합니다. 원격에만 있다면 **origin/feature/book**, **origin/feature/member**, **origin/feature/room-reservation**, 팀장의 **origin/feature/loan → Checkout** 중 본인 브랜치로 내려받습니다. 다른 사람이 작업한 브랜치인지 불확실하면 팀장에게 먼저 확인합니다.

기존 브랜치를 삭제하거나 덮어써서 새로 만들지 않습니다. 개인 브랜치에 최신 `develop` 변경을 합치는 작업은 9절의 설명을 따릅니다.

<a id="upload"></a>

## 7. 코드 수정, Commit, Push

### 7.1 담당 파일 수정과 변경 확인

1. 현재 브랜치가 본인의 `feature/...`인지 확인하고 코드를 수정합니다.
2. **Commit 창 (`Alt+0`)**에서 수정 파일을 확인합니다. 새 파일은 **Unversioned Files**에 나타날 수 있습니다.
3. 파일을 선택하거나 더블클릭해 **Diff**에서 바뀐 줄을 읽습니다. 의도하지 않은 전체 파일 변경이나 공통 파일 수정이 없는지 확인합니다.
4. 실제 기능 개발이라면 해당 기능의 테스트와 5절의 일반·UI 테스트를 진행하고 실제 결과를 기록합니다.

담당 파일은 A의 `BookService`/`BookController`/`book.fxml`/`BookServiceTest`, B의 `MemberService`/`MemberController`/`member.fxml`/`MemberServiceTest`, C의 `RoomReservationService`/`RoomReservationController`/`room.fxml`/팀룸 기본 계약 테스트입니다. 팀장은 `LoanService`/`LoanController`/`loan.fxml`과 전체 통합을 담당합니다. 자세한 경로와 API 계약은 [DEVELOPMENT](DEVELOPMENT.md)를 확인합니다.

Clone·실행과 코드 흐름 학습을 마친 뒤 협업 절차도 연습하려면 팀장과 합의한 작은 변경으로 진행할 수 있습니다. 예를 들어 개인 브랜치에서 **Project 창 → docs 우클릭 → New → File**로 A는 `ONBOARDING_BOOK.md`, B는 `ONBOARDING_MEMBER.md`, C는 `ONBOARDING_ROOM.md`를 만들고 본인이 확인한 개발 환경을 간단히 적습니다. 실제 기능을 구현하지 않았다면 기능 구현 Commit처럼 적지 마세요. 연습 PR의 구분과 종료 방법은 [8절](#pr)을 따릅니다.

### 7.2 Commit 작성

**IntelliJ 메뉴로 진행합니다.**

1. **Git → Commit (`Ctrl+K`)** 또는 **Commit 창**을 엽니다.
2. 이번 작업에 해당하는 파일만 선택합니다. 새 파일도 포함해야 하는지 확인합니다. **Staging Area**를 사용하는 설정이라면 필요한 파일을 **Stage (+)** 한 뒤 Commit합니다.
3. 메시지에 무엇을 바꿨는지 적습니다. 기존 Commit의 영어 형식에 맞춘 예: `feat: validate duplicate book IDs`, `feat: implement member search`, `docs: record book development setup`.
4. 처음에는 **Commit** 버튼으로 로컬 기록을 만듭니다. **Amend**는 선택하지 않습니다.
5. 작성자 이름·이메일 설정 창이 뜨면 본인 정보를 입력합니다. **Git 창 (`Alt+9`) → Log**에서 새 Commit을 확인합니다.

현재 프로젝트 문서에는 Commit 메시지 언어에 대한 별도 규칙이 없습니다. 위 예시는 기존 이력의 영어 형식에 맞춘 것이며, 팀에서 정한 규칙이 있다면 그 규칙을 우선합니다.

**이름·이메일을 Terminal에서 설정해야 할 때의 대안입니다.** Clone한 프로젝트에서 실행하며 예시를 본인 정보로 바꿉니다.

```powershell
git config user.name "본인 이름"
git config user.email "본인 GitHub에 등록한 이메일"
```

이 설정은 현재 저장소의 Commit 작성자 정보이며 GitHub 로그인 설정과는 별개입니다. GitHub 이메일 공개를 원하지 않으면 GitHub **Settings → Emails**에 표시된 본인의 `noreply` 이메일을 사용할 수 있습니다. ([JetBrains Commit 안내](https://www.jetbrains.com/help/idea/commit-and-push-changes.html))

### 7.3 Push 진행

**IntelliJ 메뉴로 진행합니다.**

1. **Git → Push (`Ctrl+Shift+K`)**를 엽니다.
2. 원격이 프로젝트의 **origin**인지 확인합니다. 필요하면 **Git → Manage Remotes**에서 `https://github.com/Eafia11/oop-team-project.git`인지 확인합니다.
3. 보내는 브랜치와 받는 브랜치를 확인합니다. A는 `feature/book → origin/feature/book`, B는 `feature/member → origin/feature/member`, C는 `feature/room-reservation → origin/feature/room-reservation`이어야 합니다. 팀장의 기능 브랜치는 `feature/loan`입니다.
4. 첫 Push에서 원격 브랜치를 만든다는 안내가 나오면 **동일한 개인 브랜치 이름**인지 확인합니다.
5. 전송할 Commit과 파일을 확인하고 **Push**를 누릅니다.
6. 브라우저에서 저장소의 브랜치 목록을 개인 브랜치로 바꾸고 새 Commit이 올라왔는지 확인합니다.

**Commit만 하면 GitHub에는 올라가지 않습니다.** Push가 필요합니다. 반대로 Push까지 했어도 `develop`에 합쳐진 것은 아니며 PR 검토 단계가 남아 있습니다. `main`이나 `develop`이 Push 대상으로 보이면 취소하고 본인 브랜치를 다시 확인합니다. ([JetBrains Push 안내](https://www.jetbrains.com/help/idea/commit-and-push-changes.html))

**같은 작업을 하는 Terminal 대안입니다.** 먼저 `git branch --show-current`로 현재 브랜치가 본인 기능 브랜치인지 확인하고, Commit을 만든 뒤 본인에 해당하는 명령만 실행합니다. 위 IntelliJ Push와 중복해서 실행할 필요는 없습니다.

팀원 A (`feature/book`에서):

```powershell
git push -u origin feature/book
```

팀원 B (`feature/member`에서):

```powershell
git push -u origin feature/member
```

팀원 C (`feature/room-reservation`에서):

```powershell
git push -u origin feature/room-reservation
```

`-u`는 로컬 브랜치가 같은 이름의 원격 브랜치를 추적하도록 연결하는 옵션입니다. 첫 Push 이후에는 본인 기능 브랜치에서 `git push`만 사용해도 됩니다.

<a id="pr"></a>

## 8. GitHub에서 Pull Request 생성

### 8.1 연습 PR과 실제 기능 개발 PR 구분

- **연습 PR:** 제목에 `[연습]`을 붙입니다. 예: `[연습] 도서 담당 개발 환경 기록`. 설명에는 협업 절차 연습 목적, 실제로 확인한 내용, 기능 구현 여부를 적습니다. 기능 구현이나 Merge가 연습 완료 조건은 아닙니다.
- **실제 기능 개발 PR:** 구현한 기능을 제목에 적고, 담당 API·화면 연결 범위와 실제 테스트 결과, 남은 TODO를 설명합니다. [DEVELOPMENT](DEVELOPMENT.md)의 리뷰·검증 절차를 거쳐 팀장이 Merge합니다.

두 종류 모두 아래 생성 절차와 `develop` 대상 브랜치 규칙을 사용합니다.

**브라우저의 GitHub 웹사이트에서 진행합니다.**

1. [프로젝트 저장소](https://github.com/Eafia11/oop-team-project)에 접속합니다.
2. Push 안내 배너가 있으면 **Compare & pull request**를 누릅니다. 배너가 없으면 **Pull requests → New pull request**를 누릅니다.
3. 대상 저장소가 `Eafia11/oop-team-project`인지 확인합니다.
4. **base: develop**을 선택합니다. `base`는 변경을 받을 공통 브랜치입니다. 기본값이 `main`이면 반드시 바꿉니다.
5. **compare**는 A의 경우 **feature/book**, B의 경우 **feature/member**, C의 경우 **feature/room-reservation**을 선택합니다. `compare`는 내가 작업한 브랜치입니다.
6. 변경 파일을 읽고 제목과 설명을 작성합니다.
7. **Create pull request**를 누릅니다. **Reviewers**에서 팀장을 지정할 수 있으면 지정하고, 지정할 수 없다면 팀장에게 PR 링크를 전달합니다.

| 담당 | base (받을 곳) | compare (내 변경) |
| --- | --- | --- |
| 팀원 A | `develop` | `feature/book` |
| 팀원 B | `develop` | `feature/member` |
| 팀원 C | `develop` | `feature/room-reservation` |
| 팀장 | `develop` | `feature/loan` |

PR 설명은 다음 틀을 사용하되, 각 항목을 **실제 작업 내용으로 바꿔서** 작성합니다. 연습 PR에서는 첫 항목에 연습 목적과 문서 변경 범위를 적고, 기능 구현이나 테스트를 하지 않았다면 그대로 명시합니다.

```markdown
## 변경 내용
- 구현한 기능과 화면 연결 범위:

## 확인한 내용
- 실행한 명령과 실제 성공/실패 결과:
- 직접 확인한 화면:
- 실행하지 못한 테스트와 이유:

## 남은 작업과 공유 사항
- 남은 TODO:
- 공통 API 영향 또는 팀장과 협의할 내용:
```

PR을 만들기 위한 두 브랜치 사이에 Commit 차이가 없으면 비교할 내용이 나오지 않습니다. 개인 브랜치에 변경을 Commit하고 Push했는지 확인해 주세요. ([GitHub PR 생성 안내](https://docs.github.com/en/pull-requests/how-tos/create-pull-requests/creating-a-pull-request))

실제 기능 개발 PR은 팀장이 변경과 테스트 결과를 검토한 뒤 **Merge**합니다. 팀원은 검토 없이 직접 Merge하지 않습니다. 수정 요청이 있으면 **같은 개인 브랜치**에서 수정 → Commit → Push하면 기존 열린 PR에 반영됩니다. 수정할 때마다 새 PR을 만들 필요는 없습니다.

Merge 후에는 작업 폴더를 정리하고 `develop`으로 전환하여 6.1절의 Pull 절차로 통합 결과를 받습니다. 같은 개인 브랜치를 다음 작업에 재사용할지, 새 브랜치로 진행할지는 팀장과 확인합니다. `main` 반영은 [DEVELOPMENT](DEVELOPMENT.md)의 별도 리뷰·PR 절차를 따릅니다.

<a id="practice-pr"></a>

### 8.2 연습 완료 후 Merge하지 않고 Close하기

연습용 변경을 공통 코드에 반영할 필요가 없다면 팀장과 확인한 뒤 **Merge 없이 Close**할 수 있습니다.

1. 저장소의 **Pull requests**에서 본인의 `[연습]` PR을 엽니다.
2. 연습 완료 여부와 확인한 내용을 설명에 정리합니다. 필요하면 `협업 절차 연습 완료. 공통 코드에 반영하지 않고 종료합니다.`와 같이 댓글을 남깁니다.
3. PR 하단의 댓글 입력란 아래에서 **Close pull request**를 누릅니다.
4. 상태가 **Closed**이며 **Merged**가 아닌지 확인합니다. Close만 하면 해당 PR의 변경은 `develop`에 합쳐지지 않습니다. ([GitHub PR 닫기 안내](https://docs.github.com/en/pull-requests/how-tos/merge-and-close-pull-requests/closing-a-pull-request))

Close는 기능 브랜치의 Commit을 지우지 않습니다. 이후 실제 개발에 같은 브랜치를 사용할 때는 연습 변경도 다음 PR에 포함될 수 있으므로, 브랜치 재사용과 연습 변경 정리는 팀장과 확인합니다. 브랜치를 임의로 삭제하거나 Force Push하지 않습니다.

<a id="rules"></a>

## 9. 작업을 이어갈 때의 순서와 주의사항

### 9.1 매번 작업 전후에 확인할 순서

1. 작업 전: **현재 브랜치와 Commit 창의 변경 목록**을 확인합니다.
2. 원격 정보 확인: **Git → Fetch**를 실행합니다.
3. 처음 개인 브랜치를 만들 때: 정리된 작업 폴더에서 `develop` 전환 → `origin/develop` Pull → 개인 브랜치 생성 순서로 진행합니다.
4. 기존 개인 브랜치에서 이어 할 때: 본인 브랜치를 Checkout합니다. 같은 브랜치의 원격 Commit을 받아야 한다면 **Git → Pull**에서 `origin`과 **본인의 feature 브랜치**를 선택합니다. 단순히 `develop`을 Pull한다고 개인 브랜치가 자동으로 최신 통합 상태가 되는 것은 아닙니다.
5. 개인 브랜치에 새 공통 변경이 필요할 때: 미커밋 변경을 먼저 정리하고 팀장과 함께 진행합니다. **Git → Fetch → 개인 브랜치 Checkout → 브랜치 메뉴의 origin/develop → Merge into Current**로 반영할 수 있으나, 충돌이 나면 해결 내용을 합의한 뒤 검증합니다. 기능 브랜치를 처음 만드는 절차와 구분해 주세요.
6. 실제 기능 개발 작업 후: Diff 확인 → 테스트 → Commit → 개인 브랜치로 Push → PR 생성 또는 기존 PR 확인 순서로 진행합니다.

### 9.2 함께 지킬 규칙

- **`main`, `develop`에 직접 Push하지 않습니다.** 팀원은 본인 기능 브랜치로만 Push하고 `develop` 대상 PR을 올립니다.
- **`target/`, `.idea/`, `*.iml`, `.vscode/` 등 빌드 결과와 개인 IDE 설정을 올리지 않습니다.** 현재 [.gitignore](../.gitignore)에 제외 규칙이 있습니다. Commit 목록에 나타나면 제외하고 팀장에게 알립니다. `.gitignore`는 이미 추적 중인 파일을 자동으로 제거하지는 않습니다.
- **`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`는 필요한 공유 파일입니다.** 개인 설정과 혼동해서 삭제하거나 제외하지 않습니다.
- **공통 Model, Repository, ApplicationContext, ViewLoader, 공통 화면과 `pom.xml` 설정은 수정 전에 팀장과 협의합니다.** 담당 Service·Controller·FXML·테스트 위주로 작업합니다.
- **충돌 시 임의로 덮어쓰지 않습니다.** `Accept Yours`, `Accept Theirs`, `Force Push`, `Reset` 등을 내용을 모른 채 선택하지 않습니다.
- **미커밋 변경이 있으면 Pull·Checkout 전에 먼저 보관합니다.** `Ctrl+S`로 저장한 파일도 Commit하지 않았다면 미커밋 상태입니다.

**팀장 확인 사항:** 문서의 규칙만으로 직접 Push가 자동 차단되지는 않습니다. 저장소 관리자는 GitHub **Settings → Branches**에서 `main`과 `develop` 각각의 보호 규칙에 **Require a pull request before merging**이 적용되어 있는지 확인해 주세요. 검토 승인도 강제하려면 **Require approvals** 설정을 함께 확인합니다. 이 문서는 실제 저장소의 보호 규칙이 설정되어 있다고 가정하지 않습니다. ([GitHub 브랜치 보호 설정 안내](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/managing-a-branch-protection-rule))

### 9.3 미커밋 변경을 보관하는 방법

완료된 변경이면 현재 브랜치가 본인의 기능 브랜치인지 확인한 뒤 Commit합니다. 아직 완료하지 못했다면 Commit 창에서 변경 파일 선택 → 오른쪽 클릭 **Shelve Changes**로 임시 보관할 수 있습니다. 새 파일도 포함되는지 확인하고, 보관 후 변경 목록을 다시 점검합니다. **Git → Uncommitted Changes → Stash Changes**를 사용할 수도 있으나 새 파일은 별도 포함 옵션을 확인해야 합니다.

이후 작업할 브랜치로 전환하고 필요한 Pull을 진행한 뒤, 원래 작업하던 개인 브랜치에서 **Shelf → Unshelve** 또는 **Unstash Changes**로 복원합니다. 복원 때도 충돌이 날 수 있으므로 익숙하지 않으면 팀장에게 도움을 요청합니다. `main`이나 `develop`에서 실수로 수정한 상태라면 그곳에 Commit하지 말고, 변경을 보관해 개인 브랜치로 옮기는 방법을 팀장과 확인합니다.

<a id="troubleshoot"></a>

## 10. 자주 발생하는 오류

해결이 어려우면 **현재 브랜치, 수행한 메뉴 또는 명령, 오류 전문, 수정 파일 목록**을 팀장에게 공유해 주세요. 비밀번호·토큰은 가립니다. 아래 명령도 별도 설명이 없으면 프로젝트 루트의 PowerShell에서 실행합니다.

### 10.1 Git 실행 파일을 찾지 못합니다

**원인:** Git이 설치되지 않았거나 IntelliJ의 실행 파일 경로 또는 Terminal의 PATH가 맞지 않을 수 있습니다.

**해결 순서:**

1. `git --version`으로 설치를 확인합니다. 명령을 찾지 못하면 Git for Windows를 설치하고 IntelliJ를 재시작합니다.
2. **Settings → Version Control → Git → Path to Git executable**에서 실제 `git.exe`를 선택합니다.
3. **Test** 버튼으로 확인합니다. IntelliJ에서는 성공하지만 Terminal에서 실패하면 Windows PATH 설정과 Terminal 재시작 여부를 확인합니다.

### 10.2 GitHub 인증 또는 접근 권한 오류가 납니다

**원인:** 다른 계정으로 로그인했거나, 협업 초대를 수락하지 않았거나, 쓰기 권한 또는 인증 정보가 만료되었을 수 있습니다. `Repository not found`, `Authentication failed`, `403` 등의 메시지가 나올 수 있습니다.

**해결 순서:**

1. 브라우저에서 초대를 받은 본인 계정으로 저장소가 열리는지 확인합니다.
2. 초대를 수락했는지 확인하고, 팀장에게 협업자 쓰기 권한을 확인받습니다. 읽기 가능 여부와 Push 권한은 다릅니다.
3. **Settings → Version Control → GitHub**의 계정을 확인하고 **Log In via GitHub**로 다시 인증합니다.
4. **Git → Manage Remotes**에서 `origin` URL이 이 문서의 HTTPS 저장소 주소인지 확인합니다.
5. IntelliJ 재로그인 후에도 다른 계정으로 인증된다면 Windows **자격 증명 관리자 → Windows 자격 증명**의 GitHub 관련 항목이 이전 계정인지 팀장과 확인합니다. 다른 서비스의 자격 증명을 일괄 삭제하지 않습니다. 일반 계정 비밀번호를 HTTPS Git 인증 비밀번호로 반복 입력하지 마세요.

### 10.3 JDK 버전이 맞지 않습니다

**원인:** Project SDK, Maven Runner, Importer, Terminal의 Java가 서로 다를 수 있습니다. `release version 21 not supported`, `invalid target release: 21`, `UnsupportedClassVersionError` 등이 대표적입니다.

**해결 순서:**

1. `java -version`, `javac -version`, `.\mvnw.cmd -version`의 Java가 모두 21인지 확인합니다.
2. 4절의 **Project SDK / Module SDK / Maven Runner JRE / JDK for importer**를 JDK 21로 맞춥니다.
3. `JAVA_HOME`이 JDK 21 홈을 가리키는지 확인하고 Terminal과 IntelliJ를 다시 엽니다.
4. Maven을 동기화한 뒤 `.\mvnw.cmd clean verify`로 다시 확인합니다. 로컬 환경에 맞추려고 `pom.xml`의 Java 버전을 낮추지 않습니다.

### 10.4 Maven 또는 의존성 다운로드가 실패합니다

**원인:** 최초 다운로드 중 네트워크·프록시 문제, Maven 오프라인 모드, 잘못된 JDK, 일시적인 저장소 연결 실패일 수 있습니다. `Could not resolve dependencies`, 전송 실패, 인증서 오류 등이 표시됩니다.

**해결 순서:**

1. 인터넷 연결과 오류에 표시된 다운로드 주소 접근 상태를 확인합니다. 첫 다운로드는 끝날 때까지 기다립니다.
2. 프로젝트 루트에서 실행했는지, `mvnw.cmd`와 `.mvn/wrapper/maven-wrapper.properties`가 있는지 확인합니다.
3. IntelliJ Maven 창의 **Toggle Offline Mode**가 켜져 있다면 끄고 다시 동기화합니다.
4. `.\mvnw.cmd -version`이 성공하는지 먼저 확인한 뒤 다음 명령으로 다시 시도합니다.

   ```powershell
   .\mvnw.cmd -U clean verify
   ```

5. 계속 실패하면 Wrapper 자체 다운로드 실패인지, Maven 시작 후 특정 의존성 실패인지 구분해 오류를 팀장에게 전달합니다. 학교·회사망 프록시나 인증서 문제는 해당 네트워크 설정을 확인합니다. 임의로 인증서 검증을 끄거나 `.m2` 전체를 지우지 않습니다.

### 10.5 JavaFX가 실행되지 않습니다

**원인:** 잘못된 실행 진입점, Maven 의존성 미반영, JDK 불일치, GUI를 표시할 수 없는 환경, FXML·리소스 오류일 수 있습니다.

**해결 순서:**

1. 실제 Windows 데스크톱에서 실행하고 있는지 확인합니다. UI 테스트도 실제 창을 띄울 수 있어야 합니다.
2. JDK 21과 Maven 인식을 확인하고 `.\mvnw.cmd javafx:run`으로 실행합니다. `JavaFX runtime components are missing`이면 `MainApp` 직접 실행 대신 이 명령부터 확인합니다.
3. 오래된 빌드 결과가 의심되면 `.\mvnw.cmd clean javafx:run`으로 다시 실행합니다.
4. `LoadException` 등이 나면 로그의 **Caused by**와 FXML·Controller·리소스 경로를 [CODE_GUIDE](CODE_GUIDE.md)와 대조합니다.
5. 해결되지 않으면 로그를 팀장에게 공유합니다. 일반 실행의 빈 목록과 종료 후 데이터 소멸은 메모리 저장소의 정상 동작입니다. 예상 밖 오류의 일반 안내가 표시되면 콘솔의 원인 로그를 확인하고, 갱신 안내가 뜬 경우 저장 결과를 먼저 확인합니다. 업무가 미구현이라고 단정하지 않습니다.

### 10.6 브랜치가 보이지 않습니다

**원인:** 아직 Fetch하지 않았거나, 브랜치가 로컬에만 있고 Push되지 않았거나, 다른 저장소를 열었을 수 있습니다.

**해결 순서:**

1. **Git → Fetch** 후 브랜치 메뉴에서 검색어·필터를 지우고 **Remote Branches**를 펼칩니다.
2. `origin/develop`이 보이면 **Checkout**합니다. 개인 브랜치는 GitHub에 Push된 경우에만 다른 컴퓨터에서 보입니다.
3. Terminal에서 `git branch -a`로 목록을 확인하고 **Git → Manage Remotes**의 URL도 확인합니다.
4. 원격에도 없다면 팀장에게 확인합니다. `develop`을 대신할 새 브랜치를 `main`에서 임의로 만들지 않습니다.

### 10.7 Push가 거부되거나 Merge 충돌이 발생합니다

**원인:** 권한 부족·공통 브랜치 보호 규칙, 원격 브랜치에 내 컴퓨터에 없는 Commit이 있음(`non-fast-forward`), 같은 줄을 서로 수정함 등이 원인일 수 있습니다.

**해결 순서:**

1. 메시지와 Push 대상을 먼저 확인합니다. `main`·`develop` 보호 규칙에 걸린 경우 개인 기능 브랜치 Push와 PR 방식으로 진행합니다. 인증·권한 문제라면 10.2절을 따릅니다.
2. `non-fast-forward`라면 미커밋 작업을 보관하고 **Fetch**한 뒤 **Git 창 → Log**에서 로컬과 원격 차이를 팀장과 확인합니다. **Force Push로 해결하지 않습니다.**
3. 원격의 본인 기능 브랜치 변경을 가져와야 한다면 그 개인 브랜치에서 해당 원격 브랜치를 Pull합니다. 6.1절의 `--ff-only`는 이력이 갈라지면 멈추므로, 거부되면 팀장과 Merge 등 반영 방식을 정합니다.
4. 충돌 창이 나오면 작업을 멈추고 충돌 파일과 양쪽 변경 의도를 팀장과 확인합니다. IntelliJ의 **Merge / Resolve Conflicts** 화면에서 한쪽 전체를 임의로 선택하지 않습니다.
5. 합의한 내용으로 해결 후 일반 테스트·UI 테스트·관련 화면을 확인합니다. 충돌 해결 Commit과 개인 브랜치 Push를 마치고 PR을 다시 검토받습니다.
6. GitHub PR에 충돌이 표시돼도 팀장과 함께 같은 방식으로 개인 브랜치에 최신 `develop`을 반영합니다. 웹에서 내용을 모른 채 충돌을 확정하거나 공통 브랜치를 덮어쓰지 않습니다.

<a id="checklist"></a>

## 11. 팀원 확인 체크리스트

직접 완료한 항목만 `[x]`로 바꿔 주세요. 아래는 아직 확인되지 않은 빈 체크리스트입니다.

### 11.1 첫 목표: Clone과 실행

- [ ] Git 설치 및 IntelliJ의 Git 경로 Test 완료
- [ ] IntelliJ 설정 및 GitHub 계정 연결 완료
- [ ] GitHub 협업 초대 수락 및 본인 계정으로 프로젝트 저장소 열람 확인
- [ ] JDK 21 설정 완료 (Project SDK, Maven, Terminal 확인)
- [ ] GitHub 프로젝트 Clone 완료
- [ ] 최종 소스 브랜치 `final/team12-submission`과 README의 검증 기준 소스 확인
- [ ] Maven 프로젝트 인식 및 동기화 완료
- [ ] JavaFX 프로그램 실행 성공
- [ ] 개발 샘플 실행과 일반 실행의 차이 확인

<a id="learning-checklist"></a>

### 11.2 코드 흐름 학습

[5.6절](#learn-pipeline)과 CODE_GUIDE를 읽고, 해당 코드를 찾거나 역할을 설명할 수 있을 때 표시합니다. 기능 구현 완료를 뜻하는 체크리스트가 아닙니다.

- [ ] Launcher의 JavaFX 시작과 MainApp의 Context·창 구성 역할 이해
- [ ] ApplicationContext의 공유 Repository·Service 조립과 ViewLoader의 Controller 의존성 주입 이해
- [ ] FXML의 `fx:id`·`onAction`과 Controller의 `@FXML` 필드·이벤트 메서드 연결 이해
- [ ] Controller → Service → Model/Repository의 실제 업무 책임과 흐름 이해
- [ ] 본인 담당 Service·Controller·선택 객체·오류 처리와 관련 테스트 위치 확인

### 11.3 이후 협업 연습과 실제 개발

첫 Clone·실행 학습 이후 진행할 항목입니다. 테스트는 실제 기능 개발 PR의 검증 절차를 따르고, 연습에서는 실행 여부를 사실대로 기록합니다.

- [ ] 개인 기능 브랜치 Push를 위한 쓰기 권한을 팀장에게 확인
- [ ] 일반 테스트 및 UI 포함 테스트를 직접 실행하고 실제 결과 확인
- [ ] 개인 기능 브랜치 생성 또는 기존 본인 브랜치 Checkout 완료
- [ ] 연습용 Commit 및 개인 브랜치 Push 완료
- [ ] PR의 base는 `develop`, compare는 본인 기능 브랜치임을 이해
- [ ] `[연습]` PR과 실제 기능 개발 PR의 차이 및 생성 방법 이해
- [ ] 연습 PR을 필요에 따라 Merge 없이 Close하는 절차 이해
- [ ] 실제 기능 개발 PR의 팀장 검토·테스트 확인 후 Merge 절차 이해

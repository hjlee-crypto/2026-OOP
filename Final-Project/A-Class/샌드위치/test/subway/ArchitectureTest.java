package subway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 패키지 의존 방향 검사. 설계 개선이 나중에 다시 깨지지 않도록 막는다.
 * - domain(핵심 규칙)은 ui·web·service·repository를 몰라야 한다. 화면을 바꿔도 도메인은 그대로 둘 수 있게.
 * - service는 저장소 인터페이스만 알고, 메모리 구현(Memory...) 같은 구체 클래스는 몰라야 한다 (의존성 역전).
 */
class ArchitectureTest {

    @Test
    @DisplayName("domain 패키지는 ui·web·service·repository·AppContext를 import하지 않는다")
    void domainDoesNotDependOnOuterLayers() throws IOException {
        List<String> violations = findImports(Path.of("src", "subway", "domain"), List.of(
                "import subway.ui", "import subway.web", "import subway.service", "import subway.repository",
                "import subway.AppContext", "import subway.DemoData"));
        assertEquals(List.of(), violations); // 실패하면 어떤 파일의 어떤 import인지 그대로 표시된다
    }

    @Test
    @DisplayName("service 패키지는 저장소 인터페이스에만 의존하고 구체 구현(Memory...)·DataStore를 모른다")
    void servicesDependOnRepositoryInterfaces() throws IOException {
        List<String> violations = findImports(Path.of("src", "subway", "service"), List.of(
                "import subway.repository.Memory", "import subway.repository.DataStore",
                "import subway.ui", "import subway.web"));
        assertEquals(List.of(), violations);
    }

    private static List<String> findImports(Path folder, List<String> forbidden) throws IOException {
        assertTrue(Files.isDirectory(folder)); // 프로젝트 폴더에서 실행해야 한다
        try (Stream<Path> files = Files.walk(folder)) {
            return files
                    .filter(p -> p.toString().endsWith(".java"))
                    .flatMap(file -> forbiddenImports(file, forbidden))
                    .toList();
        }
    }

    private static Stream<String> forbiddenImports(Path file, List<String> forbidden) {
        try {
            return Files.readAllLines(file).stream()
                    .map(String::trim)
                    .filter(line -> forbidden.stream().anyMatch(line::startsWith))
                    .map(line -> file.getFileName() + ": " + line);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}

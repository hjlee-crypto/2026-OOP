package subway;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 프로젝트 폴더(web/index.html이 있는 곳)를 찾는다.
 * 압축을 풀면서 폴더가 한 겹 더 생기거나(예: 다운로드\subway-order-app_(2)\subway-order-app),
 * IntelliJ에서 바깥 폴더를 열어 실행 위치가 달라져도 웹 화면 파일과 저장 파일을 같은 곳에서 찾게 한다.
 */
public final class ProjectPaths {

    private ProjectPaths() {
    }

    public static Path root() {
        Path current = Path.of("").toAbsolutePath();
        List<Path> candidates = new ArrayList<>();
        candidates.add(current);                // 1. 실행한 폴더
        candidates.addAll(classLocationParents()); // 2. 컴파일된 코드(target/classes) 위치에서 위로
        candidates.addAll(subfolders(current));    // 3. 실행한 폴더 바로 아래 (폴더가 한 겹 더 생긴 경우)
        return candidates.stream()
                .filter(p -> Files.isRegularFile(p.resolve("web").resolve("index.html")))
                .findFirst()
                .orElse(current);
    }

    private static List<Path> classLocationParents() {
        List<Path> result = new ArrayList<>();
        try {
            Path p = Path.of(ProjectPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            while (p != null) {
                result.add(p);
                p = p.getParent();
            }
        } catch (Exception ignored) {
            // 코드 위치를 알 수 없는 실행 환경이면 건너뛴다
        }
        return result;
    }

    private static List<Path> subfolders(Path folder) {
        try (Stream<Path> children = Files.list(folder)) {
            return children.filter(Files::isDirectory).toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}

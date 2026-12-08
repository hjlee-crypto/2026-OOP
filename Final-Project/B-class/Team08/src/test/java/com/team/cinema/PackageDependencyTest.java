package com.team.cinema;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 패키지 의존 방향(순환 없음)을 소스 import 로 검사한다.
 *   common ← seat ← movie, payment   (화살표 방향으로만 의존할 수 있다)
 */
class PackageDependencyTest {
    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "common", Set.of(),
            "seat", Set.of("common"),
            "movie", Set.of("seat", "common"),
            "payment", Set.of("seat", "common"));

    private static final Pattern IMPORT =
            Pattern.compile("^import\\s+(?:static\\s+)?com\\.team\\.cinema\\.(\\w+)\\.", Pattern.MULTILINE);

    @Test
    void 패키지는_허용된_방향으로만_의존한다() throws IOException {
        Path root = Path.of("src/main/java/com/team/cinema");
        List<String> violations = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                Path rel = root.relativize(file);
                if (rel.getNameCount() < 2) continue;   // CinemaApplication
                String from = rel.getName(0).toString();
                Matcher m = IMPORT.matcher(Files.readString(file));
                while (m.find()) {
                    String to = m.group(1);
                    if (!to.equals(from) && !ALLOWED.getOrDefault(from, Set.of()).contains(to))
                        violations.add(rel + " -> " + to);
                }
            }
        }
        assertTrue(violations.isEmpty(), "허용되지 않은 패키지 의존: " + violations);
    }
}

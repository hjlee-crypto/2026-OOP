package cinema.auth;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 메모리 저장소를 상속해 "저장할 때마다 파일에도 기록"하도록 확장한 저장소.
 * 한 줄 = 회원 1명 (탭 구분: 아이디, 이름, 비밀번호 해시). 프로그램을 다시 켜도 회원이 유지된다.
 */
public class FileUserRepository extends InMemoryUserRepository {
    private final Path file;

    public FileUserRepository(Path file) {
        this.file = file;
        load();
    }

    private void load() {
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split("\t", -1);
                if (p.length == 3 && !p[0].isEmpty()) {
                    super.save(new User(p[0], p[1], p[2]));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("회원 파일을 읽지 못했습니다: " + file, e);
        }
    }

    @Override
    public void save(User user) {
        super.save(user);
        List<String> lines = new ArrayList<>();
        for (User u : all()) {
            lines.add(String.join("\t", u.getId(), u.getName(), u.getPasswordHash()));
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("회원 파일을 저장하지 못했습니다: " + file, e);
        }
    }
}

package subway.repository;

import subway.exception.DataStoreException;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

/**
 * 메모리 저장소(MemoryUserRepository·MemoryOrderRepository)를 파일 하나에 저장하고 불러온다 (Java 직렬화).
 * 메뉴판은 코드로 매번 다시 만들기 때문에 저장하지 않는다.
 */
public class DataStore {

    /** 파일에 저장되는 묶음 */
    public record Snapshot(MemoryUserRepository users, MemoryOrderRepository orders) implements Serializable {
    }

    private final Path file;

    public DataStore(Path file) {
        this.file = file;
    }

    public void save(MemoryUserRepository users, MemoryOrderRepository orders) {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (OutputStream os = Files.newOutputStream(temp);
             ObjectOutputStream out = new ObjectOutputStream(os)) {
            out.writeObject(new Snapshot(users, orders));
        } catch (IOException e) {
            throw new DataStoreException("데이터를 저장하지 못했습니다: " + e.getMessage());
        }
        try {
            // 임시 파일에 다 쓴 뒤 교체해서, 저장 도중 꺼져도 기존 파일이 깨지지 않게 한다
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataStoreException("데이터 파일을 교체하지 못했습니다: " + e.getMessage());
        }
    }

    /** 저장 파일이 없으면 빈 값. 파일이 깨졌거나 코드 구조가 바뀌어 읽을 수 없으면 예외. */
    public Optional<Snapshot> load() {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try (InputStream is = Files.newInputStream(file);
             ObjectInputStream in = new ObjectInputStream(is)) {
            return Optional.of((Snapshot) in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new DataStoreException("저장된 데이터를 읽지 못했습니다 (" + e.getClass().getSimpleName() + ")");
        }
    }

    public Path getFile() {
        return file;
    }
}

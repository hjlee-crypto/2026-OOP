package cinema.repository;

import cinema.exception.CinemaException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * CinemaData 객체를 파일 하나에 통째로 저장한다. (Java 직렬화 사용)
 * 직렬화: 객체를 바이트로 바꿔 파일에 쓰는 기능. 저장 대상 클래스는 Serializable을 구현해야 한다.
 */
// [검토] 실제 프로그램용 저장 방식. 파일 위치는 Main의 DATA_FILE (홈 폴더/cinema-data.dat)
public class FileDataStore implements DataStore {

    private final File file;

    public FileDataStore(String fileName) {
        this.file = new File(fileName);
    }

    @Override
    public CinemaData load() {
        if (!file.exists()) {
            return null;   // 처음 실행이면 저장 파일이 없다.
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            // [검토] 읽어온 건 Object 타입이라 CinemaData로 형변환 (객체 안의 영화·회차·예약이 한꺼번에 복원됨)
            return (CinemaData) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // 파일이 깨졌거나 클래스 구조가 바뀌어 읽을 수 없으면 새로 시작한다.
            System.out.println("저장 파일을 읽지 못해 새 데이터로 시작합니다: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void save(CinemaData data) {
        // try-with-resources: 블록이 끝나면 파일을 자동으로 닫는다.
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(data);
        } catch (IOException e) {
            // [검토] IOException(검사형 예외)을 우리 예외로 바꿔 던짐 → 화면에서 같은 방식으로 메시지 표시
            throw new CinemaException("데이터 저장에 실패했습니다: " + e.getMessage());
        }
    }
}

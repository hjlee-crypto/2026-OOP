package subway.exception;

/** 데이터 파일 저장·불러오기 실패 */
public class DataStoreException extends SubwayException {

    public DataStoreException(String message) {
        super(message);
    }
}

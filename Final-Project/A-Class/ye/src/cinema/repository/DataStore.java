package cinema.repository;

/**
 * 데이터를 "어디에" 저장할지에 대한 규약.
 *
 * 서비스 클래스는 이 인터페이스만 알고 있다.
 * 그래서 실제 프로그램은 FileDataStore(파일 저장),
 * 테스트는 MemoryDataStore(저장 안 함)로 바꿔 끼울 수 있다. (의존 역전 원칙, DIP)
 */
public interface DataStore {

    /** 저장된 데이터를 불러온다. 저장된 것이 없으면 null을 돌려준다. */
    // [검토] Main에서 프로그램 시작할 때 한 번 호출 (null이면 SampleData로 시작)
    CinemaData load();

    /** 현재 데이터를 저장한다. */
    // [검토] 서비스에서 데이터가 바뀔 때마다(예매·취소·영화/회차 등록) 호출
    void save(CinemaData data);
}

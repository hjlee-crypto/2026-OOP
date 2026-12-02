package cinema.repository;

/**
 * 파일에 저장하지 않는 DataStore. 테스트할 때 실제 저장 파일을 건드리지 않으려고 사용한다.
 * 서비스 코드는 하나도 바꾸지 않고 저장 방식만 바꿀 수 있다는 것을 보여준다.
 */
// [검토] FeatureTest에서 사용 → 테스트를 돌려도 내 cinema-data.dat 파일이 바뀌지 않음
//        FileDataStore와 같은 인터페이스라 서비스 입장에서는 둘이 구분되지 않음 (다형성 + DIP)
public class MemoryDataStore implements DataStore {

    private CinemaData saved;

    @Override
    public CinemaData load() {
        return saved;
    }

    @Override
    public void save(CinemaData data) {
        this.saved = data;
    }
}

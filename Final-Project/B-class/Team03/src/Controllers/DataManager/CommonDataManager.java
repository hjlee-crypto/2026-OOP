package Controllers.DataManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

// 모든 DataManager가 공통적으로 사용하는 자료 관리 클래스
public abstract class CommonDataManager<T> {

    protected List<T> data;

    public CommonDataManager() {
        this.data = new ArrayList<>();
    }

    // 전체 데이터 반환 (외부에서 내부 목록을 직접 수정할 수 없도록 복사)
    public List<T> getData() {
        return new ArrayList<>(data);
    }

    // 전체 데이터 교체
    public void setData(List<T> data) {
        this.data = data == null
                ? new ArrayList<>()
                : new ArrayList<>(data);
    }

    // 데이터 추가
    public boolean addData(T object) {
        if (object == null || data.contains(object))
            return false;

        return data.add(object);
    }

    // 데이터 삭제
    public boolean removeData(T object) {
        return data.remove(object);
    }

    // 전체 데이터 초기화
    public void clearData() {
        data.clear();
    }

    // 데이터 개수 반환
    public int getDataCount() {
        return data.size();
    }

    // 데이터 존재 여부 확인
    public boolean containsData(T object) {
        return data.contains(object);
    }

    // 조건에 부합하는 데이터 검색
    public List<T> getData(Predicate<T> condition) {
        List<T> result = new ArrayList<>();

        for (T object : data) {
            if (condition.test(object))
                result.add(object);
        }

        return result;
    }
}

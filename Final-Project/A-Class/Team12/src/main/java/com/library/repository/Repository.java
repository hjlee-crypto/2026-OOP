package com.library.repository;

import java.util.List;
import java.util.Optional;

/** Service가 의존하는 저장소 계약. 향후 JSON 구현도 동일 계약을 따른다. */
public interface Repository<T, ID> {
    Optional<T> findById(ID id);
    /** 수정 불가능한 목록 스냅샷. 비어 있으면 빈 목록을 반환한다. */
    List<T> findAll();
    /** 같은 ID는 교체한다(upsert). 등록 중복 등 업무 검증은 Service 책임이다. */
    void save(T entity);
    /** 실제로 삭제한 경우 true, 없는 ID면 false. */
    boolean deleteById(ID id);
}

// 경로: src/com/library/repository/InMemoryRepository.java
package com.library.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * 메모리(Map) 기반 제네릭 저장소 구현체
 */
// [SOLID-SRP] 메모리 저장/조회만 담당
public class InMemoryRepository<T, ID> implements Repository<T, ID> {

    // [OOP-캡슐화] 내부 저장 구조는 외부에 노출하지 않음 (삽입 순서 유지)
    private final Map<ID, T> store = new LinkedHashMap<>();
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor);
    }

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "저장할 엔티티가 null입니다.");
        store.put(idExtractor.apply(entity), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        // 방어적 복사로 내부 Map 보호
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(ID id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(ID id) {
        return store.containsKey(id);
    }
}

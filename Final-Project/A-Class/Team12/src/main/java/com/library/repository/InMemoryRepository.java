package com.library.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/** 앱 실행 동안만 유지한다. 현재 단일 JavaFX 스레드에서 사용하며 스레드 안전하지 않다. */
public final class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final Map<ID, T> entities = new LinkedHashMap<>();
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor, "idExtractor");
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(entities.get(Objects.requireNonNull(id, "id")));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(entities.values());
    }

    @Override
    public void save(T entity) {
        Objects.requireNonNull(entity, "entity");
        ID id = Objects.requireNonNull(idExtractor.apply(entity), "entity id");
        entities.put(id, entity);
    }

    @Override
    public boolean deleteById(ID id) {
        return entities.remove(Objects.requireNonNull(id, "id")) != null;
    }
}

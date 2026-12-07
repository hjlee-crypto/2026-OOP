package com.library.support;

import com.library.repository.InMemoryRepository;
import com.library.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/** 저장과 조회마다 동등한 새 객체를 사용한다. 실제 DB를 추가하지 않는 계약 검증 대역이다. */
public final class CopyingRepository<T, ID> implements Repository<T, ID> {
    private final InMemoryRepository<T, ID> delegate;
    private final UnaryOperator<T> copy;

    public CopyingRepository(Function<T, ID> key, UnaryOperator<T> copy) {
        delegate = new InMemoryRepository<>(key);
        this.copy = copy;
    }

    @Override public Optional<T> findById(ID id) { return delegate.findById(id).map(copy); }
    @Override public List<T> findAll() { return delegate.findAll().stream().map(copy).toList(); }
    @Override public void save(T entity) { delegate.save(copy.apply(java.util.Objects.requireNonNull(entity))); }
    @Override public boolean deleteById(ID id) { return delegate.deleteById(id); }
}

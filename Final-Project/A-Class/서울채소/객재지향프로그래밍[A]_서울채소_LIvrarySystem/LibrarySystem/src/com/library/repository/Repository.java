// 경로: src/com/library/repository/Repository.java
package com.library.repository;

import java.util.List;
import java.util.Optional;

/**
 * 제네릭 저장소 인터페이스
 */
// [OOP-추상화] 저장 방식(메모리/DB)을 감춘 저장소 계약
// [SOLID-DIP] 서비스는 구현체가 아닌 이 인터페이스에 의존
public interface Repository<T, ID> {

    /** 저장(같은 ID면 덮어씀) */
    T save(T entity);

    /** ID로 조회 */
    Optional<T> findById(ID id);

    /** 전체 조회 */
    List<T> findAll();

    /** ID로 삭제 */
    void delete(ID id);

    /** 존재 여부 */
    boolean existsById(ID id);
}

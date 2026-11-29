// 경로: src/com/library/service/Searchable.java
package com.library.service;

import java.util.List;

/**
 * 키워드 검색 기능 인터페이스
 */
// [OOP-추상화] 검색 행위만 추상화
// [SOLID-ISP] 검색이 필요한 서비스만 구현하는 작은 인터페이스
public interface Searchable<T> {

    /** 키워드 통합 검색 */
    List<T> search(String keyword);
}

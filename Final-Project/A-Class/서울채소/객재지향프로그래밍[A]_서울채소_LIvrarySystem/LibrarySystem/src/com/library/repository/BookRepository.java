// 경로: src/com/library/repository/BookRepository.java
package com.library.repository;

import com.library.domain.Book;

/**
 * 도서 저장소
 */
// [OOP-상속] 제네릭 메모리 저장소를 상속해 ID 추출 방식만 지정
public class BookRepository extends InMemoryRepository<Book, Long> {

    public BookRepository() {
        super(Book::getId);
    }
}

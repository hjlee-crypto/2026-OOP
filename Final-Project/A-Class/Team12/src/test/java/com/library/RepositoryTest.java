package com.library;

import com.library.model.Book;
import com.library.repository.InMemoryRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    private Book book(String id, String title) {
        return new Book(id, "same-isbn", title, "저자", "출판사", 2026);
    }

    @Test
    void keysByCopyIdRatherThanIsbnAndReplacesById() {
        var repository = new InMemoryRepository<Book, String>(Book::getBookId);
        repository.save(book("b1", "첫 소장본"));
        repository.save(book("b2", "두 번째 소장본"));
        repository.save(book("b1", "수정된 제목"));
        assertEquals(2, repository.findAll().size());
        assertEquals("수정된 제목", repository.findById("b1").orElseThrow().getTitle());
        assertEquals("두 번째 소장본", repository.findById("b2").orElseThrow().getTitle());
    }

    @Test
    void snapshotsCannotModifyRepositoryOrChangeAfterLaterWrites() {
        var repository = new InMemoryRepository<Book, String>(Book::getBookId);
        var first = book("b1", "첫 소장본");
        repository.save(first);
        var snapshot = repository.findAll();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        repository.save(book("b2", "두 번째 소장본"));
        repository.deleteById("b1");
        assertEquals(1, snapshot.size());
        assertSame(first, snapshot.getFirst());
        assertEquals("b2", repository.findAll().getFirst().getBookId());
    }

    @Test
    void missingIdsAndNullsHaveExplicitBehavior() {
        var repository = new InMemoryRepository<Book, String>(Book::getBookId);
        assertTrue(repository.findById("missing").isEmpty());
        assertFalse(repository.deleteById("missing"));
        repository.save(book("b1", "도서"));
        assertTrue(repository.deleteById("b1"));
        assertThrows(NullPointerException.class, () -> repository.save(null));
        assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertThrows(NullPointerException.class, () -> repository.deleteById(null));
        var nullKeyRepository = new InMemoryRepository<Book, String>(b -> null);
        assertThrows(NullPointerException.class, () -> nullKeyRepository.save(book("b1", "도서")));
    }
}

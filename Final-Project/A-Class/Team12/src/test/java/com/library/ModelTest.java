package com.library;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.StudentMember;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 4);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingIdentifiers(String id) {
        Class<? extends RuntimeException> expected = id == null
                ? NullPointerException.class : IllegalArgumentException.class;
        assertThrows(expected, () -> new Book(id, "isbn", "제목", "저자", "출판사", 2026));
        assertThrows(expected, () -> new StudentMember(id, "회원", "010-1234-5678", DATE));
        assertThrows(expected, () -> new Loan(id, "b1", "m1", DATE, DATE.plusDays(14)));
    }

    @Test
    void validatesRequiredBookAndMemberData() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Book("b1", "", "제목", "저자", "출판사", 2026)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Book("b1", "isbn", " ", "저자", "출판사", 2026)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Book("b1", "isbn", "제목", "", "출판사", 2026)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Book("b1", "isbn", "제목", "저자", "", 2026)),
                () -> assertThrows(IllegalArgumentException.class, () -> new StudentMember("m1", "", "010", DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> new StudentMember("m1", "회원", " ", DATE)),
                () -> assertThrows(NullPointerException.class, () -> new StudentMember("m1", "회원", "010", null)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 10000})
    void rejectsInvalidPublicationYear(int year) {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("b1", "isbn", "제목", "저자", "출판사", year));
    }

    @Test
    void validatesLoanDatesAndReferences() {
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> new Loan("l1", "b1", "m1", null, DATE)),
                () -> assertThrows(NullPointerException.class, () -> new Loan("l1", "b1", "m1", DATE, null)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Loan("l1", "", "m1", DATE, DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Loan("l1", "b1", " ", DATE, DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Loan("l1", "b1", "m1", DATE, DATE.minusDays(1))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14), DATE.minusDays(1))));
    }

    @Test
    void returnStateComesOnlyFromLoanAndLateReturnsRemainValid() {
        var active = new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14));
        var returned = new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14), DATE.plusDays(20));
        assertFalse(active.isReturned());
        assertNull(active.getReturnDate());
        assertTrue(returned.isReturned());
        assertEquals(DATE.plusDays(20), returned.getReturnDate());
    }
}

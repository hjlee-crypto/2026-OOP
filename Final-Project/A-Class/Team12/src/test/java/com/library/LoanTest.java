package com.library;

import com.library.model.Loan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {
    private static final LocalDate LOAN_DATE = LocalDate.of(2026, 11, 4);
    private static final LocalDate DUE_DATE = LOAN_DATE.plusDays(14);

    @ParameterizedTest
    @CsvSource({"-15, false", "-1, false", "0, false", "1, true", "30, true"})
    void overdueStartsTheDayAfterDueDate(int daysAfterDueDate, boolean expected) {
        var loan = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE);
        assertEquals(expected, loan.isOverdue(DUE_DATE.plusDays(daysAfterDueDate)));
    }

    @Test
    void returnedLoansAreNotCurrentlyOverdueEvenWhenReturnedLate() {
        var early = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE, DUE_DATE.minusDays(1));
        var late = new Loan("l2", "b1", "m1", LOAN_DATE, DUE_DATE, DUE_DATE.plusDays(2));
        assertFalse(early.isOverdue(DUE_DATE.plusDays(3)));
        assertFalse(late.isOverdue(DUE_DATE.plusDays(3)));
    }

    @Test
    void nullReferenceDateIsRejectedRegardlessOfReturnState() {
        var active = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE);
        var returned = new Loan("l2", "b1", "m1", LOAN_DATE, DUE_DATE, DUE_DATE);
        assertThrows(NullPointerException.class, () -> active.isOverdue(null));
        assertThrows(NullPointerException.class, () -> returned.isOverdue(null));
    }

    @ParameterizedTest
    @CsvSource({"0", "14", "20"})
    void returnOnCreatesNewReturnedLoanAndPreservesOriginal(int returnDaysAfterLoan) {
        var original = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE);
        var returnDate = LOAN_DATE.plusDays(returnDaysAfterLoan);
        assertDoesNotThrow(() -> new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE, returnDate));
        var returned = original.returnOn(returnDate);
        assertNotSame(original, returned);
        assertFalse(original.isReturned());
        assertNull(original.getReturnDate());
        assertTrue(returned.isReturned());
        assertEquals(returnDate, returned.getReturnDate());
        assertEquals(original.getLoanId(), returned.getLoanId());
        assertEquals(original.getBookId(), returned.getBookId());
        assertEquals(original.getMemberId(), returned.getMemberId());
        assertEquals(original.getLoanDate(), returned.getLoanDate());
        assertEquals(original.getDueDate(), returned.getDueDate());
        assertFalse(returned.isOverdue(DUE_DATE.plusDays(30)));
    }

    @Test
    void returnBeforeLoanDateIsRejectedWithoutChangingOriginal() {
        var loan = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE);
        assertThrows(IllegalArgumentException.class,
                () -> new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE, LOAN_DATE.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> loan.returnOn(LOAN_DATE.minusDays(1)));
        assertFalse(loan.isReturned());
        assertNull(loan.getReturnDate());
    }

    @Test
    void returnDateIsRequiredForReturnOperation() {
        var loan = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE);
        assertThrows(NullPointerException.class, () -> loan.returnOn(null));
        assertNull(loan.getReturnDate());
        assertFalse(loan.isReturned());
    }

    @Test
    void returningAnAlreadyReturnedLoanIsRejected() {
        var loan = new Loan("l1", "b1", "m1", LOAN_DATE, DUE_DATE).returnOn(DUE_DATE);
        assertThrows(IllegalStateException.class, () -> loan.returnOn(DUE_DATE.plusDays(1)));
        assertEquals(DUE_DATE, loan.getReturnDate());
    }
}

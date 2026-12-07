package com.library;

import com.library.model.Loan;
import com.library.repository.InMemoryRepository;
import com.library.repository.LoanQueries;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanQueriesTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 4);

    @Test
    void distinguishesActiveLoanReturnedHistoryAndUnrelatedCopies() {
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var queries = new LoanQueries(loans);
        loans.save(new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14)));
        loans.save(new Loan("l2", "b2", "m1", DATE, DATE.plusDays(14), DATE.plusDays(2)));
        assertTrue(queries.hasActiveLoanForBook("b1"));
        assertTrue(queries.hasHistoryForBook("b1"));
        assertFalse(queries.hasActiveLoanForBook("b2"));
        assertTrue(queries.hasHistoryForBook("b2"));
        assertFalse(queries.hasActiveLoanForBook("b3"));
        assertFalse(queries.hasHistoryForBook("b3"));
    }

    @Test
    void alwaysReadsLatestSharedRepositoryState() {
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var bookQueries = new LoanQueries(loans);
        var loanQueries = new LoanQueries(loans);
        assertFalse(bookQueries.hasActiveLoanForBook("b1"));
        loans.save(new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14)));
        assertTrue(bookQueries.hasActiveLoanForBook("b1"));
        assertTrue(loanQueries.hasActiveLoanForBook("b1"));
        loans.save(new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14), DATE.plusDays(1)));
        assertFalse(bookQueries.hasActiveLoanForBook("b1"));
        assertFalse(loanQueries.hasActiveLoanForBook("b1"));
        assertTrue(bookQueries.hasHistoryForBook("b1"));
    }

    @Test
    void countsOnlyMembersActiveLoansAndReadsReturnedReplacements() {
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var queries = new LoanQueries(loans);
        assertEquals(0, queries.countActiveLoansForMember("m1"));
        var active = new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14));
        loans.save(active);
        loans.save(new Loan("l2", "b2", "m1", DATE, DATE.plusDays(14), DATE));
        loans.save(new Loan("l3", "b3", "m2", DATE, DATE.plusDays(14)));
        assertEquals(1, queries.countActiveLoansForMember("m1"));
        assertEquals(1, queries.countActiveLoansForMember("m2"));
        loans.save(active.returnOn(DATE));
        assertEquals(0, queries.countActiveLoansForMember("m1"));
    }

    @Test
    void invalidIdentifiersAreRejected() {
        var queries = new LoanQueries(new InMemoryRepository<>(Loan::getLoanId));
        assertThrows(NullPointerException.class, () -> queries.hasActiveLoanForBook(null));
        assertThrows(NullPointerException.class, () -> queries.hasHistoryForBook(null));
        assertThrows(IllegalArgumentException.class, () -> queries.hasActiveLoanForBook(" "));
        assertThrows(IllegalArgumentException.class, () -> queries.hasHistoryForBook(""));
        assertThrows(NullPointerException.class, () -> queries.countActiveLoansForMember(null));
        assertThrows(IllegalArgumentException.class, () -> queries.countActiveLoansForMember(" "));
    }
}

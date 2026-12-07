package com.library;

import com.library.config.DevelopmentData;
import com.library.model.Loan;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DevelopmentDataTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 4);

    @Test
    void suppliesFiveBooksThreeMembersAndTwoValidLoanRecords() {
        var context = DevelopmentData.createContext(DATE);
        assertEquals(5, context.getBookService().getAllBooks().size());
        assertEquals(3, context.getMemberService().getAllMembers().size());
        assertEquals(2, context.getLoanService().getAllLoans().size());
        assertEquals(2, context.getRoomReservationService().getAllRooms().size());
        assertTrue(context.getRoomReservationService().getAllReservations().isEmpty());
        assertEquals(1, context.getLoanService().getAllLoans().stream().filter(Loan::isReturned).count());
        assertEquals(1, context.getLoanService().getAllLoans().stream().filter(l -> l.isOverdue(DATE)).count());
        for (var loan : context.getLoanService().getAllLoans()) {
            assertTrue(context.getBookService().findById(loan.getBookId()).isPresent());
            var member = context.getMemberService().findById(loan.getMemberId()).orElseThrow();
            assertEquals(loan.getLoanDate().plusDays(member.getLoanDays()), loan.getDueDate());
        }
        var first = context.getBookService().findById("DEV-B001").orElseThrow();
        var second = context.getBookService().findById("DEV-B002").orElseThrow();
        assertEquals(first.getIsbn(), second.getIsbn());
        assertNotEquals(first.getBookId(), second.getBookId());
    }

    @Test
    void sampleContextsDoNotLeakIntoNormalOrOtherDevelopmentContexts() {
        var first = DevelopmentData.createContext(DATE);
        var second = DevelopmentData.createContext(DATE);
        assertNotSame(first.getBookService().findById("DEV-B001").orElseThrow(),
                second.getBookService().findById("DEV-B001").orElseThrow());
        var normal = new ApplicationContext();
        assertTrue(normal.getBookService().getAllBooks().isEmpty());
        assertTrue(normal.getMemberService().getAllMembers().isEmpty());
        assertTrue(normal.getLoanService().getAllLoans().isEmpty());
        assertTrue(normal.getRoomReservationService().getAllRooms().isEmpty());
        assertTrue(normal.getRoomReservationService().getAllReservations().isEmpty());
    }
}

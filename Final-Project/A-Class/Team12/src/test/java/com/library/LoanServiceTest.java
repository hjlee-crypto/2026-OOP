package com.library;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.InMemoryRepository;
import com.library.model.MemberType;
import com.library.service.LoanService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

class LoanServiceTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 4);
    private final InMemoryRepository<Book, String> books = new InMemoryRepository<>(Book::getBookId);
    private final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
    private final InMemoryRepository<Loan, String> loans = new InMemoryRepository<>(Loan::getLoanId);
    private final ApplicationContext context = new ApplicationContext(books, members, loans);
    private final LoanService service = context.getLoanService();

    @Test
    void readsInjectedRepositoryRatherThanPrivateDataCopy() {
        var loan = new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14));
        loans.save(loan);
        assertLoanStates(List.of(loan), context.getLoanService().getAllLoans());
        assertLoanState(loan, context.getLoanService().findById("l1").orElseThrow());
        loans.deleteById("l1");
        assertTrue(context.getLoanService().getAllLoans().isEmpty());
        assertTrue(context.getLoanService().findById("l1").isEmpty());
    }

    @Test
    void defaultScreenDateUsesInjectedClockAndZone() {
        var clock = Clock.fixed(Instant.parse("2026-11-03T15:30:00Z"), ZoneId.of("Asia/Seoul"));
        assertEquals(DATE, new LoanService(books, members, loans, clock).getToday());
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void borrowsUsingPolymorphicMemberPolicyAndNormalizedIds(MemberType type) {
        Member member = type.createMember("m1", "회원", "010", DATE.minusDays(1));
        members.save(member);
        addBook("b1");
        Loan loan = service.borrowBook(" b1 ", " m1 ", DATE);
        assertDoesNotThrow(() -> UUID.fromString(loan.getLoanId()));
        assertEquals("b1", loan.getBookId());
        assertEquals("m1", loan.getMemberId());
        assertEquals(DATE, loan.getLoanDate());
        assertEquals(DATE.plusDays(type == MemberType.STUDENT ? 14 : 30), loan.getDueDate());
        assertFalse(loan.isReturned());
        assertLoanState(loan, loans.findById(loan.getLoanId()).orElseThrow());
        assertLoanStates(List.of(loan), context.getMemberService().getLoanHistory("m1"));
        assertFalse(context.getBookService().isAvailable("b1"));
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void enforcesEachMembersLimitAndReturnFreesOnePlace(MemberType type) {
        Member member = type.createMember("m1", "회원", "010", DATE);
        members.save(member);
        // 반납 완료 기록과 다른 회원의 미반납 기록은 m1의 현재 권수에 포함되지 않는다.
        loans.save(new Loan("old", "old-book", "m1", DATE, DATE.plusDays(30), DATE));
        loans.save(new Loan("other", "other-book", "m2", DATE, DATE.plusDays(30)));
        int limit = type == MemberType.STUDENT ? 3 : 10;
        for (int i = 0; i < limit; i++) {
            addBook("b" + i);
            service.borrowBook("b" + i, "m1", DATE);
        }
        addBook("next");
        var before = loans.findAll();
        assertThrows(IllegalStateException.class, () -> service.borrowBook("next", "m1", DATE));
        assertLoanStates(before, loans.findAll());
        Loan first = loans.findAll().stream().filter(l -> l.getBookId().equals("b0")).findFirst().orElseThrow();
        service.returnBook(first.getLoanId(), DATE);
        assertEquals("next", service.borrowBook("next", "m1", DATE).getBookId());
    }

    @Test
    void duplicateActiveCopyIsRejectedButSameIsbnAndReturnedCopyCanBeBorrowed() {
        addBook("b1");
        addBook("b2");
        members.save(MemberType.STAFF.createMember("m1", "회원1", "010", DATE));
        members.save(MemberType.STUDENT.createMember("m2", "회원2", "011", DATE));
        Loan first = service.borrowBook("b1", "m1", DATE);
        Loan second = service.borrowBook("b2", "m1", DATE);
        assertNotEquals(first.getLoanId(), second.getLoanId());
        var before = loans.findAll();
        assertThrows(IllegalStateException.class, () -> service.borrowBook("b1", "m2", DATE));
        assertLoanStates(before, loans.findAll());
        service.returnBook(first.getLoanId(), DATE.plusDays(1));
        Loan next = service.borrowBook("b1", "m2", DATE.plusDays(1));
        assertNotEquals(first.getLoanId(), next.getLoanId());
        assertEquals(3, loans.findAll().size());
    }

    @Test
    void missingReferencesAndInvalidInputsNeverWriteLoans() {
        addBook("b1");
        members.save(MemberType.STUDENT.createMember("m1", "회원", "010", DATE));
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.borrowBook("missing", "m1", DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.borrowBook("b1", "missing", DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.borrowBook(" ", "m1", DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.borrowBook("b1", "", DATE)),
                () -> assertThrows(NullPointerException.class, () -> service.borrowBook(null, "m1", DATE)),
                () -> assertThrows(NullPointerException.class, () -> service.borrowBook("b1", null, DATE)),
                () -> assertThrows(NullPointerException.class, () -> service.borrowBook("b1", "m1", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.returnBook("missing", DATE)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.returnBook(" ", DATE)),
                () -> assertThrows(NullPointerException.class, () -> service.returnBook(null, DATE)));
        assertTrue(loans.findAll().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 14, 30})
    void returnsByReplacingImmutableLoanAndKeepsHistory(int days) {
        addBook("b1");
        members.save(MemberType.STUDENT.createMember("m1", "회원", "010", DATE));
        Loan original = service.borrowBook("b1", "m1", DATE);
        var snapshot = service.getAllLoans();
        Loan returned = service.returnBook(" " + original.getLoanId() + " ", DATE.plusDays(days));
        assertNotSame(original, returned);
        assertFalse(original.isReturned());
        assertLoanStates(List.of(original), snapshot);
        assertTrue(returned.isReturned());
        assertEquals(DATE.plusDays(days), returned.getReturnDate());
        assertEquals(original.getLoanId(), returned.getLoanId());
        assertEquals(original.getDueDate(), returned.getDueDate());
        assertLoanState(returned, loans.findById(original.getLoanId()).orElseThrow());
        assertLoanStates(List.of(returned), context.getMemberService().getLoanHistory("m1"));
        assertTrue(context.getBookService().isAvailable("b1"));
        assertThrows(IllegalStateException.class, () -> context.getBookService().deleteBook("b1"));
    }

    @Test
    void invalidReturnAndRepeatedReturnPreserveLatestStoredState() {
        Loan original = new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14));
        loans.save(original);
        assertThrows(IllegalArgumentException.class, () -> service.returnBook("l1", DATE.minusDays(1)));
        assertThrows(NullPointerException.class, () -> service.returnBook("l1", null));
        assertLoanState(original, loans.findById("l1").orElseThrow());
        Loan returned = service.returnBook("l1", DATE);
        assertThrows(IllegalStateException.class, () -> service.returnBook("l1", DATE.plusDays(1)));
        // 날짜 검증이 재반납 검사보다 먼저라는 Model 계약도 유지한다.
        assertThrows(IllegalArgumentException.class, () -> service.returnBook("l1", DATE.minusDays(1)));
        assertLoanState(returned, loans.findById("l1").orElseThrow());
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void memberInfoUpdatePreservesPolicyAndExistingLoanReferences(MemberType type) {
        Member member = type.createMember("m1", "이전 이름", "010", DATE);
        members.save(member);
        addBook("b1");
        addBook("b2");
        Loan existing = service.borrowBook("b1", "m1", DATE);
        context.getMemberService().updateMember("m1", "새 이름", "011");
        Loan next = service.borrowBook("b2", "m1", DATE);
        assertEquals(existing.getDueDate(), next.getDueDate());
        assertLoanState(existing, loans.findById(existing.getLoanId()).orElseThrow());
        assertEquals(member.getClass(), members.findById("m1").orElseThrow().getClass());
        assertLoanStates(List.of(existing, next), context.getMemberService().getLoanHistory("m1"));
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void acceptsTheLatestLoanDateWhosePolymorphicDueDateIsRepresentable(MemberType type) {
        Member member = type.createMember("m1", "회원", "010", DATE);
        members.save(member);
        addBook("b1");
        LocalDate latestLoanDate = LocalDate.MAX.minusDays(member.getLoanDays());

        Loan loan = service.borrowBook("b1", "m1", latestLoanDate);

        assertEquals(latestLoanDate, loan.getLoanDate());
        assertEquals(LocalDate.MAX, loan.getDueDate());
        assertFalse(loan.isReturned());
        assertLoanStates(List.of(loan), loans.findAll());
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void dueDateOverflowPreservesCauseAndAllExistingSharedData(MemberType type) {
        Member member = type.createMember("m1", "회원", "010", DATE);
        members.save(member);
        addBook("b1");
        addBook("b2");
        Loan existing = service.borrowBook("b1", "m1", DATE);
        var beforeBooks = books.findAll();
        var beforeMembers = members.findAll();
        var beforeLoans = loans.findAll();
        LocalDate firstInvalidDate = LocalDate.MAX.minusDays(member.getLoanDays()).plusDays(1);

        for (LocalDate invalidDate : List.of(firstInvalidDate, LocalDate.MAX)) {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> service.borrowBook("b2", "m1", invalidDate));
            assertInstanceOf(DateTimeException.class, error.getCause());
            assertTrue(error.getMessage().contains("반납 예정일"));
            assertBookStates(beforeBooks, books.findAll());
            assertMemberStates(beforeMembers, members.findAll());
            assertLoanStates(beforeLoans, loans.findAll());
            assertLoanStates(List.of(existing), context.getMemberService().getLoanHistory("m1"));
            assertTrue(context.getBookService().isAvailable("b2"));
            assertFalse(existing.isReturned());
        }
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void earlyAndFutureDatesKeepTheExistingInputDatePolicy(MemberType type) {
        Member member = type.createMember("m1", "회원", "010", DATE);
        members.save(member);
        addBook("early");
        addBook("future");

        Loan early = service.borrowBook("early", "m1", LocalDate.MIN);
        LocalDate futureDate = DATE.plusYears(5);
        Loan future = service.borrowBook("future", "m1", futureDate);

        assertEquals(LocalDate.MIN, early.getLoanDate());
        assertEquals(LocalDate.MIN.plusDays(member.getLoanDays()), early.getDueDate());
        assertEquals(futureDate, future.getLoanDate());
        assertEquals(futureDate.plusDays(member.getLoanDays()), future.getDueDate());
    }

    private void addBook(String id) {
        books.save(new Book(id, "same-isbn", "도서", "저자", "출판사", 2026));
    }
}

package com.library;

import com.library.model.*;
import com.library.repository.*;
import com.library.service.*;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;

import static com.library.support.DomainAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

/** 여러 오류가 동시에 있을 때의 선행 검증과 실패 무변경 계약. 예외 종류를 통일하지 않는다. */
class InputContractOrderTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);

    @Test
    void memberUpdateLooksUpIdentityBeforeValidatingReplacementFields() {
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var original = MemberType.STAFF.createMember("M 1", "Original", "010", DATE);
        members.save(original);
        var service = new MemberService(members, new InMemoryRepository<>(Loan::getLoanId));
        assertThrows(NullPointerException.class, () -> service.updateMember(null, null, null));
        var missing = assertThrows(IllegalArgumentException.class, () -> service.updateMember("missing", null, null));
        assertTrue(missing.getMessage().contains("존재하지 않는 회원"));
        assertThrows(NullPointerException.class, () -> service.updateMember(" M 1 ", null, null));
        assertMemberStates(List.of(original), service.getAllMembers());
        assertTrue(service.findById("m 1").isEmpty());
        assertTrue(service.findById("M1").isEmpty());
    }

    @Test
    void loanValidationKeepsIdDateLookupAndReturnDateOrderWithoutWriting() {
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var service = new LoanService(books, members, loans);
        assertThrows(NullPointerException.class, () -> service.borrowBook(null, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.borrowBook(" ", null, null));
        assertThrows(NullPointerException.class, () -> service.borrowBook("missing", "missing", null));
        var missingBook = assertThrows(IllegalArgumentException.class, () -> service.borrowBook("missing", "missing", DATE));
        assertTrue(missingBook.getMessage().contains("도서"));
        var missingLoan = assertThrows(IllegalArgumentException.class, () -> service.returnBook("missing", null));
        assertTrue(missingLoan.getMessage().contains("존재하지 않는 대출"));
        var returned = new Loan("l1", "b1", "m1", DATE, DATE.plusDays(14), DATE);
        loans.save(returned);
        assertThrows(NullPointerException.class, () -> service.returnBook("l1", null));
        assertThrows(IllegalArgumentException.class, () -> service.returnBook("l1", DATE.minusDays(1)));
        assertLoanStates(List.of(returned), loans.findAll());
    }

    @Test
    void roomMemberIdentityPrecedesRoomAndRangeValidationAndQueriesKeepNullContract() {
        var rooms = new InMemoryRepository<StudyRoom, String>(StudyRoom::getRoomId);
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var reservations = new InMemoryRoomReservationRepository();
        var service = new RoomReservationService(rooms, members, reservations,
                Clock.fixed(Instant.parse("2026-12-05T23:00:00Z"), ZoneId.of("Asia/Seoul")));
        members.save(MemberType.STUDENT.createMember("m1", "Name", "010", DATE));
        rooms.save(new StudyRoom("r1", "Room", 4));
        var first = assertThrows(IllegalArgumentException.class, () -> service.reserveRoom(null, null, null, null, null, -1));
        assertTrue(first.getMessage().contains("회원 ID"));
        var second = assertThrows(IllegalArgumentException.class, () -> service.reserveRoom(null, "m1", null, null, null, -1));
        assertTrue(second.getMessage().contains("팀룸 ID"));
        var third = assertThrows(IllegalArgumentException.class, () -> service.reserveRoom("r1", "m1", null, null, null, -1));
        assertTrue(third.getMessage().contains("날짜"));
        assertThrows(NullPointerException.class, () -> service.getTimeSlotStates(null, null, -1));
        assertTrue(reservations.findAll().isEmpty());
        assertEquals(1, rooms.findAll().size());
        assertEquals(1, members.findAll().size());
    }
}

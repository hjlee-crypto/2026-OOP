package com.library;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.StaffMember;
import com.library.model.StudentMember;
import com.library.repository.InMemoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

class MemberPolymorphismTest {
    @ParameterizedTest
    @MethodSource("membersForUpdates")
    void savedInfoUpdatesRemainPolymorphicAndPreservePreviousSnapshot(Member original) {
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var context = new ApplicationContext(new InMemoryRepository<Book, String>(Book::getBookId),
                members, new InMemoryRepository<Loan, String>(Loan::getLoanId));
        members.save(original);
        var snapshot = context.getMemberService().getAllMembers();

        // 이 사례는 도메인 다형성과 Repository 교체를 직접 검증한다.
        Member updated = context.getMemberService().findById(original.getMemberId()).orElseThrow()
                .withUpdatedInfo("수정 이름", "010-9999-9999");
        members.save(updated);

        Member stored = context.getMemberService().findById(original.getMemberId()).orElseThrow();
        assertMemberState(updated, stored);
        assertMemberStates(List.of(updated), context.getMemberService().getAllMembers());
        assertSame(original, snapshot.getFirst());
        assertEquals("원래 이름", snapshot.getFirst().getName());
        assertEquals("010-0000-0000", snapshot.getFirst().getPhone());
        assertEquals("수정 이름", stored.getName());
        assertEquals("010-9999-9999", stored.getPhone());
        assertEquals(original.getClass(), stored.getClass());
        assertEquals(original.getMemberId(), stored.getMemberId());
        assertEquals(original.getRegisteredAt(), stored.getRegisteredAt());
        assertEquals(original.getMemberType(), stored.getMemberType());
        assertEquals(original.getMaxLoans(), stored.getMaxLoans());
        assertEquals(original.getLoanDays(), stored.getLoanDays());
        assertTrue(stored.canBorrow(stored.getMaxLoans() - 1));
        assertFalse(stored.canBorrow(stored.getMaxLoans()));
    }

    static Stream<Member> membersForUpdates() {
        var date = LocalDate.of(2026, 11, 4);
        return Stream.of(new StudentMember("s1", "원래 이름", "010-0000-0000", date),
                new StaffMember("t1", "원래 이름", "010-0000-0000", date));
    }

    @Test
    void sharedMemberRepositoryAndContextPreserveSubtypePolicies() {
        var date = LocalDate.of(2026, 11, 4);
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var context = new ApplicationContext(new InMemoryRepository<Book, String>(Book::getBookId),
                members, new InMemoryRepository<Loan, String>(Loan::getLoanId));
        Member student = new StudentMember("s1", "학생", "010", date);
        Member staff = new StaffMember("t1", "교직원", "011", date);
        members.save(student);
        members.save(staff);
        assertMemberStates(List.of(student, staff), context.getMemberService().getAllMembers());
        Member storedStudent = context.getMemberService().findById("s1").orElseThrow();
        Member storedStaff = context.getMemberService().findById("t1").orElseThrow();
        assertMemberState(student, storedStudent);
        assertMemberState(staff, storedStaff);
        assertFalse(storedStudent.canBorrow(3));
        assertTrue(storedStaff.canBorrow(3));
        assertEquals(14, storedStudent.getLoanDays());
        assertEquals(30, storedStaff.getLoanDays());
    }
}

package com.library;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.StudentMember;
import com.library.model.StaffMember;
import com.library.repository.InMemoryRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

class MemberServiceTest {

    private final InMemoryRepository<Member, String> members =
            new InMemoryRepository<>(Member::getMemberId);

    private final InMemoryRepository<Loan, String> loans =
            new InMemoryRepository<>(Loan::getLoanId);

    private final ApplicationContext context =
            new ApplicationContext(
                    new InMemoryRepository<>(Book::getBookId),
                    members,
                    loans
            );

    // 공유 Repository를 사용하는지 확인한다.
    @Test
    void readsInjectedRepositoryRatherThanPrivateDataCopy() {

        var member = new StudentMember(
                "m1", "회원", "010",
                LocalDate.of(2026, 11, 4)
        );

        members.save(member);

        assertMemberStates(
                List.of(member),
                context.getMemberService().getAllMembers()
        );

        assertMemberState(
                member,
                context.getMemberService().findById("m1").orElseThrow()
        );

        members.deleteById("m1");

        assertTrue(context.getMemberService().getAllMembers().isEmpty());
        assertTrue(context.getMemberService().findById("m1").isEmpty());
    }

    // 회원 등록 및 중복 ID 검사
    @Test
    void registerMemberAndRejectDuplicateId() {

        var service = context.getMemberService();

        var member = new StudentMember(
                "m1", "회원", "010",
                LocalDate.of(2026, 11, 4)
        );

        service.registerMember(member);

        assertEquals(1, service.getAllMembers().size());

        assertMemberState(
                member,
                service.findById("m1").orElseThrow()
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.registerMember(
                        new StudentMember(
                                "m1", "다른 회원", "011",
                                LocalDate.of(2026, 11, 4)
                        )
                )
        );

        assertEquals(1, service.getAllMembers().size());
        assertMemberState(member, service.findById("m1").orElseThrow());
    }

    // 회원 정보 수정 및 기존 정보 보존
    @Test
    void updateMemberPreservesIdDateAndMemberType() {

        var service = context.getMemberService();

        var original = new StudentMember(
                "m1", "기존 이름", "010",
                LocalDate.of(2026, 11, 4)
        );

        members.save(original);

        service.updateMember(
                original.getMemberId(),
                "수정 이름",
                "010-9999-9999"
        );

        Member result = service.findById("m1").orElseThrow();

        assertEquals("수정 이름", result.getName());
        assertEquals("010-9999-9999", result.getPhone());

        assertEquals("m1", result.getMemberId());

        assertEquals(
                original.getRegisteredAt(),
                result.getRegisteredAt()
        );

        assertEquals(
                original.getMemberType(),
                result.getMemberType()
        );

        assertEquals(
                "기존 이름",
                original.getName()
        );
    }

    // 존재하지 않는 회원 수정 방지
    @Test
    void updateNonExistingMemberIsRejected() {

        var service = context.getMemberService();

        var member = new StudentMember(
                "m1", "회원", "010",
                LocalDate.of(2026, 11, 4)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateMember(
                        member.getMemberId(),
                        member.getName(),
                        member.getPhone()
                )
        );

        assertTrue(service.getAllMembers().isEmpty());
    }
    // 이름과 회원 ID로 부분 검색
    @Test
    void searchMembersByNameAndMemberId() {

        var service = context.getMemberService();

        var student = new StudentMember(
                "student01", "유봉석", "010",
                LocalDate.of(2026, 11, 4)
        );

        var staff = new StaffMember(
                "staff01", "유석봉", "011",
                LocalDate.of(2026, 11, 4)
        );

        members.save(student);
        members.save(staff);

        assertMemberStates(
                List.of(student),
                service.searchMembers("유봉석")
        );

        assertMemberStates(
                List.of(student),
                service.searchMembers("STUDENT")
        );

        assertMemberStates(
                List.of(staff),
                service.searchMembers("유석봉")
        );

        assertEquals(
                2,
                service.searchMembers("").size()
        );

        assertEquals(
                2,
                service.searchMembers(null).size()
        );
    }

    // 회원별 대출 이력 조회
    @Test
    void getLoanHistoryReturnsOnlySelectedMembersLoans() {

        var service = context.getMemberService();

        var student = new StudentMember(
                "m1", "학생", "010",
                LocalDate.of(2026, 11, 4)
        );

        var staff = new StaffMember(
                "m2", "교직원", "011",
                LocalDate.of(2026, 11, 4)
        );

        members.save(student);
        members.save(staff);

        var loan1 = new Loan(
                "l1", "b1", "m1",
                LocalDate.of(2026, 11, 5),
                LocalDate.of(2026, 11, 19)
        );

        var loan2 = new Loan(
                "l2", "b2", "m1",
                LocalDate.of(2026, 11, 6),
                LocalDate.of(2026, 11, 20),
                LocalDate.of(2026, 11, 10)
        );

        var loan3 = new Loan(
                "l3", "b3", "m2",
                LocalDate.of(2026, 11, 7),
                LocalDate.of(2026, 11, 21)
        );

        loans.save(loan1);
        loans.save(loan2);
        loans.save(loan3);

        assertLoanStates(
                List.of(loan1, loan2),
                service.getLoanHistory("m1")
        );

        assertLoanStates(
                List.of(loan3),
                service.getLoanHistory("m2")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "\t", "\u2003", "\u3000"})
    void searchStripsBoundaryWhitespaceAndPreservesInternalSpaces(String whitespace) {
        var service = context.getMemberService();
        var member = new StudentMember("M 01", "Alice Smith", "010", LocalDate.of(2026, 11, 4));
        service.registerMember(member);

        assertMemberStates(List.of(member), service.searchMembers(whitespace + "alice smith" + whitespace));
        assertMemberStates(List.of(member), service.searchMembers(whitespace + "m 01" + whitespace));
        assertTrue(service.searchMembers("AliceSmith").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "\t", "\u2003", "\u3000"})
    void historyStripsBoundaryWhitespaceWithoutChangingIdCase(String whitespace) {
        var service = context.getMemberService();
        var date = LocalDate.of(2026, 11, 4);
        service.registerMember(new StudentMember("M 01", "첫 회원", "010", date));
        service.registerMember(new StudentMember("m 01", "다른 회원", "011", date));
        var upper = new Loan("upper", "b1", "M 01", date, date.plusDays(14));
        var lower = new Loan("lower", "b2", "m 01", date, date.plusDays(14));
        loans.save(upper);
        loans.save(lower);

        assertLoanStates(List.of(upper), service.getLoanHistory(whitespace + "M 01" + whitespace));
        assertLoanStates(List.of(lower), service.getLoanHistory(whitespace + "m 01" + whitespace));
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "\t", "\u2003", "\u3000"})
    void findByIdUsesTheSameBoundaryNormalizationAsRegistration(String whitespace) {
        var service = context.getMemberService();
        var member = new StudentMember(whitespace + "M 01" + whitespace,
                "회원", "010", LocalDate.of(2026, 11, 4));
        service.registerMember(member);

        assertEquals("M 01", member.getMemberId());
        assertEquals("M 01", service.findById(whitespace + "M 01" + whitespace)
                .orElseThrow().getMemberId());
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "\t", "\u2003", "\u3000"})
    void updateStripsOnlyIdBoundaryWhitespaceAndPreservesMemberPolicy(String whitespace) {
        var service = context.getMemberService();
        var date = LocalDate.of(2026, 11, 4);
        var member = new StaffMember("M 01", "기존 이름", "010", date);
        service.registerMember(member);

        service.updateMember(whitespace + "M 01" + whitespace, "New Name", "010 1234");

        var updated = service.findById("M 01").orElseThrow();
        assertEquals("M 01", updated.getMemberId());
        assertEquals("New Name", updated.getName());
        assertEquals("010 1234", updated.getPhone());
        assertEquals(date, updated.getRegisteredAt());
        assertEquals(member.getMemberType(), updated.getMemberType());
        assertEquals(member.getMaxLoans(), updated.getMaxLoans());
        assertEquals(member.getLoanDays(), updated.getLoanDays());
        assertEquals("기존 이름", member.getName());
    }

    @Test
    void normalizationPreservesNullBlankMissingAndExactIdContracts() {
        var service = context.getMemberService();
        var date = LocalDate.of(2026, 11, 4);
        var upper = new StudentMember("M 01", "첫 회원", "010", date);
        var lower = new StaffMember("m 01", "다른 회원", "011", date);
        service.registerMember(upper);
        service.registerMember(lower);
        var before = service.getAllMembers();

        assertAll(
                () -> assertMemberStates(before, service.searchMembers(null)),
                () -> assertMemberStates(before, service.searchMembers("")),
                () -> assertMemberStates(before, service.searchMembers("\u2003\t\u3000")),
                () -> assertThrows(NullPointerException.class, () -> service.findById(null)),
                () -> assertThrows(NullPointerException.class, () -> service.updateMember(null, "이름", "010")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getLoanHistory(null)),
                () -> assertTrue(service.findById(" \u2003 ").isEmpty()),
                () -> assertThrows(IllegalArgumentException.class, () -> service.updateMember(" \u2003 ", "이름", "010")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getLoanHistory(" \u2003 ")),
                () -> assertTrue(service.findById("M01").isEmpty()),
                () -> assertTrue(service.findById("M  01").isEmpty()),
                () -> assertThrows(IllegalArgumentException.class, () -> service.updateMember("M01", "이름", "010")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getLoanHistory("M01")),
                () -> assertEquals("M 01", service.findById("M 01").orElseThrow().getMemberId()),
                () -> assertEquals("m 01", service.findById("m 01").orElseThrow().getMemberId()));
        assertMemberStates(before, service.getAllMembers());
        assertTrue(loans.findAll().isEmpty());
    }

    // 존재하지 않는 회원의 대출 이력 조회 방지
    @Test
    void getLoanHistoryRejectsInvalidMemberId() {

        var service = context.getMemberService();

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.getLoanHistory("unknown")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.getLoanHistory(" ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.getLoanHistory(null))
        );
    }
}

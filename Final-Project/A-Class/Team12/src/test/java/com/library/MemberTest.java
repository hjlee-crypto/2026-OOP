package com.library;

import com.library.model.Member;
import com.library.model.MemberType;
import com.library.model.StaffMember;
import com.library.model.StudentMember;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 4);

    @ParameterizedTest
    @CsvSource({"0, true", "2, true", "3, false", "4, false", "2147483647, false"})
    void studentLoanLimitIsThree(int currentLoans, boolean expected) {
        Member student = new StudentMember("s1", "학생", "010", DATE);
        assertEquals(3, student.getMaxLoans());
        assertEquals(expected, student.canBorrow(currentLoans));
    }

    @ParameterizedTest
    @CsvSource({"0, true", "3, true", "9, true", "10, false", "11, false", "2147483647, false"})
    void staffLoanLimitIsTen(int currentLoans, boolean expected) {
        Member staff = new StaffMember("t1", "교직원", "011", DATE);
        assertEquals(10, staff.getMaxLoans());
        assertEquals(expected, staff.canBorrow(currentLoans));
    }

    @Test
    void policiesDispatchThroughMemberReferencesWithoutTypeBranches() {
        Member[] members = {
                new StudentMember("s1", "학생", "010", DATE),
                new StaffMember("t1", "교직원", "011", DATE)
        };
        assertArrayEquals(new int[]{14, 30}, new int[]{members[0].getLoanDays(), members[1].getLoanDays()});
        assertArrayEquals(new int[]{3, 10}, new int[]{members[0].getMaxLoans(), members[1].getMaxLoans()});
        assertFalse(members[0].canBorrow(3));
        assertTrue(members[1].canBorrow(3));
    }

    @Test
    void negativeCurrentLoanCountsAreInvalidForBothMemberTypes() {
        Member student = new StudentMember("s1", "학생", "010", DATE);
        Member staff = new StaffMember("t1", "교직원", "011", DATE);
        assertThrows(IllegalArgumentException.class, () -> student.canBorrow(-1));
        assertThrows(IllegalArgumentException.class, () -> staff.canBorrow(-1));
    }

    @Test
    void subclassesInheritValidatedCommonInformation() {
        Member student = new StudentMember(" s1 ", " 학생 ", " 010 ", DATE);
        Member staff = new StaffMember(" t1 ", " 교직원 ", " 011 ", DATE);
        assertEquals("s1", student.getMemberId());
        assertEquals("학생", student.getName());
        assertEquals("010", student.getPhone());
        assertEquals("t1", staff.getMemberId());
        assertEquals("교직원", staff.getName());
        assertEquals("011", staff.getPhone());
        assertEquals(DATE, student.getRegisteredAt());
        assertEquals(DATE, staff.getRegisteredAt());
        assertThrows(IllegalArgumentException.class, () -> new StaffMember(" ", "교직원", "011", DATE));
        assertThrows(IllegalArgumentException.class, () -> new StaffMember("t1", " ", "011", DATE));
        assertThrows(IllegalArgumentException.class, () -> new StaffMember("t1", "교직원", " ", DATE));
        assertThrows(NullPointerException.class, () -> new StaffMember("t1", "교직원", "011", null));
    }

    @ParameterizedTest
    @MethodSource("memberPolicies")
    void memberTypesAreProvidedPolymorphically(Member member, MemberType type, int maxLoans, int loanDays) {
        assertEquals(type, member.getMemberType());
        assertEquals(maxLoans, member.getMaxLoans());
        assertEquals(loanDays, member.getLoanDays());
        assertEquals(type == MemberType.STUDENT ? "학생" : "교직원", type.toString());
    }

    @ParameterizedTest
    @MethodSource("members")
    void updatedInfoPreservesIdentityTypeDateAndPolicyWithoutChangingOriginal(Member original) {
        var originalName = original.getName();
        var originalPhone = original.getPhone();
        Member updated = original.withUpdatedInfo(" 새 이름 ", " 010-9999-9999 ");
        assertNotSame(original, updated);
        assertEquals(original.getClass(), updated.getClass());
        assertEquals(original.getMemberId(), updated.getMemberId());
        assertEquals(original.getRegisteredAt(), updated.getRegisteredAt());
        assertEquals(original.getMemberType(), updated.getMemberType());
        assertEquals(original.getMaxLoans(), updated.getMaxLoans());
        assertEquals(original.getLoanDays(), updated.getLoanDays());
        assertTrue(updated.canBorrow(updated.getMaxLoans() - 1));
        assertFalse(updated.canBorrow(updated.getMaxLoans()));
        assertEquals("새 이름", updated.getName());
        assertEquals("010-9999-9999", updated.getPhone());
        assertEquals(originalName, original.getName());
        assertEquals(originalPhone, original.getPhone());
    }

    @ParameterizedTest
    @MethodSource("members")
    void invalidUpdatesAreRejectedAndLeaveOriginalUnchanged(Member original) {
        var name = original.getName();
        var phone = original.getPhone();
        assertThrows(IllegalArgumentException.class, () -> original.withUpdatedInfo(" ", phone));
        assertThrows(IllegalArgumentException.class, () -> original.withUpdatedInfo(name, " "));
        assertThrows(NullPointerException.class, () -> original.withUpdatedInfo(null, phone));
        assertThrows(NullPointerException.class, () -> original.withUpdatedInfo(name, null));
        assertEquals(name, original.getName());
        assertEquals(phone, original.getPhone());
    }

    static Stream<Member> members() {
        return Stream.of(new StudentMember("s1", "학생", "010", DATE),
                new StaffMember("t1", "교직원", "011", DATE));
    }

    static Stream<Arguments> memberPolicies() {
        return Stream.of(
                Arguments.of(new StudentMember("s1", "학생", "010", DATE), MemberType.STUDENT, 3, 14),
                Arguments.of(new StaffMember("t1", "교직원", "011", DATE), MemberType.STAFF, 10, 30));
    }
}

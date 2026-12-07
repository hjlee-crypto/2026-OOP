package com.library.support;

import com.library.model.*;
import java.util.List;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.*;

/** equals를 구현하지 않은 불변 도메인 객체의 공개 상태를 비교한다. */
public final class DomainAssertions {
    private DomainAssertions() { }

    public static void assertBookStates(List<Book> expected, List<Book> actual) {
        assertStates(expected, actual, DomainAssertions::assertBookState);
    }
    public static void assertMemberStates(List<Member> expected, List<Member> actual) {
        assertStates(expected, actual, DomainAssertions::assertMemberState);
    }
    public static void assertLoanStates(List<Loan> expected, List<Loan> actual) {
        assertStates(expected, actual, DomainAssertions::assertLoanState);
    }
    public static void assertRoomStates(List<StudyRoom> expected, List<StudyRoom> actual) {
        assertStates(expected, actual, DomainAssertions::assertRoomState);
    }
    public static void assertReservationStates(List<RoomReservation> expected, List<RoomReservation> actual) {
        assertStates(expected, actual, DomainAssertions::assertReservationState);
    }
    private static <T> void assertStates(List<T> expected, List<T> actual, BiConsumer<T, T> compare) {
        assertEquals(expected.size(), actual.size(), "목록 크기");
        for (int i = 0; i < expected.size(); i++) compare.accept(expected.get(i), actual.get(i));
    }

    public static void assertBookState(Book expected, Book actual) {
        assertNotNull(actual);
        assertAll(
                () -> assertEquals(expected.getBookId(), actual.getBookId()),
                () -> assertEquals(expected.getIsbn(), actual.getIsbn()),
                () -> assertEquals(expected.getTitle(), actual.getTitle()),
                () -> assertEquals(expected.getAuthor(), actual.getAuthor()),
                () -> assertEquals(expected.getPublisher(), actual.getPublisher()),
                () -> assertEquals(expected.getPublicationYear(), actual.getPublicationYear()));
    }

    public static void assertMemberState(Member expected, Member actual) {
        assertNotNull(actual);
        assertAll(
                () -> assertEquals(expected.getClass(), actual.getClass()),
                () -> assertEquals(expected.getMemberId(), actual.getMemberId()),
                () -> assertEquals(expected.getName(), actual.getName()),
                () -> assertEquals(expected.getPhone(), actual.getPhone()),
                () -> assertEquals(expected.getRegisteredAt(), actual.getRegisteredAt()),
                () -> assertEquals(expected.getMemberType(), actual.getMemberType()),
                () -> assertEquals(expected.getMaxLoans(), actual.getMaxLoans()),
                () -> assertEquals(expected.getLoanDays(), actual.getLoanDays()));
    }

    public static void assertLoanState(Loan expected, Loan actual) {
        assertNotNull(actual);
        assertAll(
                () -> assertEquals(expected.getLoanId(), actual.getLoanId()),
                () -> assertEquals(expected.getBookId(), actual.getBookId()),
                () -> assertEquals(expected.getMemberId(), actual.getMemberId()),
                () -> assertEquals(expected.getLoanDate(), actual.getLoanDate()),
                () -> assertEquals(expected.getDueDate(), actual.getDueDate()),
                () -> assertEquals(expected.getReturnDate(), actual.getReturnDate()),
                () -> assertEquals(expected.isReturned(), actual.isReturned()));
    }

    public static void assertRoomState(StudyRoom expected, StudyRoom actual) {
        assertNotNull(actual);
        assertAll(
                () -> assertEquals(expected.getRoomId(), actual.getRoomId()),
                () -> assertEquals(expected.getName(), actual.getName()),
                () -> assertEquals(expected.getCapacity(), actual.getCapacity()));
    }

    public static void assertReservationState(RoomReservation expected, RoomReservation actual) {
        assertNotNull(actual);
        assertAll(
                () -> assertEquals(expected.getReservationId(), actual.getReservationId()),
                () -> assertEquals(expected.getRoomId(), actual.getRoomId()),
                () -> assertEquals(expected.getMemberId(), actual.getMemberId()),
                () -> assertEquals(expected.getDate(), actual.getDate()),
                () -> assertEquals(expected.getStartTime(), actual.getStartTime()),
                () -> assertEquals(expected.getEndTime(), actual.getEndTime()),
                () -> assertEquals(expected.getParticipants(), actual.getParticipants()),
                () -> assertEquals(expected.isCancelled(), actual.isCancelled()));
    }
}

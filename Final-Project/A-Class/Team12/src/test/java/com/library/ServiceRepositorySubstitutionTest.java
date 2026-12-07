package com.library;

import com.library.model.*;
import com.library.repository.Repository;
import com.library.repository.RoomReservationRepository;
import com.library.service.RoomReservationService;
import com.library.support.CopyingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.*;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.library.support.DomainAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

/** 같은 값을 매번 새 객체로 읽어도 네 Service의 업무 계약이 유지되는지 확인한다. */
class ServiceRepositorySubstitutionTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);
    private final CopyingRepository<Book, String> books = new CopyingRepository<>(Book::getBookId, ServiceRepositorySubstitutionTest::copy);
    private final CopyingRepository<Member, String> members = new CopyingRepository<>(Member::getMemberId, ServiceRepositorySubstitutionTest::copy);
    private final CopyingRepository<Loan, String> loans = new CopyingRepository<>(Loan::getLoanId, ServiceRepositorySubstitutionTest::copy);
    private final CopyingRepository<StudyRoom, String> rooms = new CopyingRepository<>(StudyRoom::getRoomId,
            r -> new StudyRoom(r.getRoomId(), r.getName(), r.getCapacity()));
    private final DetachedRoomRepository reservations = new DetachedRoomRepository();
    private final ApplicationContext context = new ApplicationContext(books, members, loans, rooms, reservations);
    private final RoomReservationService roomService = new RoomReservationService(rooms, members, reservations,
            Clock.fixed(Instant.parse("2026-12-05T23:00:00Z"), ZoneId.of("Asia/Seoul")));

    @Test
    void bookUpdatesKeepLoanReferencesAndDeletionRulesWithDetachedValues() {
        var service = context.getBookService();
        Book original = book("b1");
        service.registerBook(original);
        service.registerBook(book("b2"));
        assertNotSame(original, service.findById("b1").orElseThrow(), "대역이 실제로 객체를 재생성한다");
        assertBookState(original, service.findById("b1").orElseThrow());
        assertThrows(IllegalStateException.class, () -> service.registerBook(book("b1")));
        members.save(MemberType.STAFF.createMember("m1", "회원", "010", DATE));
        Loan loan = context.getLoanService().borrowBook("b1", "m1", DATE);
        var snapshot = service.getAllBooks();
        Book updated = new Book("b1", "new-isbn", "Changed", "Other", "New Press", 9999);
        service.updateBook(updated);
        assertBookState(updated, service.findById("b1").orElseThrow());
        assertBookState(original, snapshot.getFirst());
        assertLoanState(loan, context.getMemberService().getLoanHistory("m1").getFirst());
        assertFalse(service.isAvailable("b1"));
        assertBookStates(List.of(updated), service.searchBooks("other"));
        context.getLoanService().returnBook(loan.getLoanId(), DATE.plusDays(1));
        assertTrue(service.isAvailable("b1"));
        assertThrows(IllegalStateException.class, () -> service.deleteBook("b1"));
        service.deleteBook("b2");
        assertBookStates(List.of(updated), service.getAllBooks());
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void memberUpdatesPreserveSubtypePoliciesAndSharedReferences(MemberType type) {
        Member original = type.createMember("M 01", "Before", "010", DATE);
        context.getMemberService().registerMember(original);
        books.save(book("b1"));
        rooms.save(new StudyRoom("r1", "팀룸", 4));
        Loan loan = context.getLoanService().borrowBook("b1", "M 01", DATE);
        var reservation = roomService.reserveRoom("r1", "M 01", DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
        var snapshot = context.getMemberService().getAllMembers();
        context.getMemberService().updateMember("\u2003M 01\u3000", "After", "011");
        Member stored = context.getMemberService().findById("M 01").orElseThrow();
        assertMemberState(type.createMember("M 01", "After", "011", DATE), stored);
        assertTrue(stored.canBorrow(stored.getMaxLoans() - 1));
        assertFalse(stored.canBorrow(stored.getMaxLoans()));
        assertThrows(IllegalArgumentException.class, () -> stored.canBorrow(-1));
        assertMemberState(original, snapshot.getFirst());
        assertLoanState(loan, context.getMemberService().getLoanHistory("M 01").getFirst());
        assertReservationState(reservation, roomService.getMemberReservations("M 01").getFirst());
        assertThrows(IllegalArgumentException.class, () -> context.getMemberService().updateMember("M 01", " ", "011"));
        assertThrows(IllegalStateException.class, () -> context.getMemberService().registerMember(original));
        assertMemberState(stored, context.getMemberService().findById("M 01").orElseThrow());
        assertMemberStates(List.of(stored), context.getMemberService().searchMembers(" after "));
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void actualLoanLimitAndImmutableReturnWorkWithDetachedReads(MemberType type) {
        Member member = type.createMember("m1", "회원", "010", DATE);
        members.save(member);
        int limit = type == MemberType.STUDENT ? 3 : 10;
        int days = type == MemberType.STUDENT ? 14 : 30;
        for (int i = 0; i <= limit; i++) books.save(book("b" + i));
        for (int i = 0; i < limit; i++) {
            Loan loan = context.getLoanService().borrowBook("b" + i, "m1", DATE);
            assertEquals(DATE.plusDays(days), loan.getDueDate());
        }
        var before = loans.findAll();
        assertThrows(IllegalStateException.class, () -> context.getLoanService().borrowBook("b" + limit, "m1", DATE));
        assertLoanStates(before, loans.findAll());
        Loan original = before.getFirst();
        Loan returned = context.getLoanService().returnBook(original.getLoanId(), DATE);
        assertNotSame(original, returned);
        assertFalse(original.isReturned());
        assertTrue(returned.isReturned());
        assertLoanState(returned, loans.findById(original.getLoanId()).orElseThrow());
        assertThrows(IllegalStateException.class, () -> context.getLoanService().returnBook(original.getLoanId(), DATE));
        assertEquals("b" + limit, context.getLoanService().borrowBook("b" + limit, "m1", DATE).getBookId());
        assertEquals(limit + 1, loans.findAll().size());
    }

    @Test
    void roomUpdatesReservationsAndCancellationUseIdentifiersRatherThanReferences() {
        rooms.save(new StudyRoom("r1", "Before", 4));
        members.save(MemberType.STUDENT.createMember("m1", "회원", "010", DATE));
        members.save(MemberType.STAFF.createMember("m2", "회원2", "011", DATE));
        var booked = roomService.reserveRoom("r1", "m1", DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
        var before = reservations.findAll();
        roomService.updateRoom(new StudyRoom("r1", "After", 3));
        assertRoomState(new StudyRoom("r1", "After", 3), rooms.findById("r1").orElseThrow());
        assertThrows(IllegalStateException.class, () -> roomService.updateRoom(new StudyRoom("r1", "Too small", 1)));
        assertThrows(IllegalStateException.class, () -> roomService.reserveRoom("r1", "m2", DATE,
                LocalTime.of(9, 30), LocalTime.of(10, 30), 2));
        assertThrows(IllegalArgumentException.class, () -> roomService.cancelReservation(booked.getReservationId(), "m2"));
        assertReservationStates(before, reservations.findAll());
        var cancelled = roomService.cancelReservation(booked.getReservationId(), "m1");
        assertTrue(cancelled.isCancelled());
        assertFalse(booked.isCancelled());
        assertReservationState(booked, before.getFirst());
        var rebooked = roomService.reserveRoom("r1", "m1", DATE, LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
        assertNotEquals(booked.getReservationId(), rebooked.getReservationId());
        assertReservationStates(List.of(cancelled, rebooked), roomService.getMemberReservations("m1"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void repositoryPublicSnapshotAndReplacementContractAllowsBothImplementations(boolean copying) {
        Repository<Book, String> repository = copying ? books : new com.library.repository.InMemoryRepository<>(Book::getBookId);
        Book first = book("b1");
        repository.save(first);
        var before = repository.findAll();
        assertThrows(UnsupportedOperationException.class, before::clear);
        var updated = new Book("b1", "isbn2", "Changed", "Author", "Press", 1);
        repository.save(updated);
        assertBookState(updated, repository.findById("b1").orElseThrow());
        assertBookState(first, before.getFirst());
        assertTrue(repository.deleteById("b1"));
        assertFalse(repository.deleteById("b1"));
        assertTrue(repository.findById("b1").isEmpty());
        assertBookState(first, before.getFirst());
        assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertThrows(NullPointerException.class, () -> repository.save(null));
        assertThrows(NullPointerException.class, () -> repository.deleteById(null));
    }

    private static Book book(String id) { return new Book(id, "same-isbn", "Title", "Author", "Press", 2026); }
    private static Book copy(Book b) { return new Book(b.getBookId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher(), b.getPublicationYear()); }
    private static Member copy(Member m) { return m.getMemberType().createMember(m.getMemberId(), m.getName(), m.getPhone(), m.getRegisteredAt()); }
    private static Loan copy(Loan l) { return new Loan(l.getLoanId(), l.getBookId(), l.getMemberId(), l.getLoanDate(), l.getDueDate(), l.getReturnDate()); }
    private static RoomReservation copy(RoomReservation r) {
        var fresh = new RoomReservation(r.getReservationId(), r.getRoomId(), r.getMemberId(), r.getDate(), r.getStartTime(), r.getEndTime(), r.getParticipants());
        return r.isCancelled() ? fresh.cancel() : fresh;
    }

    private static final class DetachedRoomRepository implements RoomReservationRepository {
        private final CopyingRepository<RoomReservation, String> delegate = new CopyingRepository<>(
                RoomReservation::getReservationId, ServiceRepositorySubstitutionTest::copy);
        @Override public Optional<RoomReservation> findById(String id) { return delegate.findById(id); }
        @Override public List<RoomReservation> findAll() { return delegate.findAll(); }
        @Override public void save(RoomReservation r) { delegate.save(r); }
        @Override public boolean deleteById(String id) { return delegate.deleteById(id); }
        @Override public List<RoomReservation> findByRoomAndDate(String roomId, LocalDate date) {
            Objects.requireNonNull(roomId); Objects.requireNonNull(date);
            return findAll().stream().filter(r -> r.getRoomId().equals(roomId) && r.getDate().equals(date)).toList();
        }
        @Override public List<RoomReservation> findByMemberId(String memberId) {
            Objects.requireNonNull(memberId);
            return findAll().stream().filter(r -> r.getMemberId().equals(memberId)).toList();
        }
    }
}

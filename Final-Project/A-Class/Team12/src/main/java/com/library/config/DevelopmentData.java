package com.library.config;

import com.library.ApplicationContext;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.StaffMember;
import com.library.model.StudentMember;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.repository.Repository;
import com.library.repository.InMemoryRoomReservationRepository;

import java.time.LocalDate;
import java.util.Objects;

/** 명시적인 개발 실행에서만 호출하는 화면 확인용 샘플. 업무 Service와 별도로 저장소를 준비한다. */
public final class DevelopmentData {
    private DevelopmentData() { }

    public static ApplicationContext createContext(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "referenceDate");
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var rooms = new InMemoryRepository<StudyRoom, String>(StudyRoom::getRoomId);
        addBooks(books);
        addMembers(members, referenceDate);
        addLoans(loans, members, referenceDate);
        addRooms(rooms);
        return new ApplicationContext(books, members, loans, rooms, new InMemoryRoomReservationRepository());
    }

    /** 팀원 A: 도서 샘플. 다른 기능의 샘플 메서드는 수정하지 않는다. */
    private static void addBooks(Repository<Book, String> books) {
        books.save(new Book("DEV-B001", "9780134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 2018));
        books.save(new Book("DEV-B002", "9780134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 2018));
        books.save(new Book("DEV-B003", "9780132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 2008));
        books.save(new Book("DEV-B004", "9780201633610", "Design Patterns", "Erich Gamma 외", "Addison-Wesley", 1994));
        books.save(new Book("DEV-B005", "9780321356680", "Effective Java · 2판", "Joshua Bloch", "Addison-Wesley", 2008));
    }

    /** 팀원 B: 공통 회원 저장소에 두 회원 유형을 준비한다. */
    private static void addMembers(Repository<Member, String> members, LocalDate referenceDate) {
        Member student = new StudentMember("DEV-M001", "샘플 김도서", "010-0000-0001", referenceDate.minusDays(60));
        Member staff = new StaffMember("DEV-M002", "샘플 이회원", "010-0000-0002", referenceDate.minusDays(45));
        members.save(student);
        members.save(staff);
        members.save(new StudentMember("DEV-M003", "샘플 박독서", "010-0000-0003", referenceDate.minusDays(30)));
    }

    /** 팀장: 이미 준비된 도서·회원 ID를 참조하는 대출 샘플. */
    private static void addLoans(Repository<Loan, String> loans, Repository<Member, String> members,
                                 LocalDate referenceDate) {
        var student = members.findById("DEV-M001").orElseThrow();
        var staff = members.findById("DEV-M002").orElseThrow();
        var activeDate = referenceDate.minusDays(16);
        loans.save(new Loan("DEV-L001", "DEV-B001", "DEV-M001", activeDate,
                activeDate.plusDays(student.getLoanDays())));
        var returnedDate = referenceDate.minusDays(25);
        loans.save(new Loan("DEV-L002", "DEV-B003", "DEV-M002", returnedDate,
                returnedDate.plusDays(staff.getLoanDays())).returnOn(referenceDate.minusDays(15)));
    }

    /** 팀원 C: 팀룸 샘플만 관리한다. 초기 예약은 생성하지 않는다. */
    private static void addRooms(Repository<StudyRoom, String> rooms) {
        rooms.save(new StudyRoom("DEV-R001", "팀룸 A", 4));
        rooms.save(new StudyRoom("DEV-R002", "팀룸 B", 8));
    }
}

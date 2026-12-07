package com.library;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.repository.Repository;
import com.library.repository.RoomReservationRepository;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.RoomReservationService;

/** 앱마다 하나 생성하는 조립 지점. 같은 종류의 저장소를 모든 Service가 공유한다. */
public final class ApplicationContext {
    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;
    private final RoomReservationService roomReservationService;

    public ApplicationContext() {
        this(new InMemoryRepository<>(Book::getBookId),
                new InMemoryRepository<>(Member::getMemberId),
                new InMemoryRepository<>(Loan::getLoanId));
    }

    /** 향후 JSON Repository 또는 테스트 저장소를 주입하는 생성자. */
    public ApplicationContext(Repository<Book, String> books, Repository<Member, String> members,
                              Repository<Loan, String> loans) {
        this(books, members, loans, new InMemoryRepository<>(StudyRoom::getRoomId),
                new InMemoryRoomReservationRepository());
    }

    public ApplicationContext(Repository<Book, String> books, Repository<Member, String> members,
                              Repository<Loan, String> loans, Repository<StudyRoom, String> rooms,
                              RoomReservationRepository reservations) {
        bookService = new BookService(books, loans);
        memberService = new MemberService(members, loans);
        loanService = new LoanService(books, members, loans);
        roomReservationService = new RoomReservationService(rooms, members, reservations);
    }

    public BookService getBookService() { return bookService; }
    public MemberService getMemberService() { return memberService; }
    public LoanService getLoanService() { return loanService; }
    public RoomReservationService getRoomReservationService() { return roomReservationService; }
}

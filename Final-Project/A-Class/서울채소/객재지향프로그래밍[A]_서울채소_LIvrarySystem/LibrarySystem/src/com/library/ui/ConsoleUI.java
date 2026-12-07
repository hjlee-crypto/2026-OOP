// 경로: src/com/library/ui/ConsoleUI.java
package com.library.ui;

import com.library.domain.Book;
import com.library.domain.Category;
import com.library.domain.Loan;
import com.library.domain.Member;
import com.library.domain.MemberGrade;
import com.library.exception.LibraryException;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.ReturnResult;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 콘솔 메뉴 분기 담당
 */
// [SOLID-SRP] 메뉴 흐름 제어만 담당 (입력은 InputHandler, 출력은 OutputFormatter, 로직은 Service)
public class ConsoleUI {

    // [SOLID-DIP] 필요한 협력 객체를 생성자로 주입받음
    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;
    private final InputHandler input;
    private final OutputFormatter output;

    public ConsoleUI(BookService bookService, MemberService memberService, LoanService loanService,
                     InputHandler input, OutputFormatter output) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
        this.input = input;
        this.output = output;
    }

    /** 메인 루프 */
    public void run() {
        boolean running = true;
        while (running) {
            try {
                output.printMainMenu();
                int choice = input.readInt("메뉴 선택 > ");
                running = handle(choice);
            } catch (NoSuchElementException e) {
                // 입력 스트림 종료(EOF) 시 안전하게 종료
                running = false;
            } catch (LibraryException e) {
                output.printError(e.getMessage());
            } catch (RuntimeException e) {
                output.printError(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            }
        }
        System.out.println("\n프로그램을 종료합니다. 이용해주셔서 감사합니다.");
    }

    /** 메뉴 분기 - false 반환 시 종료 */
    private boolean handle(int choice) {
        switch (choice) {
            case 1 -> registerBook();
            case 2 -> deleteBook();
            case 3 -> listBooks();
            case 4 -> searchBooks();
            case 5 -> registerMember();
            case 6 -> deleteMember();
            case 7 -> listMembers();
            case 8 -> borrowBook();
            case 9 -> returnBook();
            case 10 -> loansByMember();
            case 11 -> overdueLoans();
            case 12 -> allLoans();
            case 0 -> {
                return false;
            }
            default -> output.printError("0 ~ 12 사이의 메뉴 번호를 입력해주세요.");
        }
        return true;
    }

    /** 1. 도서 등록 */
    private void registerBook() {
        output.printTitle("도서 등록");
        String title = input.readString("제목 > ");
        String author = input.readString("저자 > ");
        String isbn = input.readString("ISBN > ");
        Category category = input.readEnum("카테고리 선택", Category.class, Category::getLabel);
        Book book = bookService.register(title, author, isbn, category);
        output.printSuccess("도서가 등록되었습니다: " + book);
    }

    /** 2. 도서 삭제 */
    private void deleteBook() {
        output.printTitle("도서 삭제");
        long id = input.readId("삭제할 도서 ID > ");
        Book book = bookService.findById(id);
        if (input.confirm("『" + book.getTitle() + "』을(를) 삭제할까요?")) {
            bookService.delete(id);
            output.printSuccess("삭제되었습니다.");
        } else {
            output.printInfo("삭제를 취소했습니다.");
        }
    }

    /** 3. 도서 목록 */
    private void listBooks() {
        output.printTitle("도서 목록");
        output.printBooks(bookService.findAll());
    }

    /** 4. 도서 검색 (하위 메뉴) */
    private void searchBooks() {
        output.printSearchMenu();
        int choice = input.readInt("검색 방식 > ", 0, 5);
        if (choice == 0) {
            return;
        }
        List<Book> result = switch (choice) {
            case 1 -> bookService.searchByTitle(input.readString("제목 키워드 > "));
            case 2 -> bookService.searchByAuthor(input.readString("저자 키워드 > "));
            case 3 -> bookService.searchByIsbn(input.readString("ISBN 키워드 > "));
            case 4 -> bookService.searchByCategory(
                    input.readEnum("카테고리 선택", Category.class, Category::getLabel));
            default -> bookService.search(input.readString("통합 키워드 > "));
        };
        output.printTitle("검색 결과");
        output.printBooks(result);
    }

    /** 5. 회원 등록 */
    private void registerMember() {
        output.printTitle("회원 등록");
        String name = input.readString("이름 > ");
        String phone = input.readString("전화번호 > ");
        MemberGrade grade = input.readEnum("회원 등급 선택", MemberGrade.class, MemberGrade::getLabel);
        Member member = memberService.register(name, phone, grade);
        output.printSuccess("회원이 등록되었습니다: " + member);
    }

    /** 6. 회원 삭제 */
    private void deleteMember() {
        output.printTitle("회원 삭제");
        long id = input.readId("삭제할 회원 ID > ");
        Member member = memberService.findById(id);
        if (input.confirm(member.getName() + " 회원을 삭제할까요?")) {
            memberService.delete(id);
            output.printSuccess("삭제되었습니다.");
        } else {
            output.printInfo("삭제를 취소했습니다.");
        }
    }

    /** 7. 회원 목록 */
    private void listMembers() {
        output.printTitle("회원 목록");
        output.printMembers(memberService.findAll());
    }

    /** 8. 도서 대출 */
    private void borrowBook() {
        output.printTitle("도서 대출");
        long bookId = input.readId("도서 ID > ");
        long memberId = input.readId("회원 ID > ");
        output.printLoanDateMenu();
        int dateChoice = input.readInt("선택 > ", 1, 2);
        LocalDate loanDate = (dateChoice == 1) ? LocalDate.now() : input.readDate("대출일(yyyy-MM-dd) > ");
        Loan loan = loanService.borrow(bookId, memberId, loanDate);
        output.printSuccess("대출 완료: 『%s』 → %s | 반납예정일 %s"
                .formatted(loan.getBook().getTitle(), loan.getMember().getName(), loan.getDueDate()));
    }

    /** 9. 도서 반납 */
    private void returnBook() {
        output.printTitle("도서 반납");
        long bookId = input.readId("반납할 도서 ID > ");
        ReturnResult result = loanService.returnBook(bookId);
        output.printReturnResult(result);
    }

    /** 10. 회원별 대출 현황 */
    private void loansByMember() {
        output.printTitle("회원별 대출 현황");
        long memberId = input.readId("회원 ID > ");
        Member member = memberService.findById(memberId);
        output.printInfo(member.toString());
        output.printLoans(loanService.getLoansByMember(memberId), LocalDate.now());
    }

    /** 11. 연체 목록 */
    private void overdueLoans() {
        output.printTitle("연체 목록");
        LocalDate today = LocalDate.now();
        output.printOverdueLoans(loanService.getOverdueLoans(today), today,
                loan -> loanService.estimateLateFee(loan, today));
    }

    /** 12. 전체 대출 기록 */
    private void allLoans() {
        output.printTitle("전체 대출 기록");
        output.printLoans(loanService.getAllLoans(), LocalDate.now());
    }
}

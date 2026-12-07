package com.library;

import com.library.controller.ViewLoader;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.MemberType;
import com.library.repository.InMemoryRepository;
import com.library.support.JavaFxTestSupport;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.List;

import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;
import static com.library.support.DomainAssertions.assertLoanState;

@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class LoanUiTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 4);

    @Test
    void borrowAndReturnUpdateSharedStateAndSurviveNavigation() throws Exception {
        onFxThread(() -> {
            var context = createContext();
            var root = new ViewLoader(context).load("main");
            var stage = show(root);
            try {
                ((Button) root.lookup("#loanNav")).fire();
                assertEquals(context.getLoanService().getToday(), ((DatePicker) root.lookup("#loanDateInput")).getValue());
                borrow(root, "b1", "student");
                Loan studentLoan = context.getLoanService().getAllLoans().getFirst();
                assertEquals(DATE.plusDays(14), studentLoan.getDueDate());
                assertEquals(studentLoan.getLoanId(), ((TextField) root.lookup("#loanIdInput")).getText());
                assertFalse(context.getBookService().isAvailable("b1"));
                borrow(root, "b2", "staff");
                Loan staffLoan = context.getLoanService().getAllLoans().get(1);
                assertEquals(DATE.plusDays(30), staffLoan.getDueDate());
                var table = (TableView<?>) root.lookup("#loanTable");
                assertLoanStates(List.of(studentLoan, staffLoan), table.getItems().stream().map(Loan.class::cast).toList());
                assertEquals(studentLoan.getLoanId(), table.getColumns().get(0).getCellData(0));
                assertEquals("b1", table.getColumns().get(1).getCellData(0));
                assertEquals("student", table.getColumns().get(2).getCellData(0));
                assertEquals(DATE, table.getColumns().get(3).getCellData(0));
                assertEquals(DATE.plusDays(14), table.getColumns().get(4).getCellData(0));
                assertNull(table.getColumns().get(5).getCellData(0));

                table.getSelectionModel().select(0);
                ((DatePicker) root.lookup("#returnDateInput")).setValue(DATE.plusDays(1));
                ((Button) root.lookup("#returnButton")).fire();
                Loan returned = context.getLoanService().findById(studentLoan.getLoanId()).orElseThrow();
                assertTrue(returned.isReturned());
                assertLoanStates(List.of(returned, staffLoan), table.getItems().stream().map(Loan.class::cast).toList());
                assertEquals(DATE.plusDays(1), table.getColumns().get(5).getCellData(0));
                assertTrue(context.getBookService().isAvailable("b1"));
                assertLoanStates(List.of(returned), context.getMemberService().getLoanHistory("student"));

                ((Button) root.lookup("#memberNav")).fire();
                ((Button) root.lookup("#loanNav")).fire();
                assertLoanStates(List.of(returned, staffLoan), ((TableView<?>) root.lookup("#loanTable")).getItems().stream().map(Loan.class::cast).toList());
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void invalidInputsDuplicateBorrowAndRepeatedReturnDisplayErrorsWithoutMutation() throws Exception {
        onFxThread(() -> {
            var context = createContext();
            var root = new ViewLoader(context).load("main");
            var stage = show(root);
            try {
                ((Button) root.lookup("#loanNav")).fire();
                var status = (Label) root.lookup("#statusLabel");
                ((Button) root.lookup("#borrowButton")).fire();
                assertTrue(status.getText().startsWith("대출 실패:"));
                assertTrue(context.getLoanService().getAllLoans().isEmpty());
                ((TextField) root.lookup("#bookIdInput")).setText("b1");
                ((TextField) root.lookup("#memberIdInput")).setText("student");
                ((DatePicker) root.lookup("#loanDateInput")).setValue(null);
                ((Button) root.lookup("#borrowButton")).fire();
                assertTrue(status.getText().contains("대출일"));
                assertTrue(context.getLoanService().getAllLoans().isEmpty());

                borrow(root, "b1", "student");
                Loan loan = context.getLoanService().getAllLoans().getFirst();
                ((Button) root.lookup("#borrowButton")).fire();
                assertTrue(status.getText().startsWith("대출 실패:"));
                assertLoanStates(List.of(loan), context.getLoanService().getAllLoans());
                ((DatePicker) root.lookup("#returnDateInput")).setValue(DATE.minusDays(1));
                ((Button) root.lookup("#returnButton")).fire();
                assertTrue(status.getText().startsWith("반납 실패:"));
                assertLoanState(loan, context.getLoanService().findById(loan.getLoanId()).orElseThrow());

                ((DatePicker) root.lookup("#returnDateInput")).setValue(null);
                ((Button) root.lookup("#returnButton")).fire();
                assertTrue(status.getText().contains("반납일"));
                ((DatePicker) root.lookup("#returnDateInput")).setValue(DATE);
                ((Button) root.lookup("#returnButton")).fire();
                Loan returned = context.getLoanService().findById(loan.getLoanId()).orElseThrow();
                ((Button) root.lookup("#returnButton")).fire();
                assertTrue(status.getText().startsWith("반납 실패:"));
                assertLoanState(returned, context.getLoanService().findById(loan.getLoanId()).orElseThrow());
            } finally {
                stage.close();
            }
        });
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void dueDateOverflowDisplaysAnErrorWithoutChangingSharedStateAndAllowsRetry(MemberType type) throws Exception {
        onFxThread(() -> {
            var context = createContext();
            var root = new ViewLoader(context).load("main");
            var stage = show(root);
            try {
                ((Button) root.lookup("#loanNav")).fire();
                String memberId = type == MemberType.STUDENT ? "student" : "staff";
                borrow(root, "b1", memberId);
                var beforeLoans = context.getLoanService().getAllLoans();
                var beforeBooks = context.getBookService().getAllBooks();
                var beforeMembers = context.getMemberService().getAllMembers();
                var table = (TableView<?>) root.lookup("#loanTable");
                ((TextField) root.lookup("#bookIdInput")).setText("b2");
                ((DatePicker) root.lookup("#loanDateInput")).setValue(LocalDate.MAX);

                assertDoesNotThrow(() -> ((Button) root.lookup("#borrowButton")).fire());

                var message = ((Label) root.lookup("#statusLabel")).getText();
                assertTrue(message.startsWith("대출 실패:"));
                assertTrue(message.contains("반납 예정일"));
                assertLoanStates(beforeLoans, context.getLoanService().getAllLoans());
                assertLoanStates(beforeLoans, table.getItems().stream().map(Loan.class::cast).toList());
                assertLoanStates(beforeLoans, context.getMemberService().getLoanHistory(memberId));
                assertBookStates(beforeBooks, context.getBookService().getAllBooks());
                assertMemberStates(beforeMembers, context.getMemberService().getAllMembers());
                assertTrue(context.getBookService().isAvailable("b2"));

                borrow(root, "b2", memberId);
                assertEquals(2, context.getLoanService().getAllLoans().size());
                var retry = context.getLoanService().getAllLoans().get(1);
                int loanDays = type == MemberType.STUDENT ? 14 : 30;
                assertEquals(DATE.plusDays(loanDays), retry.getDueDate());
            } finally {
                stage.close();
            }
        });
    }

    private static ApplicationContext createContext() {
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var members = new InMemoryRepository<Member, String>(Member::getMemberId);
        books.save(new Book("b1", "isbn", "도서1", "저자", "출판사", 2026));
        books.save(new Book("b2", "isbn", "도서2", "저자", "출판사", 2026));
        members.save(MemberType.STUDENT.createMember("student", "학생", "010", DATE));
        members.save(MemberType.STAFF.createMember("staff", "교직원", "011", DATE));
        return new ApplicationContext(books, members, new InMemoryRepository<>(Loan::getLoanId));
    }

    private static Stage show(Parent root) {
        var stage = new Stage();
        stage.setScene(new Scene(root, 1180, 800));
        stage.show();
        return stage;
    }

    private static void borrow(Parent root, String bookId, String memberId) {
        ((TextField) root.lookup("#bookIdInput")).setText(bookId);
        ((TextField) root.lookup("#memberIdInput")).setText(memberId);
        ((DatePicker) root.lookup("#loanDateInput")).setValue(DATE);
        ((Button) root.lookup("#borrowButton")).fire();
        assertTrue(((Label) root.lookup("#statusLabel")).getText().startsWith("대출이 완료"));
    }
}

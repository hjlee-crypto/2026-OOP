package com.library;

import com.library.model.*;
import com.library.support.JavaFxTestSupport;
import com.library.support.LibraryUiFixture;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static com.library.support.DomainAssertions.*;
import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class BookUiTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);

    @Test
    void registersCopiesRejectsDuplicateAndKeepsDataAcrossNavigation() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(new ApplicationContext())) {
                fill(ui, "b1", "Alpha", "Author");
                ui.press("registerButton");
                var first = ui.context.getBookService().findById("b1").orElseThrow();
                assertBookState(book("b1", "Alpha", "Author"), first);
                assertBookStates(List.of(first), ui.<Book>table("bookTable").getItems());
                ui.text("titleInput", "Duplicate");
                ui.press("registerButton");
                assertTrue(ui.status().contains("이미 등록"));
                assertBookState(first, ui.context.getBookService().findById("b1").orElseThrow());
                fill(ui, "b2", "Alpha", "Author");
                ui.press("registerButton");
                assertEquals(2, ui.context.getBookService().getAllBooks().size());
                ui.press("loanNav");
                ui.press("bookNav");
                assertBookStates(ui.context.getBookService().getAllBooks(), ui.<Book>table("bookTable").getItems());
                assertEquals("same-isbn", ui.<Book>table("bookTable").getColumns().get(1).getCellData(1));
            }
        });
    }

    @Test
    void updatesBibliographyGuardsSelectedIdAndPreservesLoanReference() throws Exception {
        onFxThread(() -> {
            var context = contextWithBooksAndMember();
            Loan loan = context.getLoanService().borrowBook("b1", "m1", DATE);
            Book original = context.getBookService().findById("b1").orElseThrow();
            try (var ui = new LibraryUiFixture(context)) {
                ui.<Book>table("bookTable").getSelectionModel().select(0);
                assertEquals("b1", ((TextField) ui.node("bookIdInput")).getText());
                assertEquals(2026, ui.<Book>table("bookTable").getColumns().get(5).getCellData(0));
                ui.text("bookIdInput", "changed-id");
                ui.text("titleInput", "Changed");
                ui.press("updateButton");
                assertTrue(ui.status().contains("변경할 수 없습니다"));
                assertBookState(original, context.getBookService().findById("b1").orElseThrow());
                assertTrue(context.getBookService().findById("changed-id").isEmpty());
                fill(ui, "b1", "Changed", "Other");
                ui.text("isbnInput", "changed-isbn");
                ui.text("publisherInput", "New Press");
                ui.text("yearInput", "9999");
                ui.press("updateButton");
                assertTrue(ui.status().contains("수정"));
                Book updated = new Book("b1", "changed-isbn", "Changed", "Other", "New Press", 9999);
                assertBookState(updated, context.getBookService().findById("b1").orElseThrow());
                assertBookState(updated, ui.<Book>table("bookTable").getItems().getFirst());
                assertLoanState(loan, context.getMemberService().getLoanHistory("m1").getFirst());
                assertEquals("Alpha", original.getTitle());
                ui.press("availabilityButton");
                assertTrue(ui.status().contains("대출 중"));
            }
        });
    }

    @Test
    void searchesTitleAndAuthorWithBoundaryWhitespaceAndRestoresAll() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(contextWithBooksAndMember())) {
                ui.text("searchInput", "\u2003ALPHA\u3000");
                ui.press("searchButton");
                assertEquals(List.of("b1"), ui.<Book>table("bookTable").getItems().stream().map(Book::getBookId).toList());
                ui.text("searchInput", "second author");
                ui.press("searchButton");
                assertEquals(List.of("b2"), ui.<Book>table("bookTable").getItems().stream().map(Book::getBookId).toList());
                ui.text("searchInput", "missing");
                ui.press("searchButton");
                assertTrue(ui.table("bookTable").getItems().isEmpty());
                ui.text("searchInput", "\u2003 ");
                ui.press("searchButton");
                assertEquals(2, ui.table("bookTable").getItems().size());
            }
        });
    }

    @Test
    void availabilityAndHistoricalDeletionFollowSharedLoanAndReturnState() throws Exception {
        onFxThread(() -> {
            var context = contextWithBooksAndMember();
            try (var ui = new LibraryUiFixture(context)) {
                ui.text("bookIdInput", "b1");
                ui.press("availabilityButton");
                assertTrue(ui.status().contains("대출 가능한"));
                Loan loan = context.getLoanService().borrowBook("b1", "m1", DATE);
                ui.press("availabilityButton");
                assertTrue(ui.status().contains("대출 중"));
                var before = context.getBookService().getAllBooks();
                ui.press("deleteButton");
                assertTrue(ui.status().contains("대출 이력"));
                assertBookStates(before, context.getBookService().getAllBooks());
                var returned = context.getLoanService().returnBook(loan.getLoanId(), DATE.plusDays(1));
                ui.press("availabilityButton");
                assertTrue(ui.status().contains("대출 가능한"));
                ui.press("deleteButton");
                assertTrue(ui.status().contains("대출 이력"));
                assertBookStates(before, context.getBookService().getAllBooks());
                assertLoanState(returned, context.getMemberService().getLoanHistory("m1").getFirst());
                ui.text("bookIdInput", "b2");
                ui.press("deleteButton");
                assertTrue(ui.status().contains("삭제되었습니다"));
                assertEquals(List.of("b1"), ui.<Book>table("bookTable").getItems().stream().map(Book::getBookId).toList());
                assertEquals("", ((TextField) ui.node("bookIdInput")).getText());
            }
        });
    }

    @ParameterizedTest
    @CsvSource({"bookIdInput, ''", "isbnInput, ''", "titleInput, ''", "authorInput, ''",
            "publisherInput, ''", "yearInput, ''", "yearInput, text", "yearInput, 0",
            "yearInput, 10000", "yearInput, 2147483648"})
    void invalidRegistrationNeverChangesExistingSharedData(String field, String value) throws Exception {
        onFxThread(() -> {
            var context = contextWithBooksAndMember();
            try (var ui = new LibraryUiFixture(context)) {
                var before = context.getBookService().getAllBooks();
                fill(ui, "new", "New", "New Author");
                ui.text(field, value);
                ui.press("registerButton");
                assertTrue(ui.status().startsWith("처리 실패:"), ui.status());
                assertBookStates(before, context.getBookService().getAllBooks());
                assertBookStates(before, ui.<Book>table("bookTable").getItems());
                assertEquals(1, context.getMemberService().getAllMembers().size());
                assertTrue(context.getLoanService().getAllLoans().isEmpty());
            }
        });
    }

    @Test
    void missingSelectionOrBookProducesAnErrorWithoutChangingData() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(contextWithBooksAndMember())) {
                var before = ui.context.getBookService().getAllBooks();
                fill(ui, "b1", "Ignored", "Ignored");
                ui.press("updateButton");
                assertTrue(ui.status().contains("먼저 선택"));
                ui.text("bookIdInput", "missing");
                ui.press("deleteButton");
                assertTrue(ui.status().startsWith("처리 실패:"));
                ui.press("availabilityButton");
                assertTrue(ui.status().contains("존재하지 않는"));
                assertBookStates(before, ui.context.getBookService().getAllBooks());
            }
        });
    }

    private static void fill(LibraryUiFixture ui, String id, String title, String author) {
        ui.text("bookIdInput", id); ui.text("isbnInput", "same-isbn"); ui.text("titleInput", title);
        ui.text("authorInput", author); ui.text("publisherInput", "Press"); ui.text("yearInput", "2026");
    }
    private static Book book(String id, String title, String author) { return new Book(id, "same-isbn", title, author, "Press", 2026); }
    private static ApplicationContext contextWithBooksAndMember() {
        var context = new ApplicationContext();
        context.getBookService().registerBook(book("b1", "Alpha", "First Author"));
        context.getBookService().registerBook(book("b2", "Beta", "Second Author"));
        context.getMemberService().registerMember(MemberType.STAFF.createMember("m1", "회원", "010", DATE));
        return context;
    }
}

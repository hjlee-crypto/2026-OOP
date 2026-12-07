package com.library;

import com.library.model.*;
import com.library.support.JavaFxTestSupport;
import com.library.support.LibraryUiFixture;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.LocalDate;
import java.util.List;
import static com.library.support.JavaFxTestSupport.onFxThread;
import static com.library.support.DomainAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class FinalCorrectionBookUiTest {
    private static ApplicationContext data() {
        var context = new ApplicationContext();
        context.getBookService().registerBook(new Book("b1", "i", "Alpha", "A", "P", 2020));
        context.getBookService().registerBook(new Book("b2", "i", "Beta", "B", "P", 2021));
        context.getMemberService().registerMember(new StudentMember("m1", "Member", "010", LocalDate.of(2026, 1, 1)));
        return context;
    }
    private static String text(LibraryUiFixture ui, String id) { return ((TextField) ui.node(id)).getText(); }

    @Test
    void consecutiveUpdatesReselectStoredValuesAndKeepLoanReferences() throws Exception {
        onFxThread(() -> {
            var context = data();
            var loan = context.getLoanService().borrowBook("b1", "m1", LocalDate.of(2026, 12, 7));
            try (var ui = new LibraryUiFixture(context)) {
                ui.<Book>table("bookTable").getSelectionModel().select(0);
                for (String title : List.of("First", "Second", "Third")) {
                    ui.text("titleInput", "\u2003 " + title + " \u3000");
                    ui.press("updateButton");
                    assertTrue(ui.status().contains("수정되었습니다"), ui.status());
                    var saved = context.getBookService().findById("b1").orElseThrow();
                    assertEquals(title, saved.getTitle());
                    var selected = ui.<Book>table("bookTable").getSelectionModel().getSelectedItem();
                    assertNotNull(selected);
                    assertBookState(saved, selected);
                    assertEquals("b1", text(ui, "bookIdInput"));
                    assertEquals(title, text(ui, "titleInput"));
                    assertLoanState(loan, context.getLoanService().findById(loan.getLoanId()).orElseThrow());
                }
                ui.press("loanNav"); ui.press("bookNav");
                assertEquals("Third", context.getBookService().findById("b1").orElseThrow().getTitle());
            }
        });
    }

    @Test
    void failedUpdatePreservesStoredDataSelectionAndDraftAndAllowsRetry() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(data())) {
                ui.<Book>table("bookTable").getSelectionModel().select(0);
                var before = ui.context.getBookService().getAllBooks();
                ui.text("titleInput", " "); ui.text("authorInput", "Draft Author");
                ui.press("updateButton");
                assertTrue(ui.status().startsWith("처리 실패:"));
                assertBookStates(before, ui.context.getBookService().getAllBooks());
                assertEquals("b1", ui.<Book>table("bookTable").getSelectionModel().getSelectedItem().getBookId());
                assertEquals(" ", text(ui, "titleInput"));
                assertEquals("Draft Author", text(ui, "authorInput"));
                ui.text("titleInput", "Retry"); ui.press("updateButton");
                assertEquals("Retry", ui.context.getBookService().findById("b1").orElseThrow().getTitle());
            }
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"b2", "\u2003 b2 \u3000"})
    void mismatchedDeletionPreservesBothBooksLoansAndDraftUntilExplicitReselection(String input) throws Exception {
        onFxThread(() -> {
            var context = data();
            var loan = context.getLoanService().borrowBook("b1", "m1", LocalDate.of(2026, 12, 7));
            try (var ui = new LibraryUiFixture(context)) {
                ui.<Book>table("bookTable").getSelectionModel().select(0);
                var before = context.getBookService().getAllBooks();
                ui.text("bookIdInput", input); ui.press("deleteButton");
                assertTrue(ui.status().contains("선택한 도서와"), ui.status());
                assertBookStates(before, context.getBookService().getAllBooks());
                assertLoanStates(List.of(loan), context.getLoanService().getAllLoans());
                assertEquals(input, text(ui, "bookIdInput"));
                assertEquals("b1", ui.<Book>table("bookTable").getSelectionModel().getSelectedItem().getBookId());
                ui.<Book>table("bookTable").getSelectionModel().select(1); ui.press("deleteButton");
                assertTrue(ui.status().contains("삭제되었습니다: b2"), ui.status());
                assertTrue(context.getBookService().findById("b2").isEmpty());
                assertTrue(context.getBookService().findById("b1").isPresent());
                assertLoanStates(List.of(loan), context.getLoanService().getAllLoans());
            }
        });
    }

    @Test
    void matchingSelectedIdAcceptsBoundaryWhitespaceAndHistoryRestrictionStillApplies() throws Exception {
        onFxThread(() -> {
            var context = data();
            var loan = context.getLoanService().borrowBook("b1", "m1", LocalDate.of(2026, 12, 7));
            try (var ui = new LibraryUiFixture(context)) {
                ui.<Book>table("bookTable").getSelectionModel().select(0);
                var before = context.getBookService().getAllBooks();
                ui.text("bookIdInput", "\u2003b1\u3000"); ui.press("deleteButton");
                assertTrue(ui.status().contains("대출 이력"), ui.status());
                assertBookStates(before, context.getBookService().getAllBooks());
                assertLoanStates(List.of(loan), context.getLoanService().getAllLoans());
                ui.<Book>table("bookTable").getSelectionModel().select(1);
                ui.text("bookIdInput", "\u2003b2\u3000"); ui.press("deleteButton");
                assertTrue(context.getBookService().findById("b2").isEmpty());
            }
        });
    }

    @Test
    void directIdDeletionWithoutSelectionRemainsAvailable() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(data())) {
                assertNull(ui.table("bookTable").getSelectionModel().getSelectedItem());
                ui.text("bookIdInput", "b2"); ui.press("deleteButton");
                assertTrue(ui.status().contains("삭제되었습니다: b2"), ui.status());
                assertTrue(ui.context.getBookService().findById("b2").isEmpty());
                assertEquals(1, ui.table("bookTable").getItems().size());
            }
        });
    }
}

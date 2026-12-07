package com.library;

import com.library.controller.ViewLoader;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.MemberType;
import com.library.model.StudentMember;
import com.library.model.StaffMember;
import com.library.repository.InMemoryRepository;
import com.library.support.JavaFxTestSupport;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.List;

import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;

/** 팀장: 공통 창·화면 전환·공유 데이터의 통합 계약. 기능 내부 GUI는 담당 테스트에 둔다. */
@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class UiSmokeTest {
    @Test
    void mainAppDisplaysAndAllSidebarRoutesLoad() throws Exception {
        onFxThread(() -> {
            var stage = new Stage();
            try {
                new MainApp().start(stage);
                assertTrue(stage.isShowing());
                assertEquals("도서관 통합 관리 시스템", stage.getTitle());
                assertFalse(stage.getScene().getStylesheets().isEmpty());
                Parent root = stage.getScene().getRoot();
                assertNotNull(root.lookup("#bookView"));
                for (String screen : new String[]{"member", "loan", "room", "book", "loan", "member", "room", "book"}) {
                    var nav = (Button) root.lookup("#" + screen + "Nav");
                    nav.fire();
                    root.applyCss();
                    root.layout();
                    assertNotNull(root.lookup("#" + screen + "View"));
                    assertTrue(nav.getStyleClass().contains("selected"));
                    var table = (TableView<?>) root.lookup("#" + screen + "Table");
                    assertTrue(table.getItems().isEmpty());
                }
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void viewsRenderSharedRepositoryDataAcrossNavigation() throws Exception {
        onFxThread(() -> {
            var books = new InMemoryRepository<Book, String>(Book::getBookId);
            var members = new InMemoryRepository<Member, String>(Member::getMemberId);
            var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
            var date = LocalDate.of(2026, 11, 4);
            var book = new Book("b1", "isbn", "테스트 도서", "저자", "출판사", 2026);
            Member member = new StudentMember("m1", "테스트 회원", "010", date);
            Member staff = new StaffMember("m2", "테스트 교직원", "011", date);
            var loan = new Loan("l1", "b1", "m1", date, date.plusDays(14));
            books.save(book);
            members.save(member);
            members.save(staff);
            loans.save(loan);
            var root = new ViewLoader(new ApplicationContext(books, members, loans)).load("main");
            var stage = new Stage();
            try {
                stage.setScene(new Scene(root, 1180, 800));
                stage.show();
                assertEquals(List.of(book), ((TableView<?>) root.lookup("#bookTable")).getItems());
                ((Button) root.lookup("#memberNav")).fire();
                var memberTable = (TableView<?>) root.lookup("#memberTable");
                assertEquals(List.of(member, staff), memberTable.getItems());
                assertEquals("테스트 회원", memberTable.getColumns().get(1).getCellData(0));
                assertEquals("테스트 교직원", memberTable.getColumns().get(1).getCellData(1));
                var typeColumn = memberTable.getColumns().stream()
                        .filter(column -> "memberTypeColumn".equals(column.getId())).findFirst().orElseThrow();
                assertEquals(MemberType.STUDENT, typeColumn.getCellData(0));
                assertEquals(MemberType.STAFF, typeColumn.getCellData(1));
                assertEquals("학생", typeColumn.getCellData(0).toString());
                assertEquals("교직원", typeColumn.getCellData(1).toString());
                var typeInput = (ComboBox<?>) root.lookup("#memberTypeInput");
                assertEquals(List.of(MemberType.STUDENT, MemberType.STAFF), typeInput.getItems());
                assertEquals(MemberType.STUDENT, typeInput.getValue());
                typeInput.getSelectionModel().select(1);
                assertEquals(MemberType.STAFF, typeInput.getValue());
                assertEquals(MemberType.STUDENT, member.getMemberType());
                root.applyCss();
                root.layout();
                assertTrue(typeInput.isVisible());
                assertTrue(typeInput.getWidth() > 0);
                assertTrue(typeInput.getHeight() > 0);
                ((Button) root.lookup("#loanNav")).fire();
                var loanTable = (TableView<?>) root.lookup("#loanTable");
                assertEquals(List.of(loan), loanTable.getItems());
                assertEquals(date.plusDays(14), loanTable.getColumns().get(4).getCellData(0));
                assertNull(loanTable.getColumns().get(5).getCellData(0));
                ((Button) root.lookup("#bookNav")).fire();
                assertEquals(List.of(book), ((TableView<?>) root.lookup("#bookTable")).getItems());
                assertEquals(1, books.findAll().size());
                assertEquals(2, members.findAll().size());
                assertEquals(List.of(loan), loans.findAll());
                assertFalse(loan.isReturned());
            } finally {
                stage.close();
            }
        });
    }

}

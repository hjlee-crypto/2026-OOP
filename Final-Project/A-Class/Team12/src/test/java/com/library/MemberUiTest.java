package com.library;

import com.library.model.*;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.support.JavaFxTestSupport;
import com.library.support.LibraryUiFixture;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static com.library.support.DomainAssertions.*;
import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class MemberUiTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);

    @Test
    void selectionLocksIdentityAndClearReturnsToRegistrationWithoutLosingStoredMembers() throws Exception {
        onFxThread(() -> {
            var context = new ApplicationContext();
            for (var type : MemberType.values()) {
                context.getMemberService().registerMember(type.createMember(type.name(), type.name(), "010", DATE));
            }
            try (var ui = new LibraryUiFixture(context)) {
                ui.press("memberNav");
                var table = ui.<Member>table("memberTable");
                for (int index = 0; index < 2; index++) {
                    table.getSelectionModel().select(index);
                    assertTrue(ui.node("memberIdInput").isDisabled());
                    assertTrue(ui.node("memberTypeInput").isDisabled());
                    assertTrue(ui.node("registeredAtInput").isDisabled());
                    assertFalse(ui.node("nameInput").isDisabled());
                    assertFalse(ui.node("phoneInput").isDisabled());
                    assertEquals(table.getItems().get(index).getMemberId(), ((TextField) ui.node("memberIdInput")).getText());
                }
                ui.text("nameInput", " "); ui.text("phoneInput", "typed phone");
                var before = context.getMemberService().getAllMembers();
                ui.press("updateMemberButton");
                assertTrue(ui.status().startsWith("수정 실패:"));
                assertMemberStates(before, context.getMemberService().getAllMembers());
                assertEquals(" ", ((TextField) ui.node("nameInput")).getText());
                assertEquals("typed phone", ((TextField) ui.node("phoneInput")).getText());
                assertNotNull(table.getSelectionModel().getSelectedItem());
                ui.press("clearMemberButton");
                assertNull(table.getSelectionModel().getSelectedItem());
                assertFalse(ui.node("memberIdInput").isDisabled());
                assertFalse(ui.node("memberTypeInput").isDisabled());
                assertFalse(ui.node("registeredAtInput").isDisabled());
                assertEquals("", ((TextField) ui.node("nameInput")).getText());
                fill(ui, "new", "New", MemberType.STUDENT); ui.press("registerMemberButton");
                assertTrue(ui.status().contains("등록이 완료"));
                assertEquals(3, context.getMemberService().getAllMembers().size());
                table.getSelectionModel().select(0);
                table.getSelectionModel().clearSelection();
                assertFalse(ui.node("memberIdInput").isDisabled());
                assertEquals("", ((TextField) ui.node("memberIdInput")).getText());
                ui.press("bookNav"); ui.press("memberNav");
                assertMemberStates(context.getMemberService().getAllMembers(), ui.<Member>table("memberTable").getItems());
            }
        });
    }

    @Test
    void registersStudentAndStaffRejectsDuplicatesAndSurvivesNavigation() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(new ApplicationContext())) {
                ui.press("memberNav");
                for (var type : MemberType.values()) {
                    String id = type.name();
                    fill(ui, id, "Name " + id, type);
                    ui.press("registerMemberButton");
                    Member expected = type.createMember(id, "Name " + id, "010", DATE);
                    assertMemberState(expected, ui.context.getMemberService().findById(id).orElseThrow());
                    assertEquals("", ((TextField) ui.node("memberIdInput")).getText());
                    var before = ui.context.getMemberService().getAllMembers();
                    fill(ui, id, "Duplicate", type);
                    ui.press("registerMemberButton");
                    assertTrue(ui.status().contains("이미 등록"));
                    assertMemberStates(before, ui.context.getMemberService().getAllMembers());
                }
                ui.press("bookNav");
                ui.press("memberNav");
                var table = ui.<Member>table("memberTable");
                assertMemberStates(ui.context.getMemberService().getAllMembers(), table.getItems());
                assertEquals(MemberType.STUDENT, table.getColumns().get(4).getCellData(0));
                assertEquals(MemberType.STAFF, table.getColumns().get(4).getCellData(1));
                assertEquals(DATE, table.getColumns().get(3).getCellData(0));
            }
        });
    }

    @ParameterizedTest
    @EnumSource(MemberType.class)
    void updatePreservesIdentitySubtypePolicyAndLoanAndRoomReferences(MemberType type) throws Exception {
        onFxThread(() -> {
            var rooms = new InMemoryRepository<StudyRoom, String>(StudyRoom::getRoomId);
            var reservations = new InMemoryRoomReservationRepository();
            var context = new ApplicationContext(new InMemoryRepository<Book, String>(Book::getBookId),
                    new InMemoryRepository<Member, String>(Member::getMemberId),
                    new InMemoryRepository<Loan, String>(Loan::getLoanId), rooms, reservations);
            try (var ui = new LibraryUiFixture(context)) {
                ui.press("memberNav");
                fill(ui, "m1", "Before", type);
                ui.press("registerMemberButton");
                Member original = context.getMemberService().findById("m1").orElseThrow();
                context.getBookService().registerBook(new Book("b1", "isbn", "Title", "Author", "Press", 2026));
                Loan loan = context.getLoanService().borrowBook("b1", "m1", DATE);
                rooms.save(new StudyRoom("r1", "팀룸", 4));
                var booking = new RoomReservation("rsv", "r1", "m1", DATE,
                        LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
                reservations.save(booking);
                ui.<Member>table("memberTable").getSelectionModel().select(0);
                ui.text("nameInput", "\u2003After\u3000"); ui.text("phoneInput", " 011 ");
                assertTrue(ui.node("memberIdInput").isDisabled());
                assertTrue(ui.node("registeredAtInput").isDisabled());
                assertTrue(ui.node("memberTypeInput").isDisabled());
                // 비활성 컨트롤을 코드로 변경해도 Service의 불변 식별 정보 계약은 유지된다.
                ui.text("memberIdInput", "ignored-id");
                ((DatePicker) ui.node("registeredAtInput")).setValue(DATE.plusDays(1));
                memberType(ui).setValue(type == MemberType.STUDENT ? MemberType.STAFF : MemberType.STUDENT);
                ui.press("updateMemberButton");
                assertTrue(ui.status().contains("수정이 완료"));
                Member updated = context.getMemberService().findById("m1").orElseThrow();
                assertMemberState(type.createMember("m1", "After", "011", DATE), updated);
                assertEquals("m1", ((TextField) ui.node("memberIdInput")).getText());
                assertEquals(DATE, ((DatePicker) ui.node("registeredAtInput")).getValue());
                assertEquals(type, memberType(ui).getValue());
                assertEquals("After", ((TextField) ui.node("nameInput")).getText());
                assertEquals("011", ((TextField) ui.node("phoneInput")).getText());
                assertEquals("m1", ui.<Member>table("memberTable").getSelectionModel().getSelectedItem().getMemberId());
                assertTrue(context.getMemberService().findById("ignored-id").isEmpty());
                assertEquals("Before", original.getName());
                assertMemberState(updated, ui.<Member>table("memberTable").getItems().getFirst());
                assertLoanState(loan, context.getMemberService().getLoanHistory("m1").getFirst());
                assertReservationState(booking, context.getRoomReservationService().getMemberReservations("m1").getFirst());
                assertFalse(context.getBookService().isAvailable("b1"));
                ui.<Member>table("memberTable").getSelectionModel().select(0);
                ui.text("nameInput", " ");
                ui.press("updateMemberButton");
                assertTrue(ui.status().startsWith("수정 실패:"));
                assertMemberState(updated, context.getMemberService().findById("m1").orElseThrow());
                ui.press("bookNav"); ui.press("memberNav");
                assertMemberState(updated, ui.<Member>table("memberTable").getItems().getFirst());
            }
        });
    }

    @Test
    void searchesNamesAndIdsWithBoundaryWhitespaceAndPreservesInternalSpaces() throws Exception {
        onFxThread(() -> {
            try (var ui = new LibraryUiFixture(new ApplicationContext())) {
                ui.press("memberNav");
                fill(ui, "\u2003M 01\u3000", "Alice Smith", MemberType.STUDENT);
                ui.press("registerMemberButton");
                fill(ui, "m 01", "Other Name", MemberType.STAFF);
                ui.press("registerMemberButton");
                assertTrue(ui.context.getMemberService().findById("M 01").isPresent());
                assertTrue(ui.context.getMemberService().findById("m 01").isPresent());
                ui.text("searchInput", "\u2003ALICE SMITH\u3000");
                ui.press("searchMemberButton");
                assertEquals(List.of("M 01"), ui.<Member>table("memberTable").getItems().stream().map(Member::getMemberId).toList());
                ui.text("searchInput", "\u2003m 01\u3000");
                ((TextField) ui.node("searchInput")).fireEvent(new ActionEvent());
                assertEquals(2, ui.table("memberTable").getItems().size(), "검색만 대소문자를 구분하지 않는다");
                ui.text("searchInput", "AliceSmith"); ui.press("searchMemberButton");
                assertTrue(ui.table("memberTable").getItems().isEmpty());
                ui.text("searchInput", "M01"); ui.press("searchMemberButton");
                assertTrue(ui.table("memberTable").getItems().isEmpty());
                ui.text("searchInput", "\u2003\t\u3000"); ui.press("searchMemberButton");
                assertEquals(2, ui.table("memberTable").getItems().size());
            }
        });
    }

    @Test
    void loanHistoryDialogShowsSelectedMembersActiveAndReturnedLoansOnly() throws Exception {
        onFxThread(() -> {
            var context = new ApplicationContext();
            context.getMemberService().registerMember(MemberType.STAFF.createMember("m1", "Alice", "010", DATE));
            context.getMemberService().registerMember(MemberType.STUDENT.createMember("m2", "Bob", "011", DATE));
            for (int i = 1; i <= 3; i++) context.getBookService().registerBook(new Book("b" + i, "isbn", "Title", "Author", "Press", 2026));
            var active = context.getLoanService().borrowBook("b1", "m1", DATE);
            var returned = context.getLoanService().borrowBook("b2", "m1", DATE);
            returned = context.getLoanService().returnBook(returned.getLoanId(), DATE.plusDays(1));
            var other = context.getLoanService().borrowBook("b3", "m2", DATE);
            try (var ui = new LibraryUiFixture(context)) {
                ui.press("memberNav");
                ui.<Member>table("memberTable").getSelectionModel().select(0);
                String message = readAndCloseDialog(ui);
                assertTrue(message.contains("Alice"));
                assertTrue(message.contains(active.getLoanId()));
                assertTrue(message.contains(returned.getLoanId()));
                assertTrue(message.contains("미반납"));
                assertTrue(message.contains(DATE.plusDays(1).toString()));
                assertTrue(message.contains(DATE.plusDays(30).toString()));
                assertFalse(message.contains(other.getLoanId()));
                assertTrue(ui.status().contains("조회가 완료"));
                assertLoanStates(List.of(active, returned), context.getMemberService().getLoanHistory("m1"));
            }
        });
    }

    @Test
    void emptyHistoryAndMissingSelectionShowDialogsWithoutMutation() throws Exception {
        onFxThread(() -> {
            var context = new ApplicationContext();
            context.getMemberService().registerMember(MemberType.STUDENT.createMember("m1", "Alice", "010", DATE));
            try (var ui = new LibraryUiFixture(context)) {
                ui.press("memberNav");
                String error = readAndCloseDialog(ui);
                assertTrue(error.contains("선택해 주세요"));
                assertTrue(ui.status().startsWith("조회 실패:"));
                ui.<Member>table("memberTable").getSelectionModel().select(0);
                assertTrue(readAndCloseDialog(ui).contains("대출 이력이 없습니다"));
                assertEquals(1, context.getMemberService().getAllMembers().size());
                assertTrue(context.getLoanService().getAllLoans().isEmpty());
            }
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"memberIdInput", "nameInput", "phoneInput", "registeredAtInput", "memberTypeInput"})
    void invalidRegistrationKeepsSharedDataAndAllowsRetry(String field) throws Exception {
        onFxThread(() -> {
            var context = new ApplicationContext();
            context.getMemberService().registerMember(MemberType.STAFF.createMember("existing", "Existing", "011", DATE));
            var before = context.getMemberService().getAllMembers();
            try (var ui = new LibraryUiFixture(context)) {
                ui.press("memberNav"); fill(ui, "new", "New", MemberType.STUDENT);
                if (field.equals("registeredAtInput")) ((DatePicker) ui.node(field)).setValue(null);
                else if (field.equals("memberTypeInput")) memberType(ui).setValue(null);
                else ui.text(field, " ");
                ui.press("registerMemberButton");
                assertTrue(ui.status().startsWith("등록 실패:"), ui.status());
                assertMemberStates(before, context.getMemberService().getAllMembers());
                assertTrue(context.getLoanService().getAllLoans().isEmpty());
                assertTrue(context.getRoomReservationService().getAllReservations().isEmpty());
                fill(ui, "new", "New", MemberType.STUDENT); ui.press("registerMemberButton");
                assertTrue(ui.status().contains("등록이 완료"));
                assertEquals(2, context.getMemberService().getAllMembers().size());
            }
        });
    }

    private static void fill(LibraryUiFixture ui, String id, String name, MemberType type) {
        ui.text("memberIdInput", id); ui.text("nameInput", name); ui.text("phoneInput", "010");
        ((DatePicker) ui.node("registeredAtInput")).setValue(DATE); memberType(ui).setValue(type);
    }
    @SuppressWarnings("unchecked")
    private static ComboBox<MemberType> memberType(LibraryUiFixture ui) { return (ComboBox<MemberType>) ui.node("memberTypeInput"); }

    /** showAndWait의 중첩 FX 루프에서 실제 DialogPane을 읽고 닫는다. sleep은 필요 없다. */
    private static String readAndCloseDialog(LibraryUiFixture ui) {
        var message = new AtomicReference<String>();
        var failure = new AtomicReference<Throwable>();
        Platform.runLater(() -> {
            try {
                var dialog = List.copyOf(Window.getWindows()).stream()
                        .filter(w -> w.getScene() != null && w.getScene().getRoot() instanceof DialogPane)
                        .findFirst().orElseThrow();
                var pane = (DialogPane) dialog.getScene().getRoot();
                message.set(pane.getContentText());
                ((Button) pane.lookupButton(ButtonType.OK)).fire();
            } catch (Throwable e) {
                failure.set(e);
                for (var window : List.copyOf(Window.getWindows())) {
                    if (window.getScene() != null && window.getScene().getRoot() instanceof DialogPane) ((Stage) window).close();
                }
            }
        });
        ui.press("loanHistoryButton");
        if (failure.get() != null) throw new AssertionError("대화상자 검증 실패", failure.get());
        assertNotNull(message.get(), "실제 이력 대화상자가 표시되어야 한다");
        return message.get();
    }
}

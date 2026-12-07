package com.library;

import com.library.model.*;
import com.library.repository.*;
import com.library.support.JavaFxTestSupport;
import com.library.support.LibraryUiFixture;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.*;

import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;

/** 실제 FXML·Controller·Service에 장애 저장소를 주입해 UI 경계의 오류 계약을 확인한다. */
@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class ControllerErrorUiTest {
    private enum Operation {
        BOOK_REGISTER("bookNav", "registerButton", "BookController"),
        BOOK_UPDATE("bookNav", "updateButton", "BookController"),
        BOOK_DELETE("bookNav", "deleteButton", "BookController"),
        MEMBER_REGISTER("memberNav", "registerMemberButton", "MemberController"),
        MEMBER_UPDATE("memberNav", "updateMemberButton", "MemberController"),
        LOAN_BORROW("loanNav", "borrowButton", "LoanController"),
        LOAN_RETURN("loanNav", "returnButton", "LoanController"),
        ROOM_RESERVE("roomNav", "reserveButton", "RoomReservationController"),
        ROOM_CANCEL("roomNav", "cancelButton", "RoomReservationController"),
        ROOM_REGISTER("roomNav", "registerRoomButton", "RoomReservationController"),
        ROOM_UPDATE("roomNav", "updateRoomButton", "RoomReservationController");

        final String nav, button, controller;
        Operation(String nav, String button, String controller) { this.nav = nav; this.button = button; this.controller = controller; }
    }

    @ParameterizedTest
    @EnumSource(Operation.class)
    void successfulMutationAndFailedRefreshAreReportedSeparately(Operation operation) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture(operation.controller)) {
                data.prepare(ui, operation);
                var repository = data.target(operation);
                int before = repository.writes;
                var cause = new NullPointerException("internal refresh detail");
                repository.failReadAfterWrite = cause;
                assertDoesNotThrow(() -> ui.press(operation.button));
                assertEquals(before + 1, repository.writes, "저장은 한 번 완료되어야 한다");
                assertTrue(ui.status().contains("완료"), ui.status());
                assertTrue(ui.status().contains("갱신"), ui.status());
                assertFalse(ui.status().contains("실패"), "저장 실패로 안내해서는 안 된다: " + ui.status());
                assertFalse(ui.status().contains(cause.getMessage()));
                logs.assertRecorded(cause);
                repository.readFailure = null;
                data.assertMutation(operation);
            }
        });
    }

    @ParameterizedTest
    @EnumSource(Operation.class)
    void unexpectedMutationErrorsAreLoggedAndDoNotExposeInternalDetails(Operation operation) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture(operation.controller)) {
                data.prepare(ui, operation);
                var repository = data.target(operation);
                var before = repository.delegate.findAll();
                int writes = repository.writes;
                var cause = new NullPointerException("internal mutation detail");
                repository.writeFailure = cause;
                assertDoesNotThrow(() -> ui.press(operation.button));
                assertTrue(ui.status().contains("오류"), ui.status());
                assertFalse(ui.status().contains(cause.getMessage()));
                assertFalse(ui.status().contains("NullPointerException"));
                assertEquals(before, repository.delegate.findAll());
                assertEquals(writes, repository.writes);
                logs.assertRecorded(cause);
            }
        });
    }

    @ParameterizedTest
    @EnumSource(value = Operation.class, names = {"BOOK_REGISTER", "MEMBER_REGISTER", "LOAN_BORROW", "ROOM_CANCEL"})
    void expectedValidationErrorsAreSpecificAndAreNotLoggedAsSystemFailures(Operation operation) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture(operation.controller)) {
                ui.press(operation.nav);
                ui.press(operation.button);
                assertTrue(ui.status().contains(operation == Operation.ROOM_CANCEL ? "선택" : "입력"), ui.status());
                assertTrue(logs.records.isEmpty());
                assertEquals(0, data.loans.delegate.findAll().size());
                assertEquals(0, data.reservations.entries.delegate.findAll().size());
            }
        });
    }

    @ParameterizedTest
    @EnumSource(value = Operation.class, names = {"BOOK_REGISTER", "MEMBER_UPDATE", "LOAN_BORROW", "ROOM_RESERVE"})
    void evenBusinessExceptionTypesFromPostSaveRefreshAreLoggedAsRefreshErrors(Operation operation) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture(operation.controller)) {
                data.prepare(ui, operation);
                var cause = new IllegalStateException("internal rendering state");
                data.target(operation).failReadAfterWrite = cause;
                ui.press(operation.button);
                assertTrue(ui.status().contains("완료"));
                assertTrue(ui.status().contains("갱신"));
                assertFalse(ui.status().contains(cause.getMessage()));
                logs.assertRecorded(cause);
            }
        });
    }

    @ParameterizedTest
    @CsvSource({"book-search,argument", "book-search,state", "book-availability,state", "book-availability,unsupported",
            "member-search,argument", "member-search,state", "member-history,state", "member-history,unsupported"})
    void unexpectedReadErrorsUseSafeMessagesAndKeepTheDisplayedData(String action, String errorType) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            boolean book = action.startsWith("book");
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture(book ? "BookController" : "MemberController")) {
                ui.press(book ? "bookNav" : "memberNav");
                var table = ui.table(book ? "bookTable" : "memberTable");
                var before = List.copyOf(table.getItems());
                RuntimeException cause = switch (errorType) {
                    case "argument" -> new IllegalArgumentException("internal read detail");
                    case "state" -> new IllegalStateException("internal read detail");
                    default -> new UnsupportedOperationException("internal read detail");
                };
                switch (action) {
                    case "book-search" -> { data.books.readFailure = cause; ui.press("searchButton"); }
                    case "book-availability" -> { ui.text("bookIdInput", "b1"); data.loans.readFailure = cause; ui.press("availabilityButton"); }
                    case "member-search" -> { data.members.readFailure = cause; ui.press("searchMemberButton"); }
                    case "member-history" -> { table.getSelectionModel().select(0); data.loans.readFailure = cause; ui.press("loanHistoryButton"); }
                    default -> fail(action);
                }
                assertEquals(before, table.getItems());
                assertTrue(ui.status().contains("오류"));
                assertFalse(ui.status().contains(cause.getMessage()));
                logs.assertRecorded(cause);
            }
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"availability", "fallback", "range", "member-history", "all-history"})
    void roomReadFailuresAreLoggedAndCanBeRetriedWithoutWritingData(String action) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture("RoomReservationController")) {
                ui.press("roomNav");
                ((DatePicker) ui.node("dateInput")).setValue(data.date);
                ui.text("memberIdInput", "m1");
                RuntimeException cause = action.equals("member-history")
                        ? new IllegalStateException("internal room read detail")
                        : new UnsupportedOperationException("internal room read detail");
                if (action.endsWith("history")) {
                    data.reservations.entries.readFailure = cause;
                    ui.press(action.equals("member-history") ? "memberHistoryButton" : "allHistoryButton");
                } else {
                    if (action.equals("range")) ((ToggleButton) ui.node("slot-09-00")).fire();
                    data.reservations.slotFailure = cause;
                    if (action.equals("fallback")) ui.text("participantsInput", "not a number");
                    else if (action.equals("range")) ((ToggleButton) ui.node("slot-09-00")).fire();
                    else ui.press("availabilityButton");
                }
                assertTrue(ui.status().contains("오류"));
                assertFalse(ui.status().contains(cause.getMessage()));
                assertTrue(ui.node("reserveButton").isDisabled());
                if (action.equals("availability") || action.equals("fallback")) {
                    assertTrue(ui.node("slot-09-00").isDisabled(), "실패한 조회의 가용 카드로 예약을 진행할 수 없다");
                }
                logs.assertRecorded(cause);
                assertTrue(data.reservations.entries.delegate.findAll().isEmpty());
                data.reservations.entries.readFailure = null;
                data.reservations.slotFailure = null;
                if (action.equals("fallback")) ui.text("participantsInput", "2");
                ui.press("availabilityButton");
                assertFalse(ui.node("slot-09-00").isDisabled());
            }
        });
    }

    @ParameterizedTest
    @EnumSource(value = Operation.class, names = {"ROOM_RESERVE", "ROOM_CANCEL", "ROOM_REGISTER", "ROOM_UPDATE"})
    void roomMutationSurvivesAFailureInTheFollowingSlotRefresh(Operation operation) throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture(operation.controller)) {
                data.prepare(ui, operation);
                var cause = new UnsupportedOperationException("internal slot refresh detail");
                data.target(operation).afterWrite = () -> data.reservations.slotFailure = cause;
                ui.press(operation.button);
                assertTrue(ui.status().contains("완료"));
                assertTrue(ui.status().contains("갱신"));
                assertTrue(ui.node("reserveButton").isDisabled());
                logs.assertRecorded(cause);
                data.assertMutation(operation);
            }
        });
    }

    @Test
    void savedBookMissingFromRefreshIsReportedAsCompletedAndCanBeReopened() throws Exception {
        onFxThread(() -> {
            var data = new Data();
            try (var ui = new LibraryUiFixture(data.context); var logs = new LogCapture("BookController")) {
                data.prepare(ui, Operation.BOOK_UPDATE);
                int before = data.books.writes;
                data.books.afterWrite = () -> data.books.hideResults = true;
                ui.press("updateButton");
                assertEquals(before + 1, data.books.writes);
                assertEquals("After", data.books.delegate.findById("b1").orElseThrow().getTitle());
                assertTrue(ui.status().contains("완료"), ui.status());
                assertTrue(ui.status().contains("갱신"), ui.status());
                assertFalse(ui.status().contains("실패"));
                assertFalse(ui.status().contains("수정한 도서를 다시 조회"));
                assertEquals(1, logs.records.size());
                assertInstanceOf(IllegalStateException.class, logs.records.getFirst().getThrown());
                data.books.hideResults = false;
                ui.press("loanNav"); ui.press("bookNav");
                assertEquals("After", ui.<Book>table("bookTable").getItems().getFirst().getTitle());
            }
        });
    }

    private static final class Data {
        final LocalDate date = LocalDate.now().plusDays(1);
        final FaultingRepository<Book> books = new FaultingRepository<>(Book::getBookId);
        final FaultingRepository<Member> members = new FaultingRepository<>(Member::getMemberId);
        final FaultingRepository<Loan> loans = new FaultingRepository<>(Loan::getLoanId);
        final FaultingRepository<StudyRoom> rooms = new FaultingRepository<>(StudyRoom::getRoomId);
        final FaultingReservations reservations = new FaultingReservations();
        final ApplicationContext context = new ApplicationContext(books, members, loans, rooms, reservations);

        Data() {
            books.save(book("b1", "Before"));
            members.save(MemberType.STUDENT.createMember("m1", "Before", "010-private-phone", date));
            rooms.save(new StudyRoom("r1", "Before", 4));
        }

        @SuppressWarnings("unchecked")
        void prepare(LibraryUiFixture ui, Operation op) {
            if (op == Operation.LOAN_RETURN) context.getLoanService().borrowBook("b1", "m1", date);
            if (op == Operation.ROOM_CANCEL) context.getRoomReservationService().reserveRoom("r1", "m1", date,
                    java.time.LocalTime.of(9, 0), java.time.LocalTime.of(9, 30), 2);
            ui.press(op.nav);
            switch (op) {
                case BOOK_REGISTER, BOOK_UPDATE, BOOK_DELETE -> {
                    if (op != Operation.BOOK_REGISTER) ui.<Book>table("bookTable").getSelectionModel().select(0);
                    ui.text("bookIdInput", op == Operation.BOOK_REGISTER ? "b2" : "b1");
                    ui.text("isbnInput", "isbn"); ui.text("titleInput", "After");
                    ui.text("authorInput", "Author"); ui.text("publisherInput", "Press"); ui.text("yearInput", "2026");
                }
                case MEMBER_REGISTER, MEMBER_UPDATE -> {
                    if (op == Operation.MEMBER_UPDATE) ui.<Member>table("memberTable").getSelectionModel().select(0);
                    else {
                        ui.text("memberIdInput", "m2");
                        ((DatePicker) ui.node("registeredAtInput")).setValue(date);
                        ((ComboBox<MemberType>) ui.node("memberTypeInput")).setValue(MemberType.STAFF);
                    }
                    ui.text("nameInput", "After"); ui.text("phoneInput", "011");
                }
                case LOAN_BORROW, LOAN_RETURN -> {
                    ui.text("bookIdInput", "b1"); ui.text("memberIdInput", "m1");
                    ((DatePicker) ui.node("loanDateInput")).setValue(date);
                    ((DatePicker) ui.node("returnDateInput")).setValue(date);
                    if (op == Operation.LOAN_RETURN) ui.<Loan>table("loanTable").getSelectionModel().select(0);
                }
                case ROOM_RESERVE, ROOM_CANCEL -> {
                    ((DatePicker) ui.node("dateInput")).setValue(date);
                    ui.text("memberIdInput", "m1");
                    if (op == Operation.ROOM_CANCEL) ui.<RoomReservation>table("roomTable").getSelectionModel().select(0);
                    else {
                        ((ToggleButton) ui.node("slot-09-00")).fire();
                        ((ToggleButton) ui.node("slot-09-00")).fire();
                    }
                }
                case ROOM_REGISTER, ROOM_UPDATE -> {
                    ((javafx.scene.control.TitledPane) ui.node("roomManagementPane")).setExpanded(true);
                    ui.text("roomIdInput", op == Operation.ROOM_REGISTER ? "r2" : "r1");
                    ui.text("roomNameInput", "After"); ui.text("capacityInput", "5");
                }
            }
        }

        FaultingRepository<?> target(Operation op) {
            return switch (op) {
                case BOOK_REGISTER, BOOK_UPDATE, BOOK_DELETE -> books;
                case MEMBER_REGISTER, MEMBER_UPDATE -> members;
                case LOAN_BORROW, LOAN_RETURN -> loans;
                case ROOM_RESERVE, ROOM_CANCEL -> reservations.entries;
                case ROOM_REGISTER, ROOM_UPDATE -> rooms;
            };
        }

        void assertMutation(Operation op) {
            switch (op) {
                case BOOK_REGISTER -> assertEquals("After", books.findById("b2").orElseThrow().getTitle());
                case BOOK_UPDATE -> assertEquals("After", books.findById("b1").orElseThrow().getTitle());
                case BOOK_DELETE -> assertTrue(books.findById("b1").isEmpty());
                case MEMBER_REGISTER -> assertEquals("After", members.findById("m2").orElseThrow().getName());
                case MEMBER_UPDATE -> assertEquals("After", members.findById("m1").orElseThrow().getName());
                case LOAN_BORROW -> assertEquals(1, loans.findAll().size());
                case LOAN_RETURN -> assertTrue(loans.findAll().getFirst().isReturned());
                case ROOM_RESERVE -> assertEquals(1, reservations.findAll().size());
                case ROOM_CANCEL -> assertTrue(reservations.findAll().getFirst().isCancelled());
                case ROOM_REGISTER -> assertEquals("After", rooms.findById("r2").orElseThrow().getName());
                case ROOM_UPDATE -> assertEquals("After", rooms.findById("r1").orElseThrow().getName());
            }
        }
    }

    private static Book book(String id, String title) { return new Book(id, "isbn", title, "Author", "Press", 2026); }

    private static final class FaultingRepository<T> implements Repository<T, String> {
        final InMemoryRepository<T, String> delegate;
        RuntimeException readFailure, writeFailure, failReadAfterWrite;
        Runnable afterWrite = () -> { };
        boolean hideResults;
        int writes;
        FaultingRepository(Function<T, String> id) { delegate = new InMemoryRepository<>(id); }
        @Override public Optional<T> findById(String id) { return delegate.findById(id); }
        @Override public List<T> findAll() {
            if (readFailure != null) throw readFailure;
            return hideResults ? List.of() : delegate.findAll();
        }
        @Override public void save(T entity) {
            if (writeFailure != null) throw writeFailure;
            delegate.save(entity); writes++; readFailure = failReadAfterWrite; afterWrite.run();
        }
        @Override public boolean deleteById(String id) {
            if (writeFailure != null) throw writeFailure;
            boolean removed = delegate.deleteById(id); writes++; readFailure = failReadAfterWrite; afterWrite.run(); return removed;
        }
    }

    private static final class FaultingReservations implements RoomReservationRepository {
        final FaultingRepository<RoomReservation> entries = new FaultingRepository<>(RoomReservation::getReservationId);
        RuntimeException slotFailure;
        @Override public Optional<RoomReservation> findById(String id) { return entries.findById(id); }
        @Override public List<RoomReservation> findAll() { return entries.findAll(); }
        @Override public void save(RoomReservation value) { entries.save(value); }
        @Override public boolean deleteById(String id) { return entries.deleteById(id); }
        @Override public List<RoomReservation> findByRoomAndDate(String id, LocalDate date) {
            if (slotFailure != null) throw slotFailure;
            return findAll().stream().filter(r -> r.getRoomId().equals(id) && r.getDate().equals(date)).toList();
        }
        @Override public List<RoomReservation> findByMemberId(String id) {
            return findAll().stream().filter(r -> r.getMemberId().equals(id)).toList();
        }
    }

    private static final class LogCapture extends Handler implements AutoCloseable {
        final Logger logger;
        final Level previousLevel;
        final boolean previousParents;
        final List<LogRecord> records = new ArrayList<>();
        LogCapture(String controller) {
            logger = Logger.getLogger("com.library.controller." + controller);
            previousLevel = logger.getLevel(); previousParents = logger.getUseParentHandlers();
            logger.setLevel(Level.ALL); logger.setUseParentHandlers(false); logger.addHandler(this);
        }
        @Override public void publish(LogRecord record) { records.add(record); }
        @Override public void flush() { }
        @Override public void close() { logger.removeHandler(this); logger.setLevel(previousLevel); logger.setUseParentHandlers(previousParents); }
        void assertRecorded(Throwable cause) {
            assertEquals(1, records.size(), "한 장애에 한 번의 로그와 원인 예외가 필요하다");
            var record = records.getFirst();
            assertEquals(Level.SEVERE, record.getLevel());
            assertSame(cause, record.getThrown(), "원인과 stack trace를 보존한다");
            assertTrue(cause.getStackTrace().length > 0);
            assertFalse(record.getMessage().contains("010-private-phone"));
            assertFalse(record.getMessage().contains("Before"));
        }
    }
}

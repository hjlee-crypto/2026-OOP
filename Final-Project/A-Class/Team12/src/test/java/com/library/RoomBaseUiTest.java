package com.library;

import com.library.config.DevelopmentData;
import com.library.controller.ViewLoader;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.model.RoomReservation;
import com.library.model.StudentMember;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.support.JavaFxTestSupport;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;

/** 팀룸 화면의 공유 목록 표시와 예약·취소 후 갱신을 검증한다. */
@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class RoomBaseUiTest {
    @Test
    void injectedRoomAndReservationListsDisplayWithoutCallingBusinessOperations() throws Exception {
        onFxThread(() -> {
            var rooms = new InMemoryRepository<StudyRoom, String>(StudyRoom::getRoomId);
            var members = new InMemoryRepository<Member, String>(Member::getMemberId);
            var reservations = new InMemoryRoomReservationRepository();
            var date = LocalDate.of(2026, 11, 9);
            var room = new StudyRoom("r1", "팀룸", 4);
            var reservation = new RoomReservation("res1", "r1", "m1", date,
                    LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
            rooms.save(room);
            members.save(new StudentMember("m1", "회원", "010", date));
            reservations.save(reservation);
            var context = new ApplicationContext(new InMemoryRepository<Book, String>(Book::getBookId), members,
                    new InMemoryRepository<Loan, String>(Loan::getLoanId), rooms, reservations);
            var root = new ViewLoader(context).load("main");
            var stage = new Stage();
            try {
                stage.setScene(new Scene(root, 1180, 800));
                stage.show();
                ((Button) root.lookup("#roomNav")).fire();
                root.applyCss();
                root.layout();
                assertEquals(List.of(room), ((ComboBox<?>) root.lookup("#roomInput")).getItems());
                var table = (TableView<?>) root.lookup("#roomTable");
                assertEquals(List.of(reservation), table.getItems());
                assertEquals(date, table.getColumns().get(3).getCellData(0));
                assertEquals(List.of(reservation), reservations.findAll());
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void reservationAndCancellationRefreshTableAndAvailabilityWithoutChangingOtherDomains() throws Exception {
        onFxThread(() -> {
            var context = DevelopmentData.createContext(LocalDate.of(2026, 11, 9));
            var roomsBefore = context.getRoomReservationService().getAllRooms();
            var membersBefore = context.getMemberService().getAllMembers();
            var root = new ViewLoader(context).load("main");
            var stage = new Stage();
            try {
                stage.setScene(new Scene(root, 1180, 800));
                stage.show();
                ((Button) root.lookup("#roomNav")).fire();
                root.applyCss();
                root.layout();
                var date = context.getRoomReservationService().getToday().plusDays(1);
                ((DatePicker) root.lookup("#dateInput")).setValue(date);
                ((TextField) root.lookup("#memberIdInput")).setText("DEV-M001");
                ((Button) root.lookup("#availabilityButton")).fire();
                var grid = (GridPane) root.lookup("#timeSlotGrid");
                assertEquals(24, grid.getChildren().size());
                assertTrue(grid.getChildren().stream().noneMatch(node -> node.isDisabled()));
                var reserve = (Button) root.lookup("#reserveButton");
                var start = (ToggleButton) root.lookup("#slot-09-00");
                var last = (ToggleButton) root.lookup("#slot-09-30");
                assertTrue(reserve.isDisabled());
                start.fire();
                assertTrue(reserve.isDisabled());
                ((ToggleButton) root.lookup("#slot-12-00")).fire();
                assertTrue(reserve.isDisabled());
                assertTrue(((Label) root.lookup("#statusLabel")).getText().contains("최대 180분"));
                last.fire();
                assertFalse(reserve.isDisabled());
                reserve.fire();

                var saved = context.getRoomReservationService().getAllReservations().getFirst();
                assertEquals("DEV-M001", saved.getMemberId());
                assertEquals(date, saved.getDate());
                assertEquals(LocalTime.of(9, 0), saved.getStartTime());
                assertEquals(LocalTime.of(10, 0), saved.getEndTime());
                assertFalse(saved.isCancelled());
                var table = (TableView<?>) root.lookup("#roomTable");
                assertEquals(List.of(saved), table.getItems());
                assertTrue(start.isDisabled());
                assertTrue(last.isDisabled());
                assertTrue(reserve.isDisabled());

                table.getSelectionModel().select(0);
                ((Button) root.lookup("#cancelButton")).fire();
                var cancelled = context.getRoomReservationService().getAllReservations().getFirst();
                assertTrue(cancelled.isCancelled());
                assertEquals(saved.getReservationId(), cancelled.getReservationId());
                assertEquals(List.of(cancelled), table.getItems());
                assertFalse(start.isDisabled());
                assertFalse(last.isDisabled());
                assertTrue(((Label) root.lookup("#statusLabel")).getText().contains("취소"));
                assertEquals(roomsBefore, context.getRoomReservationService().getAllRooms());
                assertEquals(membersBefore, context.getMemberService().getAllMembers());
                assertEquals(5, context.getBookService().getAllBooks().size());
                assertEquals(2, context.getLoanService().getAllLoans().size());
            } finally {
                stage.close();
            }
        });
    }
}

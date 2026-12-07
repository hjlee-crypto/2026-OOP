package com.library;

import com.library.controller.RoomReservationController;
import com.library.model.Member;
import com.library.model.RoomReservation;
import com.library.model.StaffMember;
import com.library.model.StudentMember;
import com.library.model.StudyRoom;
import com.library.repository.InMemoryRepository;
import com.library.support.CountingRoomReservationRepository;
import com.library.support.AdjustableClock;
import com.library.service.RoomReservationService;
import com.library.support.JavaFxTestSupport;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.Clipboard;
import javafx.scene.input.DataFormat;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import static com.library.support.JavaFxTestSupport.onFxThread;
import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

/** 팀룸 화면: 시간 카드 구간 선택 → 예약/취소/내역 조회 → 목록·카드 갱신, 실패 시 무변경. */
@EnabledIfSystemProperty(named = "ui.tests", matches = "true")
@ExtendWith(JavaFxTestSupport.class)
class RoomReservationUiTest {
    /** 고정 시계: 2026-11-09 08:00 (Asia/Seoul). 운영 시작 전이라 오늘의 모든 카드가 미래 시간이다. */
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 9);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-08T23:00:00Z"), ZoneId.of("Asia/Seoul"));

    /** 화면 하나와 그 화면이 쓰는 저장소. */
    private static final class Screen implements AutoCloseable {
        final InMemoryRepository<StudyRoom, String> rooms = new InMemoryRepository<>(StudyRoom::getRoomId);
        final InMemoryRepository<Member, String> members = new InMemoryRepository<>(Member::getMemberId);
        final CountingRoomReservationRepository reservations = new CountingRoomReservationRepository();
        final RoomReservation existing = new RoomReservation("existing", "r1", "m2", TODAY,
                LocalTime.of(11, 0), LocalTime.of(12, 0), 2);
        final Stage stage = new Stage();
        final Parent root;
        final RoomReservationService service;

        Screen() throws Exception {
            this(CLOCK);
        }

        Screen(Clock clock) throws Exception {
            rooms.save(new StudyRoom("r1", "팀룸 A", 4));
            members.save(new StudentMember("m1", "학생", "010", TODAY.minusDays(10)));
            members.save(new StaffMember("m2", "교직원", "011", TODAY.minusDays(10)));
            reservations.save(existing);
            service = new RoomReservationService(rooms, members, reservations, clock);
            var loader = new FXMLLoader(getClass().getResource("/fxml/room.fxml"));
            loader.setControllerFactory(type -> new RoomReservationController(service));
            root = loader.load();
            stage.setScene(new Scene(root, 1180, 900));
            stage.show();
            ((TitledPane) find("#roomManagementPane")).setExpanded(true);
            root.applyCss();
            root.layout();
        }

        Node find(String selector) {
            var node = root.lookup(selector);
            assertNotNull(node, selector);
            return node;
        }

        ToggleButton slot(int hour, int minute) {
            return (ToggleButton) find("#slot-%02d-%02d".formatted(hour, minute));
        }

        void click(int hour, int minute) {
            slot(hour, minute).fire();
        }

        void press(String buttonId) {
            ((Button) find("#" + buttonId)).fire();
        }

        void type(String fieldId, String text) {
            ((TextField) find("#" + fieldId)).setText(text);
        }

        String slotState(int hour, int minute) {
            var graphic = (VBox) slot(hour, minute).getGraphic();
            return ((Label) graphic.getChildren().get(1)).getText();
        }

        String status() {
            return ((Label) find("#statusLabel")).getText();
        }

        String selection() {
            return ((Label) find("#selectionLabel")).getText();
        }

        boolean reserveEnabled() {
            return !find("#reserveButton").isDisabled();
        }

        @SuppressWarnings("unchecked")
        TableView<RoomReservation> table() {
            return (TableView<RoomReservation>) find("#roomTable");
        }

        @Override
        public void close() {
            stage.close();
        }
    }

    @Test
    void copyingSelectionDescribesAnUnconfirmedRangeWithoutSaving() throws Exception {
        onFxThread(() -> {
            var clipboard = Clipboard.getSystemClipboard();
            Map<DataFormat, Object> previous = new HashMap<>();
            for (var format : clipboard.getContentTypes()) previous.put(format, clipboard.getContent(format));
            try (var screen = new Screen()) {
                var before = screen.reservations.findAll();
                screen.click(9, 0); screen.click(9, 0);
                screen.press("copySelectionButton");
                String copied = clipboard.getString();
                assertNotNull(copied);
                assertTrue(copied.contains("팀룸 ID: r1"));
                assertTrue(copied.contains("날짜: " + TODAY));
                assertTrue(copied.contains("09:00 ~ 09:30"));
                assertTrue(copied.contains("예약 미확정"));
                assertTrue(screen.status().contains("아직 예약은 확정되지 않았습니다"));
                assertReservationStates(before, screen.reservations.findAll());
                screen.press("clearSelectionButton");
                assertFalse(screen.reserveEnabled());
                assertTrue(screen.find("#copySelectionButton").isDisabled());
            } finally {
                clipboard.setContent(previous);
            }
        });
    }

    @Test
    void cardsShowAvailabilityAndActionsStartDisabled() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                assertEquals(RoomReservationService.OPEN_TIME + "~" + RoomReservationService.CLOSE_TIME,
                        ((Label) screen.find("#operatingHoursLabel")).getText());
                String policy = ((Label) screen.find("#slotPolicyLabel")).getText();
                assertTrue(policy.contains(RoomReservationService.SLOT_MINUTES + "분 단위"));
                assertTrue(policy.contains("최대 " + RoomReservationService.MAX_DURATION_MINUTES / 60 + "시간"));
                assertTrue(((Label) screen.find("#reservationPolicyLabel")).getText().contains("종료 시각에 다음 예약 가능"));
                assertEquals(24, ((GridPane) screen.find("#timeSlotGrid")).getChildren().size());
                assertFalse(screen.slot(9, 0).isDisabled());
                assertFalse(screen.slot(20, 30).isDisabled());
                assertTrue(screen.slot(11, 0).isDisabled(), "기존 예약 11:00~12:00");
                assertEquals("예약됨", screen.slotState(11, 0));
                assertTrue(screen.slot(11, 30).isDisabled());
                assertFalse(screen.slot(12, 0).isDisabled(), "맞닿은 12:00은 예약 가능");
                assertFalse(screen.reserveEnabled());
                assertTrue(screen.find("#copySelectionButton").isDisabled());
                assertReservationStates(List.of(screen.existing), screen.table().getItems());
            }
        });
    }

    @Test
    void twoClicksSelectRangeAndSameCardTwiceSelectsThirtyMinutes() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.click(9, 0);
                assertFalse(screen.reserveEnabled(), "시작만 고르면 예약 불가");

                screen.click(10, 0);
                assertTrue(screen.selection().contains("09:00 ~ 10:30"), screen.selection());
                assertTrue(screen.reserveEnabled());
                assertFalse(screen.find("#copySelectionButton").isDisabled());
                assertTrue(screen.slot(9, 0).isSelected());
                assertTrue(screen.slot(9, 30).isSelected());
                assertTrue(screen.slot(10, 0).isSelected());
                assertFalse(screen.slot(10, 30).isSelected());

                // 완성 후 클릭은 새 선택, 같은 카드 두 번은 30분
                screen.click(14, 0);
                assertFalse(screen.reserveEnabled());
                screen.click(14, 0);
                assertTrue(screen.selection().contains("14:00 ~ 14:30"), screen.selection());

                screen.press("clearSelectionButton");
                assertFalse(screen.reserveEnabled());
                assertFalse(screen.slot(14, 0).isSelected());
            }
        });
    }

    @Test
    void earlierClickBeforeCompletionMovesStart() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.click(10, 0);
                screen.click(9, 0);
                assertFalse(screen.reserveEnabled(), "시작점만 바뀌고 구간은 미완성");
                screen.click(9, 30);
                assertTrue(screen.selection().contains("09:00 ~ 10:00"), screen.selection());
            }
        });
    }

    @Test
    void rejectsRangeOverThreeHoursOrCrossingReservation() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.click(12, 0);
                screen.click(15, 0); // 12:00~15:30 = 210분
                assertFalse(screen.reserveEnabled());
                assertTrue(screen.status().contains("최대 180분"), screen.status());
                assertFalse(screen.slot(15, 0).isSelected(), "거부된 종료 카드의 강조를 남기지 않는다");

                // 잘못된 종료점을 누르면 기존 시작점은 유지된다.
                assertTrue(screen.slot(12, 0).isSelected());
                screen.click(14, 30); // 12:00~15:00 = 180분 허용
                assertTrue(screen.reserveEnabled());

                screen.click(10, 0);
                screen.click(12, 0); // 11:00~12:00 예약을 건너뜀
                assertFalse(screen.reserveEnabled());
                assertTrue(screen.status().contains("이미 예약"), screen.status());
                assertTrue(screen.slot(10, 0).isSelected());
                assertFalse(screen.slot(12, 0).isSelected());
                screen.click(10, 30);
                assertTrue(screen.reserveEnabled(), "겹침 거부 후 기존 시작점으로 다시 선택할 수 있다");
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());
            }
        });
    }

    @Test
    void reserveSavesShowsInTableAndDisablesCards() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.type("memberIdInput", "m1");
                screen.type("participantsInput", "3");
                screen.click(9, 0);
                screen.click(9, 30);
                screen.press("reserveButton");

                assertEquals(2, screen.reservations.findAll().size(), screen.status());
                var saved = screen.reservations.findAll().get(1);
                assertEquals("r1", saved.getRoomId());
                assertEquals("m1", saved.getMemberId());
                assertEquals(TODAY, saved.getDate());
                assertEquals(LocalTime.of(9, 0), saved.getStartTime());
                assertEquals(LocalTime.of(10, 0), saved.getEndTime());
                assertEquals(3, saved.getParticipants());

                assertTrue(screen.table().getItems().contains(saved));
                assertTrue(screen.slot(9, 0).isDisabled());
                assertTrue(screen.slot(9, 30).isDisabled());
                assertFalse(screen.slot(10, 0).isDisabled());
                assertFalse(screen.reserveEnabled(), "예약 후 선택 초기화");
            }
        });
    }

    @Test
    void newReservationIsVisibleEvenWhenAnotherMembersFilterWasActive() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.type("memberIdInput", "m2");
                screen.press("memberHistoryButton");
                assertReservationStates(List.of(screen.existing), screen.table().getItems());

                screen.type("memberIdInput", "m1");
                screen.click(13, 0);
                screen.click(13, 0);
                screen.press("reserveButton");

                var saved = screen.reservations.findByMemberId("m1");
                assertEquals(1, saved.size(), screen.status());
                assertTrue(screen.table().getItems().contains(saved.get(0)));
            }
        });
    }

    @Test
    void failedReserveShowsErrorAndChangesNothing() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.type("memberIdInput", "missing");
                screen.click(9, 0);
                screen.click(9, 0);
                screen.press("reserveButton");

                assertEquals("존재하지 않는 회원입니다.", screen.status());
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());

                screen.type("participantsInput", "9");
                assertTrue(screen.slot(9, 0).isDisabled(), "수용 인원 초과면 카드 비활성");
                assertFalse(screen.reserveEnabled());
            }
        });
    }

    @Test
    void clearingParticipantsDisablesCardsWithoutErrorAndRetypingRestoresThem() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.click(9, 0);
                screen.click(9, 30);
                assertTrue(screen.reserveEnabled());

                assertDoesNotThrow(() -> screen.type("participantsInput", ""));
                assertTrue(screen.status().contains("예약 인원"), screen.status());
                assertTrue(screen.status().contains("입력"), screen.status());
                assertTrue(screen.slot(9, 0).isDisabled());
                assertTrue(screen.slot(12, 0).isDisabled());
                assertFalse(screen.reserveEnabled(), "인원을 비우면 선택도 초기화");
                assertFalse(screen.slot(9, 0).isSelected());

                screen.press("reserveButton");
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());

                assertDoesNotThrow(() -> screen.type("participantsInput", "2"));
                assertFalse(screen.slot(9, 0).isDisabled());
                assertEquals("예약 가능", screen.slotState(9, 0));
                assertTrue(screen.slot(11, 0).isDisabled(), "기존 예약 카드는 계속 비활성");
                assertEquals("예약됨", screen.slotState(11, 0));

                screen.click(9, 0);
                screen.click(9, 0);
                assertTrue(screen.reserveEnabled(), "복구 후 다시 선택 가능");
            }
        });
    }

    @Test
    void clearingDateDisablesCardsWithoutErrorAndReselectingRestoresThem() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                var datePicker = (DatePicker) screen.find("#dateInput");
                screen.click(9, 0);
                screen.click(9, 30);
                assertTrue(screen.reserveEnabled());

                assertDoesNotThrow(() -> datePicker.setValue(null));
                assertTrue(screen.slot(9, 0).isDisabled());
                assertEquals("조회 필요", screen.slotState(9, 0));
                assertFalse(screen.reserveEnabled(), "날짜를 비우면 선택도 초기화");
                assertDoesNotThrow(() -> screen.press("availabilityButton"));

                assertDoesNotThrow(() -> datePicker.setValue(TODAY));
                assertFalse(screen.slot(9, 0).isDisabled());
                assertEquals("예약 가능", screen.slotState(9, 0));
                assertTrue(screen.slot(11, 0).isDisabled(), "기존 예약 카드는 계속 비활성");

                datePicker.setValue(TODAY.plusDays(1));
                assertFalse(screen.slot(11, 0).isDisabled(), "다른 날짜에는 기존 예약이 없음");
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());
            }
        });
    }

    @Test
    void cancelChecksOwnerThenMarksCancelledAndFreesSlots() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.table().getSelectionModel().select(0);
                screen.type("memberIdInput", "m1");
                screen.press("cancelButton");
                assertFalse(screen.reservations.findById("existing").orElseThrow().isCancelled());
                assertTrue(screen.status().contains("본인"), screen.status());

                screen.table().getSelectionModel().select(0);
                screen.type("memberIdInput", "m2");
                screen.press("cancelButton");
                assertTrue(screen.reservations.findById("existing").orElseThrow().isCancelled());
                assertEquals("취소", screen.table().getColumns().get(7).getCellData(0));
                assertFalse(screen.slot(11, 0).isDisabled(), "취소 후 다시 예약 가능");

                screen.table().getSelectionModel().select(0);
                screen.press("cancelButton");
                assertTrue(screen.status().contains("이미 취소"), screen.status());
            }
        });
    }

    @Test
    void startedCancellationShowsBusinessErrorAndFutureReservationCanStillBeCancelled() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen(Clock.fixed(Instant.parse("2026-11-09T02:00:00Z"), CLOCK.getZone()))) {
                var future = screen.service.reserveRoom("r1", "m2", TODAY,
                        LocalTime.of(13, 0), LocalTime.of(14, 0), 2);
                screen.press("allHistoryButton");
                screen.table().getSelectionModel().select(0);
                screen.type("memberIdInput", "m2");
                var before = screen.reservations.findAll();
                screen.press("cancelButton");
                assertTrue(screen.status().contains("시작"), screen.status());
                assertReservationStates(before, screen.reservations.findAll());
                assertEquals("existing", screen.table().getSelectionModel().getSelectedItem().getReservationId());
                screen.table().getSelectionModel().select(screen.table().getItems().stream()
                        .filter(r -> r.getReservationId().equals(future.getReservationId())).findFirst().orElseThrow());
                screen.press("cancelButton");
                assertTrue(screen.status().contains("취소되었습니다"), screen.status());
                assertTrue(screen.reservations.findById(future.getReservationId()).orElseThrow().isCancelled());
                assertFalse(screen.reservations.findById("existing").orElseThrow().isCancelled());
                assertFalse(screen.slot(13, 0).isDisabled());
                assertEquals(2, screen.members.findAll().size());
            }
        });
    }

    @Test
    void capacityReductionCanBeRetriedAtExactEndWithoutCancellingHistory() throws Exception {
        onFxThread(() -> {
            var clock = new AdjustableClock(Instant.parse("2026-11-09T02:59:59.999999999Z"), CLOCK.getZone());
            try (var screen = new Screen(clock)) {
                screen.type("capacityInput", "1");
                screen.press("updateRoomButton");
                assertTrue(screen.status().contains("수용 인원"), screen.status());
                assertEquals(4, screen.rooms.findById("r1").orElseThrow().getCapacity());
                assertEquals("1", ((TextField) screen.find("#capacityInput")).getText());
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());
                clock.setInstant(Instant.parse("2026-11-09T03:00:00Z"));
                screen.press("updateRoomButton");
                assertEquals(1, screen.rooms.findById("r1").orElseThrow().getCapacity());
                assertTrue(screen.status().contains("수정"), screen.status());
                assertReservationStates(List.of(screen.existing), screen.service.getMemberReservations("m2"));
                assertFalse(screen.existing.isCancelled());
            }
        });
    }

    @Test
    void memberAndAllHistoryButtonsSwitchTable() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.type("memberIdInput", "m1");
                screen.press("memberHistoryButton");
                assertTrue(screen.table().getItems().isEmpty());

                screen.press("allHistoryButton");
                assertReservationStates(List.of(screen.existing), screen.table().getItems());

                screen.type("memberIdInput", "missing");
                screen.press("memberHistoryButton");
                assertEquals("존재하지 않는 회원입니다.", screen.status());
                assertReservationStates(List.of(screen.existing), screen.table().getItems());
            }
        });
    }

    @Test
    void registerAndUpdateRoomRefreshComboAndRejectInvalidInput() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                @SuppressWarnings("unchecked")
                var combo = (ComboBox<StudyRoom>) screen.find("#roomInput");

                screen.type("roomIdInput", "r2");
                screen.type("roomNameInput", "팀룸 B");
                screen.type("capacityInput", "6");
                screen.reservations.resetCounts();
                screen.press("registerRoomButton");
                assertEquals(1, screen.reservations.getRoomDateQueries(), "목록 교체 중간 이벤트는 조회하지 않는다");
                assertEquals(2, combo.getItems().size(), screen.status());
                assertTrue(screen.rooms.findById("r2").isPresent());

                screen.press("registerRoomButton");
                assertTrue(screen.status().contains("이미 등록"), screen.status());
                assertEquals(2, screen.rooms.findAll().size());

                screen.type("capacityInput", "여섯");
                screen.press("registerRoomButton");
                assertTrue(screen.status().contains("숫자"), screen.status());

                // 선택한 r2의 ID 입력만 r1로 바꿔도 다른 팀룸은 수정할 수 없다.
                screen.type("roomIdInput", "r1");
                screen.type("roomNameInput", "팀룸 A");
                screen.type("capacityInput", "1");
                screen.press("updateRoomButton");
                assertTrue(screen.status().contains("ID는 변경할 수 없습니다"), screen.status());
                assertEquals(4, screen.rooms.findById("r1").orElseThrow().getCapacity());
                assertEquals(6, screen.rooms.findById("r2").orElseThrow().getCapacity());

                // 실제 r1을 선택한 뒤에도 기존 2명 예약보다 작은 수용 인원은 거부한다.
                combo.getSelectionModel().select(combo.getItems().stream()
                        .filter(room -> room.getRoomId().equals("r1")).findFirst().orElseThrow());
                screen.type("capacityInput", "1");
                screen.press("updateRoomButton");
                assertTrue(screen.status().contains("수용 인원"), screen.status());
                assertEquals(4, screen.rooms.findById("r1").orElseThrow().getCapacity());

                screen.type("roomNameInput", "팀룸 A+");
                screen.type("capacityInput", "5");
                screen.reservations.resetCounts();
                screen.press("updateRoomButton");
                assertEquals(1, screen.reservations.getRoomDateQueries());
                assertEquals(5, screen.rooms.findById("r1").orElseThrow().getCapacity());
                assertTrue(combo.getItems().stream().anyMatch(room -> room.getName().equals("팀룸 A+")));
            }
        });
    }
    @Test
    void lastCardCompletesThirtyMinutesWithBothEndpointHighlights() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.click(20, 30);
                screen.click(20, 30);
                assertTrue(screen.selection().contains("20:30 ~ 21:00"));
                assertTrue(screen.reserveEnabled());
                assertTrue(screen.slot(20, 30).getStyleClass().containsAll(List.of("range-start", "range-end")));
                assertFalse(screen.slot(20, 0).isSelected());
                assertFalse(screen.find("#copySelectionButton").isDisabled());
            }
        });
    }

    @Test
    void invalidParticipantsKeepPastAndReservedDisplaysWithOneHistoryQuery() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen(Clock.fixed(Instant.parse("2026-11-09T01:10:00Z"), CLOCK.getZone()))) {
                for (String input : List.of("", "문자", "0", "-1", "5", "2147483648")) {
                    screen.reservations.resetCounts();
                    assertDoesNotThrow(() -> screen.type("participantsInput", input));
                    assertEquals("지난 시간", screen.slotState(9, 0));
                    assertEquals("예약됨", screen.slotState(11, 0));
                    assertEquals("예약 불가", screen.slotState(12, 0));
                    assertTrue(((GridPane) screen.find("#timeSlotGrid")).getChildren().stream()
                            .allMatch(Node::isDisabled));
                    assertFalse(screen.reserveEnabled());
                    assertEquals(1, screen.reservations.getRoomDateQueries());
                    assertEquals(0, screen.reservations.getAllQueries());
                }
                screen.type("participantsInput", "2");
                assertEquals("예약 가능", screen.slotState(12, 0));
                assertEquals("예약됨", screen.slotState(11, 0));
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());
            }
        });
    }

    @Test
    void missingRoomAndPastDateKeepTheirExistingDisplayContracts() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                var combo = (ComboBox<?>) screen.find("#roomInput");
                screen.reservations.resetCounts();
                assertDoesNotThrow(() -> { combo.getSelectionModel().clearSelection(); });
                assertEquals("조회 필요", screen.slotState(9, 0));
                assertTrue(screen.slot(9, 0).isDisabled());
                assertEquals(0, screen.reservations.getRoomDateQueries());
                combo.getSelectionModel().selectFirst();

                screen.reservations.resetCounts();
                ((DatePicker) screen.find("#dateInput")).setValue(TODAY.minusDays(1));
                assertTrue(screen.status().contains("지난 날짜"));
                for (var node : ((GridPane) screen.find("#timeSlotGrid")).getChildren()) {
                    assertTrue(node.isDisabled());
                    assertEquals("지난 시간", ((Label) ((VBox) ((ToggleButton) node).getGraphic()).getChildren().get(1)).getText());
                }
                assertEquals(1, screen.reservations.getRoomDateQueries());
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());
                ((DatePicker) screen.find("#dateInput")).setValue(TODAY);
                assertFalse(screen.slot(9, 0).isDisabled());
            }
        });
    }

    @Test
    void roomAndDateChangesResetSelectionAndKeepReservationsIndependent() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                var secondRoom = new StudyRoom("r2", "팀룸 B", 8);
                screen.rooms.save(secondRoom);
                @SuppressWarnings("unchecked")
                var combo = (ComboBox<StudyRoom>) screen.find("#roomInput");
                combo.getItems().add(secondRoom);
                screen.click(9, 0);
                screen.click(9, 0);
                combo.getSelectionModel().select(secondRoom);
                assertFalse(screen.reserveEnabled());
                assertFalse(screen.slot(9, 0).isSelected());
                assertEquals("예약 가능", screen.slotState(11, 0));
                combo.getSelectionModel().selectFirst();
                assertEquals("예약됨", screen.slotState(11, 0));
                ((DatePicker) screen.find("#dateInput")).setValue(TODAY.plusDays(1));
                assertEquals("예약 가능", screen.slotState(11, 0));
                ((DatePicker) screen.find("#dateInput")).setValue(TODAY);
                assertEquals("예약됨", screen.slotState(11, 0));
                assertReservationStates(List.of(screen.existing), screen.reservations.findAll());
            }
        });
    }

    @Test
    void cancellationAndRebookingRefreshCardsAndPreserveCancellationHistory() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.type("memberIdInput", "m2");
                screen.table().getSelectionModel().select(0);
                screen.press("cancelButton");
                assertEquals("예약 가능", screen.slotState(11, 0));
                screen.click(11, 0);
                screen.click(11, 30);
                screen.press("reserveButton");
                assertTrue(screen.status().contains("완료"));
                assertEquals("예약됨", screen.slotState(11, 0));
                assertTrue(screen.slot(11, 0).isDisabled());
                var history = screen.reservations.findAll();
                assertEquals(2, history.size());
                assertTrue(history.getFirst().isCancelled());
                assertFalse(history.getLast().isCancelled());
                assertNotEquals(history.getFirst().getReservationId(), history.getLast().getReservationId());
                assertEquals(history, screen.table().getItems());
            }
        });
    }

    @Test
    void reservationRechecksBookingsAddedAfterRangeSelection() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.type("memberIdInput", "m1");
                screen.click(9, 0);
                screen.click(9, 0);
                screen.service.reserveRoom("r1", "m2", TODAY, LocalTime.of(9, 0), LocalTime.of(9, 30), 2);
                var before = screen.reservations.findAll();
                screen.reservations.resetCounts();
                screen.press("reserveButton");
                assertTrue(screen.status().contains("예약할 수 없습니다"), screen.status());
                assertEquals(1, screen.reservations.getRoomDateQueries());
                assertReservationStates(before, screen.reservations.findAll());
                screen.press("availabilityButton");
                assertEquals("예약됨", screen.slotState(9, 0));
                assertFalse(screen.reserveEnabled());
            }
        });
    }

    @Test
    void reservationRechecksTheLatestTimeAfterRangeSelection() throws Exception {
        onFxThread(() -> {
            var clock = new AdjustableClock(Instant.parse("2026-11-09T00:00:00Z"), CLOCK.getZone());
            try (var screen = new Screen(clock)) {
                screen.type("memberIdInput", "m1");
                screen.click(9, 0);
                screen.click(9, 0);
                assertTrue(screen.reserveEnabled());
                clock.setInstant(Instant.parse("2026-11-09T00:00:00.000000001Z"));
                var before = screen.reservations.findAll();
                screen.press("reserveButton");
                assertTrue(screen.status().contains("이미 지난 시각"), screen.status());
                assertReservationStates(before, screen.reservations.findAll());
                screen.press("availabilityButton");
                assertEquals("지난 시간", screen.slotState(9, 0));
                assertTrue(screen.slot(9, 0).isDisabled());
            }
        });
    }

    @Test
    void refreshReadsOnceAndPureSelectionDisplayDoesNotReadReservations() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.reservations.resetCounts();
                screen.press("availabilityButton");

                assertEquals(1, screen.reservations.getRoomDateQueries());
                assertEquals(0, screen.reservations.getAllQueries());
                screen.reservations.resetCounts();
                screen.click(9, 0);
                assertEquals(0, screen.reservations.getRoomDateQueries());
                screen.click(9, 30);
                assertEquals(1, screen.reservations.getRoomDateQueries(), "전체 구간 검증만 한 번 조회");
                screen.reservations.resetCounts();
                screen.press("clearSelectionButton");
                assertEquals(0, screen.reservations.getRoomDateQueries());
                assertEquals(0, screen.reservations.getAllQueries());
            }
        });
    }

    @Test
    void clearingSelectionOnlyChangesPresentationAndDoesNotReadReservations() throws Exception {
        onFxThread(() -> {
            try (var screen = new Screen()) {
                screen.click(9, 0);
                screen.click(9, 0);
                screen.reservations.resetCounts();
                screen.press("clearSelectionButton");

                assertEquals(0, screen.reservations.getRoomDateQueries());
                assertFalse(screen.reserveEnabled());
                assertFalse(screen.slot(9, 0).isSelected());
            }
        });
    }

}

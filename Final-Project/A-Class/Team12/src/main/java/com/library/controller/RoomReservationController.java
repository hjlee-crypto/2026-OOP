package com.library.controller;

import com.library.model.RoomReservation;
import com.library.model.RoomTimeSlotStatus;
import com.library.model.StudyRoom;
import com.library.service.RoomReservationService;
import com.library.controller.support.InputValidation;
import com.library.controller.support.RoomTimeRangeSelection;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.converter.LocalDateStringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RoomReservationController {

    private static final Logger LOGGER = Logger.getLogger(RoomReservationController.class.getName());

    private final RoomReservationService service;

    @FXML private ComboBox<StudyRoom> roomInput;
    @FXML private DatePicker dateInput;
    @FXML private GridPane timeSlotGrid;
    @FXML private Label selectionLabel;
    @FXML private TextField participantsInput;
    @FXML private TextField memberIdInput;
    @FXML private TextField roomIdInput;
    @FXML private TextField roomNameInput;
    @FXML private TextField capacityInput;

    @FXML private TableView<RoomReservation> roomTable;
    @FXML private TableColumn<RoomReservation, String> reservationIdColumn;
    @FXML private TableColumn<RoomReservation, String> roomIdColumn;
    @FXML private TableColumn<RoomReservation, String> memberIdColumn;
    @FXML private TableColumn<RoomReservation, LocalDate> dateColumn;
    @FXML private TableColumn<RoomReservation, LocalTime> startTimeColumn;
    @FXML private TableColumn<RoomReservation, LocalTime> endTimeColumn;
    @FXML private TableColumn<RoomReservation, Number> participantsColumn;
    @FXML private TableColumn<RoomReservation, String> stateColumn;

    @FXML private Label statusLabel;
    @FXML private Label operatingHoursLabel;
    @FXML private Label slotPolicyLabel;
    @FXML private Label reservationPolicyLabel;

    @FXML private Button reserveButton;
    @FXML private Button copySelectionButton;

    private final Map<LocalTime, ToggleButton> timeButtons = new HashMap<>();

    private Map<LocalTime, RoomTimeSlotStatus> slotStates = Map.of();
    private final RoomTimeRangeSelection selection = new RoomTimeRangeSelection(RoomReservationService.SLOT_MINUTES);

    private String memberHistoryFilter;
    private boolean refreshingRoomList;

    public RoomReservationController(RoomReservationService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {

        operatingHoursLabel.setText(RoomReservationService.OPEN_TIME + "~" + RoomReservationService.CLOSE_TIME);
        String duration = RoomReservationService.MAX_DURATION_MINUTES % 60 == 0
                ? RoomReservationService.MAX_DURATION_MINUTES / 60 + "시간"
                : RoomReservationService.MAX_DURATION_MINUTES + "분";
        slotPolicyLabel.setText(RoomReservationService.SLOT_MINUTES + "분 단위 · 최대 " + duration);
        reservationPolicyLabel.setText(RoomReservationService.SLOT_MINUTES + "분 단위 · 1회 최대 " + duration
                + " · 종료 시각에 다음 예약 가능 · 앱 종료 시 데이터 초기화");

        reservationIdColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(
                        c.getValue().getReservationId()));

        roomIdColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(
                        c.getValue().getRoomId()));

        memberIdColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(
                        c.getValue().getMemberId()));

        dateColumn.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(
                        c.getValue().getDate()));

        startTimeColumn.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(
                        c.getValue().getStartTime()));

        endTimeColumn.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(
                        c.getValue().getEndTime()));

        participantsColumn.setCellValueFactory(
                c -> new ReadOnlyIntegerWrapper(
                        c.getValue().getParticipants()));

        stateColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(
                        c.getValue().isCancelled() ? "취소" : "예약"));

        roomTable.setItems(
                FXCollections.observableArrayList(
                        service.getAllReservations()));

        dateInput.setConverter(
                new LocalDateStringConverter(
                        DateTimeFormatter.ISO_LOCAL_DATE,
                        DateTimeFormatter.ISO_LOCAL_DATE));

        dateInput.setValue(service.getToday());

        dateInput.valueProperty().addListener(
                (observable, oldDate, newDate) -> {
                    clearSelection();
                    refreshAvailability();
                });

        roomInput.valueProperty().addListener(
                (observable, oldRoom, newRoom) -> {

                    clearSelection();

                    if (newRoom != null) {
                        roomIdInput.setText(newRoom.getRoomId());
                        roomNameInput.setText(newRoom.getName());
                        capacityInput.setText(
                                Integer.toString(newRoom.getCapacity()));
                    }

                    if (!refreshingRoomList) refreshAvailability();
                });

        participantsInput.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    clearSelection();
                    refreshAvailability();
                });

        roomInput.setItems(
                FXCollections.observableArrayList(
                        service.getAllRooms()));

        roomInput.getSelectionModel().selectFirst();

        renderTimePlaceholders();

        refreshAvailability();

        updateActionButtons();

        selectionLabel.setText("예약 시작 시간을 선택하세요.");
        statusLabel.setText("팀룸 예약 시스템이 준비되었습니다.");
    }

    /**
     * 09:00부터 20:30까지 30분 단위 시간 카드를 생성한다.
     */
    private void renderTimePlaceholders() {

        timeSlotGrid.getChildren().clear();
        timeButtons.clear();

        int index = 0;

        for (LocalTime start = RoomReservationService.OPEN_TIME;
             start.isBefore(RoomReservationService.CLOSE_TIME);
             start = start.plusMinutes(
                     RoomReservationService.SLOT_MINUTES)) {

            LocalTime slotStart = start;

            LocalTime end = slotStart.plusMinutes(
                    RoomReservationService.SLOT_MINUTES);

            Label time = new Label(slotStart + "~" + end);
            time.getStyleClass().add("slot-time");

            Label state = new Label("조회 필요");
            state.getStyleClass().add("slot-state");

            VBox graphic = new VBox(5, time, state);
            graphic.setAlignment(Pos.CENTER);

            ToggleButton slot = new ToggleButton();

            slot.setId(
                    "slot-" + slotStart.toString().replace(':', '-'));

            slot.getStyleClass().add("slot-card");
            slot.setGraphic(graphic);
            slot.setMaxWidth(Double.MAX_VALUE);
            slot.setMinWidth(0);
            slot.setDisable(true);

            slot.setAccessibleText(
                    slotStart + " · 예약 가능 여부 조회 필요");

            slot.setOnAction(event ->
                    handleSlotClick(slotStart));

            timeSlotGrid.add(
                    slot,
                    index % 4,
                    index / 4);

            timeButtons.put(slotStart, slot);

            index++;
        }
    }

    /**
     * 예약 가능한 시간 목록을 조회한다.
     */
    @FXML
    private void handleAvailability() {

        clearSelection();
        refreshAvailability();
    }

    private boolean refreshAvailability() {

        try {
            loadAvailability();
            return true;
        } catch (RuntimeException e) {
            // 실패한 조회의 이전 AVAILABLE 표시로 예약을 계속 진행하지 않는다.
            slotStates = Map.of();
            clearSelection();
            showSystemError("팀룸 슬롯 조회", e, false);
            return false;
        }
    }

    private void loadAvailability() {

        StudyRoom room = roomInput.getValue();
        LocalDate date = dateInput.getValue();

        if (room == null || date == null) {
            slotStates = Map.of();
            updateSlotDisplays();
            updateActionButtons();
            return;
        }

        try {

            int participants = parseInteger(
                    participantsInput.getText(),
                    "예약 인원");

            slotStates = service.getTimeSlotStates(
                    room.getRoomId(),
                    date,
                    participants
            );

            updateSlotDisplays();
            updateActionButtons();

            statusLabel.setText(
                    "예약 가능한 시간을 조회했습니다.");

        } catch (IllegalArgumentException e) {

            slotStates = service.getUnavailableTimeSlotStates(room.getRoomId(), date);

            updateSlotDisplays();
            updateActionButtons();

            statusLabel.setText(e.getMessage());
        }
    }

    /**
     * 시간 카드의 예약 가능 여부와 선택 상태를 갱신한다.
     */
    private void updateSlotDisplays() {

        for (Map.Entry<LocalTime, ToggleButton> entry
                : timeButtons.entrySet()) {

            LocalTime start = entry.getKey();
            ToggleButton button = entry.getValue();

            VBox graphic = (VBox) button.getGraphic();
            Label state = (Label) graphic.getChildren().get(1);

            RoomTimeSlotStatus slotStatus = slotStates.get(start);

            button.setSelected(false);
            button.setDisable(slotStatus != RoomTimeSlotStatus.AVAILABLE);

            button.getStyleClass().removeAll(
                    "range-start",
                    "range-end");

            state.setText(slotStatus == null ? "조회 필요" : switch (slotStatus) {
                case PAST -> "지난 시간";
                case RESERVED -> "예약됨";
                case AVAILABLE -> "예약 가능";
                case UNAVAILABLE -> "예약 불가";
            });

            if (selection.isStartSlot(start)) {
                button.getStyleClass().add("range-start");
                button.setSelected(true);
            }

            if (selection.isEndSlot(start)) {
                button.getStyleClass().add("range-end");
                button.setSelected(true);
            }

            if (selection.contains(start)) {
                button.setSelected(true);
            }
        }
    }

    /**
     * 시간 카드를 눌렀을 때 시작 시간과 종료 시간을 선택한다.
     */
    private void handleSlotClick(LocalTime clickedTime) {
        if (clickedTime == null) {
            return;
        }
        try {
            RoomTimeRangeSelection.Change change = selection.click(clickedTime, (start, end) -> {
                StudyRoom room = roomInput.getValue();
                int participants = parseInteger(participantsInput.getText(), "예약 인원");
                if (!service.isAvailable(room.getRoomId(), dateInput.getValue(), start, end, participants)) {
                    throw new IllegalStateException("선택한 구간에 이미 예약된 시간이 있거나 예약할 수 없습니다.");
                }
            });
            selectionLabel.setText(switch (change) {
                case STARTED -> "시작 시간: " + selection.getStart() + " / 종료 시간을 선택하세요.";
                case START_MOVED -> "시작 시간을 " + selection.getStart() + "로 변경했습니다.";
                case COMPLETED -> "선택 구간: " + selection.getStart() + " ~ " + selection.getEnd()
                        + " (" + selection.getDurationMinutes() + "분)";
            });
            if (change == RoomTimeRangeSelection.Change.COMPLETED) {
                statusLabel.setText("예약할 시간 구간이 선택되었습니다.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            statusLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("팀룸 시간 구간 선택", e, false);
        }
        // 거부된 종료 카드의 Toggle 상태도 실제 선택 상태에 맞춰 복원한다.
        updateSlotDisplays();
        updateActionButtons();
    }

    /**
     * 선택 구간이 완성되었을 때만 예약과 복사를 활성화한다.
     */
    private void updateActionButtons() {

        boolean complete = selection.isComplete();

        if (reserveButton != null) {
            reserveButton.setDisable(!complete);
        }

        if (copySelectionButton != null) {
            copySelectionButton.setDisable(!complete);
        }
    }

    /**
     * 선택한 시간 구간을 실제 예약으로 등록한다.
     */
    @FXML
    private void handleReserve() {
        boolean completed = false;
        try {

            StudyRoom room = roomInput.getValue();

            if (room == null) {
                throw new IllegalArgumentException(
                        "팀룸을 선택하세요.");
            }

            if (!selection.isComplete()) {
                throw new IllegalArgumentException(
                        "예약할 시간 구간을 먼저 선택하세요.");
            }

            String memberId = InputValidation.requiredText(
                    memberIdInput.getText(),
                    "회원 ID");

            int participants = parseInteger(
                    participantsInput.getText(),
                    "예약 인원");

            service.reserveRoom(
                    room.getRoomId(),
                    memberId,
                    dateInput.getValue(),
                    selection.getStart(),
                    selection.getEnd(),
                    participants
            );
            completed = true;

            // 다른 회원의 내역 필터가 적용되어 있더라도
            // 새 예약이 목록에 표시되도록 전체 내역으로 전환한다.
            memberHistoryFilter = null;

            refreshReservationTable();

            clearSelection();
            if (!refreshAvailability()) {
                showRefreshWarning();
                return;
            }

            statusLabel.setText(
                    "팀룸 예약이 완료되었습니다.");

        } catch (IllegalArgumentException
                 | IllegalStateException e) {

            if (completed) showSystemError("예약 후 화면 갱신", e, true);
            else statusLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("팀룸 예약", e, completed);
        }
    }

    /**
     * 선택한 예약을 취소한다.
     */
    @FXML
    private void handleCancel() {
        boolean completed = false;
        try {

            RoomReservation selected =
                    roomTable.getSelectionModel().getSelectedItem();

            if (selected == null) {
                throw new IllegalArgumentException(
                        "취소할 예약을 목록에서 선택하세요.");
            }

            service.cancelReservation(
                    selected.getReservationId(),
                    memberIdInput.getText().trim()
            );
            completed = true;

            refreshReservationTable();

            clearSelection();
            if (!refreshAvailability()) {
                showRefreshWarning();
                return;
            }

            statusLabel.setText(
                    "예약이 취소되었습니다.");

        } catch (IllegalArgumentException
                 | IllegalStateException e) {

            if (completed) showSystemError("예약 취소 후 화면 갱신", e, true);
            else statusLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("팀룸 예약 취소", e, completed);
        }
    }

    /**
     * 입력한 회원의 예약 내역을 조회한다.
     */
    @FXML
    private void handleMemberHistory() {

        try {

            String memberId = InputValidation.requiredText(
                    memberIdInput.getText(),
                    "회원 ID");

            List<RoomReservation> history =
                    service.getMemberReservations(memberId);

            memberHistoryFilter = memberId;

            roomTable.setItems(
                    FXCollections.observableArrayList(history));

            statusLabel.setText(
                    "회원별 예약 내역을 조회했습니다.");

        } catch (IllegalArgumentException e) {

            statusLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("회원 예약 이력 조회", e, false);
        }
    }

    /**
     * 전체 예약 내역을 조회한다.
     */
    @FXML
    private void handleAllHistory() {
        try {
            List<RoomReservation> reservations = service.getAllReservations();
            roomTable.setItems(FXCollections.observableArrayList(reservations));
            memberHistoryFilter = null;
            statusLabel.setText("전체 예약 내역을 조회했습니다.");
        } catch (RuntimeException e) {
            showSystemError("전체 예약 이력 조회", e, false);
        }
    }

    /**
     * 현재 필터에 맞는 최신 예약 목록을 표시한다.
     */
    private void refreshReservationTable() {

        List<RoomReservation> reservations;

        if (memberHistoryFilter == null) {

            reservations = service.getAllReservations();

        } else {

            reservations = service.getMemberReservations(
                    memberHistoryFilter);
        }

        roomTable.setItems(
                FXCollections.observableArrayList(reservations));
    }

    /**
     * 새로운 팀룸을 등록한다.
     */
    @FXML
    private void handleRegisterRoom() {
        boolean completed = false;
        try {
            StudyRoom room = readRoomForm(null);
            service.registerRoom(room);
            completed = true;
            if (!refreshRoomList(room.getRoomId())) {
                showRefreshWarning();
                return;
            }

            statusLabel.setText(
                    "팀룸이 등록되었습니다.");

        } catch (IllegalArgumentException
                 | IllegalStateException e) {

            if (completed) showSystemError("팀룸 등록 후 화면 갱신", e, true);
            else statusLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("팀룸 등록", e, completed);
        }
    }

    /**
     * 기존 팀룸 정보를 수정한다.
     */
    @FXML
    private void handleUpdateRoom() {
        boolean completed = false;
        try {
            StudyRoom selectedRoom = roomInput.getValue();

            if (selectedRoom == null) {
                throw new IllegalArgumentException(
                        "수정할 팀룸을 먼저 선택하세요.");
            }

            StudyRoom room = readRoomForm(selectedRoom.getRoomId());
            service.updateRoom(room);
            completed = true;
            if (!refreshRoomList(room.getRoomId())) {
                showRefreshWarning();
                return;
            }

            statusLabel.setText(
                    "팀룸 정보가 수정되었습니다.");

        } catch (IllegalArgumentException
                 | IllegalStateException e) {

            if (completed) showSystemError("팀룸 수정 후 화면 갱신", e, true);
            else statusLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("팀룸 수정", e, completed);
        }
    }

    private StudyRoom readRoomForm(String expectedRoomId) {

        String roomId = InputValidation.requiredText(
                roomIdInput.getText(),
                "팀룸 ID");

        if (expectedRoomId != null
                && !expectedRoomId.equals(roomId)) {
            throw new IllegalArgumentException(
                    "팀룸 수정 시 ID는 변경할 수 없습니다.");
        }

        String roomName = InputValidation.requiredText(
                roomNameInput.getText(),
                "팀룸 이름");

        int capacity = parseInteger(
                capacityInput.getText(),
                "수용 인원");

        return new StudyRoom(roomId, roomName, capacity);
    }

    /**
     * 팀룸 목록을 최신 정보로 갱신한다.
     */
    private boolean refreshRoomList(String targetRoomId) {
        // ComboBox 목록 교체 중 발생하는 중간 선택 이벤트로 슬롯 조회를 반복하지 않는다.
        refreshingRoomList = true;
        try {
            roomInput.setItems(FXCollections.observableArrayList(service.getAllRooms()));
            StudyRoom target = roomInput.getItems().stream()
                    .filter(room -> room.getRoomId().equals(targetRoomId))
                    .findFirst().orElse(null);
            if (target == null) roomInput.getSelectionModel().selectFirst();
            else roomInput.getSelectionModel().select(target);
        } finally {
            refreshingRoomList = false;
        }
        return refreshAvailability();
    }

    /**
     * 선택한 시간 구간을 초기화한다.
     */
    @FXML
    private void handleClearSelection() {

        clearSelection();

        statusLabel.setText(
                "시간 선택을 초기화했습니다.");
    }

    private void clearSelection() {

        selection.clear();

        selectionLabel.setText(
                "예약 시작 시간을 선택하세요.");

        updateSlotDisplays();
        updateActionButtons();
    }

    /**
     * 문자열 입력을 정수로 변환한다.
     */
    private int parseInteger(String input, String fieldName) {

        String value = InputValidation.requiredText(
                input,
                fieldName);

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fieldName + "은(는) 숫자로 입력하세요.",
                    e);
        }
    }

    /**
     * 선택한 예약 정보를 클립보드에 복사한다.
     * 실제 예약을 확정하지는 않는다.
     */
    @FXML
    private void handleCopySelection() {

        if (!selection.isComplete()) {

            statusLabel.setText(
                    "복사할 예약 시간 구간을 먼저 선택하세요.");

            return;
        }

        StudyRoom room = roomInput.getValue();

        if (room == null) {

            statusLabel.setText(
                    "팀룸을 선택하세요.");

            return;
        }

        String text =
                "팀룸: " + room.getName() + "\n"
                        + "팀룸 ID: " + room.getRoomId() + "\n"
                        + "날짜: " + dateInput.getValue() + "\n"
                        + "시간: " + selection.getStart()
                        + " ~ " + selection.getEnd() + "\n"
                        + "인원: " + participantsInput.getText() + "\n"
                        + "상태: 예약 미확정";

        ClipboardContent content = new ClipboardContent();
        content.putString(text);

        try {
            if (!Clipboard.getSystemClipboard().setContent(content)) {
                throw new IllegalStateException("클립보드가 선택 정보를 받지 못했습니다.");
            }
            statusLabel.setText("선택 정보가 복사되었습니다. 아직 예약은 확정되지 않았습니다.");
        } catch (RuntimeException e) {
            showSystemError("예약 선택 정보 복사", e, false);
        }
    }

    private void showSystemError(String operation, RuntimeException error, boolean completed) {
        LOGGER.log(Level.SEVERE, operation, error);
        if (completed) showRefreshWarning();
        else statusLabel.setText("처리 중 오류가 발생했습니다. 결과를 확인한 후 다시 시도하세요.");
    }

    private void showRefreshWarning() {
        statusLabel.setText("작업은 완료되었지만 화면을 갱신하지 못했습니다. 화면을 다시 열어 확인하세요.");
    }
}

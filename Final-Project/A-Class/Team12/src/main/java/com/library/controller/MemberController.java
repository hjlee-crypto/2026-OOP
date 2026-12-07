package com.library.controller;

import com.library.model.Member;
import com.library.model.MemberType;
import com.library.model.Loan;
import com.library.service.MemberService;
import com.library.controller.support.Alerts;
import com.library.controller.support.InputValidation;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MemberController {

    private static final Logger LOGGER = Logger.getLogger(MemberController.class.getName());

    private final MemberService service;

    @FXML private TableView<Member> memberTable;
    @FXML private TableColumn<Member, String> memberIdColumn;
    @FXML private TableColumn<Member, String> nameColumn;
    @FXML private TableColumn<Member, String> phoneColumn;
    @FXML private TableColumn<Member, LocalDate> registeredAtColumn;
    @FXML private TableColumn<Member, MemberType> memberTypeColumn;

    @FXML private TextField memberIdInput;
    @FXML private TextField nameInput;
    @FXML private TextField phoneInput;
    @FXML private TextField searchInput;

    @FXML private DatePicker registeredAtInput;
    @FXML private ComboBox<MemberType> memberTypeInput;

    @FXML private Label statusLabel;
    @FXML private Button registerMemberButton;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {

        memberIdColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getMemberId()
                )
        );

        nameColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getName()
                )
        );

        phoneColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getPhone()
                )
        );

        registeredAtColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        cell.getValue().getRegisteredAt()
                )
        );

        memberTypeColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        cell.getValue().getMemberType()
                )
        );

        memberTypeInput.setItems(
                FXCollections.observableArrayList(MemberType.values())
        );

        memberTypeInput.getSelectionModel().select(MemberType.STUDENT);

        registeredAtInput.setValue(LocalDate.now());

        // 회원 목록을 처음 화면에 표시한다.
        refreshMemberTable();

        // 테이블에서 회원을 선택하면 입력창에 정보를 표시한다.
        memberTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldMember, newMember) -> {

                    if (newMember == null) clearInput();
                    else showMember(newMember);
                });
    }

    // 전체 회원 목록 갱신
    private void refreshMemberTable() {

        memberTable.setItems(
                FXCollections.observableArrayList(
                        service.getAllMembers()
                )
        );
    }

    // 회원 등록
    @FXML
    private void handleRegister() {
        boolean completed = false;
        try {
            String memberId = InputValidation.requiredText(memberIdInput.getText(), "회원 ID");
            String name = InputValidation.requiredText(nameInput.getText(), "이름");
            String phone = InputValidation.requiredText(phoneInput.getText(), "연락처");
            LocalDate registeredAt = registeredAtInput.getValue();

            MemberType type = memberTypeInput.getValue();

            if (registeredAt == null || type == null) {
                throw new IllegalArgumentException(
                        "등록일과 회원 유형을 선택해 주세요."
                );
            }

            // MemberType을 통해 회원 객체 생성
            Member member = type.createMember(
                    memberId, name, phone, registeredAt
            );

            service.registerMember(member);
            completed = true;

            refreshMemberTable();
            clearInput();

            statusLabel.setText("회원 등록이 완료되었습니다.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (completed) showSystemError("회원 등록 후 화면 갱신", e, true);
            else statusLabel.setText("등록 실패: " + e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("회원 등록", e, completed);
        }
    }

    // 회원 정보 수정
    @FXML
    private void handleUpdate() {
        boolean completed = false;
        try {

            Member selectedMember =
                    memberTable.getSelectionModel().getSelectedItem();

            if (selectedMember == null) {
                throw new IllegalArgumentException(
                        "수정할 회원을 먼저 선택해 주세요."
                );
            }

            String name = InputValidation.requiredText(nameInput.getText(), "이름");
            String phone = InputValidation.requiredText(phoneInput.getText(), "연락처");

            // 회원 ID와 수정할 정보만 Service에 전달한다.
            service.updateMember(
                    selectedMember.getMemberId(),
                    name,
                    phone
            );
            completed = true;

            refreshMemberTable();
            Member saved = memberTable.getItems().stream()
                    .filter(member -> member.getMemberId().equals(selectedMember.getMemberId()))
                    .findFirst().orElseThrow(() -> new IllegalStateException("수정한 회원을 다시 조회할 수 없습니다."));
            memberTable.getSelectionModel().select(saved);
            showMember(saved);

            statusLabel.setText("회원 정보 수정이 완료되었습니다.");

        } catch (IllegalArgumentException e) {
            if (completed) showSystemError("회원 수정 후 화면 갱신", e, true);
            else statusLabel.setText("수정 실패: " + e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("회원 수정", e, completed);
        }
    }

    // 회원 검색
    @FXML
    private void handleSearch() {

        try {

            String keyword = searchInput.getText();

            List<Member> result = service.searchMembers(keyword);

            memberTable.setItems(
                    FXCollections.observableArrayList(result)
            );

            statusLabel.setText(
                    "검색 결과: " + result.size() + "명"
            );

        } catch (RuntimeException e) {
            showSystemError("회원 검색", e, false);
        }
    }

    // 회원별 대출 이력 조회
    @FXML
    private void handleLoanHistory() {

        try {

            Member selectedMember =
                    memberTable.getSelectionModel().getSelectedItem();

            if (selectedMember == null) {
                throw new IllegalArgumentException(
                        "대출 이력을 조회할 회원을 선택해 주세요."
                );
            }

            List<Loan> history =
                    service.getLoanHistory(selectedMember.getMemberId());

            // 대출 이력 목록을 문자열로 변환한다.
            String message = createLoanHistoryMessage(history);

            // 공통 Alerts 클래스를 이용해 대출 이력을 표시한다.
            Alerts.showInformation(
                    memberTable.getScene().getWindow(),
                    selectedMember.getName() + " 회원의 대출 이력\n\n" + message
            );

            statusLabel.setText("대출 이력 조회가 완료되었습니다.");

        } catch (IllegalArgumentException e) {

            statusLabel.setText("조회 실패: " + e.getMessage());

            Alerts.showError(
                    memberTable.getScene().getWindow(),
                    e.getMessage()
            );
        } catch (RuntimeException e) {
            showSystemError("회원 대출 이력 조회", e, false);
        }
    }

    // 대출 이력 목록을 문자열로 변환
    private String createLoanHistoryMessage(List<Loan> history) {

        if (history.isEmpty()) {
            return "대출 이력이 없습니다.";
        }

        StringBuilder message = new StringBuilder();

        for (Loan loan : history) {

            message.append("대출 ID: ")
                    .append(loan.getLoanId())
                    .append("\n도서 ID: ")
                    .append(loan.getBookId())
                    .append("\n대출일: ")
                    .append(loan.getLoanDate())
                    .append("\n반납 예정일: ")
                    .append(loan.getDueDate())
                    .append("\n반납일: ")
                    .append(loan.getReturnDate() == null
                            ? "미반납"
                            : loan.getReturnDate())
                    .append("\n--------------------\n");
        }

        return message.toString();
    }

    // 입력창 초기화
    private void clearInput() {

        setEditMode(false);

        memberIdInput.clear();
        nameInput.clear();
        phoneInput.clear();

        registeredAtInput.setValue(LocalDate.now());
        memberTypeInput.setValue(MemberType.STUDENT);

        memberTable.getSelectionModel().clearSelection();
    }

    private void showMember(Member member) {
        setEditMode(true);
        memberIdInput.setText(member.getMemberId());
        nameInput.setText(member.getName());
        phoneInput.setText(member.getPhone());
        registeredAtInput.setValue(member.getRegisteredAt());
        memberTypeInput.setValue(member.getMemberType());
    }

    private void setEditMode(boolean editing) {
        memberIdInput.setDisable(editing);
        memberTypeInput.setDisable(editing);
        registeredAtInput.setDisable(editing);
        registerMemberButton.setDisable(editing);
    }

    @FXML
    private void handleClearInput() {
        clearInput();
        statusLabel.setText("신규 회원 등록 정보를 입력하세요.");
    }

    private void showSystemError(String operation, RuntimeException error, boolean completed) {
        LOGGER.log(Level.SEVERE, operation, error);
        statusLabel.setText(completed
                ? "작업은 완료되었지만 화면을 갱신하지 못했습니다. 화면을 다시 열어 확인하세요."
                : "처리 중 오류가 발생했습니다. 결과를 확인한 후 다시 시도하세요.");
    }
}

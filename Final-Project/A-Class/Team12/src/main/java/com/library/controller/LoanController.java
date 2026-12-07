package com.library.controller;

import com.library.model.Loan;
import com.library.service.LoanService;
import com.library.controller.support.InputValidation;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** 입력 변환과 표시를 담당하며 업무 규칙과 저장은 Service에 위임한다. */
public final class LoanController {
    private static final Logger LOGGER = Logger.getLogger(LoanController.class.getName());
    private final LoanService service;
    @FXML private TextField bookIdInput;
    @FXML private TextField memberIdInput;
    @FXML private TextField loanIdInput;
    @FXML private DatePicker loanDateInput;
    @FXML private DatePicker returnDateInput;
    @FXML private TableView<Loan> loanTable;
    @FXML private TableColumn<Loan, String> loanIdColumn;
    @FXML private TableColumn<Loan, String> bookIdColumn;
    @FXML private TableColumn<Loan, String> memberIdColumn;
    @FXML private TableColumn<Loan, LocalDate> loanDateColumn;
    @FXML private TableColumn<Loan, LocalDate> dueDateColumn;
    @FXML private TableColumn<Loan, LocalDate> returnDateColumn;
    @FXML private Label statusLabel;

    public LoanController(LoanService service) { this.service = Objects.requireNonNull(service, "service"); }

    @FXML private void initialize() {
        loanIdColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getLoanId()));
        bookIdColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBookId()));
        memberIdColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getMemberId()));
        loanDateColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getLoanDate()));
        dueDateColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getDueDate()));
        returnDateColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getReturnDate()));
        loanDateInput.setValue(service.getToday());
        returnDateInput.setValue(service.getToday());
        loanTable.getSelectionModel().selectedItemProperty().addListener((observable, oldLoan, selected) -> {
            if (selected != null) loanIdInput.setText(selected.getLoanId());
        });
        refreshTable();
    }

    @FXML private void handleBorrow() {
        boolean completed = false;
        try {
            Loan loan = service.borrowBook(
                    InputValidation.requiredText(bookIdInput.getText(), "도서 ID"),
                    InputValidation.requiredText(memberIdInput.getText(), "회원 ID"),
                    InputValidation.requiredDate(loanDateInput.getValue(), "대출일"));
            completed = true;
            refreshTable();
            loanTable.getSelectionModel().select(loan);
            statusLabel.setText("대출이 완료되었습니다. 반납 예정일: " + loan.getDueDate());
        } catch (IllegalArgumentException | IllegalStateException e) {
            if (completed) showSystemError("대출 후 화면 갱신", e, true);
            else statusLabel.setText("대출 실패: " + e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("대출", e, completed);
        }
    }

    @FXML private void handleReturn() {
        boolean completed = false;
        try {
            Loan returned = service.returnBook(
                    InputValidation.requiredText(loanIdInput.getText(), "대출 ID"),
                    InputValidation.requiredDate(returnDateInput.getValue(), "반납일"));
            completed = true;
            refreshTable();
            loanTable.getSelectionModel().select(returned);
            statusLabel.setText("반납이 완료되었습니다: " + returned.getLoanId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            if (completed) showSystemError("반납 후 화면 갱신", e, true);
            else statusLabel.setText("반납 실패: " + e.getMessage());
        } catch (RuntimeException e) {
            showSystemError("반납", e, completed);
        }
    }

    private void refreshTable() {
        loanTable.setItems(FXCollections.observableArrayList(service.getAllLoans()));
    }

    private void showSystemError(String operation, RuntimeException error, boolean completed) {
        LOGGER.log(Level.SEVERE, operation, error);
        statusLabel.setText(completed
                ? "작업은 완료되었지만 화면을 갱신하지 못했습니다. 화면을 다시 열어 확인하세요."
                : "처리 중 오류가 발생했습니다. 결과를 확인한 후 다시 시도하세요.");
    }
}

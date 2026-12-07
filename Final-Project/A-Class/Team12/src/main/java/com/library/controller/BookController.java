
package com.library.controller;

import com.library.controller.support.InputValidation;
import com.library.model.Book;
import com.library.service.BookService;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class BookController {

    private static final Logger LOGGER = Logger.getLogger(BookController.class.getName());

    private final BookService service;

    // 현재 수정 대상으로 선택한 도서의 원래 ID
    private String selectedBookId;

    @FXML private TextField bookIdInput;
    @FXML private TextField isbnInput;
    @FXML private TextField titleInput;
    @FXML private TextField authorInput;
    @FXML private TextField publisherInput;
    @FXML private TextField yearInput;
    @FXML private TextField searchInput;

    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, String> bookIdColumn;
    @FXML private TableColumn<Book, String> isbnColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, String> publisherColumn;
    @FXML private TableColumn<Book, Number> yearColumn;

    @FXML private Label statusLabel;

    public BookController(BookService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        bookIdColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getBookId()));
        isbnColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getIsbn()));
        titleColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getTitle()));
        authorColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getAuthor()));
        publisherColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getPublisher()));
        yearColumn.setCellValueFactory(
                cell -> new ReadOnlyIntegerWrapper(cell.getValue().getPublicationYear()));

        refreshTable();

        // 테이블에서 도서를 선택하면 입력창에 해당 도서 정보를 표시한다.
        bookTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldBook, selectedBook) -> {
                    if (selectedBook != null) {
                        // 선택한 도서의 원래 ID 저장
                        selectedBookId = selectedBook.getBookId();

                        showBookDetails(selectedBook);
                    } else {
                        selectedBookId = null;
                    }
                });
    }

    // 도서 등록
    @FXML
    private void handleRegisterBook() {
        boolean completed = false;
        try {
            Book book = createBookFromInputs();

            service.registerBook(book);
            completed = true;

            refreshTable();
            statusLabel.setText("도서가 등록되었습니다: " + book.getTitle());

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (completed) showSystemError("도서 등록 후 화면 갱신", e, true);
            else showError(e);
        } catch (RuntimeException e) {
            showSystemError("도서 등록", e, completed);
        }
    }

    // 도서 수정
    @FXML
    private void handleUpdateBook() {
        boolean completed = false;
        try {
            // 먼저 테이블에서 수정할 도서를 선택했는지 확인
            if (selectedBookId == null) {
                throw new IllegalStateException(
                        "수정할 도서를 목록에서 먼저 선택해주세요.");
            }

            // 입력창에 입력된 도서 ID 확인
            String inputBookId = InputValidation.requiredText(
                    bookIdInput.getText(), "도서 ID");

            // 원래 선택한 도서 ID와 입력한 ID가 다르면 수정 거부
            if (!selectedBookId.equals(inputBookId)) {
                throw new IllegalArgumentException(
                        "도서 ID는 변경할 수 없습니다. 기존 ID를 유지해주세요.");
            }

            // ID가 동일한 경우에만 나머지 정보 수정
            Book book = createBookFromInputs();

            service.updateBook(book);
            completed = true;

            refreshTable();
            Book saved = bookTable.getItems().stream()
                    .filter(item -> item.getBookId().equals(book.getBookId()))
                    .findFirst().orElseThrow(() -> new IllegalStateException("수정한 도서를 다시 조회할 수 없습니다."));
            bookTable.getSelectionModel().select(saved);
            showBookDetails(saved);
            statusLabel.setText("도서 정보가 수정되었습니다: " + saved.getTitle());

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (completed) showSystemError("도서 수정 후 화면 갱신", e, true);
            else showError(e);
        } catch (RuntimeException e) {
            showSystemError("도서 수정", e, completed);
        }
    }

    // 도서 삭제
    @FXML
    private void handleDeleteBook() {
        boolean completed = false;
        try {
            String bookId = InputValidation.requiredText(
                    bookIdInput.getText(), "도서 ID");

            if (selectedBookId != null && !selectedBookId.equals(bookId)) {
                throw new IllegalArgumentException(
                        "선택한 도서와 입력 ID가 다릅니다. 삭제할 도서를 목록에서 다시 선택해 주세요.");
            }

            service.deleteBook(bookId);
            completed = true;

            refreshTable();
            clearInputs();
            statusLabel.setText("도서가 삭제되었습니다: " + bookId);

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (completed) showSystemError("도서 삭제 후 화면 갱신", e, true);
            else showError(e);
        } catch (RuntimeException e) {
            showSystemError("도서 삭제", e, completed);
        }
    }

    // 제목 또는 저자로 도서 검색
    @FXML
    private void handleSearchBooks() {
        try {
            String keyword = searchInput.getText();

            if (keyword == null) {
                keyword = "";
            }

            bookTable.setItems(
                    FXCollections.observableArrayList(
                            service.searchBooks(keyword)));

            statusLabel.setText(
                    "검색 결과: " + bookTable.getItems().size() + "권");

        } catch (RuntimeException e) {
            showSystemError("도서 검색", e, false);
        }
    }

    // 도서 대출 가능 여부 확인
    @FXML
    private void handleCheckAvailability() {
        try {
            String bookId = InputValidation.requiredText(
                    bookIdInput.getText(), "도서 ID");

            boolean available = service.isAvailable(bookId);

            if (available) {
                statusLabel.setText("대출 가능한 도서입니다: " + bookId);
            } else {
                statusLabel.setText("현재 대출 중인 도서입니다: " + bookId);
            }

        } catch (IllegalArgumentException e) {
            showError(e);
        } catch (RuntimeException e) {
            showSystemError("도서 가용성 조회", e, false);
        }
    }

    // 입력창의 값으로 Book 객체 생성
    private Book createBookFromInputs() {
        String bookId = InputValidation.requiredText(
                bookIdInput.getText(), "도서 ID");

        String isbn = InputValidation.requiredText(
                isbnInput.getText(), "ISBN");

        String title = InputValidation.requiredText(
                titleInput.getText(), "제목");

        String author = InputValidation.requiredText(
                authorInput.getText(), "저자");

        String publisher = InputValidation.requiredText(
                publisherInput.getText(), "출판사");

        int publicationYear = InputValidation.publicationYear(
                yearInput.getText());

        return new Book(
                bookId,
                isbn,
                title,
                author,
                publisher,
                publicationYear
        );
    }

    // Service에서 변경된 전체 도서 목록을 다시 가져온다.
    private void refreshTable() {
        bookTable.setItems(
                FXCollections.observableArrayList(service.getAllBooks()));
    }

    // 테이블에서 선택한 도서의 정보를 입력창에 표시한다.
    private void showBookDetails(Book book) {
        bookIdInput.setText(book.getBookId());
        isbnInput.setText(book.getIsbn());
        titleInput.setText(book.getTitle());
        authorInput.setText(book.getAuthor());
        publisherInput.setText(book.getPublisher());
        yearInput.setText(String.valueOf(book.getPublicationYear()));
    }

    // 입력창 초기화
    private void clearInputs() {
        bookIdInput.clear();
        isbnInput.clear();
        titleInput.clear();
        authorInput.clear();
        publisherInput.clear();
        yearInput.clear();
    }

    // 오류 메시지를 화면에 표시한다.
    private void showError(RuntimeException e) {
        statusLabel.setText("처리 실패: " + e.getMessage());
    }

    private void showSystemError(String operation, RuntimeException error, boolean completed) {
        // 입력값을 로그 메시지에 붙이지 않고 원인 예외와 stack trace를 보존한다.
        LOGGER.log(Level.SEVERE, operation, error);
        statusLabel.setText(completed
                ? "작업은 완료되었지만 화면을 갱신하지 못했습니다. 화면을 다시 열어 확인하세요."
                : "처리 중 오류가 발생했습니다. 결과를 확인한 후 다시 시도하세요.");
    }
}

package com.library.model;

/** 개별 소장본. 동일 ISBN이어도 bookId가 다르면 별개의 도서다. 불변 객체다. */
public final class Book {
    private final String bookId;
    private final String isbn;
    private final String title;
    private final String author;
    private final String publisher;
    private final int publicationYear;

    public Book(String bookId, String isbn, String title, String author,
                String publisher, int publicationYear) {
        this.bookId = Validation.requiredText(bookId, "bookId");
        this.isbn = Validation.requiredText(isbn, "isbn");
        this.title = Validation.requiredText(title, "title");
        this.author = Validation.requiredText(author, "author");
        this.publisher = Validation.requiredText(publisher, "publisher");
        if (publicationYear < 1 || publicationYear > 9999) {
            throw new IllegalArgumentException("publicationYear must be between 1 and 9999");
        }
        this.publicationYear = publicationYear;
    }

    public String getBookId() { return bookId; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getPublisher() { return publisher; }
    public int getPublicationYear() { return publicationYear; }
}

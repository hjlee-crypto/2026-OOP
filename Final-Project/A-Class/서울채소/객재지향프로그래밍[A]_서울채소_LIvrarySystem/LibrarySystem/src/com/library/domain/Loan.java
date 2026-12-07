// 경로: src/com/library/domain/Loan.java
package com.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * 대출 기록 엔티티
 */
// [SOLID-SRP] 대출 기간·반납·연체일 계산만 책임 (연체료 계산은 정책이 담당)
public class Loan {

    // [OOP-캡슐화] 반납일 외에는 모두 불변
    private final Long id;
    private final Book book;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Long id, Book book, Member member, LocalDate loanDate) {
        this.id = Objects.requireNonNull(id);
        this.book = Objects.requireNonNull(book);
        this.member = Objects.requireNonNull(member);
        this.loanDate = Objects.requireNonNull(loanDate);
        // [OOP-다형성] 회원 등급에 따라 대출 기간이 달라짐
        this.dueDate = loanDate.plusDays(member.getLoanPeriodDays());
    }

    /** 반납 완료 여부 */
    public boolean isReturned() {
        return returnDate != null;
    }

    /** 기준일 현재 연체 중인지 (미반납 + 반납예정일 경과) */
    public boolean isOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    /**
     * 연체일 계산
     * - 반납된 경우 반납일 기준, 미반납이면 today 기준
     * - 반납예정일 당일까지는 0일 (dueDate 포함 정상)
     */
    public long getOverdueDays(LocalDate today) {
        LocalDate reference = isReturned() ? returnDate : today;
        long days = ChronoUnit.DAYS.between(dueDate, reference);
        return Math.max(0, days);
    }

    /** 반납일 기록 */
    public void markReturned(LocalDate date) {
        if (isReturned()) {
            throw new IllegalStateException("이미 반납된 대출입니다. (대출 ID: " + id + ")");
        }
        this.returnDate = Objects.requireNonNull(date);
    }

    public Long getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    @Override
    public String toString() {
        return "[대출 %d] 『%s』 → %s | 대출 %s | 반납예정 %s | 반납 %s"
                .formatted(id, book.getTitle(), member.getName(), loanDate, dueDate,
                        isReturned() ? returnDate.toString() : "미반납");
    }
}

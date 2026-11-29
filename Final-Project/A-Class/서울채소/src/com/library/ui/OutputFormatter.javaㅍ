// 경로: src/com/library/ui/OutputFormatter.java
package com.library.ui;

import com.library.domain.Book;
import com.library.domain.Loan;
import com.library.domain.Member;
import com.library.service.ReturnResult;

import java.time.LocalDate;
import java.util.List;
import java.util.function.ToLongFunction;

/**
 * 콘솔 출력 형식 담당 (목록·표)
 */
// [SOLID-SRP] 화면 출력 형식만 담당, 비즈니스 로직 없음
public class OutputFormatter {

    private static final String LINE = "─".repeat(96);

    /** 메인 메뉴 */
    public void printMainMenu() {
        System.out.println("""

                ════════════════ 📚 도서관 대출 관리 시스템 ════════════════
                  1. 도서 등록        2. 도서 삭제        3. 도서 목록
                  4. 도서 검색        5. 회원 등록        6. 회원 삭제
                  7. 회원 목록        8. 도서 대출        9. 도서 반납
                 10. 회원별 대출 현황 11. 연체 목록       12. 전체 대출 기록
                  0. 종료
                ════════════════════════════════════════════════════════════""");
    }

    /** 검색 하위 메뉴 */
    public void printSearchMenu() {
        System.out.println("""
                ── 도서 검색 ──
                  1. 제목   2. 저자   3. ISBN   4. 카테고리   5. 통합(제목+저자)
                  0. 돌아가기""");
    }

    /** 대출 날짜 선택 메뉴 */
    public void printLoanDateMenu() {
        System.out.println("""
                ── 대출일 선택 ──
                  1. 오늘 날짜로 대출
                  2. 날짜 직접 입력 (yyyy-MM-dd)""");
    }

    /** 섹션 제목 */
    public void printTitle(String title) {
        System.out.println();
        System.out.println("▶ " + title);
    }

    public void printSuccess(String message) {
        System.out.println("✔ " + message);
    }

    public void printInfo(String message) {
        System.out.println("  " + message);
    }

    /** 오류 메시지 */
    public void printError(String message) {
        System.out.println("⚠ [오류] " + message);
    }

    /** 도서 목록 표 */
    public void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            printInfo("(조회된 도서가 없습니다)");
            return;
        }
        System.out.println(LINE);
        System.out.println(row(new String[]{"ID", "제목", "저자", "ISBN", "카테고리", "상태"},
                new int[]{4, 26, 16, 19, 8, 10}));
        System.out.println(LINE);
        for (Book b : books) {
            System.out.println(row(new String[]{
                    String.valueOf(b.getId()), b.getTitle(), b.getAuthor(), b.getIsbn(),
                    b.getCategory().getLabel(), b.getStatus().getLabel()
            }, new int[]{4, 26, 16, 19, 8, 10}));
        }
        System.out.println(LINE);
        printInfo("총 " + books.size() + "권");
    }

    /** 회원 목록 표 */
    public void printMembers(List<Member> members) {
        if (members.isEmpty()) {
            printInfo("(등록된 회원이 없습니다)");
            return;
        }
        int[] widths = {4, 12, 10, 16, 10, 10};
        System.out.println(LINE);
        System.out.println(row(new String[]{"ID", "이름", "등급", "전화번호", "대출", "대출기간"}, widths));
        System.out.println(LINE);
        for (Member m : members) {
            System.out.println(row(new String[]{
                    String.valueOf(m.getId()), m.getName(), m.getGrade().getLabel(), m.getPhone(),
                    m.getCurrentLoanCount() + "/" + m.getMaxLoanCount() + "권",
                    m.getLoanPeriodDays() + "일"
            }, widths));
        }
        System.out.println(LINE);
        printInfo("총 " + members.size() + "명");
    }

    /** 대출 기록 표 */
    public void printLoans(List<Loan> loans, LocalDate today) {
        if (loans.isEmpty()) {
            printInfo("(대출 기록이 없습니다)");
            return;
        }
        int[] widths = {4, 24, 10, 12, 12, 12, 14};
        System.out.println(LINE);
        System.out.println(row(new String[]{"ID", "도서", "회원", "대출일", "반납예정일", "반납일", "상태"}, widths));
        System.out.println(LINE);
        for (Loan l : loans) {
            System.out.println(row(new String[]{
                    String.valueOf(l.getId()), l.getBook().getTitle(), l.getMember().getName(),
                    l.getLoanDate().toString(), l.getDueDate().toString(),
                    l.isReturned() ? l.getReturnDate().toString() : "-",
                    statusOf(l, today)
            }, widths));
        }
        System.out.println(LINE);
        printInfo("총 " + loans.size() + "건");
    }

    /** 연체 목록 표 (예상 연체료 포함) */
    public void printOverdueLoans(List<Loan> loans, LocalDate today, ToLongFunction<Loan> feeCalculator) {
        if (loans.isEmpty()) {
            printInfo("(연체 중인 대출이 없습니다)");
            return;
        }
        int[] widths = {4, 24, 10, 10, 12, 10, 12};
        System.out.println(LINE);
        System.out.println(row(new String[]{"ID", "도서", "회원", "등급", "반납예정일", "연체일", "예상 연체료"}, widths));
        System.out.println(LINE);
        for (Loan l : loans) {
            System.out.println(row(new String[]{
                    String.valueOf(l.getId()), l.getBook().getTitle(), l.getMember().getName(),
                    l.getMember().getGrade().getLabel(), l.getDueDate().toString(),
                    l.getOverdueDays(today) + "일",
                    "%,d원".formatted(feeCalculator.applyAsLong(l))
            }, widths));
        }
        System.out.println(LINE);
        printInfo("총 " + loans.size() + "건 (기준일 " + today + ")");
    }

    /** 반납 결과 */
    public void printReturnResult(ReturnResult result) {
        Loan loan = result.loan();
        printSuccess("『%s』 반납 완료 (회원: %s, 반납일: %s)"
                .formatted(loan.getBook().getTitle(), loan.getMember().getName(), loan.getReturnDate()));
        if (result.isOverdue()) {
            System.out.printf("  ⏰ 연체 %d일, 연체료 %,d원%n", result.overdueDays(), result.lateFee());
        } else {
            printInfo("기한 내 반납되었습니다. 연체료 없음");
        }
    }

    /** 대출 상태 문자열 */
    private String statusOf(Loan loan, LocalDate today) {
        if (loan.isReturned()) {
            long days = loan.getOverdueDays(today);
            return days > 0 ? "반납(연체" + days + "일)" : "반납";
        }
        return loan.isOverdue(today) ? "연체 " + loan.getOverdueDays(today) + "일" : "대출 중";
    }

    /** 한글 폭을 고려한 표 한 줄 생성 */
    private String row(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            sb.append(pad(cells[i], widths[i])).append(' ');
        }
        return sb.toString().stripTrailing();
    }

    /** 표시 폭 기준 오른쪽 공백 채우기 (넘치면 말줄임) */
    private String pad(String text, int width) {
        StringBuilder sb = new StringBuilder();
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int w = displayWidth(c);
            if (used + w > width - 1 && i < text.length() - 1) {
                sb.append('…');
                used += 1;
                break;
            }
            if (used + w > width) {
                break;
            }
            sb.append(c);
            used += w;
        }
        return sb + " ".repeat(Math.max(0, width - used));
    }

    /** 문자 표시 폭 (한글·전각 2칸) */
    private int displayWidth(char c) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
        boolean wide = block == Character.UnicodeBlock.HANGUL_SYLLABLES
                || block == Character.UnicodeBlock.HANGUL_JAMO
                || block == Character.UnicodeBlock.HANGUL_COMPATIBILITY_JAMO
                || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS;
        return wide ? 2 : 1;
    }
}

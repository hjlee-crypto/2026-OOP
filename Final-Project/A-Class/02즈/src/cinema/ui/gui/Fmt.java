package cinema.ui.gui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** 화면 표시용 문자열 변환. */
final class Fmt {
    private Fmt() {
    }

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy.MM.dd (E) HH:mm", Locale.KOREAN);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("M/d (E)", Locale.KOREAN);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    static String won(int amount) {
        return String.format("%,d원", amount);
    }

    static String dateTime(LocalDateTime t) {
        return t.format(DATE_TIME);
    }

    static String date(LocalDate d) {
        return d.format(DATE);
    }

    static String time(LocalDateTime t) {
        return t.format(TIME);
    }
}

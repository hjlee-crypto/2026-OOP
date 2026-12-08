package airline.util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** 화면과 메시지에서 공통으로 쓰는 날짜·금액 표시 형식 */
public final class Formats {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd (E)", Locale.KOREAN);
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd (E) HH:mm", Locale.KOREAN);

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private Formats() {
    }

    /** 금액을 천 단위 쉼표와 "원"으로 표시한다. 예) 128,400원 */
    public static String money(long won) {
        return String.format("%,d원", won);
    }

    /** 100원 단위로 반올림한다. 운임과 수수료 계산에 사용한다. */
    public static long round100(double won) {
        return Math.round(won / 100.0) * 100;
    }

    /** 날짜를 표시 형식으로 바꾼다. */
    public static String date(LocalDate date) {
        return date.format(DATE);
    }

    /** 날짜를 짧은 형식으로 바꾼다. 예) 11월 14일 (토) */
    public static String shortDate(LocalDate date) {
        return date.format(SHORT_DATE);
    }

    /** 시각을 HH:mm 형식으로 바꾼다. */
    public static String time(LocalDateTime time) {
        return time.format(TIME);
    }

    /** 날짜와 시각을 함께 표시한다. */
    public static String dateTime(LocalDateTime time) {
        return time.format(DATE_TIME);
    }

    /** 소요 시간을 "1시간 10분" 형식으로 바꾼다. */
    public static String duration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        if (hours == 0) {
            return minutes + "분";
        }
        return minutes == 0 ? hours + "시간" : hours + "시간 " + minutes + "분";
    }

    /** 취소 수수료 안내용: "3일 5시간 전" 같은 형태 */
    public static String remaining(Duration duration) {
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        if (days > 0) {
            return days + "일 " + hours + "시간";
        }
        if (hours > 0) {
            return hours + "시간 " + minutes + "분";
        }
        return minutes + "분";
    }
}

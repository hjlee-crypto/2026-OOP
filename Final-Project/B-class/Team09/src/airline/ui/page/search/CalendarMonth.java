package airline.ui.page.search;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * [A 담당] 달력의 날짜 칸 배치 계산.
 * Swing과 분리한 순수 계산 클래스이므로 화면 없이 테스트할 수 있다 (SearchTest).
 * 한 주는 일요일부터 토요일까지다.
 */
public final class CalendarMonth {

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private CalendarMonth() { }

    /**
     * 해당 월을 7열 격자로 그릴 때의 칸 목록을 만든다.
     * 1일 앞의 빈 칸과 마지막 주의 남는 칸은 null로 채워 칸 수를 7의 배수로 맞춘다.
     * 예) 1일이 수요일이면 앞에 null 3개(일·월·화)가 온다.
     */
    public static List<LocalDate> cells(YearMonth month) {
        int leading = month.atDay(1).getDayOfWeek().getValue() % 7;   // 일요일=0 ... 토요일=6
        int count = ((leading + month.lengthOfMonth() + 6) / 7) * 7;   // 7의 배수로 올림
        List<LocalDate> result = new ArrayList<>(count);
        for (int i = 0; i < leading; i++) {
            result.add(null);
        }
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            result.add(month.atDay(day));
        }
        while (result.size() < count) {
            result.add(null);
        }
        return result;
    }

    /** date가 first~last 범위 안인지 판단한다 (양 끝 포함). 셋 중 하나라도 null이면 false. */
    public static boolean within(LocalDate date, LocalDate first, LocalDate last) {
        return date != null && first != null && last != null
                && !date.isBefore(first) && !date.isAfter(last);
    }
}

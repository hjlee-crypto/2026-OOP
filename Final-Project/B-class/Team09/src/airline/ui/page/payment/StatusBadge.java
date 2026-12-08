package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.domain.booking.BookingSegment;
import airline.domain.booking.BookingStatus;
import airline.ui.UiTheme;

import javax.swing.JLabel;
import java.awt.Color;
import java.time.LocalDateTime;

/**
 * 예약 상태 꼬리표: [예약 확정] [가는 편 체크인 완료] [체크인 완료] [이용 완료] [취소됨]
 *
 * 글자는 label()이, 색은 create()가 정한다. label()은 화면과 분리된 계산이라 테스트할 수 있다.
 * "이용 완료"는 마지막 구간까지 출발한 예약 (도메인의 상태가 아니라 현재 시각으로 판단하는 화면용 상태).
 */
public final class StatusBadge {

    private static final Color CONFIRMED = UiTheme.SUCCESS;
    private static final Color CHECKED_IN = UiTheme.PRIMARY;
    private static final Color INACTIVE = new Color(0x8A929E);

    /** 정적 메서드만 쓰는 클래스이므로 객체 생성을 막는다. */
    private StatusBadge() {
    }

    /** 상태 문구 */
    public static String label(Booking booking, LocalDateTime now) {
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return booking.getStatusText();                       // "취소됨"
        }
        if (isFinished(booking, now)) {
            return "이용 완료";
        }
        return booking.getStatusText();                           // "예약 확정", "가는 편 체크인 완료", "체크인 완료"
    }

    /** 색이 칠해진 꼬리표 */
    public static JLabel create(Booking booking, LocalDateTime now) {
        String text = label(booking, now);
        Color color;
        if (booking.getStatus() == BookingStatus.CANCELLED || isFinished(booking, now)) {
            color = INACTIVE;
        } else if (booking.getSegments().stream().anyMatch(BookingSegment::isCheckedIn)) {
            color = CHECKED_IN;
        } else {
            color = CONFIRMED;
        }
        return UiTheme.tag(text, color, Color.WHITE);
    }

    /** 지난 여정인지: 마지막 구간의 출발 시각이 지났으면 true */
    public static boolean isFinished(Booking booking, LocalDateTime now) {
        BookingSegment last = booking.getSegments().get(booking.getSegments().size() - 1);
        return !now.isBefore(last.getFlight().getDepartureTime());
    }
}

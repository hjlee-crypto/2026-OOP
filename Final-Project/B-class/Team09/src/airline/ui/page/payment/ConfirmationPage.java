package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;

import javax.swing.JButton;

/**
 * [C 담당] 예약 완료 페이지.
 *
 * ── 화면 구성 ──────────────────────────────────────────────
 *   예약번호 + 상태 / 구간별 항공권과 승객·좌석·e-티켓 / 결제 내역   ← BookingSummaryPanel
 *                                           [내 예약 보기] [새 예매]
 *
 * ── 페이지 계약 ────────────────────────────────────────────
 * 들어올 때: session().getLastBooking()에 방금 만든 예약이 있음
 * 나갈 때:   [내 예약 보기] → navigate(MY_BOOKINGS) / [새 예매] → app.startNewBooking()
 *
 * 내용 그리기는 BookingSummaryPanel이 하고, 이 페이지는 버튼과 연결만 한다.
 * 완료 페이지에서는 체크인 같은 동작이 없으므로 NO_ACTIONS를 넘긴다.
 */
public class ConfirmationPage extends BasePanel {

    /** 하단 버튼([내 예약 보기], [새 예매])을 배치한다. 예약 내용은 onShow()에서 그린다. */
    public ConfirmationPage(AppContext app) {
        super(app, Screen.CONFIRMATION);

        JButton myBookings = UiTheme.secondaryButton("내 예약 보기");
        myBookings.addActionListener(e -> app.navigate(Screen.MY_BOOKINGS));
        JButton again = UiTheme.primaryButton("새 예매");
        again.addActionListener(e -> app.startNewBooking());
        addFooterButton(myBookings);
        addFooterButton(again);
    }

    /** 결제 직후 보일 때마다 마지막 예약으로 다시 그린다. */
    @Override
    protected void onShow() {
        Booking booking = session().getLastBooking();
        setScrollableContent(new BookingSummaryPanel(booking, app.getClock().now(),
                BookingSummaryPanel.NO_ACTIONS));
    }
}

package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.domain.booking.BookingSegment;
import airline.domain.booking.BookingStatus;
import airline.domain.booking.CancellationQuote;
import airline.domain.user.User;
import airline.exception.AirlineException;
import airline.service.BookingService;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Window;
import java.time.LocalDateTime;
import java.util.List;

/**
 * [C 담당] 내 예약 페이지 (예약 조회 · 구간별 체크인 · 취소). 헤더의 [내 예약] 탭으로 언제든 연다.
 *
 * ── 화면 구성 ──────────────────────────────────────────────
 *   ┌ BookingListPanel ┐ ┌ BookingSummaryPanel (선택한 예약) ─────────────┐
 *   │ ▶ 예약 카드       │ │ 예약번호 A9WTPE [예약 확정]                       │
 *   │   예약 카드       │ │ [가는 편] HS1205 …               [체크인]        │
 *   │   예약 카드       │ │ [오는 편] HS1202 …               [체크인](비활성) │
 *   │   예약 카드       │ │ 결제 …                                           │
 *   └──────────────────┘ └──────────────────────────────────────────────┘
 *                                                              [예약 취소]
 *
 * ── 동작 ───────────────────────────────────────────────────
 *  - 체크인 버튼은 구간마다 따로 있다. 체크인 가능 시간(국내선 24시간 전, 국제선 48시간 전 ~ 마감)에만 눌린다.
 *    체크인을 마친 구간은 버튼 대신 "체크인 완료" 꼬리표가 표시된다 (BookingSummaryPanel).
 *  - [예약 취소]는 취소할 수 있는 예약에서만 눌린다 → 누르면 CancelQuoteDialog(수수료 견적 + 규정 표)
 *  - 헤더의 [시각 이동]으로 시간이 바뀌면 MainFrame이 onShow()를 다시 불러서 버튼 상태가 자동으로 갱신된다.
 *
 * ── 페이지 계약 ────────────────────────────────────────────
 * 들어올 때: 로그인한 사용자 app.getCurrentUser() (세션 조건 없음)
 * 나갈 때:   없음 (다른 페이지로 데이터를 넘기지 않는다)
 */
public class MyBookingsPage extends BasePanel {

    private final BookingListPanel listPanel = new BookingListPanel();
    private final JPanel detailArea = new JPanel(new BorderLayout());
    private final JButton cancelButton = UiTheme.dangerButton("예약 취소");

    /** 왼쪽 예약 목록, 오른쪽 상세 영역, 하단 [예약 취소] 버튼을 배치한다. */
    public MyBookingsPage(AppContext app) {
        super(app, Screen.MY_BOOKINGS);

        detailArea.setOpaque(false);
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);
        content.add(listPanel, BorderLayout.WEST);
        content.add(detailArea, BorderLayout.CENTER);
        setContent(content);

        listPanel.setOnSelect(this::showDetail);
        cancelButton.addActionListener(e -> cancelSelected());
        addFooterButton(cancelButton);
    }

    // ===== 화면이 보일 때 =====

    /** 페이지가 보일 때, 체크인·취소 후, 시각 이동 후 → 목록을 다시 불러온다. */
    @Override
    protected void onShow() {
        List<Booking> bookings = app.getBookingService().getMyBookings(user());
        setSubtitle("예약 " + bookings.size() + "건");
        listPanel.setBookings(bookings, now());   // 안에서 선택을 유지하고 showDetail()을 부른다
    }

    /** 오른쪽 상세를 선택된 예약으로 다시 그린다. */
    private void showDetail() {
        Booking booking = listPanel.getSelected();
        detailArea.removeAll();
        if (booking != null) {
            JPanel top = new FitWidthPanel();              // 내용이 짧아도 위에서부터 쌓이고, 가로는 화면 폭에 맞춘다
            top.setOpaque(false);
            top.add(new BookingSummaryPanel(booking, now(), this::segmentActions), BorderLayout.NORTH);
            detailArea.add(UiTheme.scroll(top), BorderLayout.CENTER);
        }
        cancelButton.setEnabled(booking != null && canCancel(booking));
        detailArea.revalidate();
        detailArea.repaint();
    }

    /**
     * 구간 제목 줄 오른쪽에 붙일 버튼을 만든다 (BookingSummaryPanel이 구간마다 호출).
     *   취소된 예약, 체크인을 마친 구간: 버튼 없음
     *   그 외: [체크인] (체크인 가능 시간에만 활성)
     */
    private List<JComponent> segmentActions(Booking booking, BookingSegment segment) {
        if (booking.getStatus() == BookingStatus.CANCELLED || segment.isCheckedIn()) {
            return List.of();
        }
        JButton checkIn = UiTheme.primaryButton("체크인");
        checkIn.setEnabled(segment.isCheckInOpen(now()));
        checkIn.addActionListener(e -> checkIn(booking, segment));
        return List.of(checkIn);
    }

    // ===== 체크인 =====

    /** 체크인 버튼 동작. 서비스에 체크인을 요청하고 화면을 다시 그린다. */
    private void checkIn(Booking booking, BookingSegment segment) {
        try {
            app.getBookingService().checkIn(user(), booking, segment.getType());
            onShow();   // 버튼이 사라지고 "체크인 완료" 꼬리표가 표시된다
        } catch (AirlineException e) {
            showError(e);
        }
    }

    // ===== 취소 =====

    /** 취소할 수 있는 예약인지: 견적을 계산해 보고 예외가 나면 불가 (상태는 바뀌지 않는다) */
    private boolean canCancel(Booking booking) {
        try {
            app.getBookingService().quoteCancellation(user(), booking);
            return true;
        } catch (AirlineException e) {
            return false;   // 이미 취소됨, 체크인한 구간 있음, 이미 출발함
        }
    }

    /** [예약 취소] 버튼 동작. 수수료 견적 창을 띄우고, 확인하면 취소한 뒤 화면을 다시 그린다. */
    private void cancelSelected() {
        Booking booking = listPanel.getSelected();
        if (booking == null) {
            return;
        }
        BookingService service = app.getBookingService();
        try {
            CancellationQuote quote = service.quoteCancellation(user(), booking);
            CancelQuoteDialog dialog = new CancelQuoteDialog(window(), booking, quote);
            dialog.setVisible(true);                // 창이 닫힐 때까지 여기서 기다린다 (모달)
            if (dialog.isConfirmed()) {
                service.cancel(user(), booking);    // 좌석 반환 + 취소 상태로
                onShow();
            }
        } catch (AirlineException e) {
            showError(e);
        }
    }

    /**
     * 스크롤 영역 안에서 가로 폭을 보이는 영역에 맞추는 패널.
     * [Swing 기법] Scrollable: JScrollPane 안에 들어가는 내용이 "가로는 화면 폭에 맞출지"를 스스로 알려 준다.
     *   이걸 안 하면 표가 원하는 폭이 화면보다 넓을 때 오른쪽이 잘린다 (가로 스크롤을 쓰지 않으므로).
     */
    private static final class FitWidthPanel extends JPanel implements Scrollable {

        /** BorderLayout을 쓰는 투명 패널로 만든다. */
        FitWidthPanel() {
            super(new BorderLayout());
        }

        /** 스크롤 영역의 기본 크기는 내용의 선호 크기로 한다. */
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        /** 마우스 휠 한 칸에 움직일 거리(16px)를 반환한다. */
        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;    // 마우스 휠 한 칸에 16px
        }

        /** Page Up/Down 한 번에 움직일 거리(보이는 높이만큼)를 반환한다. */
        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;   // Page Up/Down은 한 화면씩
        }

        /** 가로 폭을 항상 보이는 영역 폭에 맞춘다 (가로 스크롤 없음). */
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;  // 가로: 항상 보이는 폭에 맞춤
        }

        /** 세로는 내용이 길면 스크롤하도록 false를 반환한다. */
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false; // 세로: 내용이 길면 스크롤
        }
    }

    // ===== 짧게 쓰기 위한 도우미 =====

    /** 로그인한 사용자를 짧게 꺼내는 도우미. */
    private User user() {
        return app.getCurrentUser();
    }

    /** 현재 시각(시연용 이동 반영)을 짧게 꺼내는 도우미. */
    private LocalDateTime now() {
        return app.getClock().now();
    }

    /** 이 페이지가 들어 있는 창을 찾는다. 대화상자의 부모 창으로 쓴다. */
    private Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }
}

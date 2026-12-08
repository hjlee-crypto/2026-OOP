package airline.ui.page.passenger;

import airline.domain.booking.Itinerary;
import airline.domain.booking.SegmentType;
import airline.domain.flight.Flight;
import airline.domain.passenger.Passenger;
import airline.domain.seat.Seat;
import airline.exception.AirlineException;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * [B 담당] 4단계 좌석 선택 페이지.
 *
 * 화면 구성 (구간마다 탭 하나)
 *   [가는 편 (HS1201)] [오는 편 (HS1202)]
 *   ┌ 가는 편 · HS1201  날짜 | 기종 | 등급                 [이 구간 자동 배정] ┐
 *   │ ┌ 승객 선택 ──────┐ ┌ SeatMapPanel (범례 + 좌석 배치도) ────────────┐ │
 *   │ │ ▶ HONG/GILDONG  │ │                                               │ │
 *   │ │   KIM/YUNA      │ │                                               │ │
 *   하단: [이전] [모든 구간 자동 배정] [다음: 결제]
 *
 * 페이지 계약
 *   들어올 때: 여정과 승객이 세션에 있음
 *   나갈 때:   모든 구간·좌석 승객에 session().assignSeat() 완료 → PAYMENT
 *
 * 역할 분담
 *   이 페이지: 어느 승객이 좌석을 고르는지 관리하고, 좌석 클릭을 세션 배정으로 연결한다.
 *   SeatMapPanel / SeatButton: 배치도 그리기와 좌석 색 표시.
 *   BookingService.checkSeat() → Seat.checkOccupant(): 좌석 규칙 검사 (비상구 나이 제한 등, 다형성).
 */
public class SeatPage extends BasePanel {

    /** 구간 탭 */
    private final JTabbedPane segmentTabs = new JTabbedPane();
    /** 구간별로 지금 좌석을 고르는 승객 */
    private final Map<SegmentType, Passenger> activePassengerBySegment = new EnumMap<>(SegmentType.class);
    /** 구간별 화면 */
    private final Map<SegmentType, SegmentView> segmentViews = new EnumMap<>(SegmentType.class);

    /**
     * 탭 영역과 하단 버튼을 배치한다. 탭 내용은 onShow()에서 구간 수에 맞게 만든다.
     * @param app 서비스·세션·화면 이동을 제공하는 앱 문맥
     */
    public SeatPage(AppContext app) {
        super(app, Screen.SEAT);
        segmentTabs.setFont(UiTheme.font(Font.BOLD, 14));
        setScrollableContent(segmentTabs);

        addBackButton();
        JButton autoAll = UiTheme.secondaryButton("모든 구간 자동 배정");
        autoAll.addActionListener(e -> autoAssignAll());
        addFooterButton(autoAll);
        JButton next = UiTheme.primaryButton("다음: 결제");
        next.addActionListener(e -> goNext());
        addFooterButton(next);
    }

    // ===== 화면이 보일 때 =====

    /**
     * 페이지가 보일 때마다 호출된다.
     * 여정의 구간마다 탭을 새로 만들고, 구간별 "지금 고르는 승객"을 유지(없으면 첫 승객)한다.
     */
    @Override
    protected void onShow() {
        Itinerary itinerary = session().requireItinerary();
        List<Passenger> seatedPassengers = session().getSeatedPassengers();
        int previousTab = segmentTabs.getSelectedIndex();
        segmentTabs.removeAll();
        segmentViews.clear();

        for (SegmentType segment : itinerary.getSegments()) {
            Passenger current = activePassengerBySegment.get(segment);
            if (current == null || !seatedPassengers.contains(current)) {
                activePassengerBySegment.put(segment, seatedPassengers.isEmpty() ? null : seatedPassengers.get(0));
            }
            Flight flight = itinerary.getFlight(segment);
            SegmentView view = new SegmentView(segment, flight);
            segmentViews.put(segment, view);
            segmentTabs.addTab(segment.getDisplayName() + " (" + flight.getFlightNumber() + ")", view.root);
        }
        if (previousTab >= 0 && previousTab < segmentTabs.getTabCount()) {
            segmentTabs.setSelectedIndex(previousTab);
        }
        refreshAllViews();
    }

    /** 모든 구간 화면의 승객 목록과 좌석 색을 세션 상태로 다시 그린다. */
    private void refreshAllViews() {
        for (SegmentView view : segmentViews.values()) {
            view.refresh();
        }
    }

    // ===== 좌석 배정 =====

    /**
     * 좌석 버튼을 눌렀을 때의 동작 (SeatMapPanel이 호출).
     *   - 지금 승객이 이미 고른 좌석이면 선택 해제
     *   - 같은 예약의 다른 승객이 고른 좌석이면 경고
     *   - 그 외에는 BookingService.checkSeat()로 규칙 검사 후 세션에 배정
     */
    private void handleSeatClick(SegmentType segment, Flight flight, Seat seat) {
        Passenger active = activePassengerBySegment.get(segment);
        if (active == null) {
            return;
        }
        Passenger occupant = session().findPassengerAt(segment, seat).orElse(null);
        if (occupant != null) {
            if (occupant.equals(active)) {
                session().unassignSeat(segment, active);
                refreshAllViews();
            } else {
                showWarning("좌석 중복", occupant.getFullName() + " 승객이 선택한 좌석입니다.");
            }
            return;
        }
        try {
            app.getBookingService().checkSeat(flight, session().requireItinerary().getCabin(), active, seat);
            session().assignSeat(segment, active, seat);
            refreshAllViews();
        } catch (AirlineException e) {
            showError(e);   // 예: 비상구석 나이 제한, 이미 예약된 좌석, 다른 등급
        }
    }

    /**
     * 한 구간에서 좌석이 없는 승객에게 앞쪽 빈 좌석을 차례로 배정한다.
     * 배정 규칙(유료 좌석 제외 등)은 BookingService.autoAssignSeats()가 정한다.
     */
    private void autoAssign(SegmentType segment) {
        Itinerary itinerary = session().requireItinerary();
        try {
            Map<Passenger, Seat> seats = app.getBookingService().autoAssignSeats(
                    itinerary.getFlight(segment), itinerary.getCabin(),
                    session().getSeatedPassengers(), session().getSeats(segment));
            session().replaceSeats(segment, seats);
        } catch (AirlineException e) {
            showError(e);
        }
    }

    /** [모든 구간 자동 배정] 버튼 동작. 구간마다 autoAssign()을 호출한 뒤 화면을 갱신한다. */
    private void autoAssignAll() {
        for (SegmentType segment : session().requireItinerary().getSegments()) {
            autoAssign(segment);
        }
        refreshAllViews();
    }

    /**
     * [다음: 결제] 버튼 동작.
     * 모든 구간의 모든 좌석 승객에게 좌석이 있어야 결제로 넘어간다. 빠진 구간·승객을 알림창에 나열한다.
     */
    private void goNext() {
        if (session().allSeatsAssigned()) {
            app.navigate(Screen.PAYMENT);
            return;
        }
        List<String> missing = new ArrayList<>();
        for (SegmentType segment : session().requireItinerary().getSegments()) {
            for (Passenger passenger : session().getSeatedPassengers()) {
                if (session().getSeat(segment, passenger) == null) {
                    missing.add(segment.getDisplayName() + " - " + passenger.getFullName());
                }
            }
        }
        showWarning("좌석 미선택", "• " + String.join("\n• ", missing));
    }

    /**
     * 구간 하나(가는 편 또는 오는 편)의 탭 화면.
     * 왼쪽은 승객 선택 목록, 오른쪽은 SeatMapPanel이다.
     */
    private final class SegmentView {

        private final SegmentType segment;
        /** 탭에 붙일 최상위 패널 */
        private final JPanel root;
        /** 승객 버튼들이 들어가는 목록 */
        private final JPanel passengerList = new JPanel();
        /** 이 구간 항공기의 좌석 배치도 */
        private final SeatMapPanel seatMap;

        /**
         * 구간 화면을 만든다.
         * @param segment 가는 편/오는 편 구분
         * @param flight  이 구간의 항공권
         */
        SegmentView(SegmentType segment, Flight flight) {
            this.segment = segment;
            root = UiTheme.card(new BorderLayout(16, 12));

            // 위: 항공권 정보 + 이 구간 자동 배정
            JPanel topBar = new JPanel(new BorderLayout());
            topBar.setOpaque(false);
            JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            info.setOpaque(false);
            info.add(UiTheme.heading(segment.getDisplayName() + " · " + flight.getFlightNumber()));
            info.add(UiTheme.muted(Formats.dateTime(flight.getDepartureTime())
                    + " | " + flight.getAircraft().getDisplayName()
                    + " | " + session().requireItinerary().getCabin().getDisplayName()));
            topBar.add(info, BorderLayout.WEST);
            JButton autoButton = UiTheme.secondaryButton("이 구간 자동 배정");
            autoButton.addActionListener(e -> {
                autoAssign(segment);
                refreshAllViews();
            });
            topBar.add(autoButton, BorderLayout.EAST);
            root.add(topBar, BorderLayout.NORTH);

            // 왼쪽: 승객 선택 목록
            JPanel left = UiTheme.card(new BorderLayout(0, 8));
            left.setPreferredSize(new Dimension(250, 320));
            left.add(UiTheme.heading("승객 선택"), BorderLayout.NORTH);
            passengerList.setLayout(new BoxLayout(passengerList, BoxLayout.Y_AXIS));
            passengerList.setOpaque(false);
            left.add(passengerList, BorderLayout.CENTER);
            root.add(left, BorderLayout.WEST);

            // 오른쪽: 좌석 배치도 (좌석을 누르면 handleSeatClick 호출)
            seatMap = new SeatMapPanel(flight, seat -> handleSeatClick(segment, flight, seat));
            root.add(seatMap, BorderLayout.CENTER);
        }

        /** 승객 목록(선택 표시·배정 좌석)과 배치도 색을 세션 상태로 다시 그린다. */
        void refresh() {
            Passenger active = activePassengerBySegment.get(segment);
            passengerList.removeAll();
            for (Passenger passenger : session().getSeatedPassengers()) {
                passengerList.add(passengerButton(passenger, passenger.equals(active)));
                passengerList.add(Box.createVerticalStrut(6));
            }
            passengerList.revalidate();
            passengerList.repaint();
            seatMap.refresh(session().requireItinerary().getCabin(),
                    seat -> session().findPassengerAt(segment, seat).orElse(null), active);
        }

        /**
         * 승객 목록의 버튼 하나. "▶ HONG/GILDONG [12C]" 형식.
         * 누르면 이 구간에서 좌석을 고를 승객을 그 승객으로 바꾼다.
         */
        private JButton passengerButton(Passenger passenger, boolean selected) {
            Seat assigned = session().getSeat(segment, passenger);
            JButton button = new JButton((selected ? "▶ " : "   ") + passenger.getFullName()
                    + "  [" + (assigned == null ? "미선택" : assigned.getCode()) + "]");
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFont(UiTheme.font(selected ? Font.BOLD : Font.PLAIN, 13));
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            button.setBackground(selected ? UiTheme.PRIMARY_LIGHT : Color.WHITE);
            button.setForeground(selected ? UiTheme.PRIMARY : UiTheme.TEXT);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(selected ? UiTheme.PRIMARY : UiTheme.BORDER, selected ? 2 : 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            button.addActionListener(e -> {
                activePassengerBySegment.put(segment, passenger);
                refresh();
            });
            return button;
        }
    }
}

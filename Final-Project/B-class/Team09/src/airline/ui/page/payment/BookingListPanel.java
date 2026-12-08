package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.domain.booking.BookingSegment;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.List;

/**
 * [C 담당] 내 예약 페이지 왼쪽의 예약 카드 목록.
 *
 *   ┌ A9WTPE                [예약 확정] ┐
 *   │ 서울/김포 → 제주 왕복               │
 *   │ 11월 14일 (토) ~ 11월 17일 (화) · 승객 3명 │
 *   └──────────────────────────────────┘
 *
 * 선택이 바뀌면 setOnSelect()로 받은 동작을 호출한다 (MyBookingsPage가 오른쪽 상세를 바꾼다).
 */
public class BookingListPanel extends JPanel {

    private final DefaultListModel<Booking> model = new DefaultListModel<>();
    private final JList<Booking> list = new JList<>(model);
    /** 상태 꼬리표("이용 완료" 판단)에 쓰는 현재 시각 */
    private LocalDateTime now = LocalDateTime.MIN;
    /** 선택이 바뀌면 호출할 동작 */
    private Runnable onSelect = () -> { };
    /** 목록을 다시 채우는 중에는 선택 변경 알림을 잠시 막는다 (상세가 여러 번 다시 그려지지 않도록) */
    private boolean updating;

    /** 목록과 스크롤 영역을 배치한다. */
    public BookingListPanel() {
        super(new BorderLayout(0, 10));
        setOpaque(false);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new CardRenderer());
        list.setBackground(UiTheme.BACKGROUND);
        // 선택이 "확정"됐을 때만 알린다 (마우스를 누르고 있는 중간 단계는 무시)
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) {
                onSelect.run();
            }
        });
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UiTheme.BACKGROUND);

        add(scroll, BorderLayout.CENTER);
        setPreferredSize(new Dimension(380, 0));
    }

    /** 선택이 바뀌었을 때 할 일 */
    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    /**
     * 목록을 새로 채운다. 같은 예약번호가 아직 있으면 선택을 유지하고, 없으면 첫 예약을 선택한다.
     * @param bookings 표시할 예약 (서비스가 출발 빠른 순으로 준다)
     * @param now      상태 꼬리표("이용 완료")에 쓰는 현재 시각
     */
    public void setBookings(List<Booking> bookings, LocalDateTime now) {
        this.now = now;
        String keepCode = getSelected() == null ? null : getSelected().getBookingCode();

        updating = true;
        model.clear();
        bookings.forEach(model::addElement);
        int index = 0;                                   // 기본: 첫 예약
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getBookingCode().equals(keepCode)) {
                index = i;                               // 전에 보던 예약이 있으면 그대로
            }
        }
        if (bookings.isEmpty()) {
            list.clearSelection();
        } else {
            list.setSelectedIndex(index);
        }
        updating = false;
        onSelect.run();   // 선택이 같아도 상세(체크인 버튼 상태 등)는 새로 그린다
    }

    /** 선택된 예약 (없으면 null) */
    public Booking getSelected() {
        return list.getSelectedValue();
    }

    /** 날짜 표시: 편도 "11월 14일 (토)", 왕복 "11월 14일 (토) ~ 11월 17일 (화)" */
    public static String dateRange(Booking booking) {
        List<BookingSegment> segments = booking.getSegments();
        String first = Formats.shortDate(segments.get(0).getFlight().getDepartureDate());
        if (segments.size() == 1) {
            return first;
        }
        return first + " ~ " + Formats.shortDate(segments.get(segments.size() - 1).getFlight().getDepartureDate());
    }

    /**
     * 목록 한 칸을 카드 모양으로 그리는 렌더러.
     * [Swing 기법] ListCellRenderer: JList는 칸마다 컴포넌트를 만들지 않고,
     *             이 메서드가 돌려준 컴포넌트로 "도장 찍듯" 그린다. 그래서 칸 안의 버튼은 눌리지 않는다.
     */
    private final class CardRenderer implements ListCellRenderer<Booking> {
        @Override
        public Component getListCellRendererComponent(JList<? extends Booking> l, Booking booking, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JPanel card = new JPanel(new BorderLayout(0, 4));
            card.setBackground(isSelected ? UiTheme.PRIMARY_LIGHT : UiTheme.CARD);
            Color edge = isSelected ? UiTheme.PRIMARY : UiTheme.BORDER;
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 8, 0, UiTheme.BACKGROUND),        // 카드 사이 간격
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(1, isSelected ? 4 : 1, 1, 1, edge), // 선택되면 왼쪽 굵은 선
                            BorderFactory.createEmptyBorder(10, 12, 10, 12))));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel code = new JLabel(booking.getBookingCode());
            code.setFont(UiTheme.font(Font.BOLD, 17));
            code.setForeground(UiTheme.PRIMARY_DARK);
            JPanel badgeBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            badgeBox.setOpaque(false);
            badgeBox.add(StatusBadge.create(booking, now));
            top.add(code, BorderLayout.WEST);
            top.add(badgeBox, BorderLayout.EAST);

            JLabel route = new JLabel(booking.getItinerary().getOutbound().getRoute() + " "
                    + booking.getItinerary().getTripType().getDisplayName());
            route.setFont(UiTheme.font(Font.PLAIN, 14));
            route.setForeground(UiTheme.TEXT);

            JLabel dates = UiTheme.muted(dateRange(booking) + " · 승객 " + booking.getPassengers().size() + "명");

            card.add(top, BorderLayout.NORTH);
            card.add(route, BorderLayout.CENTER);
            card.add(dates, BorderLayout.SOUTH);
            return card;
        }
    }
}

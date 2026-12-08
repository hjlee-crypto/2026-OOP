package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.domain.booking.BookingSegment;
import airline.domain.booking.CancellationQuote;
import airline.domain.booking.SegmentType;
import airline.domain.booking.Ticket;
import airline.domain.flight.Flight;
import airline.payment.PaymentResult;
import airline.policy.BaggagePolicy;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 예약 한 건을 영수증처럼 보여주는 부품. 예약 완료 페이지와 내 예약 페이지가 같이 쓴다.
 *
 *   ┌ 예약번호 A9WTPE                         [예약 확정] ┐
 *   │ 서울/김포 → 제주 왕복 · 일반석                        │
 *   ┌ [가는 편] HS1201 11월 14일 (토) 07:30 … → 08:40 …  [체크인] ┐  ← 버튼은 SegmentActions가 만든다
 *   │ 승객 | 구분 | 성별 | 좌석 | 추가 수하물 | e-티켓 번호          │
 *   ┌ [오는 편] …                                                ┐
 *   ┌ 결제 수단 / 결제 정보(가린 번호) / 승인번호 / 결제 일시 / 결제 금액 ┐
 *   │ (취소된 예약이면) 취소 일시 / 취소 수수료 / 환불 금액 / 환불 방법   │
 *
 * [재사용] 구간 제목 줄 오른쪽의 버튼은 이 클래스가 정하지 않는다.
 *         밖에서 SegmentActions를 넘겨받아 붙이기만 한다 → 완료 페이지는 버튼 없음, 내 예약은 체크인 버튼.
 */
public class BookingSummaryPanel extends JPanel {

    /** 구간마다 제목 줄 오른쪽에 붙일 버튼을 만들어 주는 쪽 */
    @FunctionalInterface
    public interface SegmentActions {
        /** 예약과 구간을 받아 그 구간 제목 줄에 붙일 버튼 목록을 만든다. 버튼이 없으면 빈 목록. */
        List<JComponent> create(Booking booking, BookingSegment segment);
    }

    /** 버튼이 필요 없을 때 (예약 완료 페이지) */
    public static final SegmentActions NO_ACTIONS = (booking, segment) -> List.of();

    private static final Color TAG_OUT = new Color(0x1D4F91);
    private static final Color TAG_IN = new Color(0x2F7D6D);

    /**
     * @param now     상태 꼬리표("이용 완료" 판단)에 쓰는 현재 시각 (app.getClock().now())
     * @param actions 구간 제목 줄에 붙일 버튼
     */
    public BookingSummaryPanel(Booking booking, LocalDateTime now, SegmentActions actions) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        add(stack(createHeader(booking, now)));
        for (BookingSegment segment : booking.getSegments()) {
            add(Box.createVerticalStrut(12));
            add(stack(createSegment(booking, segment, actions)));
        }
        add(Box.createVerticalStrut(12));
        add(stack(createPayment(booking)));
    }

    // ===== 예약번호 + 상태 =====

    /** 예약번호, 상태 꼬리표, 여정 요약을 담은 머리 카드를 만든다. */
    private JPanel createHeader(Booking booking, LocalDateTime now) {
        JPanel card = UiTheme.card(new BorderLayout(0, 6));

        JPanel codeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        codeRow.setOpaque(false);
        JLabel codeTitle = UiTheme.muted("예약번호");
        codeTitle.setFont(UiTheme.font(Font.BOLD, 14));
        JLabel code = new JLabel(booking.getBookingCode());
        code.setFont(UiTheme.font(Font.BOLD, 28));
        code.setForeground(UiTheme.PRIMARY_DARK);
        codeRow.add(codeTitle);
        codeRow.add(code);
        codeRow.add(StatusBadge.create(booking, now));

        JLabel trip = new JLabel(booking.getItinerary().describe());
        trip.setFont(UiTheme.font(Font.PLAIN, 15));
        trip.setForeground(UiTheme.TEXT);

        card.add(codeRow, BorderLayout.NORTH);
        card.add(trip, BorderLayout.CENTER);
        return card;
    }

    // ===== 구간 하나 (항공권 정보 + 승객 표) =====

    /** 구간 하나의 카드(항공권 정보 + 승객별 좌석·수하물·e-티켓 표)를 만든다. */
    private JPanel createSegment(Booking booking, BookingSegment segment, SegmentActions actions) {
        Flight flight = segment.getFlight();
        JPanel card = UiTheme.card(new BorderLayout(0, 12));

        // 제목 줄 왼쪽: [가는 편] HS1201  11월 14일 (토)  07:30 서울/김포(GMP) → 08:40 제주(CJU)  1시간 10분
        JPanel title = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        title.setOpaque(false);
        Color tagColor = segment.getType() == SegmentType.OUTBOUND ? TAG_OUT : TAG_IN;
        title.add(UiTheme.tag(segment.getType().getDisplayName(), tagColor, Color.WHITE));
        JLabel number = new JLabel(flight.getFlightNumber());
        number.setFont(UiTheme.font(Font.BOLD, 16));
        title.add(number);
        JLabel schedule = new JLabel(String.format("%s   %s %s(%s) → %s %s(%s)",
                Formats.shortDate(flight.getDepartureDate()),
                Formats.time(flight.getDepartureTime()), flight.getOrigin().getCityName(), flight.getOrigin().getCode(),
                Formats.time(flight.getArrivalTime()), flight.getDestination().getCityName(),
                flight.getDestination().getCode()));
        schedule.setFont(UiTheme.font(Font.PLAIN, 15));
        title.add(schedule);
        title.add(UiTheme.muted(Formats.duration(flight.getFlightTime())));

        // 제목 줄 오른쪽: 체크인 완료 꼬리표 + 밖에서 넘겨준 버튼들
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        if (segment.isCheckedIn()) {
            right.add(UiTheme.tag("체크인 완료", UiTheme.PRIMARY, Color.WHITE));
        }
        actions.create(booking, segment).forEach(right::add);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(title, BorderLayout.WEST);
        head.add(right, BorderLayout.EAST);

        // 승객 표: 승객 한 명 = e-티켓 한 장
        ReadOnlyTable table = new ReadOnlyTable(
                new String[]{"승객", "구분", "성별", "좌석", "추가 수하물", "e-티켓 번호"});
        BaggagePolicy baggage = flight.getBaggagePolicy();
        List<Object[]> rows = new ArrayList<>();
        for (Ticket ticket : segment.getTickets()) {
            rows.add(new Object[]{
                    ticket.getPassenger().getFullName(),
                    ticket.getPassenger().getType().getDisplayName(),
                    ticket.getPassenger().getGender().getDisplayName(),
                    ticket.getSeatLabel(),
                    baggageText(baggage, ticket.getExtraBaggageUnits()),
                    ticket.getTicketNumber()});
        }
        table.setRows(rows);
        // 열 너비: 이름·e-티켓은 넓게, 구분·성별은 좁게, 좌석은 "보호자 좌석"이 잘리지 않게
        int[] widths = {190, 60, 60, 110, 100, 170};
        for (int col = 0; col < widths.length; col++) {
            table.setColumnWidth(col, widths[col]);
        }

        card.add(head, BorderLayout.NORTH);
        card.add(table.getView(), BorderLayout.CENTER);
        return card;
    }

    /** 추가 수하물 표시: 0이면 "-", 아니면 "+10kg", "+10kg × 2" */
    public static String baggageText(BaggagePolicy policy, int units) {
        if (units == 0) {
            return "-";
        }
        return "+" + policy.getExtraUnitName() + (units > 1 ? " × " + units : "");
    }

    // ===== 결제 (+ 취소 정보) =====

    /** 결제 정보 카드를 만든다. 취소된 예약이면 취소 일시·수수료·환불 금액을 덧붙인다. */
    private JPanel createPayment(Booking booking) {
        PaymentResult payment = booking.getPayment();
        JPanel card = UiTheme.card(new BorderLayout(0, 10));
        card.add(UiTheme.heading("결제"), BorderLayout.NORTH);

        // "항목 이름 | 값" 두 칸짜리 격자
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        int row = 0;
        addPair(grid, row++, "결제 수단", payment.methodName(), false);
        addPair(grid, row++, "결제 정보", payment.maskedInfo(), false);     // 가려진 번호만 저장되어 있다
        addPair(grid, row++, "승인번호", payment.approvalNumber(), false);
        addPair(grid, row++, "결제 일시", Formats.dateTime(payment.paidAt()), false);
        addPair(grid, row++, "결제 금액", Formats.money(payment.amount()), true);

        CancellationQuote cancellation = booking.getCancellation();
        if (cancellation != null) {
            addPair(grid, row++, "취소 일시", Formats.dateTime(booking.getCancelledAt()), false);
            addPair(grid, row++, "취소 수수료", Formats.money(cancellation.totalFee()), false);
            addPair(grid, row++, "환불 금액", Formats.money(cancellation.refundAmount()), true);
            addPair(grid, row, "환불 방법", booking.getPaymentMethod().getRefundGuide(), false);
        }
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    /** "항목 이름 | 값" 한 줄을 격자에 추가한다. emphasize면 값을 굵게 표시한다. */
    private static void addPair(JPanel grid, int row, String name, String value, boolean emphasize) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 28);
        JLabel nameLabel = UiTheme.muted(name);
        nameLabel.setFont(UiTheme.font(Font.BOLD, 14));
        grid.add(nameLabel, c);

        c.gridx = 1;
        c.weightx = 1.0;   // 값 칸이 남는 가로 공간을 차지 → 표가 왼쪽에 붙는다
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UiTheme.font(emphasize ? Font.BOLD : Font.PLAIN, emphasize ? 17 : 15));
        valueLabel.setForeground(emphasize ? UiTheme.PRIMARY_DARK : UiTheme.TEXT);
        grid.add(valueLabel, c);
    }

    // ===== 배치 도우미 =====

    /** BoxLayout 안에서 카드가 세로로 늘어나지 않고, 가로는 꽉 차게 */
    private static JComponent stack(JPanel card) {
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }
}

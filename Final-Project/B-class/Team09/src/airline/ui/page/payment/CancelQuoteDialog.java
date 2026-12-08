package airline.ui.page.payment;

import airline.domain.booking.Booking;
import airline.domain.booking.CancellationQuote;
import airline.policy.CancellationPolicy;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 예약 취소 확인 창.
 *
 *   취소 수수료
 *   구간     편명     출발까지     수수료율   수수료
 *   가는 편  HS1205   1일 3시간      10%     18,300원
 *   오는 편  HS1202   4일 0시간      10%     18,700원
 *   결제 금액 466,700원 / 취소 수수료 37,000원 / 환불 금액 429,700원 / 환불 방법 …
 *
 *   국내선 취소 규정
 *   취소 시점                   취소 수수료   적용
 *   출발 7일 전까지                없음
 *   출발 7일 이내 ~ 24시간 전    운임의 10%   가는 편 · 오는 편     ← 강조
 *   출발 24시간 이내             운임의 20%
 *                                              [닫기] [예약 취소]
 *
 * 수수료는 지금 시각 기준으로 BookingService가 계산한 견적(CancellationQuote)을 그대로 보여준다.
 * 규정 표에서는 지금 각 구간에 적용되는 줄을 강조하고 "적용" 칸에 구간 이름을 적는다.
 * [예약 취소]를 누르면 창이 닫히고 isConfirmed()가 true가 된다. 실제 취소는 MyBookingsPage가 한다.
 */
public class CancelQuoteDialog extends JDialog {

    private boolean confirmed;

    /** 취소 확인창을 만든다. 구간별 수수료 표, 결제·수수료·환불 금액, 규정 표를 보여 준다. */
    public CancelQuoteDialog(Window owner, Booking booking, CancellationQuote quote) {
        super(owner, "예약 취소 · " + booking.getBookingCode(), ModalityType.APPLICATION_MODAL);
        CancellationPolicy policy = booking.getItinerary().getOutbound().getCancellationPolicy();

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(left(UiTheme.heading("취소 수수료")));
        content.add(Box.createVerticalStrut(8));
        content.add(left(createFeeTable(quote).getView()));
        content.add(Box.createVerticalStrut(12));
        content.add(left(createAmounts(booking, quote)));
        content.add(Box.createVerticalStrut(22));
        content.add(left(UiTheme.heading(policy.getName())));
        content.add(Box.createVerticalStrut(8));
        content.add(left(createPolicyTable(policy, quote).getView()));

        JButton close = UiTheme.secondaryButton("닫기");
        close.addActionListener(e -> dispose());
        JButton cancelBooking = UiTheme.dangerButton("예약 취소");
        cancelBooking.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(close);
        buttons.add(cancelBooking);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(UiTheme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        root.add(content, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(close);   // Enter는 안전한 쪽(닫기)
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** [예약 취소]를 눌러서 닫혔는지 */
    public boolean isConfirmed() {
        return confirmed;
    }

    /** 구간별 수수료 표 */
    private static ReadOnlyTable createFeeTable(CancellationQuote quote) {
        ReadOnlyTable table = new ReadOnlyTable(new String[]{"구간", "편명", "출발까지", "수수료율", "수수료"}, 2, 3, 4);
        List<Object[]> rows = new ArrayList<>();
        for (CancellationQuote.SegmentFee fee : quote.segmentFees()) {
            rows.add(new Object[]{fee.segment().getDisplayName(), fee.flightNumber(),
                    Formats.remaining(fee.timeBeforeDeparture()), fee.feeRatePercent() + "%",
                    Formats.money(fee.fee())});
        }
        table.setRows(rows);
        table.setColumnWidth(0, 80);
        table.setColumnWidth(2, 120);
        table.setColumnWidth(4, 120);
        return table;
    }

    /** 결제 금액 / 취소 수수료 / 환불 금액 / 환불 방법 */
    private static JComponent createAmounts(Booking booking, CancellationQuote quote) {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        addPair(grid, 0, "결제 금액", Formats.money(quote.totalPaid()), false);
        addPair(grid, 1, "취소 수수료", Formats.money(quote.totalFee()), false);
        addPair(grid, 2, "환불 금액", Formats.money(quote.refundAmount()), true);
        addPair(grid, 3, "환불 방법", booking.getPaymentMethod().getRefundGuide(), false);
        return grid;
    }

    /** 규정 표 + "적용" 칸 (지금 적용되는 줄 강조) */
    private static ReadOnlyTable createPolicyTable(CancellationPolicy policy, CancellationQuote quote) {
        ReadOnlyTable table = new ReadOnlyTable(new String[]{"취소 시점", "취소 수수료", "적용"}, 1);
        List<String[]> base = RefundPolicyDialog.rows(policy);
        String[] applied = appliedSegments(policy, quote);
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < base.size(); i++) {
            rows.add(new Object[]{base.get(i)[0], base.get(i)[1], applied[i]});
        }
        table.setRows(rows);
        for (int i = 0; i < applied.length; i++) {
            if (!applied[i].isEmpty()) {
                table.highlightRow(i);
            }
        }
        table.setColumnWidth(0, 240);
        table.setColumnWidth(1, 120);
        table.setColumnWidth(2, 150);
        return table;
    }

    /**
     * 규정 표의 줄마다 지금 그 줄이 적용되는 구간 이름. 적용되는 구간이 없으면 빈 문자열.
     * 예) 국내선 왕복, 가는 편 1일 3시간 전·오는 편 4일 전 → ["", "가는 편 · 오는 편", ""]
     * (화면과 분리 → 테스트 가능)
     */
    public static String[] appliedSegments(CancellationPolicy policy, CancellationQuote quote) {
        String[] applied = new String[policy.getFeeTable().size()];
        Arrays.fill(applied, "");
        for (CancellationQuote.SegmentFee fee : quote.segmentFees()) {
            int row = RefundPolicyDialog.tierIndex(policy, fee.timeBeforeDeparture());
            String name = fee.segment().getDisplayName();
            applied[row] = applied[row].isEmpty() ? name : applied[row] + " · " + name;
        }
        return applied;
    }

    /** "항목 이름 | 값" 한 줄을 격자에 추가한다. emphasize면 값을 굵게 표시한다. */
    private static void addPair(JPanel grid, int row, String name, String value, boolean emphasize) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 0, 3, 24);
        JLabel nameLabel = UiTheme.muted(name);
        nameLabel.setFont(UiTheme.font(Font.BOLD, 14));
        grid.add(nameLabel, c);
        c.gridx = 1;
        c.weightx = 1.0;
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UiTheme.font(emphasize ? Font.BOLD : Font.PLAIN, emphasize ? 17 : 15));
        valueLabel.setForeground(emphasize ? UiTheme.DANGER : UiTheme.TEXT);
        grid.add(valueLabel, c);
    }

    /** BoxLayout 안에서 왼쪽 정렬 */
    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}

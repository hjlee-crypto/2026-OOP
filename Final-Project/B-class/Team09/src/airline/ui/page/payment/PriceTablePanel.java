package airline.ui.page.payment;

import airline.domain.booking.PriceBreakdown;
import airline.domain.booking.SegmentType;
import airline.domain.passenger.Passenger;
import airline.service.BookingRequest;
import airline.service.BookingService;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * 요금 상세표 + 총 결제 금액 (결제 페이지).
 *
 *   구간     승객           운임      세금     좌석     수하물     합계
 *   가는 편  HONG/GILDONG  60,900   19,200       0   20,000   100,100
 *   ...
 *                                          총 결제 금액   466,700원
 *
 * 금액 계산은 하지 않는다. BookingService.quote(...)가 계산한 값을 표에 옮겨 적기만 한다.
 */
public class PriceTablePanel extends JPanel {

    /** 2번 열(운임)부터 끝까지는 금액이라 오른쪽 정렬 */
    private final ReadOnlyTable table = new ReadOnlyTable(
            new String[]{"구간", "승객", "운임", "세금", "좌석", "수하물", "합계"}, 2, 3, 4, 5, 6);
    private final JLabel totalLabel = UiTheme.title("");

    /** 요금 표와 총액 라벨을 배치하고 열 너비를 정한다. */
    public PriceTablePanel() {
        super(new BorderLayout(0, 12));
        setOpaque(false);
        table.setColumnWidth(0, 70);
        table.setColumnWidth(1, 180);

        JPanel totalRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        totalRow.setOpaque(false);
        JLabel totalTitle = new JLabel("총 결제 금액");
        totalTitle.setFont(UiTheme.font(Font.BOLD, 15));
        totalTitle.setForeground(UiTheme.MUTED);
        totalLabel.setForeground(UiTheme.PRIMARY_DARK);
        totalRow.add(totalTitle);
        totalRow.add(totalLabel);

        add(table.getView(), BorderLayout.CENTER);
        add(totalRow, BorderLayout.SOUTH);
    }

    /**
     * 표를 다시 채우고 총액을 돌려준다.
     * 줄 순서: 가는 편 승객 전원 → 오는 편 승객 전원 (유아도 운임·세금이 있을 수 있어서 포함)
     */
    public long update(BookingService service, BookingRequest request) {
        List<Object[]> rows = new ArrayList<>();
        for (SegmentType segment : request.getItinerary().getSegments()) {
            for (Passenger passenger : request.getPassengers()) {
                PriceBreakdown p = service.quote(request, segment, passenger);
                rows.add(new Object[]{
                        segment.getDisplayName(), passenger.getFullName(),
                        number(p.fare()), number(p.tax()), number(p.seatFee()), number(p.baggageFee()),
                        number(p.total())});
            }
        }
        table.setRows(rows);
        long total = service.quoteTotal(request).total();
        totalLabel.setText(Formats.money(total));
        revalidate();
        return total;
    }

    /** 표 안에서는 "원"을 빼고 숫자만 (열 제목이 금액이라 충분) */
    private static String number(long won) {
        return String.format("%,d", won);
    }
}

package cinema.ui;

import cinema.service.SalesService;
import cinema.ui.design.BarView;
import cinema.ui.design.CardPanel;
import cinema.ui.design.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.Map;

/** 매출 통계 화면: 위쪽 요약 숫자 3개 + 아래쪽 영화별·관객 유형별 막대 */
public class SalesPanel extends JPanel implements Refreshable {

    private final SalesService salesService;

    private final JLabel salesValue = Theme.title("", 30);
    private final JLabel ticketValue = Theme.title("", 30);
    private final JLabel reservationValue = Theme.title("", 30);
    private final JPanel movieRows = Theme.clearPanel(null);
    private final JPanel audienceRows = Theme.clearPanel(null);

    public SalesPanel(SalesService salesService) {
        this.salesService = salesService;

        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel stats = Theme.clearPanel(new GridLayout(1, 3, 16, 0));
        stats.add(statCard("총 매출", salesValue));
        stats.add(statCard("판매 매수", ticketValue));
        stats.add(statCard("예약 건수", reservationValue));
        add(stats, BorderLayout.NORTH);

        JPanel details = Theme.clearPanel(new GridLayout(1, 2, 16, 0));
        details.add(listCard("영화별 매출", movieRows));
        details.add(listCard("관객 유형별 판매", audienceRows));
        add(details, BorderLayout.CENTER);

        refresh();
    }

    private JPanel statCard(String name, JLabel valueLabel) {
        CardPanel card = new CardPanel(new BorderLayout(0, 6));
        card.add(Theme.caption(name), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel listCard(String title, JPanel rows) {
        CardPanel card = new CardPanel(new BorderLayout(0, 16));
        card.add(Theme.title(title, 17), BorderLayout.NORTH);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        JPanel top = Theme.clearPanel(new BorderLayout());
        top.add(rows, BorderLayout.NORTH);   // 행들을 위쪽부터 쌓기
        card.add(top, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        salesValue.setText(String.format("%,d원", salesService.getTotalSales()));
        ticketValue.setText(salesService.getTotalTickets() + "매");
        reservationValue.setText(salesService.getReservationCount() + "건");

        // 영화별: 가장 많이 번 영화를 100%로 놓고 막대 길이 계산
        Map<String, Integer> sales = salesService.getSalesByMovie();
        Map<String, Integer> tickets = salesService.getTicketsByMovie();
        int maxSales = sales.isEmpty() ? 1 : Collections.max(sales.values());
        movieRows.removeAll();
        sales.forEach((title, amount) -> movieRows.add(barRow(title,
                String.format("%d매 · %,d원", tickets.get(title), amount), (double) amount / maxSales)));

        Map<String, Long> audiences = salesService.getTicketsByAudience();
        long maxCount = audiences.isEmpty() ? 1 : Collections.max(audiences.values());
        audienceRows.removeAll();
        audiences.forEach((name, count) -> audienceRows.add(barRow(name, count + "매", (double) count / maxCount)));

        if (sales.isEmpty()) {
            movieRows.add(Theme.caption("아직 판매 내역이 없습니다."));
            audienceRows.add(Theme.caption("아직 판매 내역이 없습니다."));
        }
        revalidate();
        repaint();
    }

    /**  이름 ········· 값
     *   ████████░░░░░░        */
    private JPanel barRow(String name, String value, double ratio) {
        JPanel row = Theme.clearPanel(new BorderLayout(0, 8));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel labels = Theme.clearPanel(new BorderLayout());
        labels.add(Theme.text(name, 14), BorderLayout.WEST);
        labels.add(Theme.caption(value), BorderLayout.EAST);
        row.add(labels, BorderLayout.NORTH);
        row.add(new BarView(ratio), BorderLayout.CENTER);
        row.add(Box.createVerticalStrut(14), BorderLayout.SOUTH);
        return row;
    }
}

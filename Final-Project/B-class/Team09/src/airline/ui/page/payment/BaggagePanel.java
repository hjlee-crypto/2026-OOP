package airline.ui.page.payment;

import airline.domain.booking.Itinerary;
import airline.domain.booking.SegmentType;
import airline.domain.passenger.Passenger;
import airline.policy.BaggagePolicy;
import airline.ui.BookingSession;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * 추가 수하물 선택표. 행 = 좌석을 쓰는 승객(유아 제외), 열 = 구간(가는 편, 오는 편).
 *
 *                 가는 편 · 무료 20kg      오는 편 · 무료 20kg
 *   HONG/GILDONG  [추가 없음      ▼]      [+10kg · 20,000원 ▼]
 *   HONG/JIHO     [추가 없음      ▼]      [추가 없음      ▼]
 *
 * 선택이 바뀌면 바로 세션(BookingSession.setExtraBaggage)에 저장하고,
 * 생성자로 받은 onChange를 호출해서 PaymentPage가 요금을 다시 계산하게 한다.
 * 수하물 요금·최대 수량은 각 구간 항공권의 BaggagePolicy(국내선/국제선)가 정한다.
 */
public class BaggagePanel extends JPanel {

    private final Runnable onChange;

    /** 콤보박스 한 칸의 선택지: 몇 단위를 사고 화면에 어떻게 보일지 */
    record Option(int units, String label) {
        @Override
        public String toString() {      // JComboBox는 toString()을 화면에 보여준다
            return label;
        }
    }

    /** 수하물이 바뀌었을 때 호출할 동작을 받아 빈 패널을 만든다. 내용은 rebuild()에서 채운다. */
    public BaggagePanel(Runnable onChange) {
        super(new GridBagLayout());
        this.onChange = onChange;
        setOpaque(false);
    }

    /** 세션의 여정·승객·저장된 수하물 값으로 표를 다시 만든다 (PaymentPage.onShow에서 호출). */
    public void rebuild(BookingSession session) {
        removeAll();
        Itinerary itinerary = session.requireItinerary();
        List<SegmentType> segments = itinerary.getSegments();
        List<Passenger> passengers = session.getSeatedPassengers();   // 유아는 수하물 구매 불가 → 제외

        // 첫 줄: 구간 제목 (예: "가는 편 · 무료 20kg")
        for (int col = 0; col < segments.size(); col++) {
            SegmentType segment = segments.get(col);
            BaggagePolicy policy = itinerary.getFlight(segment).getBaggagePolicy();
            JLabel header = new JLabel(segment.getDisplayName() + " · 무료 "
                    + policy.getFreeAllowance(itinerary.getCabin()));
            header.setFont(UiTheme.font(Font.BOLD, 13));
            header.setForeground(UiTheme.MUTED);
            add(header, cell(col + 1, 0, 0));
        }

        // 승객마다 한 줄: 이름 + 구간별 콤보박스
        for (int row = 0; row < passengers.size(); row++) {
            Passenger passenger = passengers.get(row);
            JLabel name = new JLabel(passenger.getFullName());
            name.setFont(UiTheme.font(Font.PLAIN, 14));
            add(name, cell(0, row + 1, 0));

            for (int col = 0; col < segments.size(); col++) {
                SegmentType segment = segments.get(col);
                BaggagePolicy policy = itinerary.getFlight(segment).getBaggagePolicy();
                JComboBox<Option> box = new JComboBox<>(options(policy).toArray(new Option[0]));
                box.setPreferredSize(new Dimension(220, 32));
                // 리스너보다 먼저 저장된 값을 선택해 둔다 (그래야 다시 그릴 때 onChange가 불리지 않는다)
                box.setSelectedIndex(session.getExtraBaggage(segment, passenger));
                box.addActionListener(e -> {
                    Option chosen = (Option) box.getSelectedItem();
                    session.setExtraBaggage(segment, passenger, chosen.units());
                    onChange.run();
                });
                add(box, cell(col + 1, row + 1, 0));
            }
        }

        // 맨 오른쪽 빈 열이 남는 가로 공간을 차지해서 표가 왼쪽에 붙게 한다
        add(new JLabel(), cell(segments.size() + 1, 0, 1.0));
        revalidate();
        repaint();
    }

    /** 0단위(추가 없음)부터 최대 단위까지의 선택지. 예) "+10kg · 20,000원", "+10kg × 2 · 40,000원" */
    static List<Option> options(BaggagePolicy policy) {
        List<Option> list = new ArrayList<>();
        list.add(new Option(0, "추가 없음"));
        for (int units = 1; units <= policy.getMaxExtraUnits(); units++) {
            String amount = units == 1 ? "" : " × " + units;
            list.add(new Option(units, "+" + policy.getExtraUnitName() + amount + " · "
                    + Formats.money(policy.calculateExtraFee(units))));
        }
        return list;
    }

    /** GridBagLayout 칸 위치와 가로 늘림 비율을 지정한다. */
    private static GridBagConstraints cell(int x, int y, double weightX) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.weightx = weightX;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 24);
        return c;
    }
}

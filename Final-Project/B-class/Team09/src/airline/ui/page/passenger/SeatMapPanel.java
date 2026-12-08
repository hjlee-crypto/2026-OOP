package airline.ui.page.passenger;

import airline.domain.flight.AircraftType;
import airline.domain.flight.Flight;
import airline.domain.passenger.Passenger;
import airline.domain.seat.CabinClass;
import airline.domain.seat.Seat;
import airline.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * [B 담당] 항공기 한 대의 좌석 배치도 (범례 + 좌석 버튼 격자).
 *
 *   [선택 가능] [선택됨] [유료 좌석] [예약됨] [다른 등급]   ← 범례
 *        A  B  C     D  E  F
 *    1  [ ][ ][ ]   [ ][ ][ ]
 *    2  ...                         가운데 열은 통로
 *
 * 설계 개선
 *   초기 설계 버전: SeatPage(473줄) 안에서 배치도 그리기, 승객 선택, 좌석 배정, 요약 표시를 모두 처리했다.
 *   최종 버전: "배치도를 그리고 좌석 상태를 색으로 표시하는 일"만 이 클래스로 분리했다 (단일 책임 원칙).
 *             좌석을 눌렀을 때 무엇을 할지는 SeatPage가 콜백(onSeatClick)으로 넘겨준다.
 */
class SeatMapPanel extends JPanel {

    /** 이 배치도의 좌석 버튼들 */
    private final List<SeatButton> seatButtons = new ArrayList<>();

    /**
     * 항공기 기종의 행·열 구성대로 좌석 버튼을 배치한다.
     * @param flight      좌석 목록을 가진 항공권
     * @param onSeatClick 좌석 버튼을 누르면 호출할 동작 (눌린 좌석을 넘겨받는다)
     */
    SeatMapPanel(Flight flight, Consumer<Seat> onSeatClick) {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        add(createLegend(), BorderLayout.NORTH);
        add(createGrid(flight, onSeatClick), BorderLayout.CENTER);
    }

    /**
     * 모든 좌석 버튼의 색을 현재 상태로 다시 칠한다.
     * @param cabin        이번 예약의 좌석 등급
     * @param occupantOf   좌석 → 이번 예약에서 그 좌석을 고른 승객 (없으면 null)
     * @param active       지금 좌석을 고르는 승객
     */
    void refresh(CabinClass cabin, Function<Seat, Passenger> occupantOf, Passenger active) {
        for (SeatButton button : seatButtons) {
            Passenger occupant = occupantOf.apply(button.getSeat());
            button.updateAppearance(cabin, occupant, occupant != null && occupant.equals(active));
        }
    }

    /** 좌석 색의 의미를 알려 주는 범례 줄을 만든다. */
    private static JPanel createLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        legend.setOpaque(false);
        legend.add(legendChip("선택 가능", Color.WHITE, UiTheme.BORDER, UiTheme.TEXT));
        legend.add(legendChip("선택됨", UiTheme.PRIMARY, UiTheme.PRIMARY, Color.WHITE));
        legend.add(legendChip("유료 좌석", UiTheme.SEAT_EXIT, UiTheme.WARNING, UiTheme.TEXT));
        legend.add(legendChip("예약됨", UiTheme.SEAT_TAKEN, UiTheme.SEAT_TAKEN, UiTheme.MUTED));
        legend.add(legendChip("다른 등급", UiTheme.SEAT_OTHER_CABIN, UiTheme.BORDER, UiTheme.MUTED));
        return legend;
    }

    /** 범례 칸 하나 (색 상자 안에 글자) */
    private static JComponent legendChip(String text, Color background, Color border, Color foreground) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.font(Font.BOLD, 12));
        label.setOpaque(true);
        label.setBackground(background);
        label.setForeground(foreground);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        return label;
    }

    /**
     * 좌석 격자를 만든다.
     * 열: A B C [통로] D E F (AircraftType.ALL_COLUMNS), 행: 1 ~ 기종의 전체 행 수.
     * 비즈니스석(2-2 배치)처럼 좌석이 없는 칸은 빈 공간으로 채운다.
     */
    private JPanel createGrid(Flight flight, Consumer<Seat> onSeatClick) {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(UiTheme.CARD);
        grid.setBorder(UiTheme.cardBorder());

        Map<String, Seat> seatByCode = new HashMap<>();
        for (Seat seat : flight.getSeats()) {
            seatByCode.put(seat.getCode(), seat);
        }

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);

        // 0행: 열 이름 (A B C   D E F)
        char[] columns = AircraftType.ALL_COLUMNS;
        c.gridy = 0;
        c.gridx = 0;
        grid.add(new JLabel(""), c);
        for (int col = 0; col < columns.length; col++) {
            c.gridx = gridColumn(col);
            grid.add(headerLabel(String.valueOf(columns[col]), SwingConstants.CENTER), c);
        }

        // 1행부터: 행 번호 + 좌석 버튼
        int totalRows = flight.getAircraft().getTotalRows();
        for (int row = 1; row <= totalRows; row++) {
            c.gridy = row;
            c.gridx = 0;
            JLabel rowLabel = headerLabel(String.valueOf(row), SwingConstants.RIGHT);
            rowLabel.setPreferredSize(new Dimension(26, 30));
            grid.add(rowLabel, c);

            c.gridx = 4;   // 가운데 통로
            grid.add(Box.createHorizontalStrut(20), c);

            for (int col = 0; col < columns.length; col++) {
                c.gridx = gridColumn(col);
                Seat seat = seatByCode.get(row + String.valueOf(columns[col]));
                if (seat == null) {
                    grid.add(Box.createHorizontalStrut(46), c);
                    continue;
                }
                SeatButton button = new SeatButton(seat);
                button.addActionListener(e -> onSeatClick.accept(seat));
                seatButtons.add(button);
                grid.add(button, c);
            }
        }
        return grid;
    }

    /** 좌석 열 번호(0~5)를 격자 칸 번호로 바꾼다. 0칸은 행 번호, 4칸은 통로이므로 건너뛴다. */
    private static int gridColumn(int seatColumn) {
        return seatColumn < 3 ? seatColumn + 1 : seatColumn + 2;
    }

    /** 열 이름·행 번호용 회색 굵은 글자 */
    private static JLabel headerLabel(String text, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(UiTheme.font(Font.BOLD, 12));
        label.setForeground(UiTheme.MUTED);
        return label;
    }
}

package cinema.ui;

import cinema.exception.CinemaException;
import cinema.model.Reservation;
import cinema.model.Screening;
import cinema.model.SeatMap;
import cinema.model.Ticket;
import cinema.model.seat.Seat;
import cinema.policy.AudienceType;
import cinema.service.CinemaService;
import cinema.service.ReservationService;
import cinema.ui.design.CardPanel;
import cinema.ui.design.RoundButton;
import cinema.ui.design.ScreenView;
import cinema.ui.design.Stepper;
import cinema.ui.design.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 예매 화면:  [상영 시간표]  [좌석 배치도]  [예매 정보·요금]
 * 화면은 입력을 받고 결과를 보여주기만 하고, 규칙 검사와 요금 계산은 ReservationService가 한다.
 */
public class ReservationPanel extends JPanel implements Refreshable {

    private static final int MAX_SEATS = 8;
    private static final Map<String, Color> SEAT_COLORS = Map.of(
            "일반석", Theme.SEAT_NORMAL,
            "프리미엄석", Theme.SEAT_PREMIUM,
            "커플석", Theme.SEAT_COUPLE,
            "VIP석", Theme.SEAT_VIP);

    private final CinemaService cinemaService;
    private final ReservationService reservationService;

    private final JPanel screeningList = Theme.clearPanel(null);
    private final JPanel seatGrid = Theme.clearPanel(new GridLayout(SeatMap.ROWS, SeatMap.COLS, 6, 6));
    private final JLabel movieTitleLabel = Theme.title("", 22);
    private final JLabel movieInfoLabel = Theme.caption("");
    private final JLabel seatsLabel = Theme.text("", 14);
    private final List<AudienceType> audienceTypes;                     // Main에서 받은 관객 유형 목록
    private final Map<AudienceType, Stepper> steppers = new LinkedHashMap<>();   // 유형별 인원 조절기
    private final JPanel breakdownList = Theme.clearPanel(null);
    private final JLabel hintLabel = Theme.caption("");
    private final JLabel totalLabel = Theme.title("0원", 28);
    private final RoundButton reserveButton = RoundButton.primary("예매하기");

    private final List<Seat> selectedSeats = new ArrayList<>();   // 클릭한 순서대로 저장
    private Screening currentScreening;

    /**
     * 관객 유형 목록은 밖(Main)에서 받는다.
     * 이 화면은 Adult, Youth 같은 구체적인 클래스를 모르고, 받은 목록만큼 인원 조절기를 만든다.
     * 그래서 새 관객 유형이 생겨도 이 화면은 고칠 필요가 없다. (OCP)
     */
    public ReservationPanel(CinemaService cinemaService, ReservationService reservationService,
                            List<AudienceType> audienceTypes) {
        this.cinemaService = cinemaService;
        this.reservationService = reservationService;
        this.audienceTypes = new ArrayList<>(audienceTypes);

        setOpaque(false);
        setLayout(new BorderLayout(16, 0));
        add(createScreeningCard(), BorderLayout.WEST);
        add(createSeatCard(), BorderLayout.CENTER);
        add(createSummaryCard(), BorderLayout.EAST);

        refresh();
    }

    // ===================== 왼쪽: 상영 시간표 =====================

    private JPanel createScreeningCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 14));
        card.setPreferredSize(new Dimension(240, 0));
        card.add(Theme.title("상영 시간표", 17), BorderLayout.NORTH);
        screeningList.setLayout(new BoxLayout(screeningList, BoxLayout.Y_AXIS));
        card.add(Theme.scroll(screeningList), BorderLayout.CENTER);
        return card;
    }

    private void drawScreeningList() {
        screeningList.removeAll();
        for (Screening screening : cinemaService.getScreenings()) {
            screeningList.add(new ScreeningItem(screening));
            screeningList.add(Box.createVerticalStrut(8));
        }
        screeningList.revalidate();
        screeningList.repaint();
    }

    /** 시간표의 회차 한 칸. 선택된 회차는 파란색으로 표시된다. */
    private class ScreeningItem extends JPanel {

        private final Color background;

        ScreeningItem(Screening screening) {
            boolean selected = screening == currentScreening;
            background = selected ? Theme.ACCENT : Theme.BACKGROUND;
            Color main = selected ? Color.WHITE : Theme.TEXT;
            Color sub = selected ? new Color(255, 255, 255, 190) : Theme.SUBTEXT;

            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            add(label(screening.getStartTime() + "   " + screening.getScreenType()
                    + "  · " + screening.getHallName(), Font.BOLD, 16, main));
            add(Box.createVerticalStrut(2));
            add(label(screening.getMovie().getTitle(), Font.PLAIN, 13, main));
            add(label("잔여 " + screening.getSeatMap().countAvailable() + "석 · "
                    + screening.getMovie().getAgeLabel(), Font.PLAIN, 12, sub));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectScreening(screening);
                }
            });
        }

        private JLabel label(String text, int style, int size, Color color) {
            JLabel label = new JLabel(text);
            label.setFont(Theme.font(style, size));
            label.setForeground(color);
            return label;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
        }
    }

    private void selectScreening(Screening screening) {
        currentScreening = screening;
        selectedSeats.clear();
        drawAll();
    }

    // ===================== 가운데: 좌석 배치도 =====================

    private JPanel createSeatCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));

        JPanel heading = Theme.clearPanel(null);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(movieTitleLabel);
        heading.add(Box.createVerticalStrut(4));
        heading.add(movieInfoLabel);
        card.add(heading, BorderLayout.NORTH);

        // 스크린 + 좌석을 한 덩어리로 묶고, GridBagLayout으로 카드 정가운데에 놓는다.
        JPanel theater = Theme.clearPanel(new BorderLayout(0, 10));
        ScreenView screen = new ScreenView();
        screen.setPreferredSize(new Dimension(10, 48));   // 너비는 좌석 영역에 맞춰짐
        theater.add(screen, BorderLayout.NORTH);
        theater.add(seatGrid, BorderLayout.CENTER);
        JPanel center = Theme.clearPanel(new GridBagLayout());
        center.add(theater);
        card.add(center, BorderLayout.CENTER);

        JPanel legend = Theme.clearPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        legend.add(legend("일반석 12,000", Theme.SEAT_NORMAL));
        legend.add(legend("프리미엄석 15,000", Theme.SEAT_PREMIUM));
        legend.add(legend("커플석 14,000", Theme.SEAT_COUPLE));
        legend.add(legend("VIP석 20,000", Theme.SEAT_VIP));
        legend.add(legend("선택", Theme.ACCENT));
        legend.add(legend("예약됨", Theme.SEAT_RESERVED));
        card.add(legend, BorderLayout.SOUTH);
        return card;
    }

    private void drawSeats() {
        seatGrid.removeAll();
        if (currentScreening != null) {
            SeatMap seatMap = currentScreening.getSeatMap();
            for (int r = 0; r < SeatMap.ROWS; r++) {
                for (int c = 0; c < SeatMap.COLS; c++) {
                    seatGrid.add(createSeatButton(seatMap.getSeat(r, c)));
                }
            }
        }
        seatGrid.revalidate();
        seatGrid.repaint();
    }

    private RoundButton createSeatButton(Seat seat) {
        Color color = SEAT_COLORS.getOrDefault(seat.getTypeName(), Theme.SEAT_NORMAL);
        RoundButton button = new RoundButton(seat.getCode(), color, Theme.TEXT, 12);
        button.setFont(Theme.font(Font.PLAIN, 11));
        button.setPreferredSize(new Dimension(48, 36));
        button.setFadeWhenDisabled(false);
        button.setToolTipText(String.format("%s %,d원", seat.getTypeName(), seat.getBasePrice()));

        if (seat.isReserved()) {
            button.setColors(Theme.SEAT_RESERVED, Color.WHITE);
            button.setEnabled(false);
            button.setCursor(Cursor.getDefaultCursor());
        } else if (selectedSeats.contains(seat)) {
            button.setColors(Theme.ACCENT, Color.WHITE);
        }
        button.addActionListener(e -> toggleSeat(seat));
        return button;
    }

    /** 좌석을 누르면 선택/선택 해제 */
    private void toggleSeat(Seat seat) {
        if (selectedSeats.contains(seat)) {
            selectedSeats.remove(seat);
        } else if (selectedSeats.size() >= MAX_SEATS) {
            Theme.showMessage(this, "한 번에 최대 " + MAX_SEATS + "석까지 선택할 수 있습니다.");
            return;
        } else {
            selectedSeats.add(seat);
        }
        drawSeats();
        updateSummary();
    }

    // ===================== 오른쪽: 예매 정보·요금 =====================

    private JPanel createSummaryCard() {
        CardPanel card = new CardPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(320, 0));

        JPanel box = Theme.clearPanel(null);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        box.add(left(Theme.title("예매 정보", 17)));
        box.add(Box.createVerticalStrut(10));
        box.add(left(seatsLabel));
        box.add(Box.createVerticalStrut(18));

        box.add(left(Theme.caption("인원 · 좌석 선택 순서대로 배정")));
        box.add(Box.createVerticalStrut(6));
        // 관객 유형마다 인원 조절기를 하나씩 만든다.
        for (AudienceType type : audienceTypes) {
            Stepper stepper = new Stepper(0, MAX_SEATS);
            stepper.setOnChange(this::updateSummary);   // 인원이 바뀌면 바로 요금 다시 계산
            steppers.put(type, stepper);
            box.add(left(stepperRow(type.getName(), type.getDescription(), stepper)));
            box.add(Box.createVerticalStrut(8));
        }
        box.add(Box.createVerticalStrut(8));
        box.add(left(divider()));
        box.add(Box.createVerticalStrut(16));

        box.add(left(Theme.caption("요금 상세")));
        box.add(Box.createVerticalStrut(8));
        breakdownList.setLayout(new BoxLayout(breakdownList, BoxLayout.Y_AXIS));
        box.add(left(breakdownList));

        box.add(Box.createVerticalGlue());
        box.add(left(hintLabel));
        box.add(Box.createVerticalStrut(10));
        box.add(left(Theme.caption("총 결제 금액")));
        box.add(left(totalLabel));
        box.add(Box.createVerticalStrut(14));

        RoundButton clearButton = RoundButton.secondary("선택 초기화");
        reserveButton.addActionListener(e -> reserve());
        clearButton.addActionListener(e -> clearSelection());
        JPanel buttons = Theme.clearPanel(new GridLayout(2, 1, 0, 8));
        buttons.add(reserveButton);
        buttons.add(clearButton);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        box.add(left(buttons));

        card.add(box, BorderLayout.CENTER);
        return card;
    }

    private JPanel stepperRow(String name, String note, Stepper stepper) {
        JPanel row = Theme.clearPanel(new BorderLayout());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        JPanel labels = Theme.clearPanel(null);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.add(Theme.text(name, 14));
        if (!note.isEmpty()) {
            labels.add(Theme.caption(note));
        }
        row.add(labels, BorderLayout.WEST);
        row.add(stepper, BorderLayout.EAST);
        return row;
    }

    /**
     * 좌석·인원이 바뀔 때마다 요금을 다시 계산해 보여준다.
     * 조건이 맞지 않으면 서비스가 던진 예외 메시지를 안내 문구로 보여준다.
     */
    // [검토] 호출되는 곳: 좌석 클릭(toggleSeat), 인원 +/− (stepper.setOnChange), 회차 변경·새로고침(drawAll)
    //        계산은 직접 안 하고 reservationService.createTickets()에 맡김 → 화면은 결과만 그림
    private void updateSummary() {
        if (selectedSeats.isEmpty()) {
            seatsLabel.setText("좌석을 선택하세요");
        } else {
            List<String> codes = new ArrayList<>();
            selectedSeats.forEach(seat -> codes.add(seat.getCode()));
            seatsLabel.setText(String.join(", ", codes) + "  (" + selectedSeats.size() + "석)");
        }

        if (currentScreening == null || selectedSeats.isEmpty()) {
            showSummaryError("");
            return;
        }
        try {
            List<Ticket> tickets = reservationService.createTickets(
                    currentScreening, selectedSeats, buildAudiences());
            breakdownList.removeAll();
            int total = 0;
            for (Ticket ticket : tickets) {
                String explain = reservationService.explainPrice(
                        currentScreening, ticket.getSeat(), ticket.getAudience());
                breakdownList.add(ticketRow(ticket, explain));
                total += ticket.getPrice();
            }
            breakdownList.revalidate();
            breakdownList.repaint();
            totalLabel.setText(String.format("%,d원", total));
            hintLabel.setText("");
            reserveButton.setEnabled(true);
        } catch (CinemaException ex) {
            // [검토] 좌석 수≠인원 수, 청소년+19세 영화 같은 규칙 위반은 서비스가 예외로 알려줌 → 빨간 안내 문구 + 예매 버튼 비활성화
            showSummaryError(ex.getMessage());
        }
    }

    /**  E5 프리미엄석 · 성인          20,000원
     *   15,000 + IMAX 5,000 → 성인 (계산 과정)   */
    private JPanel ticketRow(Ticket ticket, String explain) {
        JPanel row = Theme.clearPanel(new BorderLayout(0, 2));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel top = Theme.clearPanel(new BorderLayout());
        top.add(Theme.text(ticket.getSeat().getCode() + " " + ticket.getSeat().getTypeName()
                + " · " + ticket.getAudience().getName(), 13), BorderLayout.WEST);
        top.add(Theme.title(String.format("%,d원", ticket.getPrice()), 13), BorderLayout.EAST);
        row.add(top, BorderLayout.NORTH);

        // "E5 프리미엄석 15,000 + IMAX ..." 에서 앞의 좌석 코드 부분을 빼고 계산식만 표시
        String formula = explain.substring(explain.indexOf(' ') + 1);
        row.add(Theme.caption(formula), BorderLayout.SOUTH);
        return row;
    }

    private void showSummaryError(String message) {
        breakdownList.removeAll();
        breakdownList.revalidate();
        breakdownList.repaint();
        totalLabel.setText("0원");
        hintLabel.setForeground(Theme.DANGER);
        hintLabel.setText(message.isEmpty() ? "" : "<html><body style='width:240px'>" + message + "</body></html>");
        reserveButton.setEnabled(false);
    }

    // [검토] '예매하기' 버튼을 누르면 호출 → ReservationService.reserve()로 넘김, 성공하면 영수증 창
    private void reserve() {
        try {
            Reservation reservation = reservationService.reserve(
                    currentScreening, selectedSeats, buildAudiences());

            JTextArea receipt = new JTextArea(reservation.toReceipt());
            receipt.setEditable(false);
            receipt.setOpaque(false);
            receipt.setFont(Theme.font(Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, receipt, "예매 완료", JOptionPane.INFORMATION_MESSAGE);

            selectedSeats.clear();
            steppers.values().forEach(stepper -> stepper.setValue(0));
            refresh();
        } catch (CinemaException ex) {
            Theme.showMessage(this, ex.getMessage());
        }
    }

    /**
     * 입력한 인원 수만큼 관객 유형을 목록에 담는다. (예: 성인 2, 청소년 1 → [성인, 성인, 청소년])
     * 리스트 타입은 AudienceType(인터페이스)이지만 실제로는 Adult, Youth 등이 섞여 들어간다.
     */
    // [검토] audienceTypes는 Main에서 받은 목록 → 대학생처럼 새 유형을 추가해도 이 메소드는 안 바뀜 (설계 개선 ②)
    private List<AudienceType> buildAudiences() {
        List<AudienceType> audiences = new ArrayList<>();
        for (AudienceType type : audienceTypes) {
            int count = steppers.get(type).getValue();
            for (int i = 0; i < count; i++) {
                audiences.add(type);
            }
        }
        return audiences;
    }

    // ===================== 새로고침 =====================

    @Override
    public void refresh() {
        List<Screening> screenings = cinemaService.getScreenings();
        if (currentScreening == null || !screenings.contains(currentScreening)) {
            currentScreening = screenings.isEmpty() ? null : screenings.get(0);
        }
        selectedSeats.removeIf(Seat::isReserved);   // 그 사이 예약된 좌석은 선택에서 제외
        drawAll();
    }

    private void drawAll() {
        drawScreeningList();
        drawSeats();
        if (currentScreening != null) {
            movieTitleLabel.setText(currentScreening.getMovie().getTitle());
            movieInfoLabel.setText(String.format("%s  ·  %s  ·  %s  ·  %s 관람가  ·  %d분  ·  잔여 %d석",
                    currentScreening.getStartTime(), currentScreening.getScreenType(), currentScreening.getHallName(),
                    currentScreening.getMovie().getAgeLabel(), currentScreening.getMovie().getRunningTime(),
                    currentScreening.getSeatMap().countAvailable()));
        }
        updateSummary();
    }

    private void clearSelection() {
        selectedSeats.clear();
        drawSeats();
        updateSummary();
    }

    // ===================== 작은 도우미 메소드 =====================

    /** BoxLayout에서 왼쪽 정렬 */
    private static <T extends JComponent> T left(T component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    private static JComponent divider() {
        JPanel line = new JPanel();
        line.setBackground(Theme.LINE);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(10, 1));
        return line;
    }

    /** 범례: 둥근 색 사각형 + 글자 */
    private static JLabel legend(String text, Color color) {
        JLabel label = Theme.caption(text);
        label.setIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(x, y, 14, 14, 5, 5);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 14;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        });
        label.setIconTextGap(6);
        return label;
    }
}

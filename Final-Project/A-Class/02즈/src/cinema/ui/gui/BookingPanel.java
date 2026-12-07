package cinema.ui.gui;

import cinema.exception.CinemaException;
import cinema.model.CustomerType;
import cinema.model.Movie;
import cinema.model.Reservation;
import cinema.model.Seat;
import cinema.model.Showtime;
import cinema.pricing.PriceResult;
import cinema.service.SeatRequest;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 좌석 선택/결제 화면.
 * 순서: 관람 인원(성인·청소년·어린이·경로) 선택 → 같은 수만큼 좌석 선택 → 실시간 요금 확인 → 결제.
 * 요금 계산과 예약 확정은 ReservationService 에 맡기고, 이 화면은 선택 상태와 표시만 관리한다.
 */
final class BookingPanel extends JPanel implements SeatMapPanel.Listener {
    private static final int MAX_PEOPLE = 8;

    private final AppRoot app;
    private final Showtime showtime;
    private final Movie movie;
    private final SeatMapPanel map;
    private final Map<CustomerType, CounterField> counters = new EnumMap<>(CustomerType.class);
    private final Set<String> selected = new LinkedHashSet<>();

    private final JLabel seatLines = new JLabel();
    private final JLabel totalLabel = Theme.label(Fmt.won(0), Font.BOLD, 24, Theme.TEXT);
    private final JLabel statusLabel = new JLabel();
    private final RoundedButton payButton = new RoundedButton("결제하기", RoundedButton.Kind.PRIMARY).pad(20, 13);

    BookingPanel(AppRoot app, Showtime showtime) {
        super(new BorderLayout(20, 12));
        this.app = app;
        this.showtime = showtime;
        this.movie = showtime.getMovie();
        this.map = new SeatMapPanel(showtime, this);
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 28, 22, 28));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMapCard(), BorderLayout.CENTER);
        add(buildSidebar(), BorderLayout.EAST);

        counters.get(CustomerType.ADULT).setValue(1);
        refresh();
        payButton.addActionListener(e -> pay());
    }

    // ---------- 화면 구성 ----------

    private JComponent buildHeader() {
        JPanel head = new JPanel(new BorderLayout(14, 0));
        head.setOpaque(false);
        RoundedButton back = new RoundedButton("← 상영 시간표", RoundedButton.Kind.GHOST).pad(8, 6);
        back.addActionListener(e -> app.showMovie(movie));
        head.add(back, BorderLayout.WEST);
        head.add(Theme.label(movie.getTitle() + "   ·   " + showtime.getScreen().getName() + "   ·   "
                + Fmt.dateTime(showtime.getStartTime()), Font.BOLD, 18, Theme.TEXT), BorderLayout.CENTER);
        return head;
    }

    private JComponent buildMapCard() {
        Card card = new Card(Theme.PANEL, 20);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(map);
        JScrollPane sp = Theme.scroll(holder);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildSidebar() {
        Card side = new Card(Theme.PANEL, 20);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        side.setPreferredSize(new Dimension(340, 10));

        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        top.add(new PosterView(movie, true, 76, 110), BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(left(Theme.label(movie.getTitle(), Font.BOLD, 17, Theme.TEXT)));
        info.add(Box.createVerticalStrut(4));
        info.add(left(Theme.label(movie.getRating().getLabel() + " · " + movie.getRunningMinutes() + "분",
                Font.PLAIN, 12, Theme.DIM)));
        info.add(left(Theme.label(showtime.getScreen().getName() + " (" + showtime.getScreen().getTypeName() + ")",
                Font.PLAIN, 12, Theme.DIM)));
        info.add(left(Theme.label(Fmt.time(showtime.getStartTime()) + " ~ " + Fmt.time(showtime.getEndTime()),
                Font.PLAIN, 12, Theme.DIM)));
        top.add(info, BorderLayout.CENTER);
        side.add(top);
        side.add(Box.createVerticalStrut(16));

        side.add(left(Theme.label("관람 인원", Font.BOLD, 15, Theme.TEXT)));
        side.add(Box.createVerticalStrut(6));
        for (CustomerType type : CustomerType.values()) {
            side.add(counterRow(type));
        }
        side.add(Box.createVerticalStrut(14));

        side.add(left(Theme.label("선택 좌석", Font.BOLD, 15, Theme.TEXT)));
        side.add(Box.createVerticalStrut(6));
        seatLines.setFont(Theme.font(Font.PLAIN, 14));
        seatLines.setForeground(Theme.TEXT);
        seatLines.setAlignmentX(Component.LEFT_ALIGNMENT);
        seatLines.setVerticalAlignment(SwingConstants.TOP);
        side.add(seatLines);
        side.add(Box.createVerticalGlue());

        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.setAlignmentX(Component.LEFT_ALIGNMENT);
        total.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        total.add(Theme.label("총 결제금액", Font.PLAIN, 14, Theme.DIM), BorderLayout.WEST);
        total.add(totalLabel, BorderLayout.EAST);
        side.add(total);
        side.add(Box.createVerticalStrut(8));

        statusLabel.setFont(Theme.font(Font.PLAIN, 13));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(statusLabel);
        side.add(Box.createVerticalStrut(10));
        side.add(Theme.fill(payButton));
        return side;
    }

    private JComponent counterRow(CustomerType type) {
        CounterField counter = new CounterField();
        boolean allowed = movie.getRating().isAllowed(type.getRepresentativeAge());
        counter.setLocked(!allowed);
        counter.setOnChange(this::refresh);
        counters.put(type, counter);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        String hint = allowed ? type.getAgeHint() : "관람 불가";
        JLabel name = new JLabel("<html><span style='color:#eceff1'>" + type.getLabel()
                + "</span> <span style='color:#90a4ae;font-size:10px'>" + hint + "</span></html>");
        name.setFont(Theme.font(Font.BOLD, 14));
        row.add(name, BorderLayout.WEST);
        row.add(counter, BorderLayout.EAST);
        return row;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // ---------- 선택 상태 ----------

    private int totalPeople() {
        int sum = 0;
        for (CounterField c : counters.values()) {
            sum += c.getValue();
        }
        return sum;
    }

    /** 인원 수만큼 (성인 → 청소년 → 어린이 → 경로 순으로) 유형 목록을 펼친다. 선택한 좌석에 순서대로 배정된다. */
    private List<CustomerType> slots() {
        List<CustomerType> slots = new ArrayList<>();
        for (Map.Entry<CustomerType, CounterField> e : counters.entrySet()) {
            for (int i = 0; i < e.getValue().getValue(); i++) {
                slots.add(e.getKey());
            }
        }
        return slots;
    }

    @Override
    public void onSeatClicked(Seat seat) {
        String code = seat.getCode();
        if (seat.isReserved()) {
            warn("이미 예매된 좌석입니다.");
            return;
        }
        if (selected.remove(code)) {
            refresh();
            return;
        }
        int total = totalPeople();
        if (total == 0) {
            warn("먼저 관람 인원을 선택해 주세요.");
            return;
        }
        if (selected.size() >= total) {
            warn("선택한 인원(" + total + "명)만큼만 고를 수 있어요. 인원을 늘려 주세요.");
            return;
        }
        selected.add(code);
        refresh();
    }

    private void warn(String message) {
        setStatus(message, Theme.ERROR);
    }

    private void setStatus(String message, Color color) {
        statusLabel.setForeground(color);
        statusLabel.setText("<html><div style='width:290px'>" + message + "</div></html>");
    }

    private void refresh() {
        int total = totalPeople();
        if (selected.size() > total) {
            List<String> keep = new ArrayList<>(selected).subList(0, total);
            selected.clear();
            selected.addAll(keep);
        }
        for (CounterField c : counters.values()) {
            c.setPlusAllowed(total < MAX_PEOPLE);
        }
        map.setSelected(selected);

        List<CustomerType> slots = slots();
        StringBuilder html = new StringBuilder("<html><table width='290' cellspacing='0' cellpadding='3'>");
        int sum = 0;
        int i = 0;
        for (String code : selected) {
            CustomerType type = slots.get(i++);
            Seat seat = showtime.getSeat(code);
            PriceResult price = app.reservations().quote(showtime, code, type);
            sum += price.finalPrice();
            html.append("<tr><td>").append(seat.getDisplayCode())
                    .append(" <font color='#90a4ae'>").append(seat.getTypeName()).append(" · ")
                    .append(type.getLabel()).append("</font></td><td align='right'>")
                    .append(Fmt.won(price.finalPrice())).append("</td></tr>");
        }
        html.append("</table></html>");
        seatLines.setText(selected.isEmpty()
                ? "<html><font color='#90a4ae'>좌석을 선택해 주세요.</font></html>" : html.toString());
        totalLabel.setText(Fmt.won(sum));

        boolean ready = total > 0 && selected.size() == total;
        payButton.setEnabled(ready);
        if (total == 0) {
            setStatus("관람 인원을 선택해 주세요.", Theme.DIM);
        } else if (!ready) {
            setStatus((total - selected.size()) + "석을 더 선택해 주세요.", Theme.DIM);
        } else {
            setStatus("좌석 선택이 끝났어요. 결제하기를 눌러 주세요.", Theme.DIM);
        }
    }

    // ---------- 결제 ----------

    private void pay() {
        List<CustomerType> slots = slots();
        List<SeatRequest> requests = new ArrayList<>();
        int i = 0;
        StringBuilder seats = new StringBuilder();
        for (String code : selected) {
            requests.add(SeatRequest.of(code, slots.get(i++)));
            if (seats.length() > 0) {
                seats.append(", ");
            }
            seats.append(showtime.getSeat(code).getDisplayCode());
        }
        String summary = movie.getTitle() + "\n" + showtime.getScreen().getName() + " · "
                + Fmt.dateTime(showtime.getStartTime()) + "\n좌석: " + seats
                + "\n결제 금액: " + totalLabel.getText();
        if (!Theme.confirm(this, "결제 확인", summary + "\n\n결제하시겠습니까?")) {
            return;
        }
        try {
            Reservation r = app.reservations().reserve(showtime, app.user().getId(), requests);
            Theme.info(this, "예매 완료", "예매가 완료되었습니다.\n\n예매번호: " + r.getId()
                    + "\n" + summary);
            app.showReservations();
        } catch (CinemaException ex) {
            Theme.error(this, "예매 실패", ex.getMessage());
            refresh();
        }
    }
}

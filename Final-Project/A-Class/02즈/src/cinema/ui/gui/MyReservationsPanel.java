package cinema.ui.gui;

import cinema.exception.CinemaException;
import cinema.model.CustomerType;
import cinema.model.Reservation;
import cinema.model.Ticket;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** 내 예매 내역: 최신 예매가 위로 오고, 상영 전이면 환불 금액을 확인한 뒤 취소할 수 있다. */
final class MyReservationsPanel extends JPanel {
    private final AppRoot app;

    MyReservationsPanel(AppRoot app) {
        super(new BorderLayout(0, 18));
        this.app = app;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 24, 32));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(left(Theme.label("예매 내역", Font.BOLD, 28, Theme.TEXT)));
        head.add(Box.createVerticalStrut(4));
        head.add(left(Theme.label(app.user().getName() + "님의 예매 내역입니다", Font.PLAIN, 14, Theme.DIM)));
        add(head, BorderLayout.NORTH);

        List<Reservation> list = new ArrayList<>(app.reservations().findByCustomer(app.user().getId()));
        Collections.reverse(list);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        if (list.isEmpty()) {
            column.add(left(Theme.label("아직 예매 내역이 없습니다.", Font.PLAIN, 16, Theme.DIM)));
            column.add(Box.createVerticalStrut(14));
            RoundedButton go = new RoundedButton("영화 보러 가기", RoundedButton.Kind.PRIMARY).pad(22, 11);
            go.addActionListener(e -> app.showMovies());
            column.add(left(go));
        }
        for (Reservation r : list) {
            column.add(card(r));
            column.add(Box.createVerticalStrut(14));
        }
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(column, BorderLayout.NORTH);
        add(Theme.scroll(holder), BorderLayout.CENTER);
    }

    private JComponent card(Reservation r) {
        Card card = new Card(Theme.PANEL, 18);
        card.setLayout(new BorderLayout(18, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        card.add(new PosterView(r.getShowtime().getMovie(), false, 78, 112), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        String status = r.isCancelled() ? "  <span style='color:#ff8a8a;font-size:12px'>취소됨</span>"
                : "  <span style='color:#6fcf97;font-size:12px'>예매 완료</span>";
        JLabel title = new JLabel("<html>" + r.getShowtime().getMovie().getTitle() + status + "</html>");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        info.add(left(title));
        info.add(Box.createVerticalStrut(5));
        info.add(left(Theme.label(r.getShowtime().getScreen().getName() + " · "
                + Fmt.dateTime(r.getShowtime().getStartTime()), Font.PLAIN, 14, Theme.DIM)));
        info.add(left(Theme.label("좌석 " + seatNames(r) + "   (" + headcount(r) + ")", Font.PLAIN, 14, Theme.TEXT)));
        info.add(left(Theme.label("예매번호 " + r.getId() + "   ·   결제 " + Fmt.won(r.getTotalPrice()),
                Font.PLAIN, 13, Theme.DIM)));
        card.add(info, BorderLayout.CENTER);

        if (!r.isCancelled()) {
            RoundedButton cancel = new RoundedButton("예매 취소", RoundedButton.Kind.SECONDARY).pad(18, 10);
            cancel.addActionListener(e -> cancel(r));
            JPanel east = new JPanel(new GridBagLayout());
            east.setOpaque(false);
            east.add(cancel);
            card.add(east, BorderLayout.EAST);
        }
        return card;
    }

    private void cancel(Reservation r) {
        try {
            int refund = app.reservations().previewRefund(r.getId());
            if (!Theme.confirm(this, "예매 취소", r.getShowtime().getMovie().getTitle() + "\n좌석 " + seatNames(r)
                    + "\n\n환불 예정 금액: " + Fmt.won(refund) + "\n예매를 취소하시겠습니까?")) {
                return;
            }
            int done = app.reservations().cancel(r.getId());
            Theme.info(this, "취소 완료", "예매가 취소되었습니다.\n환불 금액: " + Fmt.won(done));
            app.showReservations();
        } catch (CinemaException ex) {
            Theme.error(this, "취소할 수 없습니다", ex.getMessage());
        }
    }

    private static String seatNames(Reservation r) {
        StringBuilder sb = new StringBuilder();
        for (Ticket t : r.getTickets()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(t.getSeat().getDisplayCode());
        }
        return sb.toString();
    }

    private static String headcount(Reservation r) {
        Map<CustomerType, Integer> counts = new EnumMap<>(CustomerType.class);
        for (Ticket t : r.getTickets()) {
            counts.merge(t.getCustomerType(), 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<CustomerType, Integer> e : counts.entrySet()) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(e.getKey().getLabel()).append(' ').append(e.getValue());
        }
        return sb.toString();
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}

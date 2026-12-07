package cinema.ui.gui;

import cinema.model.Movie;
import cinema.model.Showtime;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 영화 상세 + 날짜별/상영관별 상영 시간표. 시간을 누르면 좌석 선택 화면으로 이동한다. */
final class MovieDetailPanel extends JPanel {
    private final AppRoot app;
    private final Movie movie;
    private final JPanel showtimeList = new JPanel();
    private final List<RoundedButton> dateTabs = new ArrayList<>();
    private final List<LocalDate> dates;
    private LocalDate selectedDate;

    MovieDetailPanel(AppRoot app, Movie movie) {
        super(new BorderLayout(0, 12));
        this.app = app;
        this.movie = movie;
        this.dates = app.catalog().getDates();
        this.selectedDate = firstBookableDate();
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 32, 24, 32));

        RoundedButton back = new RoundedButton("← 영화 목록", RoundedButton.Kind.GHOST).pad(8, 6);
        back.addActionListener(e -> app.showMovies());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(back);
        add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildInfoCard());
        body.add(Box.createVerticalStrut(18));
        body.add(buildShowtimeCard());
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(body, BorderLayout.NORTH);
        add(Theme.scroll(holder), BorderLayout.CENTER);

        rebuildShowtimes();
    }

    private LocalDate firstBookableDate() {
        LocalDateTime now = app.now();
        for (LocalDate d : dates) {
            for (Showtime s : app.catalog().getShowtimes(movie, d)) {
                if (!s.hasStarted(now)) {
                    return d;
                }
            }
        }
        return dates.isEmpty() ? now.toLocalDate() : dates.get(0);
    }

    private JComponent buildInfoCard() {
        Card card = new Card(Theme.PANEL, 20);
        card.setLayout(new BorderLayout(26, 0));
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 26));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        card.add(new PosterView(movie, true, 200, 290), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(left(Theme.label(movie.getTitle(), Font.BOLD, 32, Theme.TEXT)));
        info.add(Box.createVerticalStrut(8));
        info.add(left(Theme.label(movie.getGenre() + "   |   " + movie.getRunningMinutes() + "분   |   "
                + movie.getRating().getLabel(), Font.PLAIN, 15, Theme.DIM)));
        info.add(Box.createVerticalStrut(18));
        info.add(left(Theme.label("줄거리", Font.BOLD, 15, Theme.TEXT)));
        info.add(Box.createVerticalStrut(6));
        JTextArea synopsis = new JTextArea(movie.getSynopsis());
        synopsis.setLineWrap(true);
        synopsis.setWrapStyleWord(true);
        synopsis.setEditable(false);
        synopsis.setFocusable(false);
        synopsis.setOpaque(false);
        synopsis.setBorder(null);
        synopsis.setFont(Theme.font(Font.PLAIN, 15));
        synopsis.setForeground(Theme.TEXT);
        synopsis.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(synopsis);
        info.add(Box.createVerticalGlue());
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildShowtimeCard() {
        Card card = new Card(Theme.PANEL, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 26, 26));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(left(Theme.label("상영 시간표", Font.BOLD, 20, Theme.TEXT)));
        card.add(Box.createVerticalStrut(14));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabs.setOpaque(false);
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        LocalDate today = app.now().toLocalDate();
        for (LocalDate d : dates) {
            String text = (d.equals(today) ? "오늘 " : "") + Fmt.date(d);
            RoundedButton tab = new RoundedButton(text, RoundedButton.Kind.SECONDARY).pad(14, 8);
            tab.setActive(d.equals(selectedDate));
            tab.addActionListener(e -> {
                selectedDate = d;
                dateTabs.forEach(t -> t.setActive(t == tab));
                rebuildShowtimes();
            });
            dateTabs.add(tab);
            tabs.add(tab);
        }
        card.add(tabs);
        card.add(Box.createVerticalStrut(18));

        showtimeList.setOpaque(false);
        showtimeList.setLayout(new BoxLayout(showtimeList, BoxLayout.Y_AXIS));
        showtimeList.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(showtimeList);
        return card;
    }

    private void rebuildShowtimes() {
        showtimeList.removeAll();
        List<Showtime> list = app.catalog().getShowtimes(movie, selectedDate);
        if (list.isEmpty()) {
            showtimeList.add(left(Theme.label("이 날짜에는 상영 일정이 없습니다.", Font.PLAIN, 14, Theme.DIM)));
        }
        Map<String, List<Showtime>> byScreen = new LinkedHashMap<>();
        for (Showtime s : list) {
            byScreen.computeIfAbsent(s.getScreen().getName(), k -> new ArrayList<>()).add(s);
        }
        LocalDateTime now = app.now();
        for (List<Showtime> group : byScreen.values()) {
            Showtime first = group.get(0);
            JPanel row = new JPanel(new BorderLayout(16, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

            JPanel name = new JPanel();
            name.setOpaque(false);
            name.setLayout(new BoxLayout(name, BoxLayout.Y_AXIS));
            name.setPreferredSize(new Dimension(150, 50));
            name.add(left(Theme.label(first.getScreen().getName(), Font.BOLD, 16, Theme.TEXT)));
            name.add(left(Theme.label(first.getScreen().getTypeName() + " · 기본 "
                    + Fmt.won(first.getScreen().getBasePrice()), Font.PLAIN, 12, Theme.DIM)));
            row.add(name, BorderLayout.WEST);

            JPanel times = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            times.setOpaque(false);
            for (Showtime s : group) {
                times.add(timeButton(s, now));
            }
            row.add(times, BorderLayout.CENTER);
            showtimeList.add(row);
        }
        showtimeList.revalidate();
        showtimeList.repaint();
    }

    private RoundedButton timeButton(Showtime s, LocalDateTime now) {
        boolean started = s.hasStarted(now);
        boolean full = s.countAvailable() == 0;
        String text = Fmt.time(s.getStartTime()) + "   "
                + (started ? "상영 시작" : full ? "매진" : s.countAvailable() + "/" + s.totalSeats() + "석");
        RoundedButton b = new RoundedButton(text, RoundedButton.Kind.SECONDARY).pad(16, 9);
        b.setEnabled(!started && !full);
        b.setToolTipText(s.getScreen().getName() + " · " + Fmt.time(s.getStartTime()) + " ~ " + Fmt.time(s.getEndTime()));
        b.addActionListener(e -> app.showBooking(s));
        return b;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}

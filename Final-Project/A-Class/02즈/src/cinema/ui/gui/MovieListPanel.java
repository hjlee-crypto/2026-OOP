package cinema.ui.gui;

import cinema.model.Movie;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** 현재 상영작 목록: 포스터 카드를 나란히 보여주고 클릭하면 상세/시간표로 이동한다. */
final class MovieListPanel extends JPanel {
    MovieListPanel(AppRoot app) {
        super(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 24, 32));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(left(Theme.label("현재 상영작", Font.BOLD, 28, Theme.TEXT)));
        head.add(Box.createVerticalStrut(4));
        head.add(left(Theme.label("보고 싶은 영화를 선택해 상영 시간표를 확인하세요", Font.PLAIN, 14, Theme.DIM)));
        add(head, BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 18));
        row.setOpaque(false);
        for (Movie movie : app.catalog().getMovies()) {
            row.add(card(app, movie));
        }
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(row, BorderLayout.NORTH);
        add(Theme.scroll(holder), BorderLayout.CENTER);
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private JComponent card(AppRoot app, Movie movie) {
        Card card = new Card(Theme.PANEL, 18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 14, 12));
        card.setPreferredSize(new Dimension(172, 410));

        PosterView poster = new PosterView(movie, true, 148, 214);
        poster.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        poster.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.showMovie(movie);
            }
        });
        card.add(poster, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(left(Theme.label(movie.getTitle(), Font.BOLD, 16, Theme.TEXT)));
        info.add(Box.createVerticalStrut(3));
        info.add(left(Theme.label(movie.getGenre(), Font.PLAIN, 12, Theme.DIM)));
        info.add(Box.createVerticalStrut(2));
        info.add(left(Theme.label(movie.getRunningMinutes() + "분 · " + movie.getRating().getLabel(),
                Font.PLAIN, 12, Theme.DIM)));
        info.add(Box.createVerticalGlue());
        RoundedButton book = new RoundedButton("예매하기", RoundedButton.Kind.PRIMARY).pad(10, 9);
        book.addActionListener(e -> app.showMovie(movie));
        info.add(Theme.fill(book));
        card.add(info, BorderLayout.CENTER);
        return card;
    }
}

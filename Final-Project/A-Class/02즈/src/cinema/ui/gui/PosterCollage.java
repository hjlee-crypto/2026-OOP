package cinema.ui.gui;

import cinema.model.Movie;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/** 로그인/회원가입 화면 왼쪽의 포스터 콜라주. */
final class PosterCollage extends JComponent {
    private final List<Movie> movies;

    PosterCollage(List<Movie> movies) {
        this.movies = movies;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (movies.size() < 3) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        int cy = h / 2 - 30;

        // 좌우 → 가운데 순서로 겹쳐 그린다. {영화 번호, dx, dy, 너비, 높이, 기울기(도)}
        int[][] spec = {{1, -190, 50, 190, 275, -9}, {3, 190, 50, 190, 275, 9}, {0, 0, -5, 240, 346, 0}};
        for (int[] s : spec) {
            Movie movie = movies.get(s[0] % movies.size());
            int pw = s[3];
            int ph = s[4];
            AffineTransform old = g.getTransform();
            g.translate(cx + s[1], cy + s[2]);
            g.rotate(Math.toRadians(s[5]));
            g.setColor(new Color(0, 0, 0, 90));
            g.fill(new RoundRectangle2D.Double(-pw / 2.0 + 8, -ph / 2.0 + 14, pw, ph, 16, 16));
            g.setClip(new RoundRectangle2D.Double(-pw / 2.0, -ph / 2.0, pw, ph, 14, 14));
            g.drawImage(Posters.get(movie, pw, ph), -pw / 2, -ph / 2, null);
            g.setClip(null);
            g.setTransform(old);
        }

        String line1 = "지금, 가장 빠르게 예매하세요";
        g.setFont(Theme.font(Font.BOLD, 22));
        FontMetrics fm = g.getFontMetrics();
        int ty = cy + 346 / 2 + 70;
        g.setColor(Theme.TEXT);
        g.drawString(line1, (w - fm.stringWidth(line1)) / 2, ty);
        String line2 = "원하는 좌석을 직접 고르고, 요금은 바로 확인";
        g.setFont(Theme.font(Font.PLAIN, 14));
        fm = g.getFontMetrics();
        g.setColor(Theme.DIM);
        g.drawString(line2, (w - fm.stringWidth(line2)) / 2, ty + 28);
        g.dispose();
    }
}

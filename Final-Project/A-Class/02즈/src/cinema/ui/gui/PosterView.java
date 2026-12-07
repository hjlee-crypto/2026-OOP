package cinema.ui.gui;

import cinema.model.AgeRating;
import cinema.model.Movie;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** 영화 포스터를 그리는 컴포넌트 (선택적으로 관람등급 배지 표시). */
final class PosterView extends JComponent {
    private final Movie movie;
    private final boolean badge;

    PosterView(Movie movie, boolean badge, int prefW, int prefH) {
        this.movie = movie;
        this.badge = badge;
        setPreferredSize(new Dimension(prefW, prefH));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        BufferedImage img = Posters.get(movie, w, h);
        g.setClip(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
        g.drawImage(img, 0, 0, null);
        g.setClip(null);
        if (badge) {
            drawBadge(g, 8, 8, Math.max(24, Math.min(32, w / 6)));
        }
        g.dispose();
    }

    private void drawBadge(Graphics2D g, int x, int y, int d) {
        AgeRating r = movie.getRating();
        g.setColor(badgeColor(r));
        g.fillOval(x, y, d, d);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(x, y, d, d);
        String s = r.getShortLabel();
        g.setFont(Theme.font(Font.BOLD, s.length() > 2 ? d * 0.34f : d * 0.46f));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, x + (d - fm.stringWidth(s)) / 2, y + (d - fm.getHeight()) / 2 + fm.getAscent());
    }

    private static Color badgeColor(AgeRating r) {
        return switch (r) {
            case ALL -> new Color(0x2e9d5a);
            case AGE_12 -> new Color(0xe0a900);
            case AGE_15 -> new Color(0xef7d22);
            case AGE_19 -> new Color(0xd32f2f);
        };
    }
}

package cinema.ui.gui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * 자동 생성 포스터의 그림 종류. posters/{키}.png 파일이 없을 때 영화 키(posterKey)에 맞는 그림을 직접 그려 만든다.
 * 상수마다 paintScene()을 다르게 구현(다형성)하고, 제목/장르 글자는 공통으로 render()에서 얹는다.
 * 모두 코드로 그린 오리지널 그림이다.
 */
enum PosterTheme {
    SPACE("space") {
        @Override
        void paintScene(Graphics2D g, int w, int h, Random r) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x080b1f), 0, h, new Color(0x4a2a7a)));
            g.fillRect(0, 0, w, h);
            for (int i = 0; i < 110; i++) {
                float a = 0.3f + r.nextFloat() * 0.7f;
                double s = (0.6 + r.nextDouble() * 1.6) * Math.max(1, w / 220.0);
                g.setColor(new Color(1f, 1f, 1f, a));
                g.fill(new Ellipse2D.Double(r.nextDouble() * w, r.nextDouble() * h, s, s));
            }
            double cx = w * 0.64, cy = h * 0.30, rad = w * 0.21;
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - rad * 0.35, cy - rad * 0.35),
                    (float) (rad * 1.5), new float[]{0f, 1f},
                    new Color[]{new Color(0xffc27a), new Color(0x8e2c5a)}));
            g.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2, rad * 2));
            AffineTransform old = g.getTransform();
            g.rotate(-0.35, cx, cy);
            g.setStroke(new BasicStroke(Math.max(2f, w * 0.012f)));
            g.setColor(new Color(255, 255, 255, 170));
            g.draw(new Ellipse2D.Double(cx - rad * 1.75, cy - rad * 0.4, rad * 3.5, rad * 0.8));
            g.setTransform(old);
            g.setColor(new Color(0xcfd8ff));
            double mr = w * 0.04;
            g.fill(new Ellipse2D.Double(w * 0.18, h * 0.46, mr * 2, mr * 2));
            g.setPaint(new GradientPaint((float) (w * 0.1), (float) (h * 0.10), new Color(255, 255, 255, 0),
                    (float) (w * 0.32), (float) (h * 0.18), new Color(255, 255, 255, 230)));
            g.setStroke(new BasicStroke(Math.max(1.5f, w * 0.008f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(w * 0.1, h * 0.10, w * 0.32, h * 0.18));
        }
    },

    CHASE("chase") {
        @Override
        void paintScene(Graphics2D g, int w, int h, Random r) {
            g.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(0, h),
                    new float[]{0f, 0.55f, 0.82f},
                    new Color[]{new Color(0x0b1026), new Color(0x3d2b6b), new Color(0xe0525f)}));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0xfff1d0));
            double mr = w * 0.08;
            g.fill(new Ellipse2D.Double(w * 0.72 - mr, h * 0.2 - mr, mr * 2, mr * 2));
            double baseY = h * 0.80;
            double x = 0;
            while (x < w) {
                double bw = w * (0.06 + r.nextDouble() * 0.07);
                double bh = h * (0.12 + r.nextDouble() * 0.30);
                g.setColor(new Color(0x0a0d18));
                g.fill(new Rectangle2D.Double(x, baseY - bh, bw, bh + h));
                double ws = Math.max(2, bw * 0.09);
                for (double wy = baseY - bh + bw * 0.18; wy < baseY - 6; wy += bw * 0.24) {
                    for (double wx = x + bw * 0.14; wx < x + bw - bw * 0.2; wx += bw * 0.24) {
                        if (r.nextFloat() < 0.45f) {
                            g.setColor(new Color(255, 209, 102, 200));
                            g.fill(new Rectangle2D.Double(wx, wy, ws, ws * 1.3));
                        }
                    }
                }
                x += bw + w * 0.006;
            }
            g.setStroke(new BasicStroke(Math.max(2f, w * 0.012f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setPaint(new GradientPaint((float) (w * 0.05), (float) (h * 0.86), new Color(255, 80, 80, 0),
                    (float) (w * 0.55), (float) (h * 0.84), new Color(255, 80, 80, 230)));
            g.draw(new Line2D.Double(w * 0.05, h * 0.86, w * 0.55, h * 0.84));
            g.setPaint(new GradientPaint((float) (w * 0.95), (float) (h * 0.80), new Color(255, 255, 255, 0),
                    (float) (w * 0.45), (float) (h * 0.82), new Color(255, 255, 255, 230)));
            g.draw(new Line2D.Double(w * 0.95, h * 0.80, w * 0.45, h * 0.82));
        }
    },

    MOON("moon") {
        @Override
        void paintScene(Graphics2D g, int w, int h, Random r) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x040404), 0, h, new Color(0x3a0b10)));
            g.fillRect(0, 0, w, h);
            double cx = w * 0.5, cy = h * 0.33, rad = w * 0.26;
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) (w * 0.55),
                    new float[]{0f, 1f}, new Color[]{new Color(210, 30, 40, 150), new Color(210, 30, 40, 0)}));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - rad * 0.3, cy - rad * 0.3),
                    (float) (rad * 1.6), new float[]{0f, 1f},
                    new Color[]{new Color(0xf0474d), new Color(0x7d1218)}));
            g.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2, rad * 2));
            g.setColor(new Color(0x0b0305));
            g.fill(new Ellipse2D.Double(-w * 0.25, h * 0.74, w * 1.5, h * 0.6));
            g.setColor(new Color(0x0b0305));
            g.setStroke(new BasicStroke(Math.max(2f, w * 0.016f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            branch(g, w * 0.2, h * 0.78, h * 0.15, Math.PI / 2 + 0.1, 5, w);
            g.setStroke(new BasicStroke(Math.max(1.5f, w * 0.008f)));
            g.setColor(new Color(0x0b0305));
            for (int i = 0; i < 5; i++) {
                double bx = w * (0.15 + r.nextDouble() * 0.7);
                double by = h * (0.08 + r.nextDouble() * 0.18);
                double bs = w * (0.03 + r.nextDouble() * 0.03);
                g.draw(new Arc2D.Double(bx, by, bs, bs * 0.6, 0, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(bx + bs, by, bs, bs * 0.6, 0, 180, Arc2D.OPEN));
            }
        }
    },

    SEA("sea") {
        @Override
        void paintScene(Graphics2D g, int w, int h, Random r) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x7fd3f7), 0, h * 0.62f, new Color(0xeafaff)));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.7, h * 0.26), (float) (w * 0.32),
                    new float[]{0f, 1f}, new Color[]{new Color(255, 244, 200, 230), new Color(255, 244, 200, 0)}));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0xfff2b8));
            double sr = w * 0.09;
            g.fill(new Ellipse2D.Double(w * 0.7 - sr, h * 0.26 - sr, sr * 2, sr * 2));
            g.setColor(new Color(255, 255, 255, 190));
            for (int i = 0; i < 3; i++) {
                double cx = w * (0.15 + i * 0.3), cy = h * (0.14 + 0.06 * (i % 2));
                double cw = w * 0.2;
                g.fill(new Ellipse2D.Double(cx, cy, cw, cw * 0.28));
                g.fill(new Ellipse2D.Double(cx + cw * 0.2, cy - cw * 0.12, cw * 0.5, cw * 0.3));
            }
            Color[] waves = {new Color(0x4fc3d9), new Color(0x2aa4c4), new Color(0x1b84ad),
                    new Color(0x136392), new Color(0x0c4570)};
            for (int i = 0; i < waves.length; i++) {
                double baseY = h * (0.50 + i * 0.085);
                double amp = h * 0.016 * (1 + i * 0.3);
                Path2D p = new Path2D.Double();
                p.moveTo(0, h);
                p.lineTo(0, baseY);
                for (double x = 0; x <= w; x += 3) {
                    p.lineTo(x, baseY + Math.sin(x / w * Math.PI * (3 + i) + i * 1.3) * amp);
                }
                p.lineTo(w, h);
                p.closePath();
                g.setColor(waves[i]);
                g.fill(p);
                if (i == 1) {
                    drawBoat(g, w * 0.30, baseY - amp, w * 0.13);
                }
            }
        }

        private void drawBoat(Graphics2D g, double x, double y, double s) {
            Path2D hull = new Path2D.Double();
            hull.moveTo(x - s * 0.6, y - s * 0.1);
            hull.lineTo(x + s * 0.6, y - s * 0.1);
            hull.lineTo(x + s * 0.4, y + s * 0.18);
            hull.lineTo(x - s * 0.4, y + s * 0.18);
            hull.closePath();
            g.setColor(new Color(0x7a3b2e));
            g.fill(hull);
            Path2D sail = new Path2D.Double();
            sail.moveTo(x, y - s * 1.1);
            sail.lineTo(x + s * 0.5, y - s * 0.18);
            sail.lineTo(x, y - s * 0.18);
            sail.closePath();
            g.setColor(Color.WHITE);
            g.fill(sail);
            g.setColor(new Color(0x5b3a2e));
            g.fill(new Rectangle2D.Double(x - s * 0.02, y - s * 1.1, s * 0.04, s));
        }
    },

    SUMMER("summer") {
        @Override
        void paintScene(Graphics2D g, int w, int h, Random r) {
            g.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(0, h),
                    new float[]{0f, 0.5f, 0.85f},
                    new Color[]{new Color(0x5b6ee1), new Color(0xff8fa3), new Color(0xffc371)}));
            g.fillRect(0, 0, w, h);
            double cx = w * 0.5, cy = h * 0.5;
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) (w * 0.5),
                    new float[]{0f, 1f}, new Color[]{new Color(255, 240, 200, 220), new Color(255, 240, 200, 0)}));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(0xfff0c9));
            double sr = w * 0.14;
            g.fill(new Ellipse2D.Double(cx - sr, cy - sr, sr * 2, sr * 2));
            g.setColor(new Color(0x2d1b3d));
            g.fill(new Ellipse2D.Double(-w * 0.3, h * 0.68, w * 1.2, h * 0.5));
            g.setColor(new Color(0x1f1230));
            g.fill(new Ellipse2D.Double(w * 0.2, h * 0.72, w * 1.3, h * 0.5));
            drawPerson(g, w * 0.43, h * 0.755, w * 0.9, 0.04);
            drawPerson(g, w * 0.55, h * 0.755, w * 0.8, -0.04);
            for (int i = 0; i < 26; i++) {
                double fx = r.nextDouble() * w, fy = h * (0.1 + r.nextDouble() * 0.55);
                double fr = w * (0.004 + r.nextDouble() * 0.006);
                g.setColor(new Color(255, 245, 170, 60));
                g.fill(new Ellipse2D.Double(fx - fr * 3, fy - fr * 3, fr * 6, fr * 6));
                g.setColor(new Color(255, 250, 200, 230));
                g.fill(new Ellipse2D.Double(fx - fr, fy - fr, fr * 2, fr * 2));
            }
        }

        private void drawPerson(Graphics2D g, double x, double groundY, double scaleW, double lean) {
            double s = scaleW * 0.07;
            AffineTransform old = g.getTransform();
            g.rotate(lean, x, groundY);
            g.setColor(new Color(0x120a1c));
            g.fill(new RoundRectangle2D.Double(x - s * 0.45, groundY - s * 3.0, s * 0.9, s * 3.0, s * 0.6, s * 0.6));
            g.fill(new Ellipse2D.Double(x - s * 0.4, groundY - s * 3.9, s * 0.8, s * 0.8));
            g.setTransform(old);
        }
    },

    MASK("mask") {
        @Override
        void paintScene(Graphics2D g, int w, int h, Random r) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x0b0c14), 0, h, new Color(0x2a2340)));
            g.fillRect(0, 0, w, h);
            double cx = w * 0.5, cy = h * 0.34, rx = w * 0.17, ry = w * 0.22;
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) (w * 0.52),
                    new float[]{0f, 1f}, new Color[]{new Color(255, 200, 90, 100), new Color(255, 200, 90, 0)}));
            g.fillRect(0, 0, w, h);
            Shape face = new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2);
            g.setPaint(new GradientPaint((float) (cx - rx), (float) (cy - ry), new Color(0xd3dae2),
                    (float) (cx + rx), (float) (cy + ry), new Color(0x44505f)));
            g.fill(face);
            g.setStroke(new BasicStroke(Math.max(1.5f, w * 0.008f)));
            g.setColor(new Color(0xe0b24d));
            g.draw(face);
            g.setColor(new Color(0x0b0c14));
            for (int side = -1; side <= 1; side += 2) {
                double ex = cx + side * rx * 0.48, ey = cy - ry * 0.12;
                Path2D eye = new Path2D.Double();
                eye.moveTo(ex - rx * 0.30, ey - ry * 0.02 * side);
                eye.lineTo(ex + rx * 0.30, ey - ry * 0.10);
                eye.lineTo(ex + rx * 0.26, ey + ry * 0.07);
                eye.lineTo(ex - rx * 0.26, ey + ry * 0.07);
                eye.closePath();
                g.fill(eye);
            }
            g.setColor(new Color(255, 255, 255, 70));
            g.draw(new Line2D.Double(cx, cy - ry * 0.05, cx, cy + ry * 0.45));
            g.setColor(new Color(0xe0b24d));
            for (int side = -1; side <= 1; side += 2) {
                double rvx = cx + side * rx * 0.78, rvy = cy - ry * 0.45;
                double rr = w * 0.012;
                g.fill(new Ellipse2D.Double(rvx - rr, rvy - rr, rr * 2, rr * 2));
            }
            double baseY = h * 0.78;
            Path2D roof = new Path2D.Double();
            roof.moveTo(0, baseY + h * 0.02);
            roof.quadTo(w * 0.2, baseY + h * 0.01, w * 0.32, baseY - h * 0.04);
            roof.lineTo(w * 0.68, baseY - h * 0.04);
            roof.quadTo(w * 0.8, baseY + h * 0.01, w, baseY + h * 0.02);
            roof.lineTo(w, h);
            roof.lineTo(0, h);
            roof.closePath();
            g.setColor(new Color(0x07070d));
            g.fill(roof);
            Path2D upper = new Path2D.Double();
            upper.moveTo(w * 0.30, baseY - h * 0.04);
            upper.quadTo(w * 0.38, baseY - h * 0.045, w * 0.42, baseY - h * 0.085);
            upper.lineTo(w * 0.58, baseY - h * 0.085);
            upper.quadTo(w * 0.62, baseY - h * 0.045, w * 0.70, baseY - h * 0.04);
            upper.closePath();
            g.fill(upper);
        }
    };

    private final String key;

    PosterTheme(String key) {
        this.key = key;
    }

    /** 장면(배경 그림)만 그린다. 제목 글자는 render()가 공통으로 얹는다. */
    abstract void paintScene(Graphics2D g, int w, int h, Random random);

    static PosterTheme of(String key) {
        for (PosterTheme t : values()) {
            if (t.key.equals(key)) {
                return t;
            }
        }
        return values()[Math.floorMod(String.valueOf(key).hashCode(), values().length)];
    }

    BufferedImage render(String title, String genre, int w, int h) {
        int width = Math.max(1, w);
        int height = Math.max(1, h);
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        paintScene(g, width, height, new Random(title.hashCode()));
        g.setStroke(new BasicStroke(1f));
        g.setPaint(new GradientPaint(0, height * 0.45f, new Color(0, 0, 0, 0),
                0, height * 0.95f, new Color(0, 0, 0, 205)));
        g.fillRect(0, 0, width, height);
        drawTitle(g, title, genre, width, height);
        g.setColor(new Color(255, 255, 255, 40));
        g.drawRect(0, 0, width - 1, height - 1);
        g.dispose();
        return img;
    }

    private static void drawTitle(Graphics2D g, String title, String genre, int w, int h) {
        String[] lines = title.trim().split("\\s+");
        float size = Math.max(11f, w * 0.17f);
        Font font = Theme.font(Font.BOLD, size);
        FontMetrics fm = g.getFontMetrics(font);
        while (size > 10) {
            font = Theme.font(Font.BOLD, size);
            fm = g.getFontMetrics(font);
            int widest = 0;
            for (String s : lines) {
                widest = Math.max(widest, fm.stringWidth(s));
            }
            if (widest <= w * 0.84) {
                break;
            }
            size -= 1;
        }
        g.setFont(font);
        int lineH = (int) (fm.getHeight() * 0.95);
        int lastBase = h - (int) (h * 0.07);
        int firstBase = lastBase - (lines.length - 1) * lineH;
        for (int i = 0; i < lines.length; i++) {
            int x = (w - fm.stringWidth(lines[i])) / 2;
            int y = firstBase + i * lineH;
            g.setColor(new Color(0, 0, 0, 150));
            g.drawString(lines[i], x + 2, y + 2);
            g.setColor(Color.WHITE);
            g.drawString(lines[i], x, y);
        }
        if (genre != null && !genre.isBlank()) {
            Font gf = Theme.font(Font.PLAIN, Math.max(9f, w * 0.055f));
            g.setFont(gf);
            FontMetrics gm = g.getFontMetrics();
            int gy = firstBase - fm.getAscent() - 6;
            g.setColor(new Color(255, 255, 255, 215));
            g.drawString(genre, (w - gm.stringWidth(genre)) / 2, gy);
        }
    }

    /** 가지가 갈라지는 나무 (재귀) */
    private static void branch(Graphics2D g, double x, double y, double len, double angle, int depth, int w) {
        if (depth == 0) {
            return;
        }
        double x2 = x + Math.cos(angle) * len;
        double y2 = y - Math.sin(angle) * len;
        g.setStroke(new BasicStroke(Math.max(1f, depth * w * 0.004f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x, y, x2, y2));
        branch(g, x2, y2, len * 0.74, angle + 0.5, depth - 1, w);
        branch(g, x2, y2, len * 0.74, angle - 0.42, depth - 1, w);
    }
}

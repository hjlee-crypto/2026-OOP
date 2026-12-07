package cinema.ui.gui;

import cinema.model.PremiumSeat;
import cinema.model.Screen;
import cinema.model.Seat;
import cinema.model.Showtime;
import cinema.model.VipSeat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 좌석 배치도: SCREEN 막대, 행 문자(A~), 통로로 나뉜 좌석 블록, 선택(파랑)/예매 완료(어둡게 + X) 표시.
 * 좌석을 눌렀다는 사실만 Listener 로 알리고, 선택 규칙(인원 수 제한 등)은 예매 화면이 정한다.
 */
final class SeatMapPanel extends JComponent {
    interface Listener {
        void onSeatClicked(Seat seat);
    }

    private static final int CELL_W = 34;
    private static final int CELL_H = 30;
    private static final int GAP = 5;
    private static final int AISLE = 30;
    private static final int LEFT = 64;
    private static final int RIGHT = 24;
    private static final int TOP = 92;
    private static final int BOTTOM = 84;

    private final Showtime showtime;
    private final Screen screen;
    private final Listener listener;
    private final Set<String> selected = new HashSet<>();
    private final boolean hasPremium;
    private final boolean hasVip;
    private Seat hovered;

    SeatMapPanel(Showtime showtime, Listener listener) {
        this.showtime = showtime;
        this.screen = showtime.getScreen();
        this.listener = listener;
        boolean premium = false;
        boolean vip = false;
        for (int r = 0; r < screen.getRows(); r++) {
            for (int c = 0; c < screen.getCols(); c++) {
                Seat s = showtime.getSeatAt(r, c);
                premium |= s instanceof PremiumSeat;
                vip |= s instanceof VipSeat;
            }
        }
        this.hasPremium = premium;
        this.hasVip = vip;

        setOpaque(false);
        setPreferredSize(new Dimension(LEFT + seatsWidth() + RIGHT,
                TOP + screen.getRows() * (CELL_H + GAP) + BOTTOM));

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Seat s = seatAt(e.getPoint());
                if (s != hovered) {
                    hovered = s;
                    setCursor(s == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hovered != null) {
                    hovered = null;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                Seat s = seatAt(e.getPoint());
                if (s != null && SwingUtilities.isLeftMouseButton(e)) {
                    listener.onSeatClicked(s);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    void setSelected(Collection<String> codes) {
        selected.clear();
        selected.addAll(codes);
        repaint();
    }

    // ---------- 좌표 계산 ----------

    private int seatsWidth() {
        return screen.getCols() * CELL_W + (screen.getCols() - 1) * GAP + screen.getAisleAfterCols().length * AISLE;
    }

    private int colX(int col) {
        int aislesBefore = 0;
        for (int a : screen.getAisleAfterCols()) {
            if (a <= col) {
                aislesBefore++;
            }
        }
        return LEFT + col * (CELL_W + GAP) + aislesBefore * AISLE;
    }

    private int rowY(int row) {
        return TOP + row * (CELL_H + GAP);
    }

    private Seat seatAt(Point p) {
        for (int r = 0; r < screen.getRows(); r++) {
            if (p.y < rowY(r) || p.y > rowY(r) + CELL_H) {
                continue;
            }
            for (int c = 0; c < screen.getCols(); c++) {
                if (p.x >= colX(c) && p.x <= colX(c) + CELL_W) {
                    return showtime.getSeatAt(r, c);
                }
            }
        }
        return null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Seat s = seatAt(e.getPoint());
        if (s == null) {
            return null;
        }
        String text = s.getDisplayCode() + " · " + s.getTypeName();
        if (s.getSurcharge() > 0) {
            text += " (+" + Fmt.won(s.getSurcharge()) + ")";
        }
        return s.isReserved() ? text + " · 예매 완료" : text;
    }

    // ---------- 그리기 ----------

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int seatsW = seatsWidth();
        g.setColor(Color.WHITE);
        g.fillRoundRect(LEFT, 14, seatsW, 38, 6, 6);
        g.setFont(Theme.font(Font.BOLD, 17));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(new Color(0x263238));
        g.drawString("SCREEN", LEFT + (seatsW - fm.stringWidth("SCREEN")) / 2, 14 + (38 - fm.getHeight()) / 2 + fm.getAscent());

        for (int r = 0; r < screen.getRows(); r++) {
            drawRowLabel(g, r);
            for (int c = 0; c < screen.getCols(); c++) {
                drawSeat(g, showtime.getSeatAt(r, c), colX(c), rowY(r));
            }
        }
        drawLegend(g, rowY(screen.getRows()) + 14);
        g.dispose();
    }

    private void drawRowLabel(Graphics2D g, int row) {
        int cy = rowY(row) + CELL_H / 2;
        g.setColor(Color.WHITE);
        g.fillOval(LEFT - 48, cy - 13, 26, 26);
        g.setColor(new Color(0x263238));
        g.setFont(Theme.font(Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        String s = String.valueOf((char) ('A' + row));
        g.drawString(s, LEFT - 48 + (26 - fm.stringWidth(s)) / 2, cy - fm.getHeight() / 2 + fm.getAscent());
    }

    private void drawSeat(Graphics2D g, Seat seat, int x, int y) {
        boolean taken = seat.isReserved();
        boolean sel = selected.contains(seat.getCode());
        boolean hover = seat == hovered && !taken;
        g.setColor(taken ? Theme.SEAT_TAKEN : sel ? Theme.BLUE : hover ? Theme.SEAT_HOVER : Theme.SEAT);
        g.fillRoundRect(x, y, CELL_W, CELL_H, 8, 8);

        Color accent = accentOf(seat);
        if (accent != null && !taken) {
            g.setStroke(new BasicStroke(2f));
            g.setColor(accent);
            g.drawRoundRect(x + 1, y + 1, CELL_W - 2, CELL_H - 2, 8, 8);
        }
        if (taken) {
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0x5d6d75));
            int cx = x + CELL_W / 2;
            int cy = y + CELL_H / 2;
            g.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
            g.drawLine(cx - 5, cy + 5, cx + 5, cy - 5);
            return;
        }
        g.setFont(Theme.font(Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        String num = String.format("%02d", seat.getNumber());
        g.setColor(sel ? Color.WHITE : Theme.SEAT_TEXT);
        g.drawString(num, x + (CELL_W - fm.stringWidth(num)) / 2, y + (CELL_H - fm.getHeight()) / 2 + fm.getAscent());
    }

    /** 좌석 등급별 테두리 색 (일반석은 없음) */
    private static Color accentOf(Seat seat) {
        if (seat instanceof VipSeat) {
            return Theme.VIP;
        }
        if (seat instanceof PremiumSeat) {
            return Theme.PREMIUM;
        }
        return null;
    }

    private void drawLegend(Graphics2D g, int y) {
        record Item(String text, Color fill, Color border, boolean taken) {
        }
        java.util.List<Item> items = new java.util.ArrayList<>();
        items.add(new Item("선택 가능", Theme.SEAT, null, false));
        items.add(new Item("선택", Theme.BLUE, null, false));
        items.add(new Item("예매 완료", Theme.SEAT_TAKEN, null, true));
        if (hasPremium) {
            items.add(new Item("프리미엄 +" + Fmt.won(new PremiumSeat('A', 1).getSurcharge()), Theme.SEAT, Theme.PREMIUM, false));
        }
        if (hasVip) {
            items.add(new Item("VIP +" + Fmt.won(new VipSeat('A', 1).getSurcharge()), Theme.SEAT, Theme.VIP, false));
        }
        g.setFont(Theme.font(Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        int total = 0;
        for (Item it : items) {
            total += 20 + 6 + fm.stringWidth(it.text()) + 22;
        }
        total -= 22;
        int x = LEFT + (seatsWidth() - total) / 2;
        for (Item it : items) {
            g.setColor(it.fill());
            g.fillRoundRect(x, y, 20, 18, 5, 5);
            if (it.border() != null) {
                g.setStroke(new BasicStroke(2f));
                g.setColor(it.border());
                g.drawRoundRect(x + 1, y + 1, 18, 16, 5, 5);
            }
            if (it.taken()) {
                g.setStroke(new BasicStroke(1.6f));
                g.setColor(new Color(0x5d6d75));
                g.drawLine(x + 6, y + 5, x + 14, y + 13);
                g.drawLine(x + 6, y + 13, x + 14, y + 5);
            }
            g.setColor(Theme.DIM);
            g.drawString(it.text(), x + 26, y + (18 - fm.getHeight()) / 2 + fm.getAscent());
            x += 20 + 6 + fm.stringWidth(it.text()) + 22;
        }
    }
}

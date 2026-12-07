package cinema.ui.gui;

import javax.swing.*;
import java.awt.*;

/** 둥근 모서리 버튼. PRIMARY(빨강) / SECONDARY(회색) / GHOST(투명, 메뉴용), active 로 선택 상태 표시. */
final class RoundedButton extends JButton {
    enum Kind {PRIMARY, SECONDARY, GHOST}

    private final Kind kind;
    private boolean active;
    private int padX = 20;
    private int padY = 10;

    RoundedButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.font(Font.BOLD, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    RoundedButton pad(int x, int y) {
        this.padX = x;
        this.padY = y;
        return this;
    }

    void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + padX * 2, fm.getHeight() + padY * 2);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean hover = getModel().isRollover();
        boolean pressed = getModel().isPressed();
        int w = getWidth();
        int h = getHeight();

        Color bg = null;
        Color fg = Color.WHITE;
        if (!isEnabled()) {
            bg = kind == Kind.GHOST ? null : new Color(0x2c3a41);
            fg = new Color(0x667983);
        } else if (kind == Kind.PRIMARY || (active && kind == Kind.SECONDARY)) {
            bg = pressed ? Theme.ACCENT_DARK : hover ? Theme.ACCENT.brighter() : Theme.ACCENT;
        } else if (kind == Kind.SECONDARY) {
            bg = pressed ? Theme.LINE : hover ? new Color(0x405560) : Theme.PANEL_2;
            fg = Theme.TEXT;
        } else {
            fg = active || hover ? Color.WHITE : Theme.DIM;
        }

        if (bg != null) {
            g.setColor(bg);
            g.fillRoundRect(0, 0, w, h, 12, 12);
        }
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(fg);
        g.drawString(getText(), tx, ty);

        if (kind == Kind.GHOST && active) {
            g.setColor(Theme.ACCENT);
            g.fillRoundRect(tx, h - 4, fm.stringWidth(getText()), 3, 3, 3);
        }
        g.dispose();
    }
}

package cinema.ui.gui;

import javax.swing.*;
import java.awt.*;

/** 둥근 배경을 가진 패널. */
class Card extends JPanel {
    private final Color fill;
    private final int arc;

    Card(Color fill, int arc) {
        this.fill = fill;
        this.arc = arc;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(fill);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        g.dispose();
        super.paintComponent(g0);
    }
}

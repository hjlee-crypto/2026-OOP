package cinema.ui.design;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** 매출 통계용 가로 막대 (0.0 ~ 1.0 비율만큼 채움) */
public class BarView extends JComponent {

    private final double ratio;

    public BarView(double ratio) {
        this.ratio = Math.max(0, Math.min(1, ratio));
        setPreferredSize(new Dimension(100, 8));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = getHeight();
        g2.setColor(Theme.FILL);
        g2.fillRoundRect(0, 0, getWidth(), h, h, h);
        g2.setColor(Theme.ACCENT);
        g2.fillRoundRect(0, 0, (int) (getWidth() * ratio), h, h, h);
        g2.dispose();
    }
}

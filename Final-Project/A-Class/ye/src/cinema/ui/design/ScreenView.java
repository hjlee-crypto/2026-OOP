package cinema.ui.design;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.QuadCurve2D;

/** 좌석 배치도 위의 둥글게 휜 스크린 표시 */
public class ScreenView extends JComponent {

    public ScreenView() {
        setPreferredSize(new Dimension(400, 48));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();

        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0, 113, 227, 140));
        g2.draw(new QuadCurve2D.Double(w * 0.12, 26, w / 2.0, 4, w * 0.88, 26));

        g2.setFont(Theme.font(Font.PLAIN, 11));
        g2.setColor(Theme.SUBTEXT);
        String text = "S C R E E N";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (w - fm.stringWidth(text)) / 2, 42);
        g2.dispose();
    }
}

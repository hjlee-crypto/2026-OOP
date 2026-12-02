package cinema.ui.design;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/** 드롭다운(JComboBox)을 둥근 테두리 + 얇은 화살표(⌄) 모양으로 그린다. */
public class FlatComboBoxUI extends BasicComboBoxUI {

    /** 드롭다운에 이 디자인을 적용한다. */
    public static void apply(JComboBox<?> comboBox) {
        comboBox.setUI(new FlatComboBoxUI());
        comboBox.setBackground(Theme.CARD);
        comboBox.setForeground(Theme.TEXT);
        comboBox.setBorder(new RoundBorder(Theme.FIELD_LINE, 12, new Insets(2, 6, 2, 4)));
        comboBox.setRenderer(new BasicComboBoxRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focused);
                label.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
                label.setBackground(selected ? Theme.SELECTED_ROW : Theme.CARD);
                label.setForeground(Theme.TEXT);
                return label;
            }
        });
    }

    @Override
    protected JButton createArrowButton() {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SUBTEXT);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                Path2D chevron = new Path2D.Double();
                chevron.moveTo(cx - 4, cy - 2);
                chevron.lineTo(cx, cy + 2);
                chevron.lineTo(cx + 4, cy - 2);
                g2.draw(chevron);
                g2.dispose();
            }
        };
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        return button;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        g.setColor(Theme.CARD);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        hasFocus = false;   // 선택값에 파란 포커스 배경이 칠해지지 않게
        super.paint(g, c);
    }
}

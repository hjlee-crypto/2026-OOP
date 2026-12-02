package cinema.ui.design;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 모서리가 둥근 버튼.
 * JButton을 상속하고 그리는 방법(paintComponent)만 오버라이딩했다.
 * 클릭 처리(addActionListener)는 부모 JButton의 기능을 그대로 쓴다.
 */
public class RoundButton extends JButton {

    private final int radius;
    private Color background;
    private Color pressedBackground;
    private boolean hover;
    private boolean fadeWhenDisabled = true;

    public RoundButton(String text, Color background, Color foreground, int radius) {
        super(text);
        this.radius = radius;
        setColors(background, foreground);

        setContentAreaFilled(false);   // 기본 사각형 배경을 그리지 않음
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.font(Font.PLAIN, 13));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    /** 버튼 색 바꾸기 (좌석 선택, 탭 선택 등) */
    public void setColors(Color background, Color foreground) {
        this.background = background;
        this.pressedBackground = Theme.darker(background, 0.07);
        setForeground(foreground);
        repaint();
    }

    /** 비활성화됐을 때 흐리게 보일지 (예약된 좌석은 색으로 구분하므로 끔) */
    public void setFadeWhenDisabled(boolean fade) {
        this.fadeWhenDisabled = fade;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (!isEnabled() && fadeWhenDisabled) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        }

        // 1) 둥근 배경
        boolean active = isEnabled() && (hover || getModel().isPressed());
        g2.setColor(active ? pressedBackground : background);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // 2) 가운데 글자
        g2.setFont(getFont());
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);

        g2.dispose();
    }

    // ----- 자주 쓰는 버튼 모양 -----

    /** 파란 강조 버튼 (주요 동작) */
    public static RoundButton primary(String text) {
        RoundButton button = new RoundButton(text, Theme.ACCENT, Color.WHITE, 40);
        button.setFont(Theme.font(Font.BOLD, 14));
        return button;
    }

    /** 회색 보조 버튼 */
    public static RoundButton secondary(String text) {
        return new RoundButton(text, Theme.FILL, Theme.TEXT, 40);
    }

    /** 빨간 글자 버튼 (취소 등) */
    public static RoundButton danger(String text) {
        return new RoundButton(text, new Color(0xFFECEB), Theme.DANGER, 40);
    }
}

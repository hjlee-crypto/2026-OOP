package cinema.ui.gui;

import javax.swing.*;
import java.awt.*;

/** 로그인/회원가입 공통 화면 틀: 왼쪽 포스터 콜라주 + 오른쪽 입력 카드. */
final class AuthLayout extends JPanel {
    AuthLayout(AppRoot app, JComponent card) {
        super(new BorderLayout());
        add(new PosterCollage(app.catalog().getMovies()), BorderLayout.CENTER);
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(540, 10));
        right.add(card);
        add(right, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setPaint(new GradientPaint(0, 0, Theme.HEADER, getWidth(), getHeight(), Theme.PANEL));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }

    /** "CINEMA" 로고 라벨 */
    static JLabel logo() {
        JLabel l = new JLabel("<html><span style='color:#e5383b'>CINE</span>MA</html>");
        l.setFont(Theme.font(Font.BOLD, 34));
        l.setForeground(Color.WHITE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JLabel caption(String text) {
        JLabel l = Theme.label(text, Font.BOLD, 13, Theme.DIM);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(14, 0, 6, 0));
        return l;
    }
}

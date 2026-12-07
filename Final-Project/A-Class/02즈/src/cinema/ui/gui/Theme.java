package cinema.ui.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/** 색상·폰트·공통 위젯 생성 도우미 (GUI 전체가 같은 모양을 쓰도록 한곳에 모았다). */
final class Theme {
    private Theme() {
    }

    static final Color BG = new Color(0x182026);
    static final Color HEADER = new Color(0x10171b);
    static final Color PANEL = new Color(0x263238);
    static final Color PANEL_2 = new Color(0x34454e);
    static final Color LINE = new Color(0x4a5f69);
    static final Color TEXT = new Color(0xeceff1);
    static final Color DIM = new Color(0x90a4ae);
    static final Color ACCENT = new Color(0xe5383b);
    static final Color ACCENT_DARK = new Color(0xb92b2e);
    static final Color BLUE = new Color(0x2f86c8);
    static final Color ERROR = new Color(0xff8a8a);

    static final Color SEAT = new Color(0x72777a);
    static final Color SEAT_HOVER = new Color(0x8b9093);
    static final Color SEAT_TEXT = new Color(0xdfe3e5);
    static final Color SEAT_TAKEN = new Color(0x3b474d);
    static final Color PREMIUM = new Color(0xf2b84b);
    static final Color VIP = new Color(0xb784ff);

    private static final String FAMILY = resolveFamily();

    static Font font(int style, float size) {
        return new Font(FAMILY, style, Math.round(size));
    }

    private static String resolveFamily() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[]{"Apple SD Gothic Neo", "Malgun Gothic", "맑은 고딕",
                "NanumGothic", "Noto Sans CJK KR", "Noto Sans KR"}) {
            if (installed.contains(f)) {
                return f;
            }
        }
        return Font.DIALOG;
    }

    static void installDefaults() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // 기본 룩앤필 사용
        }
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.yesButtonText", "예");
        UIManager.put("OptionPane.noButtonText", "아니오");
        UIManager.put("OptionPane.okButtonText", "확인");
        UIManager.put("OptionPane.cancelButtonText", "취소");
        UIManager.put("Button.font", font(Font.BOLD, 13));
        UIManager.put("ToolTip.background", PANEL_2);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(LINE));
        UIManager.put("ScrollBar.thumb", PANEL_2);
        UIManager.put("ScrollBar.thumbHighlight", PANEL_2);
        UIManager.put("ScrollBar.thumbShadow", PANEL_2);
        UIManager.put("ScrollBar.thumbDarkShadow", PANEL_2);
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("ScrollBar.background", BG);
    }

    // ---------- 위젯 도우미 ----------

    static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /** BoxLayout 안에서 가로 전체로 늘어나게 감싼다. */
    static JComponent fill(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return p;
    }

    static <T extends JTextField> T field(T f) {
        f.setFont(font(Font.PLAIN, 15));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBackground(PANEL_2);
        f.setOpaque(true);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return f;
    }

    static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(font(Font.PLAIN, 14));
        box.setBackground(PANEL_2);
        box.setForeground(TEXT);
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                l.setFont(font(Font.PLAIN, 14));
                l.setBackground(selected ? BLUE : PANEL_2);
                l.setForeground(TEXT);
                l.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return l;
            }
        });
        return box;
    }

    static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return sp;
    }

    // ---------- 대화상자 ----------

    private static JLabel message(String text) {
        String html = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        JLabel l = new JLabel("<html><div style='width:300px'>" + html + "</div></html>");
        l.setFont(font(Font.PLAIN, 14));
        l.setForeground(TEXT);
        return l;
    }

    static void info(Component parent, String title, String text) {
        JOptionPane.showMessageDialog(parent, message(text), title, JOptionPane.PLAIN_MESSAGE);
    }

    static void error(Component parent, String title, String text) {
        JOptionPane.showMessageDialog(parent, message(text), title, JOptionPane.PLAIN_MESSAGE);
    }

    static boolean confirm(Component parent, String title, String text) {
        return JOptionPane.showConfirmDialog(parent, message(text), title,
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.YES_OPTION;
    }
}

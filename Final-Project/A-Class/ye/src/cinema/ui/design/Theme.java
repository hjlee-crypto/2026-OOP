package cinema.ui.design;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 화면 디자인(색, 글꼴, 공통 스타일)을 한곳에 모은 클래스.
 * 색이나 글꼴을 바꾸고 싶으면 이 파일만 고치면 모든 화면에 반영된다.
 */
public final class Theme {

    // ----- 색상 (Apple 스타일 팔레트) -----
    public static final Color BACKGROUND = new Color(0xF5F5F7);   // 창 배경 (아주 옅은 회색)
    public static final Color CARD = Color.WHITE;                  // 카드 배경
    public static final Color TEXT = new Color(0x1D1D1F);          // 기본 글자
    public static final Color SUBTEXT = new Color(0x86868B);       // 보조 글자
    public static final Color ACCENT = new Color(0x0071E3);        // 강조(파랑)
    public static final Color FILL = new Color(0xE8E8ED);          // 보조 버튼·트랙
    public static final Color LINE = new Color(0xE5E5EA);          // 구분선
    public static final Color FIELD_LINE = new Color(0xD2D2D7);    // 입력칸 테두리
    public static final Color DANGER = new Color(0xFF3B30);        // 경고(빨강)
    public static final Color SELECTED_ROW = new Color(0xE8F1FC);  // 목록 선택

    public static final Color SEAT_NORMAL = new Color(0xE8E8ED);
    public static final Color SEAT_PREMIUM = new Color(0xD3E4FA);
    public static final Color SEAT_COUPLE = new Color(0xEBDDF9);
    public static final Color SEAT_VIP = new Color(0xFCE8B2);
    public static final Color SEAT_RESERVED = new Color(0xAEAEB2);

    private static final List<String> FONT_CANDIDATES = Arrays.asList(
            "Apple SD Gothic Neo", "Malgun Gothic", "맑은 고딕", "Noto Sans CJK KR", "NanumGothic");

    private static String fontName = Font.DIALOG;

    private Theme() {
        // 객체를 만들 필요가 없는 도구 클래스
    }

    /** 프로그램 시작 시 한 번 호출: 기본 모양·글꼴 설정 */
    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");   // 글자를 부드럽게
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // 실패하면 기본 모양 사용
        }

        fontName = pickFont();
        FontUIResource baseFont = new FontUIResource(font(Font.PLAIN, 13));
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, baseFont);
            }
        }

        UIManager.put("Panel.background", new ColorUIResource(BACKGROUND));
        UIManager.put("OptionPane.background", new ColorUIResource(CARD));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT));
        UIManager.put("Button.gradient", null);                     // 버튼의 입체 그라데이션 제거
        UIManager.put("Button.background", new ColorUIResource(FILL));
        UIManager.put("Button.focus", new ColorUIResource(FILL));
        UIManager.put("ComboBox.background", new ColorUIResource(CARD));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACCENT));
        UIManager.put("List.selectionBackground", new ColorUIResource(SELECTED_ROW));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.background", new ColorUIResource(CARD));
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(LINE));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }

    /** 컴퓨터에 설치된 한글 글꼴 중 Apple 느낌에 가까운 것을 고른다. */
    private static String pickFont() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String candidate : FONT_CANDIDATES) {
            if (installed.contains(candidate)) {
                return candidate;
            }
        }
        return Font.DIALOG;
    }

    public static Font font(int style, int size) {
        return new Font(fontName, style, size);
    }

    // ----- 자주 쓰는 컴포넌트 만들기 -----

    /** 굵은 제목 글자 */
    public static JLabel title(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, size));
        label.setForeground(TEXT);
        return label;
    }

    /** 일반 글자 */
    public static JLabel text(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, size));
        label.setForeground(TEXT);
        return label;
    }

    /** 회색 보조 글자 */
    public static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 12));
        label.setForeground(SUBTEXT);
        return label;
    }

    /** 배경을 칠하지 않는(투명한) 패널 - 카드 안에 넣을 때 사용 */
    public static JPanel clearPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** 입력칸을 둥근 테두리로 꾸민다. */
    public static void styleField(JComponent field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setBackground(CARD);
        field.setForeground(TEXT);
        field.setBorder(new RoundBorder(FIELD_LINE, 12, new Insets(7, 10, 7, 10)));
    }

    /** 얇은 스크롤바를 가진 스크롤 영역 */
    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        pane.getHorizontalScrollBar().setUI(new ThinScrollBarUI());
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    /** 색을 조금 어둡게 (버튼 누름 효과용) */
    public static Color darker(Color color, double amount) {
        int r = (int) (color.getRed() * (1 - amount));
        int g = (int) (color.getGreen() * (1 - amount));
        int b = (int) (color.getBlue() * (1 - amount));
        return new Color(r, g, b);
    }

    /** 경고 메시지 창 */
    public static void showMessage(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "알림", JOptionPane.WARNING_MESSAGE);
    }
}

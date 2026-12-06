package bank.ui;

import bank.domain.Money;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

final class Ui {
    static final Color NAVY = new Color(29, 67, 115);
    static final Color BLUE = new Color(28, 91, 168);
    static final Color TEXT = new Color(26, 47, 73);
    static final Color MUTED = new Color(70, 91, 117);
    static final Color CANVAS = new Color(237, 242, 248);
    static final Color PALE = new Color(222, 235, 251);
    static final Color LINE = new Color(185, 202, 222);
    static final Color GREEN = new Color(31, 113, 65);
    static final Color GREEN_PALE = new Color(226, 245, 233);
    static final Color RED = new Color(155, 41, 42);
    static final Color RED_PALE = new Color(251, 231, 230);
    private static final Font FONT = new Font("Malgun Gothic", Font.PLAIN, 13);

    private Ui() {}

    static void install() {
        // Resolving a Swing default can modify the table while initializing a lazy value.
        List<Object> keys = List.copyOf(UIManager.getLookAndFeelDefaults().keySet());
        for (Object key : keys) {
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, new FontUIResource(FONT));
        }
        UIManager.put("Panel.background", CANVAS);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Table.gridColor", new Color(225, 231, 240));
    }

    static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    static JPanel surface(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        return panel;
    }

    static JPanel section(String title, Component content) {
        JPanel panel = surface(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(LINE));
        JLabel header = heading(title, 14);
        header.setOpaque(true);
        header.setBackground(PALE);
        header.setForeground(NAVY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), padding(7, 11, 7, 11)));
        panel.add(header, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    static JPanel inset(Component content) {
        JPanel panel = surface(new BorderLayout());
        panel.setBorder(padding(10, 10, 10, 10));
        panel.add(content);
        return panel;
    }

    static JLabel heading(String text, int size) {
        JLabel label = plainLabel(text);
        label.setFont(FONT.deriveFont(Font.BOLD, size));
        return label;
    }

    static JLabel muted(String text) {
        JLabel label = plainLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    private static JLabel plainLabel(String text) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setText(text);
        return label;
    }

    static JLabel feedback(String text) {
        JLabel label = muted(text);
        label.setOpaque(true);
        label.setBackground(PALE);
        label.setBorder(padding(9, 11, 9, 11));
        return label;
    }

    static void showResult(JLabel label, String text, Color foreground, Color background) {
        label.setText(text);
        label.setForeground(foreground);
        label.setBackground(background);
    }

    static JButton primary(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setMargin(new Insets(5, 11, 5, 11));
        button.addActionListener(event -> action.run());
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        return button;
    }

    static JPanel buttons(Component... components) {
        JPanel panel = surface(new FlowLayout(FlowLayout.LEFT, 6, 3));
        for (Component component : components) panel.add(component);
        return panel;
    }

    static JPanel stack(Component... components) {
        JPanel panel = surface(new GridLayout(0, 1, 0, 5));
        for (Component component : components) panel.add(component);
        return panel;
    }

    static JScrollPane scroll(Component content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    static String won(BigDecimal value) {
        return NumberFormat.getIntegerInstance(Locale.KOREA).format(value) + "원";
    }

    static String pct(BigDecimal value) { return value.toPlainString() + "%"; }

    static BigDecimal amount(JTextField field) {
        String value = field.getText().strip();
        if (value.length() > 32 || !value.matches("-?(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]+)?")) {
            throw new IllegalArgumentException("금액의 숫자 형식을 확인하세요.");
        }
        return Money.won(new BigDecimal(value.replace(",", "")));
    }

    static final class Form extends JPanel {
        private int row;

        Form() {
            super(new GridBagLayout());
            setBackground(Color.WHITE);
        }

        Form addField(String name, JComponent field) {
            JLabel label = new JLabel(name);
            label.setLabelFor(field);
            GridBagConstraints left = constraints(0);
            left.anchor = GridBagConstraints.LINE_START;
            add(label, left);
            GridBagConstraints right = constraints(1);
            right.weightx = 1;
            right.fill = GridBagConstraints.HORIZONTAL;
            add(field, right);
            row++;
            return this;
        }

        private GridBagConstraints constraints(int column) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = column;
            constraints.gridy = row;
            constraints.insets = new Insets(4, 2, 4, 8);
            return constraints;
        }
    }

    static final class BankMark implements Icon {
        private final Color color;
        private final int size;

        BankMark(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override public int getIconHeight() { return size; }
        @Override public int getIconWidth() { return size; }

        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.scale(size / 32.0, size / 32.0);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.fillPolygon(new int[]{1, 16, 31}, new int[]{9, 1, 9}, 3);
            g.fillRect(3, 11, 26, 3);
            g.fillRect(5, 15, 4, 11);
            g.fillRect(14, 15, 4, 11);
            g.fillRect(23, 15, 4, 11);
            g.fillRect(3, 27, 26, 2);
            g.fillRect(1, 30, 30, 2);
            g.dispose();
        }
    }
}

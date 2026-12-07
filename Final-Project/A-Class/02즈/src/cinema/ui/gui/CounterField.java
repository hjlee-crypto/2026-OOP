package cinema.ui.gui;

import javax.swing.*;
import java.awt.*;

/** [ − 2 + ] 형태의 인원 선택 위젯. */
final class CounterField extends JPanel {
    private final JLabel label = Theme.label("0", Font.BOLD, 16, Theme.TEXT);
    private final RoundedButton minus = new RoundedButton("−", RoundedButton.Kind.SECONDARY).pad(11, 4);
    private final RoundedButton plus = new RoundedButton("+", RoundedButton.Kind.SECONDARY).pad(11, 4);
    private int value;
    private boolean locked;
    private boolean plusAllowed = true;
    private Runnable onChange = () -> {
    };

    CounterField() {
        super(new FlowLayout(FlowLayout.CENTER, 8, 0));
        setOpaque(false);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(24, 28));
        add(minus);
        add(label);
        add(plus);
        minus.addActionListener(e -> change(-1));
        plus.addActionListener(e -> change(1));
        update();
    }

    int getValue() {
        return value;
    }

    void setValue(int v) {
        value = Math.max(0, v);
        update();
    }

    void setOnChange(Runnable r) {
        this.onChange = r;
    }

    /** 이 유형은 선택할 수 없음 (예: 청소년 관람불가 영화의 어린이) */
    void setLocked(boolean locked) {
        this.locked = locked;
        update();
    }

    void setPlusAllowed(boolean allowed) {
        this.plusAllowed = allowed;
        update();
    }

    private void change(int delta) {
        value = Math.max(0, value + delta);
        update();
        onChange.run();
    }

    private void update() {
        label.setText(String.valueOf(value));
        label.setForeground(locked ? Theme.LINE : Theme.TEXT);
        minus.setEnabled(!locked && value > 0);
        plus.setEnabled(!locked && plusAllowed);
    }
}

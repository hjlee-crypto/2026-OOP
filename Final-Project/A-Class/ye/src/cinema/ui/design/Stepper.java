package cinema.ui.design;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** iOS 스타일 인원 조절기:  [ − ]  2  [ + ] */
public class Stepper extends JPanel {

    private final int min;
    private final int max;
    private int value;

    private final RoundButton minusButton = new RoundButton("−", Theme.FILL, Theme.TEXT, 30);
    private final RoundButton plusButton = new RoundButton("+", Theme.FILL, Theme.TEXT, 30);
    private final JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
    private Runnable onChange = () -> { };   // 값이 바뀌면 실행할 동작 (기본: 아무것도 안 함)

    public Stepper(int min, int max) {
        this.min = min;
        this.max = max;
        this.value = min;

        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        Dimension buttonSize = new Dimension(30, 30);
        minusButton.setPreferredSize(buttonSize);
        plusButton.setPreferredSize(buttonSize);
        minusButton.setFont(Theme.font(Font.BOLD, 15));
        plusButton.setFont(Theme.font(Font.BOLD, 15));
        valueLabel.setFont(Theme.font(Font.BOLD, 15));
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setPreferredSize(new Dimension(24, 30));

        minusButton.addActionListener(e -> setValue(value - 1));
        plusButton.addActionListener(e -> setValue(value + 1));

        add(minusButton);
        add(valueLabel);
        add(plusButton);
        updateButtons();
    }

    public int getValue() {
        return value;
    }

    public void setValue(int newValue) {
        if (newValue < min || newValue > max) {
            return;
        }
        value = newValue;
        valueLabel.setText(String.valueOf(value));
        updateButtons();
        onChange.run();
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    private void updateButtons() {
        minusButton.setEnabled(value > min);
        plusButton.setEnabled(value < max);
    }
}

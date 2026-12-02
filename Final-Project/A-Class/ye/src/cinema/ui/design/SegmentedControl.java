package cinema.ui.design;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** iOS 스타일 탭 전환 버튼:  ( 예매 | 조회·취소 | 매출 통계 | 관리자 ) */
public class SegmentedControl extends JPanel {

    private final List<RoundButton> buttons = new ArrayList<>();
    private int selectedIndex = 0;
    private IntConsumer onSelect = index -> { };

    public SegmentedControl(String... labels) {
        setOpaque(false);
        setLayout(new GridLayout(1, labels.length, 2, 0));
        setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));

        for (int i = 0; i < labels.length; i++) {
            RoundButton button = new RoundButton(labels[i], Theme.FILL, Theme.TEXT, 16);
            button.setBorder(BorderFactory.createEmptyBorder(7, 22, 7, 22));
            int index = i;   // 람다 안에서 쓰려면 값이 바뀌지 않는 변수여야 한다.
            button.addActionListener(e -> select(index));
            buttons.add(button);
            add(button);
        }
        updateColors();
    }

    public void select(int index) {
        selectedIndex = index;
        updateColors();
        onSelect.accept(index);
    }

    public void setOnSelect(IntConsumer onSelect) {
        this.onSelect = onSelect;
    }

    private void updateColors() {
        for (int i = 0; i < buttons.size(); i++) {
            RoundButton button = buttons.get(i);
            if (i == selectedIndex) {
                button.setColors(Theme.CARD, Theme.TEXT);
                button.setFont(Theme.font(Font.BOLD, 13));
            } else {
                button.setColors(Theme.FILL, Theme.SUBTEXT);
                button.setFont(Theme.font(Font.PLAIN, 13));
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.FILL);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2.dispose();
    }
}

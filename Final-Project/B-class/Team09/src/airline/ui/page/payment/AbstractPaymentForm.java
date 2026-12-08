package airline.ui.page.payment;

import airline.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * 결제 입력 폼들의 공통 부모.
 *
 * [상속] "라벨 위, 입력칸 아래" 모양의 칸을 격자로 배치하는 코드를 여기 한 번만 작성하고,
 *       카드·계좌이체·간편결제 폼은 addField()로 칸만 추가한다.
 * getComponent()는 자기 자신(JPanel)을 돌려주므로 하위 클래스는 구현할 필요가 없다.
 */
public abstract class AbstractPaymentForm extends JPanel implements PaymentForm {

    /** 입력칸 높이 (모든 폼 통일) */
    protected static final int FIELD_HEIGHT = 34;

    /** 하위 폼이 호출하는 공통 생성자. GridBagLayout을 쓰는 투명 패널로 만든다. */
    protected AbstractPaymentForm() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    /** 이 폼 자신을 화면에 붙일 컴포넌트로 반환한다. */
    @Override
    public JComponent getComponent() {
        return this;
    }

    /**
     * 격자의 (column, row) 위치에 "라벨 + 입력칸"을 놓는다.
     * @param width 입력칸 너비(px). 칸마다 내용 길이가 달라서 직접 정한다.
     */
    protected void addField(String label, JComponent field, int column, int row, int width) {
        JLabel title = new JLabel(label);
        title.setFont(UiTheme.font(Font.BOLD, 13));
        title.setForeground(UiTheme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setLabelFor(field);   // 제목과 입력칸 연결 (보조기기·화면 테스트가 제목으로 입력칸을 찾는다)

        field.setPreferredSize(new Dimension(width, FIELD_HEIGHT));
        field.setMinimumSize(new Dimension(width, FIELD_HEIGHT));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setFont(UiTheme.font(Font.PLAIN, 15));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder());
        box.add(title);
        box.add(Box.createVerticalStrut(4));
        box.add(field);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 14, 18);   // 칸 사이 간격: 아래 14px, 오른쪽 18px
        add(box, c);
    }

    /**
     * 격자의 (column, row) 위치에 [시연용 예시 입력] 버튼을 놓는다.
     * 발표 시연 시간을 줄이기 위한 버튼이며, 누르면 하위 폼이 넘겨준 fill 동작으로 입력칸을 채운다.
     * 위쪽에 빈 라벨을 두어 버튼이 다른 입력칸과 같은 높이에 오게 한다.
     */
    protected void addSampleButton(int column, int row, Runnable fill) {
        JButton button = UiTheme.secondaryButton("시연용 예시 입력");
        button.addActionListener(e -> fill.run());

        JLabel spacer = new JLabel(" ");
        spacer.setFont(UiTheme.font(Font.BOLD, 13));
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.add(spacer);
        box.add(Box.createVerticalStrut(4));
        box.add(button);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 14, 18);
        add(box, c);
    }

    /**
     * 남는 공간을 빈 칸으로 채워서 입력칸들이 왼쪽 위에 붙게 한다.
     * (폼마다 줄 수가 달라서, 이걸 안 하면 짧은 폼은 가운데로 떠 보인다)
     * @param column 마지막 입력칸 다음 열 번호
     */
    protected void fillRemainingSpace(int column) {
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = column;
        right.gridy = 0;
        right.weightx = 1.0;                       // 가로로 남는 공간을 이 칸이 모두 가져감
        add(Box.createHorizontalGlue(), right);

        GridBagConstraints bottom = new GridBagConstraints();
        bottom.gridx = 0;
        bottom.gridy = 99;                         // 어떤 폼보다도 아래 줄
        bottom.weighty = 1.0;                      // 세로로 남는 공간을 이 칸이 모두 가져감
        add(Box.createVerticalGlue(), bottom);
    }
}

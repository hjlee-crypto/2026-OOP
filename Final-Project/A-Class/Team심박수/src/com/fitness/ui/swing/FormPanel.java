// 패키지 경로: src/com/fitness/ui/swing/FormPanel.java
package com.fitness.ui.swing;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * "라벨 : 입력칸" 형태의 줄을 차례로 쌓는 입력 폼 패널.
 * 여러 화면에서 반복되는 GridBagLayout 코드를 한곳에 모아 중복을 없앤다.
 */
class FormPanel extends JPanel {

    private int row = 0;

    FormPanel() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        setOpaque(false);
    }

    /** 한 줄 추가 */
    FormPanel addRow(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0;
        add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(field, c);
        return this;
    }

    /** 두 칸 전체를 차지하는 줄 추가 (버튼, 카드 영역 등) */
    FormPanel addWide(JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        add(comp, c);
        return this;
    }
}

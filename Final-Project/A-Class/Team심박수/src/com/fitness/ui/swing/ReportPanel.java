// 패키지 경로: src/com/fitness/ui/swing/ReportPanel.java
package com.fitness.ui.swing;

import com.fitness.domain.activity.food.NutritionFacts;
import com.fitness.service.DailyReport;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * 오늘 리포트 요약 영역: 섭취·소모·순 섭취 카드 + 목표 대비 진행 막대 + 판정 결과.
 * [SRP] DailyReport를 "보여 주는 것"만 한다. 계산은 ReportService가 이미 끝낸 상태로 받는다.
 */
class ReportPanel extends JPanel {

    static final Color INTAKE_COLOR = new Color(0xE8, 0x7A, 0x1E);   // 섭취: 주황
    static final Color BURN_COLOR = new Color(0x1F, 0x77, 0xB4);     // 소모: 파랑
    private static final Color OK_COLOR = new Color(0x2E, 0x9E, 0x4F);
    private static final Color WARN_COLOR = new Color(0xD9, 0x8E, 0x04);
    private static final Color OVER_COLOR = new Color(0xD6, 0x27, 0x28);

    private final JLabel intakeValue = valueLabel(INTAKE_COLOR);
    private final JLabel burnValue = valueLabel(BURN_COLOR);
    private final JLabel netValue = valueLabel(Color.DARK_GRAY);
    private final JProgressBar progress = new JProgressBar(0, 150);
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel recommendationLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel nutritionLabel = new JLabel(" ");   // 영양소 합계

    ReportPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("일일 리포트"),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.add(card("총 섭취", intakeValue));
        cards.add(card("총 소모", burnValue));
        cards.add(card("순 섭취 (섭취 − 소모)", netValue));

        progress.setStringPainted(true);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 15f));

        nutritionLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDD, 0xDD, 0xDD)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.add(nutritionLabel, BorderLayout.NORTH);
        bottom.add(progress, BorderLayout.CENTER);
        JPanel result = new JPanel(new GridLayout(2, 1));
        result.add(statusLabel); result.add(recommendationLabel);
        bottom.add(result, BorderLayout.SOUTH);

        add(cards, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        clear();
    }

    /** 리포트 표시 */
    void show(DailyReport r) {
        intakeValue.setText(String.format("%,.0f kcal", r.getTotalIntake()));
        burnValue.setText(String.format("%,.0f kcal", r.getTotalBurned()));
        netValue.setText(String.format("%,.0f kcal", r.getNetCalories()));

        int percent = (int) Math.round(Math.max(0, r.getComparisonCalories()) / r.getTargetCalories() * 100);
        progress.setValue(Math.min(percent, progress.getMaximum()));
        progress.setString(String.format("목표 %,.1f kcal 대비 %d%%", r.getTargetCalories(), percent));

        Color c = switch (r.getStatus()) {
            case ACHIEVED -> OK_COLOR;
            case UNDER -> WARN_COLOR;
            case OVER -> OVER_COLOR;
        };
        progress.setForeground(c);
        statusLabel.setForeground(c);
        statusLabel.setText("결과: " + r.getStatus().getLabel() + (r.usesAutomaticGoal() ? " (총 섭취 기준)" : " (순 섭취 기준)"));
        statusLabel.setToolTipText(r.getRecommendation());

        recommendationLabel.setText(r.getRecommendation());
        NutritionFacts n = r.getNutrition();
        double[] ratio = n.macroEnergyRatio();
        nutritionLabel.setText(String.format("<html>"
                + "<b>영양소 합계</b> &nbsp; 탄수화물 <b>%.0fg</b> (당류 %.0f · 식이섬유 %.0f) &nbsp;|&nbsp; "
                + "단백질 <b>%.0fg</b> &nbsp;|&nbsp; 지방 <b>%.0fg</b> (포화 %.0f · 트랜스 %.1f)<br>"
                + "콜레스테롤 %,.0fmg &nbsp;|&nbsp; 나트륨 <font color='%s'><b>%,.0fmg</b>%s</font>"
                + " &nbsp;|&nbsp; 열량 비율 탄:단:지 = %.0f : %.0f : %.0f</html>",
                n.getCarbohydrate(), n.getSugars(), n.getDietaryFiber(), n.getProtein(),
                n.getFat(), n.getSaturatedFat(), n.getTransFat(), n.getCholesterolMg(),
                r.isSodiumOver() ? "#D62728" : "#333333", n.getSodiumMg(),
                r.isSodiumOver() ? " (권고량 2,000mg 초과)" : "",
                ratio[0], ratio[1], ratio[2]));
    }

    /** 프로필이 없을 때 */
    void clear() {
        intakeValue.setText("-");
        burnValue.setText("-");
        netValue.setText("-");
        progress.setValue(0);
        progress.setString("조회할 기록이 없습니다");
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setText(" ");
        recommendationLabel.setText(" ");
        nutritionLabel.setText("<html><b>영양소 합계</b> &nbsp; -<br>&nbsp;</html>");
    }

    // ---- 도우미 ----
    private static JLabel valueLabel(Color color) {
        JLabel l = new JLabel("-", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
        l.setForeground(color);
        return l;
    }

    private static JPanel card(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDD, 0xDD, 0xDD)),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setForeground(Color.GRAY);
        p.add(t, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }
}

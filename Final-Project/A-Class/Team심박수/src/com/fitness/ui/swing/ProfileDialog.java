// 패키지 경로: src/com/fitness/ui/swing/ProfileDialog.java
package com.fitness.ui.swing;

import com.fitness.domain.user.*;
import com.fitness.domain.goal.*;
import javax.swing.JComboBox;
import com.fitness.ui.InputValidator;
import com.fitness.ui.exception.InvalidInputException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * 프로필 등록·수정 창 (모달 대화상자).
 *
 * 수정할 때 값 하나만 잘못돼도 일부만 바뀌는 일이 없도록,
 * 먼저 임시 User를 만들어 전체 값을 검증한 뒤 통과하면 실제 객체에 반영한다.
 */
class ProfileDialog extends JDialog {

    private final JTextField nameField = new JTextField(14);
    private final JTextField ageField = new JTextField(14);
    private final JTextField heightField = new JTextField(14);
    private final JTextField weightField = new JTextField(14);
    private final JTextField targetField = new JTextField(14);

    private final JComboBox<Sex> sexBox = new JComboBox<>(Sex.values());
    private final JComboBox<ActivityLevel> levelBox = new JComboBox<>(ActivityLevel.values());
    private final JComboBox<String> goalBox = new JComboBox<>(new String[]{"수동 목표", "감량", "증량", "유지"});
    private final User original;   // 수정 대상 (신규 등록이면 null)
    private User result;           // 저장 결과 (취소하면 null)

    private ProfileDialog(JFrame owner, User original) {
        super(owner, original == null ? "프로필 등록" : "프로필 수정", true);
        this.original = original;

        if (original != null) {
            nameField.setText(original.getName());
            ageField.setText(String.valueOf(original.getAge()));
            heightField.setText(String.valueOf(original.getHeightCm()));
            weightField.setText(String.valueOf(original.getWeightKg()));
            targetField.setText(String.valueOf(original.getManualTargetCalories()));
            if (original.getSex() != null) sexBox.setSelectedItem(original.getSex());
            if (original.getActivityLevel() != null) levelBox.setSelectedItem(original.getActivityLevel());
            if (original.getGoal() != null) goalBox.setSelectedItem(original.getGoal().getLabel());
        }

        FormPanel form = new FormPanel()
                .addRow("이름", nameField)
                .addRow("나이 (10~120)", ageField)
                .addRow("키 cm (100~250)", heightField)
                .addRow("체중 kg (20~300)", weightField)
                .addRow("성별 (자동 계산용)", sexBox)
                .addRow("활동량", levelBox)
                .addRow("목표 방식 (자동: 성인용)", goalBox)
                .addRow("수동 목표 kcal (1000~5000)", targetField);
        goalBox.addActionListener(e -> targetField.setEnabled(goalBox.getSelectedIndex() == 0));
        targetField.setEnabled(goalBox.getSelectedIndex() == 0);

        JButton save = new JButton("저장");
        JButton cancel = new JButton("취소");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(save);   // Enter = 저장

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** 창을 띄우고, 저장하면 User를 반환 (취소하면 null) */
    static User show(JFrame owner, User current) {
        ProfileDialog dialog = new ProfileDialog(owner, current);
        dialog.setVisible(true);   // 모달: 창이 닫힐 때까지 여기서 대기
        return dialog.result;
    }

    private void onSave() {
        try {
            String name = InputValidator.parseText(nameField.getText(), "이름");
            int age = InputValidator.parseInt(ageField.getText(), "나이", 10, 120);
            double height = InputValidator.parseDouble(heightField.getText(), "키", 100, 250);
            double weight = InputValidator.parseDouble(weightField.getText(), "체중", 20, 300);
            Goal goal = switch (goalBox.getSelectedIndex()) {
                case 1 -> new WeightLoss(); case 2 -> new MuscleGain(); case 3 -> new Maintenance(); default -> null;
            };
            Sex sex = (Sex) sexBox.getSelectedItem();
            ActivityLevel level = (ActivityLevel) levelBox.getSelectedItem();
            double target = goal == null ? InputValidator.parseDouble(targetField.getText(), "목표 칼로리", 1000, 5000) : (original == null ? 2000 : original.getManualTargetCalories());

            User validated = new User(name, age, height, weight, target);   // 전체 검증
            validated.setGoalProfile(sex, level, goal);
            if (original == null) {
                result = validated;
            } else {
                // 기존 객체를 유지해야 저장소의 기록과 연결이 끊기지 않는다
                original.setGoalProfile(null, null, null);
                original.setName(name);
                original.setAge(age);
                original.setHeightCm(height);
                original.setWeightKg(weight);
                original.setTargetCalories(target);
                original.setGoalProfile(sex, level, goal);
                result = original;
            }
            dispose();
        } catch (InvalidInputException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
        }
    }
}

// 패키지 경로: src/com/fitness/ui/swing/ActivityFormPanel.java
package com.fitness.ui.swing;

import com.fitness.domain.activity.Activity;
import com.fitness.domain.activity.food.Food;
import com.fitness.domain.activity.food.FoodCategory;
import com.fitness.domain.activity.food.NutritionFacts;
import com.fitness.domain.activity.workout.Cardio;
import com.fitness.domain.activity.workout.Flexibility;
import com.fitness.domain.activity.workout.CardioType;
import com.fitness.domain.activity.workout.Intensity;
import com.fitness.domain.activity.workout.Weight;
import com.fitness.domain.activity.workout.WeightType;
import com.fitness.domain.user.User;
import com.fitness.ui.InputValidator;
import com.fitness.ui.exception.InvalidInputException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 운동·식단 입력 탭 (유산소 | 무산소 | 식단).
 *
 * [SRP] 입력값을 읽어 Activity 객체를 "만드는 것"까지만 책임진다.
 *       만든 객체를 어디에 저장할지는 생성자로 받은 onAdd(콜백)에 맡긴다.
 *
 * - 운동: 이름을 직접 적지 않고 목록(CardioType, WeightType)에서 고른다 → 종류별 MET·계수 적용
 * - 식단: 영양성분표 9개 항목을 입력 → 식품군(Carbs/Protein/General)별 환산계수로 열량 계산
 */
class ActivityFormPanel extends JPanel {

    private static final Color HINT_COLOR = new Color(0x1F, 0x77, 0xB4);
    private static final Color ERROR_COLOR = new Color(0xC0, 0x39, 0x2B);

    private final Supplier<User> userSupplier;
    private final Consumer<Activity> onAdd;

    // ---- 유산소 입력칸 ----
    private final JTabbedPane cardioTabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.WRAP_TAB_LAYOUT);
    private final JComboBox<Intensity> intensity = new JComboBox<>(Intensity.values());
    private final JTextField cardioMinutes = new JTextField("30", 8);
    private final JLabel cardioHint = hintLabel();

    // ---- 무산소 입력칸 ----
    private final JComboBox<WeightType> weightType = new JComboBox<>(WeightType.values());
    private final JTextField liftedKg = new JTextField(8);
    private final JTextField sets = new JTextField(8);
    private final JTextField reps = new JTextField(8);
    private final JTextField weightMinutes = new JTextField("20", 8);
    private final JLabel weightHint = hintLabel();

    // ---- 식단 입력칸 ----
    private final JComboBox<FoodCategory> foodType = new JComboBox<>(FoodCategory.values());
    private final JTextField foodName = new JTextField(8);
    private final JTextField foodGrams = new JTextField(8);
    private final JTextField referenceGrams = new JTextField("100", 8);
    private final JTextField carbohydrate = new JTextField(8);
    private final JTextField sugars = new JTextField(8);
    private final JTextField dietaryFiber = new JTextField(8);
    private final JTextField protein = new JTextField(8);
    private final JTextField fat = new JTextField(8);
    private final JTextField saturatedFat = new JTextField(8);
    private final JTextField transFat = new JTextField(8);
    private final JTextField cholesterol = new JTextField(8);
    private final JTextField sodium = new JTextField(8);
    private final JLabel foodHint = hintLabel();

    ActivityFormPanel(Supplier<User> userSupplier, Consumer<Activity> onAdd) {
        super(new BorderLayout());
        this.userSupplier = userSupplier;
        this.onAdd = onAdd;

        intensity.setSelectedItem(Intensity.MEDIUM);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("유산소", buildCardioTab());
        tabs.addTab("무산소", buildWeightTab());
        tabs.addTab("유연성", buildFlexibilityTab());
        tabs.addTab("식단", buildFoodTab());
        add(tabs, BorderLayout.CENTER);
        setPreferredSize(new Dimension(320, 0));

        // 값이 바뀔 때마다 예상 칼로리 안내 갱신
        intensity.addActionListener(e -> updateHints());
        weightType.addActionListener(e -> updateHints());
        foodType.addActionListener(e -> updateHints());
        for (JTextField f : new JTextField[]{cardioMinutes, foodGrams, referenceGrams, carbohydrate, sugars,
                dietaryFiber, protein, fat, saturatedFat, transFat, cholesterol, sodium}) {
            onTextChange(f, this::updateHints);
        }
        updateHints();
    }

    // ===================== 탭 구성 =====================

    private JComponent buildCardioTab() {
        JButton add = new JButton("유산소 기록 추가");
        add.addActionListener(e -> submit(this::buildCardio));
        FormPanel form = new FormPanel()
                .addRow("강도", intensity)
                .addRow("시간 (분)", cardioMinutes)
                .addWide(cardioHint)
                .addWide(add);

        // CardioType 목록에서 세부 탭을 자동 생성한다.
        for (CardioType type : CardioType.values()) {
            JPanel page = new JPanel(new BorderLayout());
            cardioTabs.addTab(type.getDisplayName(), page);
        }
        cardioTabs.setSelectedIndex(CardioType.RUNNING.ordinal());
        JPanel initialPage = (JPanel) cardioTabs.getSelectedComponent();
        initialPage.add(form, BorderLayout.NORTH);

        // 선택한 운동 탭에 공통 입력 폼을 옮겨 입력값을 유지한다.
        cardioTabs.addChangeListener(e -> {
            JPanel page = (JPanel) cardioTabs.getSelectedComponent();
            if (page == null) return;
            page.add(form, BorderLayout.NORTH);
            page.revalidate();
            page.repaint();
            updateHints();
        });
        return cardioTabs;
    }

    private CardioType selectedCardioType() {
        return CardioType.values()[cardioTabs.getSelectedIndex()];
    }

    private JComponent buildWeightTab() {
        JButton add = new JButton("무산소 기록 추가");
        add.addActionListener(e -> submit(this::buildWeight));
        return wrap(new FormPanel()
                .addRow("운동 선택", weightType)
                .addRow("중량 kg", liftedKg)
                .addRow("세트 수", sets)
                .addRow("세트당 반복", reps)
                .addRow("시간 (분)", weightMinutes)
                .addWide(weightHint)
                .addWide(add));
    }

    private JComponent buildFlexibilityTab() {
        JTextField minutes = new JTextField("20", 8);
        JButton add = new JButton("스트레칭 기록 추가");
        add.addActionListener(e -> submit(user -> new Flexibility(InputValidator.parseInt(minutes.getText(), "시간", 1, 600), user.getWeightKg())));
        return wrap(new FormPanel().addWide(new JLabel("스트레칭 (MET 2.3, 수업용 추정)"))
                .addRow("시간 (분)", minutes).addWide(add));
    }

    private JComponent buildFoodTab() {
        JButton add = new JButton("식단 기록 추가");
        add.addActionListener(e -> submit(this::buildFood));

        JLabel section = new JLabel("<html><b>영양성분</b> (기준량당 · <font color='#C0392B'>*</font> 필수, 빈칸 = 0)</html>");
        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xCC, 0xCC, 0xCC)),
                BorderFactory.createEmptyBorder(6, 0, 0, 0)));

        JComponent form = wrap(new FormPanel()
                .addRow("종류", foodType)
                .addRow("음식 이름", foodName)
                .addRow("먹은 양 (g)", foodGrams)
                .addRow("기준량 (g당)", referenceGrams)
                .addWide(section)
                .addRow("* 탄수화물 g", carbohydrate)
                .addRow("   └ 당류 g", sugars)
                .addRow("   └ 식이섬유 g", dietaryFiber)
                .addRow("* 단백질 g", protein)
                .addRow("* 지방 g", fat)
                .addRow("   └ 포화지방 g", saturatedFat)
                .addRow("   └ 트랜스지방 g", transFat)
                .addRow("콜레스테롤 mg", cholesterol)
                .addRow("나트륨 mg", sodium)
                .addWide(foodHint)
                .addWide(add));

        JScrollPane scroll = new JScrollPane(form);   // 화면이 작아도 모든 칸이 보이도록
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** 폼을 탭 위쪽에 붙이고 남는 공간은 아래로 */
    private JPanel wrap(JPanel form) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        p.add(form, BorderLayout.NORTH);
        return p;
    }

    // ===================== 예상 칼로리 안내 =====================

    /** 프로필이 바뀌었을 때 SwingUI에서도 호출한다 */
    void updateHints() {
        // 유산소
        CardioType type = selectedCardioType();
        Intensity level = (Intensity) intensity.getSelectedItem();
        double met = type.getMet(level);
        User user = userSupplier.get();
        String estimate;
        if (user == null) {
            estimate = "프로필을 등록하면 예상 칼로리가 표시됩니다";
        } else {
            double perHour = met * user.getWeightKg();
            Integer min = tryParseMinutes(cardioMinutes.getText());
            estimate = (min == null)
                    ? String.format("1시간에 약 %,.0f kcal 소모", perHour)
                    : String.format("%d분 → 약 %,.0f kcal 소모", min, perHour * min / 60.0);
        }
        cardioHint.setText(String.format("<html>%s · %s → MET %.1f<br>%s</html>", type, level, met, estimate));

        // 무산소
        WeightType w = (WeightType) weightType.getSelectedItem();
        weightHint.setText(String.format("<html>%s · 운동 계수 %.1f<br>"
                + "(여러 관절·큰 근육을 쓰는 운동일수록 계수가 큼)</html>", w, w.getFactor()));

        // 식단: 입력 중인 값으로 미리 객체를 만들어 본다 (오류면 이유를 표시)
        String factors = factorText();
        try {
            Food preview = buildFood(null);
            foodHint.setForeground(HINT_COLOR);
            foodHint.setText(String.format("<html>%s<br>예상: 약 <b>%,.0f kcal</b> 섭취<br>(%s)</html>",
                    factors, preview.calculateCalories(), preview.getNutrition().toMacroString()));
        } catch (InvalidInputException | IllegalArgumentException e) {
            boolean empty = foodGrams.getText().isBlank() && carbohydrate.getText().isBlank()
                    && protein.getText().isBlank() && fat.getText().isBlank();
            foodHint.setForeground(empty ? HINT_COLOR : ERROR_COLOR);
            foodHint.setText(String.format("<html>%s<br>%s</html>", factors,
                    empty ? "값을 입력하면 예상 칼로리가 표시됩니다" : "※ " + e.getMessage()));
        }
    }

    /** 선택한 식품군의 열량 환산계수 안내 (각 클래스의 상수를 그대로 사용) */
    private String factorText() {
        return ((FoodCategory) foodType.getSelectedItem()).factorText();
    }

    private Integer tryParseMinutes(String raw) {
        try {
            int m = Integer.parseInt(raw.trim());
            return (m >= 1 && m <= 600) ? m : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ===================== 객체 생성 =====================

    /** 입력값 → 객체 생성 과정에서 InvalidInputException을 던질 수 있는 함수 */
    @FunctionalInterface
    private interface ActivityBuilder {
        Activity build(User user) throws InvalidInputException;
    }

    /** 공통 처리: 프로필 확인 → 객체 생성 → 콜백 전달, 실패하면 경고창 (프로그램은 계속 실행) */
    private void submit(ActivityBuilder builder) {
        User user = userSupplier.get();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "먼저 프로필을 등록해 주세요.", "안내", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Activity activity = builder.build(user);
            onAdd.accept(activity);
        } catch (InvalidInputException e) {                             // 형식·범위 오류
            JOptionPane.showMessageDialog(this, e.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | NullPointerException e) {   // 도메인 규칙 위반
            JOptionPane.showMessageDialog(this, e.getMessage(), "저장할 수 없음", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Activity buildCardio(User user) throws InvalidInputException {
        int min = InputValidator.parseInt(cardioMinutes.getText(), "시간", 1, 600);
        return new Cardio(selectedCardioType(), min, user.getWeightKg(),
                (Intensity) intensity.getSelectedItem());
    }

    private Activity buildWeight(User user) throws InvalidInputException {
        double kg = InputValidator.parseDouble(liftedKg.getText(), "중량", 0, 500);
        int s = InputValidator.parseInt(sets.getText(), "세트 수", 1, 50);
        int r = InputValidator.parseInt(reps.getText(), "세트당 반복", 1, 200);
        int min = InputValidator.parseInt(weightMinutes.getText(), "시간", 1, 600);
        return new Weight((WeightType) weightType.getSelectedItem(), min, user.getWeightKg(), kg, s, r);
    }

    /** @param user 음식 생성에는 사용자 정보가 필요 없다 (미리보기에서는 null로 호출) */
    private Food buildFood(User user) throws InvalidInputException {
        String name = foodName.getText().isBlank() && user == null
                ? "미리보기"                                         // 미리보기에서는 이름이 없어도 계산
                : InputValidator.parseText(foodName.getText(), "음식 이름");
        double grams = InputValidator.parseDouble(foodGrams.getText(), "먹은 양", 1, 5000);
        double ref = InputValidator.parseDouble(referenceGrams.getText(), "기준량", 1, 5000);

        NutritionFacts facts = NutritionFacts.builder(ref)
                .carbohydrate(InputValidator.parseDouble(carbohydrate.getText(), "탄수화물", 0, 5000))
                .sugars(InputValidator.parseOptionalDouble(sugars.getText(), "당류", 0, 5000))
                .dietaryFiber(InputValidator.parseOptionalDouble(dietaryFiber.getText(), "식이섬유", 0, 5000))
                .protein(InputValidator.parseDouble(protein.getText(), "단백질", 0, 5000))
                .fat(InputValidator.parseDouble(fat.getText(), "지방", 0, 5000))
                .saturatedFat(InputValidator.parseOptionalDouble(saturatedFat.getText(), "포화지방", 0, 5000))
                .transFat(InputValidator.parseOptionalDouble(transFat.getText(), "트랜스지방", 0, 5000))
                .cholesterolMg(InputValidator.parseOptionalDouble(cholesterol.getText(), "콜레스테롤", 0, 100000))
                .sodiumMg(InputValidator.parseOptionalDouble(sodium.getText(), "나트륨", 0, 100000))
                .build();

        return ((FoodCategory) foodType.getSelectedItem()).create(name, grams, facts);
    }

    /** 식단 추가에 성공하면 다음 음식을 바로 입력할 수 있도록 칸을 비운다 (기준량은 유지) */
    void clearFoodFields() {
        for (JTextField f : new JTextField[]{foodName, foodGrams, carbohydrate, sugars, dietaryFiber,
                protein, fat, saturatedFat, transFat, cholesterol, sodium}) {
            f.setText("");
        }
    }

    // ===================== 도우미 =====================

    private static JLabel hintLabel() {
        JLabel l = new JLabel(" ");
        l.setForeground(HINT_COLOR);
        l.setFont(l.getFont().deriveFont(Font.PLAIN));
        l.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        return l;
    }

    private static void onTextChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }
}

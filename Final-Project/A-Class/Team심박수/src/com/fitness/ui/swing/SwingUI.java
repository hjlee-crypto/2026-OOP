// 패키지 경로: src/com/fitness/ui/swing/SwingUI.java
package com.fitness.ui.swing;

import com.fitness.domain.activity.Activity;
import com.fitness.domain.activity.food.Food;
import com.fitness.domain.record.DailyRecord;
import com.fitness.domain.user.User;
import com.fitness.repository.RecordRepository;
import com.fitness.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Swing 기반 메인 창.
 *
 * [SRP] 화면 배치와 이벤트 연결만 담당한다. 콘솔 버전(ConsoleUI)과 똑같이
 *       RecordRepository·ReportService·도메인 클래스를 "그대로" 재사용한다.
 *       → 화면이 바뀌어도 아래 계층은 한 줄도 수정하지 않았다는 점이 SRP의 효과다.
 *
 * 화면 구성
 *  ┌──────────── 상단: 제목 · 사용자 정보 · [프로필] 버튼 ─────────────┐
 *  │ 왼쪽: 운동/식단 입력 탭 │ 가운데: 오늘 기록 표 · [선택 삭제]        │
 *  │                        │ 아래: 리포트(섭취/소모/순섭취, 목표 막대)  │
 *  └──────────────────────────────────────────────────────────────────┘
 */
public final class SwingUI extends JFrame {

    private static final String[] COLUMNS = {"#", "구분", "클래스", "상세 내용", "칼로리"};

    private final RecordRepository repository;
    private final ReportService reportService;
    private User user;
    private LocalDate selectedDate = LocalDate.now();
    private final JLabel dateLabel = new JLabel();

    private final JLabel userLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }   // 표에서 직접 수정 금지
    };
    private final JTable table = new JTable(tableModel);
    private final ReportPanel reportPanel = new ReportPanel();
    private final ActivityFormPanel formPanel;

    public SwingUI(RecordRepository repository, ReportService reportService) {
        super("맞춤형 피트니스 & 식단 관리 시스템");
        this.repository = Objects.requireNonNull(repository);
        this.reportService = Objects.requireNonNull(reportService);
        this.formPanel = new ActivityFormPanel(() -> user, this::addActivity);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(buildContent());
        setMinimumSize(new Dimension(1040, 700));
        pack();
        setLocationRelativeTo(null);
        refresh();
    }

    /** GUI 시작 (Main에서 호출). Swing 화면은 이벤트 디스패치 스레드에서 만들어야 안전하다. */
    public static void launch(RecordRepository repository, ReportService reportService) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());   // Mac이면 Mac 스타일
            } catch (Exception ignored) {
                // 기본 Look&Feel 사용
            }
            SwingUI ui = new SwingUI(repository, reportService);
            ui.setVisible(true);
            ui.editProfile();   // 시작하자마자 프로필 등록 창
        });
    }

    // ===================== 화면 구성 =====================

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.WEST);
        root.add(buildCenter(), BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("맞춤형 피트니스 & 식단 관리");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JButton profileButton = new JButton("프로필 등록/수정");
        profileButton.addActionListener(e -> editProfile());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(userLabel);
        right.add(profileButton);

        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {30, 50, 80, 420, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(4).setCellRenderer(new CalorieRenderer());

        JButton deleteButton = new JButton("선택 기록 삭제");
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel tableArea = new JPanel(new BorderLayout(0, 6));
        tableArea.setBorder(BorderFactory.createTitledBorder("날짜별 기록"));
        JButton dateButton = new JButton("날짜 조회");
        dateButton.addActionListener(e -> chooseDate());
        JButton todayButton = new JButton("오늘");
        todayButton.addActionListener(e -> { selectedDate = LocalDate.now(); refresh(); });
        JPanel dates = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dates.add(dateLabel); dates.add(dateButton); dates.add(todayButton);
        tableArea.add(dates, BorderLayout.NORTH);
        tableArea.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(deleteButton);
        tableArea.add(buttons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.add(tableArea, BorderLayout.CENTER);
        center.add(reportPanel, BorderLayout.SOUTH);
        return center;
    }

    // ===================== 이벤트 처리 =====================

    private void editProfile() {
        User saved = ProfileDialog.show(this, user);
        if (saved != null) {
            user = saved;
            if (user.getGoal() != null) JOptionPane.showMessageDialog(this,
                    String.format("BMR %.1f kcal%nTDEE %.1f kcal%n%s 목표 %.1f kcal%n성인용 수업 예시이며 실제 식단 처방이 아닙니다.",
                            user.calculateBmr(), user.calculateTdee(), user.getGoal().getLabel(), user.getTargetCalories()), "자동 목표 계산", JOptionPane.INFORMATION_MESSAGE);
            formPanel.updateHints();   // 체중이 바뀌면 예상 칼로리도 다시 계산
            refresh();
        }
    }

    /** ActivityFormPanel이 객체를 만들면 호출된다 */
    private void addActivity(Activity activity) {
        todayRecord().addActivity(activity);
        selectedDate = LocalDate.now();
        if (activity.isIntake()) {
            formPanel.clearFoodFields();   // 다음 음식을 바로 입력할 수 있도록
        }
        refresh();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (user == null || row < 0) {
            JOptionPane.showMessageDialog(this, "삭제할 기록을 표에서 선택해 주세요.", "안내", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        DailyRecord record = repository.findByDate(user, selectedDate).orElse(null);
        if (record == null) return;
        Activity target = record.getActivities().get(row);
        int answer = JOptionPane.showConfirmDialog(this, target.getDetails() + "\n이 기록을 삭제할까요?",
                "기록 삭제", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            record.removeActivity(target);
            refresh();
        }
    }

    /** 사용자 정보·표·리포트를 현재 상태로 다시 그린다 */
    private void refresh() {
        tableModel.setRowCount(0);
        dateLabel.setText(selectedDate.toString());
        if (user == null) {
            userLabel.setText("사용자: (미등록)");
            reportPanel.clear();
            return;
        }
        userLabel.setText(String.format("%s · %.1fkg · BMI %.1f · 목표 %,.1f kcal",
                user.getName(), user.getWeightKg(), user.calculateBmi(), user.getTargetCalories()));
        if (user.getGoal() != null) userLabel.setToolTipText(String.format("%s · BMR %.1f · TDEE %.1f kcal", user.getGoal().getLabel(), user.calculateBmr(), user.calculateTdee()));
        else userLabel.setToolTipText(null);

        DailyRecord record = repository.findByDate(user, selectedDate).orElse(null);
        if (record == null || record.isEmpty()) { reportPanel.clear(); return; }
        List<Activity> list = record.getActivities();
        for (int i = 0; i < list.size(); i++) {
            Activity a = list.get(i);
            boolean intake = a.isIntake();
            double kcal = a.calculateCalories();   // 다형성: 실제 타입별 계산식 실행
            tableModel.addRow(new Object[]{
                    i + 1,
                    intake ? "섭취" : "소모",
                    a.getClass().getSimpleName(),
                    a.getDetails(),
                    String.format("%s%,.0f", intake ? "+" : "−", kcal)
            });
        }
        reportPanel.show(reportService.generateReport(record));
    }

    private void chooseDate() {
        String text = JOptionPane.showInputDialog(this, "조회 날짜 (YYYY-MM-DD)", selectedDate.toString());
        if (text == null) return;
        try { selectedDate = LocalDate.parse(text.trim()); refresh(); }
        catch (java.time.format.DateTimeParseException e) { JOptionPane.showMessageDialog(this, "날짜 형식이 올바르지 않습니다."); }
    }
    private DailyRecord todayRecord() {
        return repository.findOrCreate(user, LocalDate.now());
    }

    /** 칼로리 칸: 섭취(+)는 주황, 소모(−)는 파랑, 오른쪽 정렬 */
    private static class CalorieRenderer extends DefaultTableCellRenderer {
        CalorieRenderer() { setHorizontalAlignment(RIGHT); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            if (!selected) {
                String s = String.valueOf(value);
                c.setForeground(s.startsWith("+") ? ReportPanel.INTAKE_COLOR : ReportPanel.BURN_COLOR);
            }
            setFont(getFont().deriveFont(Font.BOLD));
            return c;
        }
    }
}

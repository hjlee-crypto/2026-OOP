package cinema.ui;

import cinema.exception.CinemaException;
import cinema.model.Movie;
import cinema.model.ScreenType;
import cinema.model.Screening;
import cinema.model.layout.SeatLayout;
import cinema.model.layout.StandardLayout;
import cinema.model.layout.VipLayout;
import cinema.service.CinemaService;
import cinema.ui.design.CardPanel;
import cinema.ui.design.FlatComboBoxUI;
import cinema.ui.design.RoundButton;
import cinema.ui.design.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** 관리자 화면: 영화 등록, 상영 회차 등록 */
public class AdminPanel extends JPanel implements Refreshable {

    private static final String[] AGE_OPTIONS = {"전체", "12", "15", "19"};

    private final CinemaService cinemaService;

    // 영화 등록 입력칸
    private final JTextField titleField = new JTextField();
    private final JComboBox<String> ageBox = new JComboBox<>(AGE_OPTIONS);
    private final JTextField runningField = new JTextField();

    // 회차 등록 입력칸
    private final JComboBox<Movie> movieBox = new JComboBox<>();
    private final JTextField timeField = new JTextField("19:00");
    private final JComboBox<ScreenType> typeBox = new JComboBox<>(ScreenType.values());
    private final JComboBox<SeatLayout> layoutBox = new JComboBox<>(
            new SeatLayout[]{new StandardLayout(), new VipLayout()});

    private final JTextArea listArea = new JTextArea();

    public AdminPanel(CinemaService cinemaService) {
        this.cinemaService = cinemaService;

        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        Theme.styleField(titleField);
        Theme.styleField(runningField);
        Theme.styleField(timeField);

        RoundButton addMovieButton = RoundButton.primary("영화 등록");
        RoundButton addScreeningButton = RoundButton.primary("회차 등록");
        addMovieButton.addActionListener(e -> addMovie());
        addScreeningButton.addActionListener(e -> addScreening());

        JPanel forms = Theme.clearPanel(new GridLayout(1, 2, 16, 0));
        forms.add(formCard("영화 등록", addMovieButton,
                formRow("제목", titleField),
                formRow("관람 등급", ageBox),
                formRow("상영 시간(분)", runningField)));
        forms.add(formCard("상영 회차 등록", addScreeningButton,
                formRow("영화", movieBox),
                formRow("시작 시간", timeField),
                formRow("상영 형태", typeBox),
                formRow("상영관", layoutBox)));
        add(forms, BorderLayout.NORTH);

        CardPanel listCard = new CardPanel(new BorderLayout(0, 12));
        listCard.add(Theme.title("등록 현황", 17), BorderLayout.NORTH);
        listArea.setEditable(false);
        listArea.setOpaque(false);
        listArea.setFont(Theme.font(Font.PLAIN, 13));
        listArea.setForeground(Theme.TEXT);
        listCard.add(Theme.scroll(listArea), BorderLayout.CENTER);
        add(listCard, BorderLayout.CENTER);

        refresh();
    }

    private JPanel formCard(String title, RoundButton button, JPanel... rows) {
        CardPanel card = new CardPanel(new BorderLayout());
        JPanel box = Theme.clearPanel(null);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel titleLabel = Theme.title(title, 17);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(titleLabel);
        box.add(Box.createVerticalStrut(14));
        for (JPanel row : rows) {
            box.add(row);
            box.add(Box.createVerticalStrut(10));
        }
        JPanel buttonRow = Theme.clearPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(button);
        box.add(buttonRow);
        card.add(box, BorderLayout.CENTER);
        return card;
    }

    private JPanel formRow(String name, JComponent field) {
        JPanel row = Theme.clearPanel(new BorderLayout(12, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel label = Theme.text(name, 13);
        label.setPreferredSize(new Dimension(100, 36));
        if (field instanceof JComboBox) {
            FlatComboBoxUI.apply((JComboBox<?>) field);
        }
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void addMovie() {
        try {
            String ageText = (String) ageBox.getSelectedItem();
            int ageLimit = "전체".equals(ageText) ? 0 : Integer.parseInt(ageText);
            int runningTime = Integer.parseInt(runningField.getText().trim());

            Movie movie = cinemaService.addMovie(titleField.getText(), ageLimit, runningTime);
            JOptionPane.showMessageDialog(this, movie + " 영화를 등록했습니다.");
            titleField.setText("");
            runningField.setText("");
            refresh();
        } catch (NumberFormatException ex) {
            Theme.showMessage(this, "상영 시간은 숫자로 입력하세요.");
        } catch (IllegalArgumentException | CinemaException ex) {
            Theme.showMessage(this, ex.getMessage());
        }
    }

    private void addScreening() {
        try {
            Movie movie = (Movie) movieBox.getSelectedItem();
            LocalTime startTime = LocalTime.parse(timeField.getText().trim());
            ScreenType type = (ScreenType) typeBox.getSelectedItem();
            SeatLayout layout = (SeatLayout) layoutBox.getSelectedItem();

            Screening screening = cinemaService.addScreening(movie, startTime, type, layout);
            JOptionPane.showMessageDialog(this, "회차를 등록했습니다.\n" + screening);
            refresh();
        } catch (DateTimeParseException ex) {
            Theme.showMessage(this, "시작 시간은 HH:mm 형식으로 입력하세요. (예: 09:30, 19:00)");
        } catch (IllegalArgumentException | CinemaException ex) {
            Theme.showMessage(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        movieBox.setModel(new DefaultComboBoxModel<>(cinemaService.getMovies().toArray(new Movie[0])));

        StringBuilder sb = new StringBuilder("영화\n");
        cinemaService.getMovies().forEach(m -> sb.append("    ").append(m).append('\n'));
        sb.append("\n상영 회차\n");
        cinemaService.getScreenings().forEach(s -> sb.append("    ").append(s).append('\n'));
        listArea.setText(sb.toString());
    }
}

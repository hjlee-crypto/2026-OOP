package airline.ui.page.passenger;

import airline.domain.booking.Itinerary;
import airline.domain.passenger.AgeCalculator;
import airline.domain.passenger.Gender;
import airline.domain.passenger.Passenger;
import airline.domain.passenger.PassengerFactory;
import airline.domain.passenger.PassengerType;
import airline.exception.AirlineException;
import airline.service.SearchCriteria;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * [B 담당] 3단계 승객 정보 입력 페이지.
 *
 * 화면 구성
 *   승객 수만큼 입력 카드를 세로로 쌓는다 (성인 → 소아 → 유아 순서).
 *   카드 한 장: "승객 1 · 성인" / 영문 성 · 영문 이름 · 성별 · 생년월일 · (국제선) 여권번호
 *   하단 버튼: [이전] [시연용 예시 입력] [다음: 좌석 선택]
 *
 * 페이지 계약
 *   들어올 때: 검색 조건(인원)과 확정된 여정이 세션에 있음
 *   나갈 때:   BookingService.validatePassengers() 통과 후 session().setPassengers(승객 목록) → SEAT
 *
 * 역할 분담
 *   이 페이지는 입력값을 모아 Passenger 객체로 만드는 일만 한다.
 *   나이·여권·보호자 규칙 검사는 서비스와 승객 클래스(성인·소아·유아가 각자 validateAge)가 한다.
 */
public class PassengerPage extends BasePanel {

    /** 시연용 예시 이름 (승객 수가 더 많으면 앞에서부터 다시 사용) */
    private static final String[][] SAMPLE_NAMES = {
            {"HONG", "GILDONG"}, {"KIM", "YUNA"}, {"PARK", "MINJUN"},
            {"LEE", "SEOJUN"}, {"CHOI", "JIWOO"}, {"JUNG", "HAYOON"}
    };

    /** 승객 카드들을 세로로 쌓는 영역 */
    private final JPanel formList = new JPanel();
    /** 승객 카드 목록 (입력 순서 = 승객 순서) */
    private final List<PassengerRow> rows = new ArrayList<>();
    /** 지금 카드들이 어떤 검색 조건으로 만들어졌는지. 조건이 바뀌면 카드를 새로 만든다. */
    private SearchCriteria builtFor;

    /**
     * 카드 영역과 하단 버튼을 배치한다.
     * @param app 서비스·세션·화면 이동을 제공하는 앱 문맥
     */
    public PassengerPage(AppContext app) {
        super(app, Screen.PASSENGER);
        formList.setLayout(new BoxLayout(formList, BoxLayout.Y_AXIS));
        formList.setOpaque(false);
        setScrollableContent(formList);

        addBackButton();
        JButton demoButton = UiTheme.secondaryButton("시연용 예시 입력");
        demoButton.addActionListener(e -> fillDemoData());
        addFooterButton(demoButton);
        JButton next = UiTheme.primaryButton("다음: 좌석 선택");
        next.addActionListener(e -> goNext());
        addFooterButton(next);
    }

    // ===== 화면이 보일 때 =====

    /**
     * 페이지가 보일 때마다 호출된다.
     * 검색 조건이 바뀌었으면 인원에 맞게 카드를 새로 만들고, 세션에 저장된 승객이 있으면 카드에 다시 채운다.
     */
    @Override
    protected void onShow() {
        SearchCriteria criteria = session().getCriteria();
        Itinerary itinerary = session().requireItinerary();
        if (criteria != builtFor) {
            buildRows(criteria.toPassengerTypes(), itinerary.requiresPassport());
            builtFor = criteria;
        }
        List<Passenger> saved = session().getPassengers();
        for (int i = 0; i < saved.size() && i < rows.size(); i++) {
            rows.get(i).fill(saved.get(i));
        }
    }

    /**
     * 승객 유형 목록대로 입력 카드를 만든다.
     * @param types         검색 인원을 펼친 유형 목록 (예: 성인, 성인, 유아)
     * @param needsPassport 국제선이면 true (여권번호 칸 표시)
     */
    private void buildRows(List<PassengerType> types, boolean needsPassport) {
        formList.removeAll();
        rows.clear();
        for (int i = 0; i < types.size(); i++) {
            PassengerRow row = new PassengerRow(i + 1, types.get(i), needsPassport);
            rows.add(row);
            formList.add(row.getPanel());
            formList.add(Box.createVerticalStrut(12));
        }
        formList.revalidate();
        formList.repaint();
    }

    // ===== 버튼 동작 =====

    /**
     * [시연용 예시 입력] 버튼 동작. 발표 시연 시간을 줄이기 위해 모든 카드에 올바른 예시 값을 채운다.
     * 생년월일은 탑승일 기준으로 각 유형의 나이 범위에 들도록 계산한다 (성인 30세, 소아 8세, 유아 10개월).
     */
    private void fillDemoData() {
        LocalDate base = session().requireItinerary().getOutbound().getDepartureDate();
        for (int i = 0; i < rows.size(); i++) {
            PassengerRow row = rows.get(i);
            String[] name = SAMPLE_NAMES[i % SAMPLE_NAMES.length];
            LocalDate birthDate = switch (row.getType()) {
                case ADULT -> base.minusYears(30).minusDays(i * 15L);
                case CHILD -> base.minusYears(8).minusDays(i * 10L);
                case INFANT -> base.minusMonths(10).minusDays(i * 5L);
            };
            Gender gender = Gender.values()[i % Gender.values().length];
            row.fillSample(name[0], name[1], gender, birthDate, String.format("M%08d", 12345670 + i));
        }
    }

    /**
     * [다음: 좌석 선택] 버튼 동작.
     * 1) 카드마다 Passenger 객체 생성 (이름·성별 형식 오류는 여기서 예외)
     * 2) BookingService.validatePassengers()로 나이·여권·보호자 규칙 검사
     * 3) 세션에 저장 후 좌석 선택 페이지로 이동
     * 이전 단계에서 돌아왔는데 입력이 그대로면 세션 값을 바꾸지 않는다 (이미 고른 좌석·수하물 유지).
     */
    private void goNext() {
        Itinerary itinerary = session().requireItinerary();
        try {
            List<Passenger> passengers = new ArrayList<>();
            for (PassengerRow row : rows) {
                passengers.add(row.toPassenger());
            }
            app.getBookingService().validatePassengers(itinerary, passengers);
            if (!sameAsSaved(passengers)) {
                session().setPassengers(passengers);   // 승객이 바뀌면 세션이 좌석·수하물을 비운다
            }
            app.navigate(Screen.SEAT);
        } catch (AirlineException e) {
            showError(e);
        }
    }

    /** 새로 입력한 승객 목록이 세션에 저장된 목록과 순서·내용까지 같은지 판단한다. */
    private boolean sameAsSaved(List<Passenger> entered) {
        List<Passenger> saved = session().getPassengers();
        if (saved.size() != entered.size()) {
            return false;
        }
        for (int i = 0; i < saved.size(); i++) {
            if (!saved.get(i).hasSameInfoAs(entered.get(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 승객 한 명의 입력 카드.
     * 입력 컴포넌트를 private 필드로 숨기고, 바깥에는 "승객 객체 만들기 / 값 채우기"만 공개한다.
     */
    private static final class PassengerRow {

        private final PassengerType type;
        private final boolean needsPassport;
        private final JPanel panel;
        private final JTextField lastName = new JTextField(10);
        private final JTextField firstName = new JTextField(12);
        private final JComboBox<Gender> gender = new JComboBox<>(Gender.values());
        private final JTextField birth = new JTextField(10);
        private final JTextField passport = new JTextField(11);

        /**
         * 카드 하나를 만든다.
         * @param number        화면에 표시할 승객 번호 (1부터)
         * @param type          승객 유형
         * @param needsPassport 여권번호 칸을 보일지 여부
         */
        PassengerRow(int number, PassengerType type, boolean needsPassport) {
            this.type = type;
            this.needsPassport = needsPassport;
            gender.setSelectedIndex(-1);   // 성별은 직접 고르게 비워 둔다

            panel = UiTheme.card(new BorderLayout(0, 8));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(UiTheme.heading("승객 " + number + " · " + type.getDisplayName()), BorderLayout.NORTH);

            JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
            fields.setOpaque(false);
            fields.add(field("영문 성", lastName));
            fields.add(field("영문 이름", firstName));
            fields.add(field("성별", gender));
            fields.add(field("생년월일 (8자리)", birth));
            if (needsPassport) {
                fields.add(field("여권번호", passport));
            }
            panel.add(fields, BorderLayout.CENTER);
        }

        /** 화면에 붙일 카드 패널 */
        JPanel getPanel() {
            return panel;
        }

        /** 이 카드의 승객 유형 */
        PassengerType getType() {
            return type;
        }

        /**
         * 입력값으로 승객 객체를 만든다. 유형에 맞는 하위 클래스(성인·소아·유아)는 PassengerFactory가 고른다.
         * 이름의 대문자 변환과 형식 검사는 Passenger 생성자가 한다.
         * @throws AirlineException 이름·성별·생년월일 형식이 틀린 경우
         */
        Passenger toPassenger() throws AirlineException {
            return PassengerFactory.create(type, lastName.getText(), firstName.getText(),
                    (Gender) gender.getSelectedItem(), AgeCalculator.parseBirthDate(birth.getText()),
                    passport.getText());
        }

        /** 세션에 저장된 승객 정보로 입력칸을 채운다 (이전 단계에서 돌아온 경우). */
        void fill(Passenger passenger) {
            fillSample(passenger.getLastName(), passenger.getFirstName(), passenger.getGender(),
                    passenger.getBirthDate(), passenger.getPassportNumber());
        }

        /** 입력칸에 값을 채운다. 국내선이면 여권번호는 무시한다. */
        void fillSample(String last, String first, Gender sex, LocalDate birthDate, String passportNumber) {
            lastName.setText(last);
            firstName.setText(first);
            gender.setSelectedItem(sex);
            birth.setText(birthDate.toString().replace("-", ""));   // 2026-01-31 → 20260131
            if (needsPassport) {
                passport.setText(passportNumber == null ? "" : passportNumber);
            }
        }

        /** "작은 제목 + 입력칸"을 위아래로 묶은 칸 하나를 만든다. */
        private static JComponent field(String label, JComponent input) {
            JPanel box = new JPanel();
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            box.setOpaque(false);
            JLabel title = UiTheme.muted(label);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            title.setLabelFor(input);   // 테스트와 보조기기가 제목으로 입력칸을 찾을 수 있게 연결
            input.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(title);
            box.add(Box.createVerticalStrut(3));
            box.add(input);
            return box;
        }
    }
}

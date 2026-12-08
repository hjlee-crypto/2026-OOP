package airline.ui.page.search;

import airline.domain.booking.TripType;
import airline.domain.flight.Airport;
import airline.domain.passenger.PassengerType;
import airline.domain.seat.CabinClass;
import airline.exception.AirlineException;
import airline.exception.InvalidPassengerException;
import airline.service.FlightSearchService;
import airline.service.SearchCriteria;
import airline.service.SearchResult;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.List;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * [A 담당] 1단계 항공권 검색 페이지.
 *
 * 화면 구성
 *   여정(편도/왕복) · 출발지 · 도착지(+교환 버튼) · 가는 날/오는 날 달력 · 좌석 등급 · 인원 · 안내 버튼
 *
 * 페이지 계약
 *   들어올 때: 조건 없음 (첫 페이지)
 *   나갈 때:   검색 성공 시 session().startSearch(조건, 결과) 후 FLIGHT_SELECT로 이동
 *
 * 역할 분담
 *   이 클래스는 입력값을 모아 SearchCriteria를 만들고 결과를 세션에 넘기는 일만 한다.
 *   조건 검사와 항공권 검색은 FlightSearchService, 날짜 칸 계산은 CalendarMonth가 담당한다.
 */
public class SearchPage extends BasePanel {

    // ===== 입력 컴포넌트 =====
    private final JRadioButton oneWayButton = new JRadioButton("편도", true);
    private final JRadioButton roundTripButton = new JRadioButton("왕복");
    private final JComboBox<Airport> originBox = new JComboBox<>();
    /** 도착지 목록. 선택한 출발지에서 운항하는 공항만 들어간다. */
    private final JComboBox<Airport> destinationBox = new JComboBox<>();
    private final JComboBox<CabinClass> cabinBox = new JComboBox<>(CabinClass.values());
    private final JSpinner adultSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 9, 1));
    private final JSpinner childSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 8, 1));
    private final JSpinner infantSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 9, 1));
    private final List<JSpinner> passengerSpinners = List.of(adultSpinner, childSpinner, infantSpinner);
    /** 가는 날 달력. 날짜를 고르면 오는 날 달력의 선택 범위를 다시 계산한다. */
    private final CalendarPicker departurePicker = new CalendarPicker("가는 날 선택", d -> refreshDateAvailability());
    /** 오는 날 달력. 날짜를 고르면 왕복 기간 표시만 갱신한다. */
    private final CalendarPicker returnPicker = new CalendarPicker("오는 날 선택", d -> updateTripDates());
    private final JButton swapButton = UiTheme.secondaryButton("출발 ⇄ 도착");
    private final JButton ageButton = UiTheme.secondaryButton("만 나이 계산기");
    private final JLabel returnLabel = UiTheme.heading("오는 날");
    /** 날짜 입력 오류 표시 줄 */
    private final JLabel dateError = errorLabel();
    /** 인원 입력 오류 표시 줄 */
    private final JLabel passengerError = errorLabel();

    /**
     * 입력 폼을 배치하고 각 입력의 이벤트를 연결한다.
     * @param app 서비스·세션·화면 이동을 제공하는 앱 문맥
     */
    public SearchPage(AppContext app) {
        super(app, Screen.SEARCH);

        // 편도/왕복은 둘 중 하나만 선택되도록 묶는다.
        ButtonGroup tripGroup = new ButtonGroup();
        tripGroup.add(oneWayButton);
        tripGroup.add(roundTripButton);
        oneWayButton.setOpaque(false);     // 카드 배경색이 보이도록 투명 처리
        roundTripButton.setOpaque(false);
        oneWayButton.addActionListener(e -> updateTripType());
        roundTripButton.addActionListener(e -> updateTripType());
        originBox.addActionListener(e -> reloadDestinations());
        destinationBox.addActionListener(e -> refreshDateAvailability());
        cabinBox.addActionListener(e -> refreshDateAvailability());
        swapButton.addActionListener(e -> swapAirports());
        ageButton.addActionListener(e -> AgeCalculatorDialog.show(this, departurePicker.getSelectedDate(),
                app.getSearchService().findRoute(selectedOrigin(), selectedDestination()).orElse(null)));
        for (JSpinner spinner : passengerSpinners) {
            JSpinner.NumberEditor editor = (JSpinner.NumberEditor) spinner.getEditor();
            // 포커스가 바뀌어도 입력 중인 값을 버리지 않는다. 검색 시점에 직접 검사한다.
            editor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);
            spinner.addChangeListener(e -> setError(passengerError, ""));
        }

        JPanel form = UiTheme.card(new GridBagLayout());
        int row = 0;
        addRow(form, row++, "여정", flow(oneWayButton, roundTripButton));
        addRow(form, row++, "출발지", originBox);
        addRow(form, row++, "도착지", flow(destinationBox, swapButton));
        addRow(form, row++, "가는 날", departurePicker);
        addRow(form, row++, returnLabel, returnPicker);
        addRow(form, row++, new JLabel(), dateError);
        addRow(form, row++, "좌석 등급", cabinBox);
        addRow(form, row++, PassengerType.ADULT.getDisplayName(),
                flow(adultSpinner, UiTheme.muted(PassengerType.ADULT.getAgeGuide())));
        addRow(form, row++, PassengerType.CHILD.getDisplayName(),
                flow(childSpinner, UiTheme.muted(PassengerType.CHILD.getAgeGuide())));
        addRow(form, row++, PassengerType.INFANT.getDisplayName(),
                flow(infantSpinner, UiTheme.muted(PassengerType.INFANT.getAgeGuide())));
        addRow(form, row++, new JLabel(), passengerError);
        addRow(form, row, "안내", flow(ageButton, FareGuide.button(this)));
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(form);
        setScrollableContent(wrapper);

        JButton searchButton = UiTheme.primaryButton("항공권 검색");
        searchButton.addActionListener(e -> search());
        addFooterButton(searchButton);
        updateTripType();
    }

    // ===== 화면이 보일 때 =====

    /**
     * 페이지가 보일 때마다 호출된다.
     * 처음 한 번은 출발지 목록을 채우고, 매번 달력의 선택 가능 날짜를 현재 시각 기준으로 다시 계산한다.
     */
    @Override
    protected void onShow() {
        setError(passengerError, "");
        FlightSearchService service = app.getSearchService();
        if (originBox.getItemCount() == 0) {
            originBox.setModel(new DefaultComboBoxModel<>(service.getOrigins().toArray(new Airport[0])));
            reloadDestinations();
        }
        refreshDateAvailability();   // 시연용 시각 이동 반영
        updateTripType();
    }

    // ===== 출발지·도착지 =====

    /** 출발지가 바뀌면 그 출발지에서 운항하는 도착지로 목록을 다시 채운다. 기존 도착지가 남아 있으면 유지한다. */
    private void reloadDestinations() {
        Airport origin = selectedOrigin();
        Airport oldDestination = selectedDestination();
        List<Airport> destinations = origin == null ? List.of() : app.getSearchService().getDestinations(origin);
        DefaultComboBoxModel<Airport> options = new DefaultComboBoxModel<>(destinations.toArray(new Airport[0]));
        if (oldDestination != null && destinations.contains(oldDestination)) {
            options.setSelectedItem(oldDestination);
        }
        destinationBox.setModel(options);
        refreshDateAvailability();
    }

    /** 선택된 출발지. 목록이 비어 있으면 null. */
    private Airport selectedOrigin() {
        return (Airport) originBox.getSelectedItem();
    }

    /** 선택된 도착지. 목록이 비어 있으면 null. */
    private Airport selectedDestination() {
        return (Airport) destinationBox.getSelectedItem();
    }

    /** 출발지와 도착지를 맞바꾼다. 역방향 노선이 없으면 바꾸지 않는다. */
    private void swapAirports() {
        Airport origin = selectedOrigin();
        Airport destination = selectedDestination();
        if (origin == null || destination == null) {
            return;
        }
        if (!app.getSearchService().isServed(destination, origin)) {
            showWarning("노선 변경", "역방향 노선이 없습니다.");
            return;
        }
        originBox.setSelectedItem(destination);   // 출발지 이벤트가 도착지 목록을 다시 채운다
        destinationBox.setSelectedItem(origin);
        refreshDateAvailability();
    }

    // ===== 달력 =====

    /**
     * 노선·좌석 등급에 운항편이 없는 날짜를 달력에서 막고, 날짜별 최저가를 표시하도록 설정한다.
     * 이미 고른 날짜가 계속 유효하면 유지하고, 아니면 가장 가까운 운항일로 바꾼다.
     */
    private void refreshDateAvailability() {
        if (app == null) {
            return;   // 생성자에서 필드 초기화 중 호출된 경우
        }
        FlightSearchService search = app.getSearchService();
        LocalDate first = search.getFirstSearchableDate();
        LocalDate last = search.getLastSearchableDate();
        Airport origin = selectedOrigin();
        Airport destination = selectedDestination();
        CabinClass cabin = (CabinClass) cabinBox.getSelectedItem();
        LocalDate oldDeparture = departurePicker.getSelectedDate();
        LocalDate oldReturn = returnPicker.getSelectedDate();
        swapButton.setEnabled(destination != null);

        // 가는 날: 출발지 → 도착지 방향의 성인 1인 최저가
        Function<LocalDate, OptionalLong> outboundFare = day -> lowestFare(search, origin, destination, day, cabin);
        departurePicker.setRange(first, last);
        departurePicker.setAvailability(day -> outboundFare.apply(day).isPresent());
        departurePicker.setLowestPriceProvider(outboundFare);
        if (oldDeparture != null && departurePicker.isSelectable(oldDeparture)) {
            departurePicker.setSelectedDate(oldDeparture);
        } else {
            // 기본값은 내일. 내일 운항편이 없으면 범위 안의 첫 운항일.
            departurePicker.setSelectedDate(firstAvailable(departurePicker, first.plusDays(1), last));
            if (departurePicker.getSelectedDate() == null) {
                departurePicker.setSelectedDate(firstAvailable(departurePicker, first, last));
            }
        }

        // 오는 날: 도착지 → 출발지 방향, 가는 날 이후만 선택 가능
        LocalDate departure = departurePicker.getSelectedDate();
        Function<LocalDate, OptionalLong> inboundFare = day -> lowestFare(search, destination, origin, day, cabin);
        returnPicker.setRange(departure == null ? first : departure, last);
        returnPicker.setAvailability(day -> inboundFare.apply(day).isPresent());
        returnPicker.setLowestPriceProvider(inboundFare);
        if (oldReturn != null && returnPicker.isSelectable(oldReturn)) {
            returnPicker.setSelectedDate(oldReturn);
        } else if (roundTripButton.isSelected()) {
            // 기본값은 가는 날 2일 뒤. 없으면 가는 날 이후 첫 운항일.
            LocalDate suggested = departure == null ? first : departure.plusDays(2);
            returnPicker.setSelectedDate(firstAvailable(returnPicker, suggested, last));
            if (returnPicker.getSelectedDate() == null && departure != null) {
                returnPicker.setSelectedDate(firstAvailable(returnPicker, departure, last));
            }
        }
        updateTripDates();
    }

    /**
     * 한 방향·하루의 성인 1인 최저가를 조회한다. 공항이나 등급이 비어 있으면 빈 값.
     * 계산은 공용 서비스 FlightSearchService.findLowestAdultPrice()가 한다.
     */
    private static OptionalLong lowestFare(FlightSearchService search, Airport from, Airport to,
                                           LocalDate day, CabinClass cabin) {
        if (from == null || to == null || cabin == null) {
            return OptionalLong.empty();
        }
        return search.findLowestAdultPrice(from, to, day, cabin);
    }

    /** from부터 last까지 순서대로 보며 달력에서 선택 가능한 첫 날짜를 찾는다. 없으면 null. */
    private static LocalDate firstAvailable(CalendarPicker picker, LocalDate from, LocalDate last) {
        for (LocalDate date = from; !date.isAfter(last); date = date.plusDays(1)) {
            if (picker.isSelectable(date)) {
                return date;
            }
        }
        return null;
    }

    /** 왕복이면 두 달력에 여행 기간(가는 날~오는 날)을 표시하고, 편도면 표시를 지운다. */
    private void updateTripDates() {
        boolean roundTrip = roundTripButton.isSelected();
        LocalDate departure = roundTrip ? departurePicker.getSelectedDate() : null;
        LocalDate back = roundTrip ? returnPicker.getSelectedDate() : null;
        departurePicker.setTripDates(departure, back);
        returnPicker.setTripDates(departure, back);
        setError(dateError, "");
    }

    /** 편도/왕복 선택에 따라 오는 날 입력을 보이거나 숨긴다. */
    private void updateTripType() {
        boolean roundTrip = roundTripButton.isSelected();
        returnLabel.setVisible(roundTrip);
        returnPicker.setVisible(roundTrip);
        if (roundTrip) {
            refreshDateAvailability();
        } else {
            updateTripDates();
        }
        revalidate();
        repaint();
    }

    // ===== 검색 =====

    /**
     * [항공권 검색] 버튼 동작.
     * 1) 날짜·인원 입력 형식 확인 → 2) SearchCriteria 생성 → 3) 서비스 검색
     * → 4) 결과가 있으면 세션에 저장하고 항공권 선택 페이지로 이동한다.
     * 인원 규칙 위반(InvalidPassengerException)은 인원 칸 아래에, 그 밖의 오류는 알림창으로 표시한다.
     */
    private void search() {
        setError(dateError, "");
        setError(passengerError, "");
        TripType tripType = roundTripButton.isSelected() ? TripType.ROUND_TRIP : TripType.ONE_WAY;
        LocalDate departure = departurePicker.getSelectedDate();
        LocalDate back = roundTripButton.isSelected() ? returnPicker.getSelectedDate() : null;
        if (departure == null) {
            setError(dateError, "가는 날을 선택하세요.");
            return;
        }
        if (tripType == TripType.ROUND_TRIP && (back == null || back.isBefore(departure))) {
            setError(dateError, "오는 날은 가는 날 이후여야 합니다.");
            return;
        }
        if (!commitPassengerCounts()) {
            setError(passengerError, "인원은 범위 안의 정수로 입력하세요.");
            return;
        }

        SearchCriteria criteria = new SearchCriteria(tripType, selectedOrigin(), selectedDestination(),
                departure, back, (CabinClass) cabinBox.getSelectedItem(),
                (Integer) adultSpinner.getValue(), (Integer) childSpinner.getValue(),
                (Integer) infantSpinner.getValue());
        try {
            SearchResult result = app.getSearchService().search(criteria);
            if (!result.hasOptions()) {   // 왕복은 서로 연결되는 조합이 하나 이상 있어야 한다
                showInfo("검색 결과 없음", "조건에 맞는 항공권이 없습니다.");
                return;
            }
            session().startSearch(result.criteria(), result);
            app.navigate(Screen.FLIGHT_SELECT);
        } catch (InvalidPassengerException e) {
            setError(passengerError, e.getMessage());
        } catch (AirlineException e) {
            showError(e);
        }
    }

    /**
     * 인원 입력칸에 직접 타이핑한 값을 스피너 값으로 확정한다.
     * @return 세 칸 모두 정수로 읽히면 true
     */
    private boolean commitPassengerCounts() {
        try {
            for (JSpinner spinner : passengerSpinners) {
                JSpinner.NumberEditor editor = (JSpinner.NumberEditor) spinner.getEditor();
                Integer.parseInt(editor.getTextField().getText());
                spinner.commitEdit();
            }
            return true;
        } catch (NumberFormatException | ParseException e) {
            return false;
        }
    }

    // ===== 배치 도우미 =====

    /** 빨간 글씨 오류 표시 줄을 만든다. 처음에는 숨겨 둔다. */
    private static JLabel errorLabel() {
        JLabel label = UiTheme.muted("");
        label.setForeground(UiTheme.DANGER);
        label.setVisible(false);
        return label;
    }

    /** 오류 줄에 문구를 쓴다. 빈 문자열이면 줄을 숨긴다. */
    private static void setError(JLabel label, String message) {
        label.setText(message);
        label.setVisible(!message.isEmpty());
    }

    /** 폼에 "제목 | 입력" 한 줄을 추가한다 (제목이 문자열인 경우). */
    private static void addRow(JPanel form, int row, String label, Component field) {
        addRow(form, row, UiTheme.heading(label), field);
    }

    /** 폼에 "제목 | 입력" 한 줄을 추가한다. GridBagLayout의 row번째 줄에 배치한다. */
    private static void addRow(JPanel form, int row, Component label, Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(6, 4, 6, 16);
        c.anchor = GridBagConstraints.WEST;
        form.add(label, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
    }

    /** 여러 컴포넌트를 왼쪽부터 가로로 나열한 투명 패널을 만든다. */
    private static JPanel flow(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        for (Component component : components) {
            panel.add(component);
        }
        return panel;
    }
}

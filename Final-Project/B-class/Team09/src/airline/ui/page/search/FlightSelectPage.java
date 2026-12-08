package airline.ui.page.search;

import airline.domain.flight.Flight;
import airline.exception.AirlineException;
import airline.service.SearchCriteria;
import airline.service.SearchResult;
import airline.ui.AppContext;
import airline.ui.BasePanel;
import airline.ui.Screen;
import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;

/**
 * [A 담당] 2단계 항공권 선택 페이지.
 *
 * 화면 구성
 *   ┌ 가는 편 ───────────────┐ ┌ 오는 편 (왕복만) ───────┐
 *   │ [시간대 필터][정렬]     │ │ [시간대 필터][정렬]     │
 *   │ 항공권 카드 목록        │ │ 고른 가는 편과 연결되는 │
 *   │                        │ │ 항공권 카드 목록        │
 *   └────────────────────────┘ └────────────────────────┘
 *   예상 합계 (선택한 구간 × 전체 인원)                   [요금 안내]
 *
 * 페이지 계약
 *   들어올 때: session().getSearchResult()에 검색 결과가 있음
 *   나갈 때:   session().selectOutbound(가는 편), 왕복이면 selectInbound(오는 편) 후 PASSENGER로 이동
 *
 * 왕복 연결 가능 여부는 SearchResult.inboundOptionsFor() → Itinerary.canPair()가 판단한다.
 */
public class FlightSelectPage extends BasePanel {

    // ===== 목록 =====
    private final DefaultListModel<Flight> outboundModel = new DefaultListModel<>();
    private final DefaultListModel<Flight> inboundModel = new DefaultListModel<>();
    private final JList<Flight> outboundList = new JList<>(outboundModel);
    private final JList<Flight> inboundList = new JList<>(inboundModel);

    // ===== 필터·정렬 (항목 타입을 TimeFilter, FlightSort enum으로 통일) =====
    private final JComboBox<TimeFilter> outboundFilter = new JComboBox<>(TimeFilter.values());
    private final JComboBox<TimeFilter> inboundFilter = new JComboBox<>(TimeFilter.values());
    private final JComboBox<FlightSort> outboundSort = new JComboBox<>(FlightSort.values());
    private final JComboBox<FlightSort> inboundSort = new JComboBox<>(FlightSort.values());

    // ===== 상태 표시 =====
    private final JLabel outboundCount = UiTheme.muted("");
    private final JLabel inboundCount = UiTheme.muted("");
    private final JLabel totalLabel = UiTheme.heading("");
    private final JLabel totalGuide = UiTheme.muted("");
    private final JLabel selectionLabel = UiTheme.muted("");

    /** 가는 편·오는 편 카드를 좌우로 나누는 영역 */
    private final JPanel lists = new JPanel(new GridLayout(1, 0, 14, 0));
    /** 오는 편 카드. 편도일 때는 lists에서 뺀다. */
    private final JPanel inboundPanel;
    /** 마지막으로 그린 검색 결과. 새 검색이면 이전 선택을 지우기 위해 비교한다. */
    private SearchResult shownResult;
    /** 목록을 다시 채우는 동안 선택 변경 이벤트를 무시하기 위한 표시 */
    private boolean refreshing;

    /**
     * 목록·필터·합계 영역을 배치하고 이벤트를 연결한다.
     * @param app 서비스·세션·화면 이동을 제공하는 앱 문맥
     */
    public FlightSelectPage(AppContext app) {
        super(app, Screen.FLIGHT_SELECT);
        for (JList<Flight> list : List.of(outboundList, inboundList)) {
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setFixedCellHeight(112);
            list.setCellRenderer(new FlightCardRenderer());   // 항목 하나를 카드 모양으로 그린다
            list.setBackground(UiTheme.BACKGROUND);
            list.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        }

        outboundFilter.addActionListener(e -> refreshOutbound());
        outboundSort.addActionListener(e -> refreshOutbound());
        inboundFilter.addActionListener(e -> refreshInbound());
        inboundSort.addActionListener(e -> refreshInbound());
        // 가는 편이 바뀌면 연결 가능한 오는 편이 달라지므로 오는 편 목록을 다시 만든다.
        outboundList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refreshing) {
                refreshInbound();
            }
        });
        inboundList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refreshing) {
                updateTotal();
            }
        });

        lists.setOpaque(false);
        lists.add(listPanel("가는 편", outboundList, outboundFilter, outboundSort, outboundCount));
        inboundPanel = listPanel("오는 편", inboundList, inboundFilter, inboundSort, inboundCount);

        JPanel summary = UiTheme.card(new BorderLayout(16, 0));
        JPanel summaryText = new JPanel(new BorderLayout(0, 4));
        summaryText.setOpaque(false);
        summaryText.add(totalLabel, BorderLayout.NORTH);
        summaryText.add(selectionLabel, BorderLayout.CENTER);
        summaryText.add(totalGuide, BorderLayout.SOUTH);
        JPanel summaryActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        summaryActions.setOpaque(false);
        summaryActions.add(FareGuide.button(this));
        summary.add(summaryText, BorderLayout.CENTER);
        summary.add(summaryActions, BorderLayout.EAST);
        selectionLabel.setVisible(false);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(lists, BorderLayout.CENTER);
        content.add(summary, BorderLayout.SOUTH);
        setContent(content);
        addBackButton();

        JButton next = UiTheme.primaryButton("다음: 승객 정보");
        next.addActionListener(e -> goNext());
        addFooterButton(next);
    }

    // ===== 화면이 보일 때 =====

    /**
     * 페이지가 보일 때마다 호출된다.
     * 편도/왕복에 맞게 목록 영역을 구성하고, 필터를 초기화한 뒤 목록을 다시 채운다.
     * 세션에 이미 고른 항공권이 있으면(뒤로 왔다가 다시 온 경우) 그 항목을 다시 선택한다.
     */
    @Override
    protected void onShow() {
        SearchResult result = session().getSearchResult();
        if (result == null) {
            return;
        }
        setSubtitle(result.criteria().describe());
        // GridLayout은 숨긴 컴포넌트에도 칸을 배정하므로, 편도에서는 오는 편 카드를 아예 뺀다.
        if (result.criteria().isRoundTrip()) {
            if (inboundPanel.getParent() == null) {
                lists.add(inboundPanel);
            }
        } else {
            lists.remove(inboundPanel);
        }
        lists.revalidate();
        lists.repaint();

        refreshing = true;
        if (result != shownResult) {   // 새 검색 결과면 이전 선택을 지운다
            outboundList.clearSelection();
            inboundList.clearSelection();
            shownResult = result;
        }
        outboundFilter.setSelectedItem(TimeFilter.ALL);
        inboundFilter.setSelectedItem(TimeFilter.ALL);
        outboundSort.setSelectedItem(FlightSort.DEPARTURE);
        inboundSort.setSelectedItem(FlightSort.DEPARTURE);
        refreshing = false;
        refreshOutbound();

        Flight savedOutbound = session().getOutbound();
        if (savedOutbound != null && outboundModel.contains(savedOutbound)) {
            outboundList.setSelectedValue(savedOutbound, true);
        }
        Flight savedInbound = session().getInbound();
        if (savedInbound != null && inboundModel.contains(savedInbound)) {
            inboundList.setSelectedValue(savedInbound, true);
        }
    }

    // ===== 목록 채우기 =====

    /**
     * 가는 편 목록을 다시 채운다. 왕복이면 연결 가능한 오는 편이 있는 가는 편만 보여 준다
     * (SearchResult.outboundOptions()). 기존 선택은 목록에 남아 있으면 유지한다.
     */
    private void refreshOutbound() {
        SearchResult result = session().getSearchResult();
        if (refreshing || result == null) {
            return;
        }
        Flight oldSelected = outboundList.getSelectedValue();
        List<Flight> flights = filterAndSort(result.outboundOptions(), outboundFilter, outboundSort,
                result.criteria());
        fill(outboundModel, flights);
        if (oldSelected != null && flights.contains(oldSelected)) {
            outboundList.setSelectedValue(oldSelected, true);
        }
        outboundCount.setText(flights.isEmpty() ? "해당 시간대 항공권 없음" : "가는 편 " + flights.size() + "편");
        refreshInbound();
    }

    /** 오는 편 목록을 다시 채운다. 선택한 가는 편과 연결 가능한 항공권만 보여 준다. */
    private void refreshInbound() {
        SearchResult result = session().getSearchResult();
        if (refreshing || result == null) {
            return;
        }
        if (!result.criteria().isRoundTrip()) {
            fill(inboundModel, List.of());
            updateTotal();
            return;
        }
        Flight selected = outboundList.getSelectedValue();
        Flight previous = inboundList.getSelectedValue();
        List<Flight> candidates = selected == null ? List.of() : result.inboundOptionsFor(selected);
        List<Flight> filtered = filterAndSort(candidates, inboundFilter, inboundSort, result.criteria());
        fill(inboundModel, filtered);
        if (previous != null && filtered.contains(previous)) {
            inboundList.setSelectedValue(previous, true);
        }
        inboundCount.setText(selected == null ? "가는 편 미선택" : "오는 편 " + filtered.size() + "편");
        updateTotal();
    }

    /**
     * 후보 항공권에서 지금 예약할 수 있고 시간대 필터를 통과하는 것만 남긴 뒤 정렬한다.
     * 필터 판단은 TimeFilter.matches(), 정렬 방법은 FlightSort.comparator()에 맡긴다.
     */
    private List<Flight> filterAndSort(List<Flight> source, JComboBox<TimeFilter> filterBox,
                                       JComboBox<FlightSort> sortBox, SearchCriteria criteria) {
        TimeFilter filter = filterBox.getItemAt(filterBox.getSelectedIndex());
        FlightSort sort = sortBox.getItemAt(sortBox.getSelectedIndex());
        LocalDateTime now = app.getClock().now();
        return source.stream()
                .filter(flight -> flight.isBookable(now) && filter.matches(flight))
                .sorted(sort.comparator(flight -> app.getSearchService().getAdultPrice(flight, criteria.cabin())))
                .toList();
    }

    /** 목록 모델을 새 항공권들로 바꾼다. 바꾸는 동안 선택 이벤트는 무시한다. */
    private void fill(DefaultListModel<Flight> model, List<Flight> flights) {
        refreshing = true;
        try {
            model.clear();
            flights.forEach(model::addElement);
        } finally {
            refreshing = false;
        }
    }

    // ===== 예상 합계 =====

    /**
     * 하단 예상 합계를 갱신한다.
     * 금액은 FlightSearchService.estimateTotal()이 승객 유형별 운임 비율을 반영해 계산한다.
     */
    private void updateTotal() {
        SearchResult result = session().getSearchResult();
        if (result == null) {
            return;
        }
        SearchCriteria criteria = result.criteria();
        Flight go = outboundList.getSelectedValue();
        Flight back = criteria.isRoundTrip() ? inboundList.getSelectedValue() : null;
        totalGuide.setText(criteria.describePassengers() + " · 좌석·수하물 요금 제외");
        selectionLabel.setVisible(go != null && criteria.isRoundTrip());
        if (go == null) {
            selectionLabel.setText("");
            totalLabel.setText("예상 합계 -");
            return;
        }
        if (criteria.isRoundTrip()) {
            String inbound = back == null ? "미선택" : flightSummary(back);
            selectionLabel.setText("가는 편 " + flightSummary(go) + "   |   오는 편 " + inbound);
        }
        long total = app.getSearchService().estimateTotal(go, back, criteria);
        totalLabel.setText("예상 합계 " + Formats.money(total)
                + (criteria.isRoundTrip() && back == null ? " (가는 편)" : ""));
    }

    /** 합계 영역에 쓰는 항공권 요약. 예) "HS1201 07:30" */
    private static String flightSummary(Flight flight) {
        return flight.getFlightNumber() + " " + Formats.time(flight.getDepartureTime());
    }

    // ===== 다음 단계 =====

    /**
     * [다음: 승객 정보] 버튼 동작.
     * 필요한 항공권이 모두 선택됐는지 확인하고 세션에 저장한 뒤 승객 정보 페이지로 이동한다.
     * 왕복 연결 규칙 위반은 세션(selectInbound)이 예외로 알려 준다.
     */
    private void goNext() {
        Flight go = outboundList.getSelectedValue();
        if (go == null) {
            showWarning("항공권 선택", "가는 편을 선택하세요.");
            return;
        }
        Flight back = inboundList.getSelectedValue();
        if (session().getCriteria().isRoundTrip() && back == null) {
            showWarning("항공권 선택", "오는 편을 선택하세요.");
            return;
        }
        try {
            session().selectOutbound(go);
            if (session().getCriteria().isRoundTrip()) {
                session().selectInbound(back);
            }
            app.navigate(Screen.PASSENGER);
        } catch (AirlineException e) {
            showError(e);
        }
    }

    // ===== 배치 도우미 =====

    /** 제목, 필터·정렬 도구줄, 개수 표시, 항공권 목록으로 된 카드 하나를 만든다. */
    private static JPanel listPanel(String title, JList<Flight> list, JComboBox<TimeFilter> filter,
                                    JComboBox<FlightSort> sort, JLabel count) {
        JPanel panel = UiTheme.card(new BorderLayout(0, 8));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        toolbar.setOpaque(false);
        toolbar.add(filter);
        toolbar.add(sort);
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(UiTheme.heading(title), BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);
        top.add(count, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        JScrollPane scroll = UiTheme.scroll(list);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    /**
     * 목록의 항공권 한 개를 카드 모양으로 그리는 렌더러.
     * [Swing 기법] ListCellRenderer: JList는 항목마다 이 객체에게 "그릴 컴포넌트"를 받아 도장 찍듯 그린다.
     *   항목마다 컴포넌트를 새로 만들지 않고 이 패널 하나의 글자만 바꿔 재사용한다.
     */
    private final class FlightCardRenderer extends JPanel implements ListCellRenderer<Flight> {
        private final JPanel card = new JPanel(new BorderLayout(12, 0));
        /** 편명·기종 */
        private final JLabel headline = UiTheme.muted("");
        /** 출발 시각 → 도착 시각 */
        private final JLabel times = UiTheme.heading("");
        /** 공항 코드와 소요 시간 */
        private final JLabel detail = UiTheme.muted("");
        /** 성인 1인 요금 */
        private final JLabel price = UiTheme.heading("");
        /** 남은 좌석 수 */
        private final JLabel seatsLabel = UiTheme.muted("");

        /** 카드 안의 글자 칸들을 배치한다. 내용은 그릴 때마다 채운다. */
        FlightCardRenderer() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            JPanel details = new JPanel(new GridLayout(3, 1, 0, 2));
            details.setOpaque(false);
            times.setFont(UiTheme.font(Font.BOLD, 19));
            details.add(headline);
            details.add(times);
            details.add(detail);

            JPanel fare = new JPanel(new GridLayout(3, 1, 0, 2));
            fare.setOpaque(false);
            JLabel perAdult = UiTheme.muted("성인 1인");
            for (JLabel label : List.of(perAdult, price, seatsLabel)) {
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                fare.add(label);
            }
            card.add(details, BorderLayout.CENTER);
            card.add(fare, BorderLayout.EAST);
            add(card, BorderLayout.CENTER);
        }

        /** JList가 항목 하나를 그릴 때 호출한다. 항공권 정보로 글자를 채우고 선택 여부에 따라 색을 바꾼다. */
        @Override
        public Component getListCellRendererComponent(JList<? extends Flight> list, Flight flight,
                                                      int index, boolean selected, boolean focus) {
            if (flight == null) {
                return this;
            }
            SearchCriteria criteria = session().getCriteria();
            int seats = flight.countAvailableSeats(criteria.cabin());
            headline.setText(flight.getFlightNumber() + " · " + flight.getAircraft());
            times.setText(Formats.time(flight.getDepartureTime()) + "  →  " + Formats.time(flight.getArrivalTime()));
            detail.setText(flight.getOrigin().getCode() + " → " + flight.getDestination().getCode()
                    + " · " + Formats.duration(flight.getFlightTime()));
            seatsLabel.setText("잔여 " + seats + "석");
            price.setText(Formats.money(app.getSearchService().getAdultPrice(flight, criteria.cabin())));
            card.setBackground(selected ? UiTheme.PRIMARY_LIGHT : UiTheme.CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(selected || focus ? UiTheme.PRIMARY : UiTheme.BORDER),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)));
            headline.setForeground(selected ? UiTheme.PRIMARY_DARK : UiTheme.MUTED);
            seatsLabel.setForeground(seats <= 5 ? UiTheme.WARNING : UiTheme.MUTED);   // 5석 이하는 주황색
            price.setForeground(selected ? UiTheme.PRIMARY_DARK : UiTheme.PRIMARY);
            return this;
        }
    }
}

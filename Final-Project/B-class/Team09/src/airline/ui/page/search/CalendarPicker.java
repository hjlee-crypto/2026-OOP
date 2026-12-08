package airline.ui.page.search;

import airline.ui.UiTheme;
import airline.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * [A 담당] 날짜 선택 컴포넌트 (버튼 + 팝업 달력).
 *
 *   [2026.12.10 (목) ▾]  ← 누르면 아래 달력이 팝업으로 열린다
 *   ◀   2026년 12월   ▶
 *   일 월 화 수 목 금 토
 *   날짜 칸마다 날짜와 성인 1인 최저가 표시, 운항편이 없는 날은 비활성
 *
 * 캡슐화: 달력의 월 이동·칸 그리기·선택 상태는 이 클래스 안에서만 다룬다.
 *   바깥(SearchPage)은 범위·선택 가능 여부·최저가 조회 방법을 넘겨주고, 고른 날짜를 콜백으로 받기만 한다.
 * 칸 배치 계산은 CalendarMonth에 맡긴다 (화면과 계산 분리).
 */
public final class CalendarPicker extends JPanel {

    /** 버튼과 접근성 이름에 쓰는 날짜 형식. 예) 2026.12.10 (목) */
    private static final DateTimeFormatter BUTTON_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd (E)", Locale.KOREAN);
    /** 달력 제목 형식. 예) 2026년 12월 */
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy년 M월");

    // ===== 화면 구성 요소 =====
    private final JButton openButton;
    private final JPopupMenu popup = new JPopupMenu();
    private final JLabel monthTitle = UiTheme.heading("");
    /** 요일 머리글과 날짜 칸이 들어가는 7열 격자 */
    private final JPanel days = new JPanel(new GridLayout(0, 7, 4, 4));
    private final JButton previous = UiTheme.secondaryButton("◀");
    private final JButton next = UiTheme.secondaryButton("▶");
    private final JLabel guide = UiTheme.muted("성인 1인 최저가 (세금 포함)");

    // ===== 바깥에서 받은 설정 =====
    /** 날짜를 고르면 호출할 동작 (SearchPage가 넘겨준다) */
    private final Consumer<LocalDate> onChanged;
    /** 날짜를 고르기 전 버튼에 표시할 글자 */
    private final String placeholder;
    /** 이 날짜에 예약 가능한 항공권이 있는지 판단하는 함수 */
    private Predicate<LocalDate> available = date -> true;
    /** 날짜별 성인 1인 최저가를 조회하는 함수 */
    private Function<LocalDate, OptionalLong> lowestPriceProvider = day -> OptionalLong.empty();

    // ===== 상태 =====
    private LocalDate firstDate;      // 선택 가능 범위 시작
    private LocalDate lastDate;       // 선택 가능 범위 끝
    private LocalDate selectedDate;
    private LocalDate tripStart;      // 왕복 기간 표시 시작 (편도면 null)
    private LocalDate tripEnd;        // 왕복 기간 표시 끝
    private YearMonth visibleMonth;   // 팝업에 보이는 달

    /**
     * 버튼과 팝업 달력을 만든다.
     * @param placeholder 날짜를 고르기 전 버튼 글자
     * @param onChanged   날짜를 고르면 호출할 동작
     */
    public CalendarPicker(String placeholder, Consumer<LocalDate> onChanged) {
        super(new BorderLayout());
        this.placeholder = Objects.requireNonNull(placeholder);
        this.onChanged = Objects.requireNonNull(onChanged);
        setOpaque(false);
        openButton = UiTheme.secondaryButton(placeholder + "  ▾");
        openButton.addActionListener(e -> openPopup());
        add(openButton, BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        monthTitle.setHorizontalAlignment(JLabel.CENTER);
        previous.getAccessibleContext().setAccessibleName("이전 달");
        next.getAccessibleContext().setAccessibleName("다음 달");
        previous.addActionListener(e -> changeMonth(-1));
        next.addActionListener(e -> changeMonth(1));
        header.add(previous, BorderLayout.WEST);
        header.add(monthTitle, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(UiTheme.CARD);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        days.setOpaque(false);
        content.add(header, BorderLayout.NORTH);
        content.add(days, BorderLayout.CENTER);
        content.add(guide, BorderLayout.SOUTH);
        popup.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        popup.add(content);
    }

    /** 버튼을 누르면 선택된 날짜(없으면 범위 첫날)가 있는 달로 팝업 달력을 연다. */
    private void openPopup() {
        if (firstDate == null || lastDate == null || firstDate.isAfter(lastDate)) {
            return;
        }
        visibleMonth = YearMonth.from(selectedDate != null ? selectedDate : firstDate);
        drawCalendar();
        popup.show(openButton, 0, openButton.getHeight());
    }

    // ===== 바깥에서 쓰는 메서드 =====

    /** 선택된 날짜. 고르지 않았으면 null. */
    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    /**
     * 선택 가능 날짜 범위를 정한다 (서비스의 검색 가능 기간).
     * 기존 선택이 범위를 벗어나면 선택을 지운다.
     */
    public void setRange(LocalDate first, LocalDate last) {
        firstDate = first;
        lastDate = last;
        if (!isSelectable(selectedDate)) {
            selectedDate = null;
        }
        updateButton();
        if (visibleMonth != null) {
            drawCalendar();
        }
    }

    /**
     * 날짜별 예약 가능 여부 판단 함수를 받는다 (노선·좌석 등급에 운항편이 있는 날만 true).
     * 기존 선택이 더 이상 가능하지 않으면 선택을 지운다.
     */
    public void setAvailability(Predicate<LocalDate> available) {
        this.available = Objects.requireNonNull(available);
        if (!isSelectable(selectedDate)) {
            selectedDate = null;
        }
        updateButton();
        if (visibleMonth != null) {
            drawCalendar();
        }
    }

    /** 날짜 칸에 표시할 최저가 조회 함수를 받는다. */
    public void setLowestPriceProvider(Function<LocalDate, OptionalLong> provider) {
        lowestPriceProvider = Objects.requireNonNull(provider);
        if (visibleMonth != null) {
            drawCalendar();
        }
    }

    /**
     * 코드에서 날짜를 지정한다 (화면 재진입 시 유지·기본값 설정용).
     * 선택 불가능한 날짜면 선택을 지운다. onChanged 콜백은 호출하지 않는다.
     */
    public void setSelectedDate(LocalDate date) {
        selectedDate = isSelectable(date) ? date : null;
        updateButton();
        if (visibleMonth != null) {
            drawCalendar();
        }
    }

    /** 범위 안이고 운항편이 있는 날짜인지 판단한다. */
    public boolean isSelectable(LocalDate date) {
        return CalendarMonth.within(date, firstDate, lastDate) && available.test(date);
    }

    /** 왕복 여행 기간(가는 날~오는 날)을 달력에 색으로 표시하도록 설정한다. 편도면 null을 넘긴다. */
    void setTripDates(LocalDate start, LocalDate end) {
        tripStart = start;
        tripEnd = end;
        if (popup.isVisible()) {
            drawCalendar();
        }
    }

    // ===== 내부 동작 =====

    /** 보이는 달을 delta만큼 옮긴다. 선택 가능 범위 밖의 달로는 옮기지 않는다. */
    private void changeMonth(int delta) {
        YearMonth candidate = visibleMonth.plusMonths(delta);
        if (firstDate != null && lastDate != null
                && !candidate.isBefore(YearMonth.from(firstDate))
                && !candidate.isAfter(YearMonth.from(lastDate))) {
            visibleMonth = candidate;
            drawCalendar();
        }
    }

    /**
     * 보이는 달의 요일 머리글과 날짜 칸을 다시 그린다.
     * 날짜 칸 배치(앞쪽 빈 칸 포함)는 CalendarMonth.cells()가 계산한다.
     */
    private void drawCalendar() {
        if (visibleMonth == null || firstDate == null || lastDate == null) {
            return;
        }
        monthTitle.setText(visibleMonth.format(MONTH_FORMAT));
        previous.setEnabled(visibleMonth.isAfter(YearMonth.from(firstDate)));
        next.setEnabled(visibleMonth.isBefore(YearMonth.from(lastDate)));
        days.removeAll();
        for (String heading : List.of("일", "월", "화", "수", "목", "금", "토")) {
            JLabel weekday = UiTheme.muted(heading);
            weekday.setHorizontalAlignment(JLabel.CENTER);
            days.add(weekday);
        }
        for (LocalDate date : CalendarMonth.cells(visibleMonth)) {
            days.add(date == null ? new JLabel("") : dayButton(date));
        }
        days.revalidate();
        days.repaint();
        popup.pack();
    }

    /**
     * 날짜 칸 버튼 하나를 만든다.
     * 날짜·최저가를 두 줄로 쓰고, 상태(선택됨 / 왕복 기간 / 선택 가능 / 불가)에 따라 색을 정한다.
     */
    private JButton dayButton(LocalDate date) {
        boolean selectable = isSelectable(date);
        boolean selected = date.equals(selectedDate);
        boolean inTrip = CalendarMonth.within(date, tripStart, tripEnd);
        boolean tripEndpoint = inTrip && (date.equals(tripStart) || date.equals(tripEnd));
        OptionalLong price = selectable ? lowestPriceProvider.apply(date) : OptionalLong.empty();
        String priceText = price.isPresent() ? Formats.money(price.getAsLong()) : "-";

        // [Swing 기법] 버튼 글자에 HTML을 쓰면 두 줄·글자 크기 지정이 가능하다.
        JButton day = UiTheme.secondaryButton("<html><center><b>" + date.getDayOfMonth()
                + "</b><br><font size='-2'>" + priceText + "</font></center></html>");
        day.getAccessibleContext().setAccessibleName(date.format(BUTTON_FORMAT)
                + (selectable ? " " + priceText : " 선택 불가") + (selected ? " 선택됨" : ""));
        day.setFont(UiTheme.font(Font.PLAIN, 12));
        day.setFocusPainted(true);
        day.setEnabled(selectable);
        day.setBackground(selected ? UiTheme.PRIMARY
                : inTrip ? UiTheme.PRIMARY_LIGHT : selectable ? UiTheme.CARD : UiTheme.BACKGROUND);
        day.setForeground(selected ? UiTheme.CARD : selectable ? UiTheme.TEXT : UiTheme.MUTED);
        day.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected || tripEndpoint ? UiTheme.PRIMARY : UiTheme.BORDER),
                BorderFactory.createEmptyBorder(7, 6, 7, 6)));
        day.addActionListener(e -> choose(date));
        return day;
    }

    /** 날짜 칸을 누르면 선택을 바꾸고 팝업을 닫은 뒤 바깥에 알린다. */
    private void choose(LocalDate date) {
        if (!isSelectable(date)) {
            return;
        }
        selectedDate = date;
        updateButton();
        popup.setVisible(false);
        onChanged.accept(date);
    }

    /** 버튼 글자를 선택된 날짜(없으면 안내 글자)로 바꾸고, 범위가 없으면 버튼을 막는다. */
    private void updateButton() {
        openButton.setText(selectedDate == null ? placeholder + "  ▾" : selectedDate.format(BUTTON_FORMAT) + "  ▾");
        openButton.setEnabled(firstDate != null && lastDate != null && !firstDate.isAfter(lastDate));
    }
}

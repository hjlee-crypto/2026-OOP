package airline.ui.page.search;

import airline.domain.flight.Flight;
import airline.domain.flight.TimeBand;

/**
 * [A 담당] 항공권 선택 페이지의 시간대 필터 항목.
 *
 * 설계 개선: 초기 설계 버전에서는 콤보박스에 문자열 "전체 시간대"와 TimeBand를 섞어 넣고
 * instanceof로 항목 종류를 구분했다. 항목을 이 enum 하나로 통일하고,
 * "이 항공권이 필터를 통과하는가"는 각 항목이 matches()로 직접 답하게 했다.
 * ALL 항목은 matches()를 재정의하여 항상 통과시킨다 (상수별 메서드 재정의 = 다형성).
 */
public enum TimeFilter {

    /** 모든 시간대 통과 */
    ALL("전체 시간대", null) {
        /** 전체 시간대 항목은 항상 통과시킨다. */
        @Override
        public boolean matches(Flight flight) {
            return true;
        }
    },
    DAWN(TimeBand.DAWN),
    MORNING(TimeBand.MORNING),
    AFTERNOON(TimeBand.AFTERNOON),
    EVENING(TimeBand.EVENING);

    /** 콤보박스에 표시할 이름 */
    private final String label;
    /** 통과시킬 출발 시간대 (ALL은 null) */
    private final TimeBand band;

    /** 시간대 하나에 대응하는 항목을 만든다. 표시 이름은 "오전 (06:00~12:00)" 형식. */
    TimeFilter(TimeBand band) {
        this(band.describe(), band);
    }

    /** 표시 이름과 시간대를 직접 지정해 항목을 만든다. */
    TimeFilter(String label, TimeBand band) {
        this.label = label;
        this.band = band;
    }

    /**
     * 항공권이 이 필터를 통과하는지 판단한다.
     * 기본 동작: 항공권의 출발 시간대가 이 항목의 시간대와 같으면 통과.
     */
    public boolean matches(Flight flight) {
        return flight.getTimeBand() == band;
    }

    /** 콤보박스가 항목을 그릴 때 호출하는 표시 문자열 */
    @Override
    public String toString() {
        return label;
    }
}

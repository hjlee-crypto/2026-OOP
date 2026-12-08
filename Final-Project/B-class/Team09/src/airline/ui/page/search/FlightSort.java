package airline.ui.page.search;

import airline.domain.flight.Flight;

import java.util.Comparator;
import java.util.function.ToLongFunction;

/**
 * [A 담당] 항공권 선택 페이지의 정렬 기준.
 *
 * 설계 개선: 초기 설계 버전에서는 콤보박스의 선택 번호(0, 1, 2)를 if 문으로 나눠 정렬 방식을 골랐다.
 * 정렬 기준마다 comparator()를 재정의하는 enum으로 바꿔, 페이지는 선택된 기준에게
 * 비교 방법만 받아서 쓴다. 정렬 기준을 추가할 때 페이지 코드는 바꾸지 않는다 (개방-폐쇄 원칙).
 */
public enum FlightSort {

    /** 출발 시각이 빠른 순 */
    DEPARTURE("출발 빠른순") {
        /** 출발 시각만 비교한다. */
        @Override
        public Comparator<Flight> comparator(ToLongFunction<Flight> adultPrice) {
            return Comparator.comparing(Flight::getDepartureTime);
        }
    },

    /** 성인 1인 요금이 낮은 순 (같으면 출발 시각순) */
    PRICE_LOW("가격 낮은순") {
        /** 요금 오름차순, 같으면 출발 시각순으로 비교한다. */
        @Override
        public Comparator<Flight> comparator(ToLongFunction<Flight> adultPrice) {
            return Comparator.comparingLong(adultPrice).thenComparing(Flight::getDepartureTime);
        }
    },

    /** 성인 1인 요금이 높은 순 (같으면 출발 시각순) */
    PRICE_HIGH("가격 높은순") {
        /** 요금 내림차순, 같으면 출발 시각순으로 비교한다. */
        @Override
        public Comparator<Flight> comparator(ToLongFunction<Flight> adultPrice) {
            return Comparator.comparingLong(adultPrice).reversed().thenComparing(Flight::getDepartureTime);
        }
    };

    /** 콤보박스에 표시할 이름 */
    private final String label;

    /** 표시 이름을 지정해 정렬 기준을 만든다. */
    FlightSort(String label) {
        this.label = label;
    }

    /**
     * 이 기준으로 항공권을 비교하는 Comparator를 돌려준다.
     * @param adultPrice 항공권의 성인 1인 요금을 구하는 함수 (요금 계산은 서비스가 하므로 밖에서 받는다)
     */
    public abstract Comparator<Flight> comparator(ToLongFunction<Flight> adultPrice);

    /** 콤보박스가 항목을 그릴 때 호출하는 표시 문자열 */
    @Override
    public String toString() {
        return label;
    }
}

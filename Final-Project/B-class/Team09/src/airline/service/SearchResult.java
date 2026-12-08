package airline.service;

import airline.domain.booking.Itinerary;
import airline.domain.flight.Flight;

import java.util.List;

/**
 * 검색 결과: 가는 편 항공권 목록과 (왕복이면) 오는 편 항공권 목록.
 * 두 목록 모두 지금 예약할 수 있고 남은 좌석이 충분한 항공권만, 출발 시각 순으로 담는다.
 */
public record SearchResult(SearchCriteria criteria, List<Flight> outbound, List<Flight> inbound) {

    public SearchResult {
        outbound = List.copyOf(outbound);
        inbound = List.copyOf(inbound);
    }

    /** 고른 가는 편과 왕복으로 묶을 수 있는 오는 편만 (같은 날 왕복이면 도착 1시간 뒤 출발편부터) */
    public List<Flight> inboundOptionsFor(Flight selectedOutbound) {
        return inbound.stream().filter(in -> Itinerary.canPair(selectedOutbound, in)).toList();
    }

    /**
     * 선택 화면에 보여 줄 가는 편 목록.
     * 편도는 가는 편 전체, 왕복은 연결할 수 있는 오는 편이 하나 이상 있는 가는 편만 돌려준다.
     */
    public List<Flight> outboundOptions() {
        if (!criteria.isRoundTrip()) {
            return outbound;
        }
        return outbound.stream().filter(out -> !inboundOptionsFor(out).isEmpty()).toList();
    }

    /**
     * 예약을 진행할 수 있는 결과인지 판단한다.
     * 편도: 가는 편 1개 이상. 왕복: 서로 연결되는 가는 편·오는 편 조합이 1개 이상.
     */
    public boolean hasOptions() {
        return !outboundOptions().isEmpty();
    }
}

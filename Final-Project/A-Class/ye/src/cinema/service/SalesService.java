package cinema.service;

import cinema.model.Reservation;
import cinema.repository.CinemaData;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 매출 통계. 10주차에 배운 Stream으로 예약 목록을 집계한다.
 * 취소된 예약은 목록에서 지워지므로 자동으로 통계에서 빠진다.
 */
public class SalesService {

    private final CinemaData data;

    // [검토] 매출 통계 탭(SalesPanel)이 화면을 그릴 때 이 메소드들을 호출함
    //        매출을 따로 저장하지 않고 매번 예약 목록에서 계산 → 취소하면 숫자가 바로 맞게 바뀜
    public SalesService(CinemaData data) {
        this.data = data;
    }

    public int getTotalSales() {
        return data.getReservations().stream()
                // [검토] 예약 → 금액(int)으로 바꾼 뒤 sum() (메소드 참조 Reservation::getTotalPrice)
                .mapToInt(Reservation::getTotalPrice)
                .sum();
    }

    public int getTotalTickets() {
        return data.getReservations().stream()
                .mapToInt(Reservation::getTicketCount)
                .sum();
    }

    public int getReservationCount() {
        return data.getReservations().size();
    }

    /** 영화 제목별 매출 합계 (제목 가나다순) */
    // [검토] groupingBy(분류 기준, 담을 Map, 합치는 방법) 3개 인자 버전 → TreeMap이라 제목 순 정렬
    public Map<String, Integer> getSalesByMovie() {
        return data.getReservations().stream()
                .collect(Collectors.groupingBy(
                        r -> r.getScreening().getMovie().getTitle(),   // 무엇으로 묶을지
                        TreeMap::new,                                   // 결과를 담을 Map (정렬됨)
                        Collectors.summingInt(Reservation::getTotalPrice)));  // 묶은 것을 어떻게 합칠지
    }

    /** 영화 제목별 판매 매수 */
    public Map<String, Integer> getTicketsByMovie() {
        return data.getReservations().stream()
                .collect(Collectors.groupingBy(
                        r -> r.getScreening().getMovie().getTitle(),
                        TreeMap::new,
                        Collectors.summingInt(Reservation::getTicketCount)));
    }

    /** 관객 유형별 판매 매수 (성인/청소년/경로) */
    public Map<String, Long> getTicketsByAudience() {
        return data.getReservations().stream()
                .flatMap(r -> r.getTickets().stream())       // 예약들 → 표 한 장 한 장으로 펼침
                .collect(Collectors.groupingBy(
                        t -> t.getAudience().getName(),
                        TreeMap::new,
                        Collectors.counting()));
    }
}

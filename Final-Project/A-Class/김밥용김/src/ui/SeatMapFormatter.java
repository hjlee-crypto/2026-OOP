package ui;

import domain.Screening;
import domain.Seat;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 좌석 배치도를 문자열로 만든다. 표현 방식은 이 클래스만 안다. */
public class SeatMapFormatter {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String format(Screening screening) {
        Map<Character, List<Seat>> rows = new LinkedHashMap<>();
        for (Seat seat : screening.getSeats()) {
            rows.computeIfAbsent(seat.getSeatCode().charAt(0), k -> new ArrayList<>()).add(seat);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== [").append(screening.getMovie().getTitle()).append("] ")
                .append(screening.getSequence()).append("회차 (")
                .append(screening.getStartTime().format(TIME_FORMATTER)).append(") 좌석 현황 ===\n");
        for (Map.Entry<Character, List<Seat>> row : rows.entrySet()) {
            sb.append(row.getKey()).append("  ");
            for (Seat seat : row.getValue()) {
                sb.append(seat.isReserved() ? "[XX]" : "[" + seat.getSeatCode() + "]").append(' ');
            }
            Seat first = row.getValue().get(0);
            sb.append(String.format(" %s %,d원", first.getGradeName(),
                    first.calculateSeatPrice(screening.getMovie().getBasePrice())));
            if (first.getCapacity() > 1) {
                sb.append(String.format(" (좌석당 %d인)", first.getCapacity()));
            }
            sb.append('\n');
        }
        sb.append("[XX] = 예매됨");
        return sb.toString();
    }
}

package ui;

import domain.Seat;
import reservation.Reservation;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** 예매 내역을 영수증 문자열로 만든다. */
public class ReceiptFormatter {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String format(Reservation r) {
        List<String> codes = new ArrayList<>();
        for (Seat s : r.getReservedSeats()) {
            codes.add(s.getSeatCode() + "(" + s.getGradeName() + ")");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("예매 번호 : ").append(r.getReservationId()).append(" [").append(r.getStatus().getLabel()).append("]\n");
        sb.append("예매자명 : ").append(r.getCustomerName()).append('\n');
        sb.append("영화 제목 : ").append(r.getScreening().getMovie().getTitle()).append('\n');
        sb.append("상영 회차 : ").append(r.getScreening().getSequence()).append("회차 (")
                .append(r.getScreening().getStartTime().format(FORMATTER)).append(")\n");
        sb.append("선택 좌석 : ").append(String.join(", ", codes)).append('\n');
        sb.append(String.format("정가      : %,d원%n", r.getOriginalPrice()));
        sb.append(String.format("할인      : -%,d원 (%s)%n", r.getDiscountAmount(), r.getPolicyName()));
        sb.append(String.format("총 결제액 : %,d원%n", r.getTotalPrice()));
        sb.append("예매 일시 : ").append(r.getReservedAt().format(FORMATTER)).append('\n');
        sb.append("==========================================");
        return sb.toString();
    }
}

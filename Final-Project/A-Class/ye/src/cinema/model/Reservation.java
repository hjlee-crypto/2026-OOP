package cinema.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 예약 한 건. 한 번에 여러 장의 표(Ticket)를 묶어서 가진다.
 */
public class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String id;
    private final Screening screening;
    private final List<Ticket> tickets;
    private final LocalDateTime reservedAt;

    public Reservation(String id, Screening screening, List<Ticket> tickets) {
        this.id = id;
        this.screening = screening;
        this.tickets = new ArrayList<>(tickets);   // 받은 리스트를 복사해서 저장 (밖에서 원본을 바꿔도 영향 없음)
        this.reservedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Screening getScreening() {
        return screening;
    }

    /** 읽기 전용 리스트를 돌려준다. 밖에서 표를 추가·삭제할 수 없다. (은닉성) */
    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public int getTicketCount() {
        return tickets.size();
    }

    /** 총 결제 금액 = 표 가격의 합 */
    public int getTotalPrice() {
        return tickets.stream()
                .mapToInt(Ticket::getPrice)
                .sum();
    }

    /** 예매 완료·조회 화면에 보여줄 영수증 문자열 */
    public String toReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("예약번호 : ").append(id).append('\n');
        sb.append("영화     : ").append(screening.getMovie()).append('\n');
        sb.append("상영     : ").append(screening.getStartTime())
          .append(" [").append(screening.getScreenType()).append("]\n");
        sb.append("예매일시 : ").append(reservedAt.format(TIME_FORMAT)).append('\n');
        sb.append("------------------------------------\n");
        for (Ticket ticket : tickets) {
            sb.append("  ").append(ticket).append('\n');
        }
        sb.append("------------------------------------\n");
        sb.append(String.format("총 %d매 / 합계 %,d원", getTicketCount(), getTotalPrice()));
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s | %s %s | %d매 | %,d원",
                id, screening.getStartTime(), screening.getMovie().getTitle(),
                getTicketCount(), getTotalPrice());
    }
}

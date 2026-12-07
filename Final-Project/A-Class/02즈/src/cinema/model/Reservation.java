package cinema.model;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** 예약: 한 번의 결제 단위. 취소 시 자신이 잡은 좌석을 스스로 해제한다. */
public class Reservation {
    private final String id;
    private final String customerName;
    private final Showtime showtime;
    private final List<Ticket> tickets;
    private ReservationStatus status = ReservationStatus.CONFIRMED;

    public Reservation(String id, String customerName, Showtime showtime, List<Ticket> tickets) {
        this.id = id;
        this.customerName = customerName;
        this.showtime = showtime;
        this.tickets = List.copyOf(tickets);
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Showtime getShowtime() {
        return showtime;
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public int getTotalPrice() {
        return tickets.stream().mapToInt(Ticket::getFinalPrice).sum();
    }

    public boolean isCancelled() {
        return status == ReservationStatus.CANCELLED;
    }

    public void cancel() {
        if (isCancelled()) return;
        tickets.forEach(t -> t.getSeat().release());
        status = ReservationStatus.CANCELLED;
    }

    public String seatCodes() {
        return tickets.stream().map(t -> t.getSeat().getCode()).collect(Collectors.joining(", "));
    }
}

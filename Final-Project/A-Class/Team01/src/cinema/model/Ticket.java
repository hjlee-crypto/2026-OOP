package cinema.model;

import cinema.model.seat.Seat;
import cinema.policy.AudienceType;

import java.io.Serializable;

/**
 * 표 한 장 = 좌석 1개 + 관객 1명 + 최종 가격.
 * 한 번 발행된 표는 바뀌지 않으므로 setter가 없다.
 */
public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Seat seat;
    private final AudienceType audience;
    private final int price;

    public Ticket(Seat seat, AudienceType audience, int price) {
        this.seat = seat;
        this.audience = audience;
        this.price = price;
    }

    public Seat getSeat() {
        return seat;
    }

    public AudienceType getAudience() {
        return audience;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("%s %s / %s / %,d원",
                seat.getCode(), seat.getTypeName(), audience.getName(), price);
    }
}

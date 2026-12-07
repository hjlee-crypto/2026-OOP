package domain;

public class StandardSeat extends Seat {
    public static final int EXTRA_CHARGE = 0;

    public StandardSeat(String seatCode) {
        super(seatCode);
    }

    @Override
    public String getGradeName() {
        return "일반석";
    }

    @Override
    public int getExtraCharge() {
        return EXTRA_CHARGE;
    }
}

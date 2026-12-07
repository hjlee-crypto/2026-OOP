package domain;

public class CoupleSeat extends Seat {
    public static final int EXTRA_CHARGE = 5000;

    public CoupleSeat(String seatCode) {
        super(seatCode);
    }

    @Override
    public String getGradeName() {
        return "커플석";
    }

    @Override
    public int getExtraCharge() {
        return EXTRA_CHARGE;
    }

    @Override
    public int getCapacity() {
        return 2;
    }
}

package domain;

public class PrimeSeat extends Seat {
    public static final int EXTRA_CHARGE = 2000;

    public PrimeSeat(String seatCode) {
        super(seatCode);
    }

    @Override
    public String getGradeName() {
        return "프라임석";
    }

    @Override
    public int getExtraCharge() {
        return EXTRA_CHARGE;
    }
}

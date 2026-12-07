package cinema.model;

public class VipSeat extends Seat {
    public VipSeat(char row, int number) {
        super(row, number);
    }

    @Override
    public int getSurcharge() {
        return 5000;
    }

    @Override
    public String getTypeName() {
        return "VIP석";
    }

    @Override
    public char getSymbol() {
        return 'V';
    }
}

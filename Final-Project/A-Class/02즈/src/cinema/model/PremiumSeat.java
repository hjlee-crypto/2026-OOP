package cinema.model;

public class PremiumSeat extends Seat {
    public PremiumSeat(char row, int number) {
        super(row, number);
    }

    @Override
    public int getSurcharge() {
        return 2000;
    }

    @Override
    public String getTypeName() {
        return "프리미엄석";
    }

    @Override
    public char getSymbol() {
        return 'P';
    }
}

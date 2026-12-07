package cinema.model;

public class StandardSeat extends Seat {
    public StandardSeat(char row, int number) {
        super(row, number);
    }

    @Override
    public int getSurcharge() {
        return 0;
    }

    @Override
    public String getTypeName() {
        return "일반석";
    }

    @Override
    public char getSymbol() {
        return 'O';
    }
}

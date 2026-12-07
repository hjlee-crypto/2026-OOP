package cinema.model;

/** IMAX관: A~J행 × 16열. D~H행 중앙은 프리미엄석, I~J행 중앙은 VIP석. */
public class ImaxScreen extends Screen {
    public ImaxScreen(String name) {
        super(name, 10, 16, 4, 12);
    }

    @Override
    public int getBasePrice() {
        return 16000;
    }

    @Override
    public String getTypeName() {
        return "IMAX관";
    }

    @Override
    protected Seat createSeat(int rowIndex, int number) {
        char row = rowLabel(rowIndex);
        boolean center = number >= 5 && number <= 12;
        if (center && rowIndex >= 8) {
            return new VipSeat(row, number);
        }
        if (center && rowIndex >= 3 && rowIndex <= 7) {
            return new PremiumSeat(row, number);
        }
        return new StandardSeat(row, number);
    }
}

package cinema.model;

/** 일반관: A~J행 × 16열, 4·12번 좌석 오른쪽이 통로. 중앙 E~G행 5~12번이 프리미엄석. */
public class NormalScreen extends Screen {
    public NormalScreen(String name) {
        super(name, 10, 16, 4, 12);
    }

    @Override
    public int getBasePrice() {
        return 12000;
    }

    @Override
    public String getTypeName() {
        return "일반관";
    }

    @Override
    protected Seat createSeat(int rowIndex, int number) {
        char row = rowLabel(rowIndex);
        boolean center = rowIndex >= 4 && rowIndex <= 6 && number >= 5 && number <= 12;
        return center ? new PremiumSeat(row, number) : new StandardSeat(row, number);
    }
}

package cinema.model;

/** 4DX관: A~F행 × 12열, 모든 좌석이 모션 좌석(프리미엄). */
public class FourDxScreen extends Screen {
    public FourDxScreen(String name) {
        super(name, 6, 12, 4, 8);
    }

    @Override
    public int getBasePrice() {
        return 18000;
    }

    @Override
    public String getTypeName() {
        return "4DX관";
    }

    @Override
    protected Seat createSeat(int rowIndex, int number) {
        return new PremiumSeat(rowLabel(rowIndex), number);
    }
}

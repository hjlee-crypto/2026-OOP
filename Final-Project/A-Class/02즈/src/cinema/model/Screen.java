package cinema.model;

/**
 * 상영관 추상 클래스. 상영관 종류마다 기본 요금, 좌석 배치(등급), 통로 위치가 다르다.
 * 상영관은 "배치 정의"만 담당하고, 좌석의 예약 상태는 상영 회차(Showtime)가 가진다.
 * createSeatMap()은 템플릿 메소드, createSeat()은 하위 클래스가 구현하는 훅이다.
 */
public abstract class Screen {
    private final String name;
    private final int rows;
    private final int cols;
    private final int[] aisleAfterCols;

    /** aisleAfterCols: 해당 번호(1부터) 좌석 오른쪽에 통로를 둔다. 예) 4, 12 → 4번과 5번 사이, 12번과 13번 사이 */
    protected Screen(String name, int rows, int cols, int... aisleAfterCols) {
        this.name = name;
        this.rows = rows;
        this.cols = cols;
        this.aisleAfterCols = aisleAfterCols.clone();
    }

    public String getName() {
        return name;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int[] getAisleAfterCols() {
        return aisleAfterCols.clone();
    }

    public abstract int getBasePrice();

    public abstract String getTypeName();

    /** rowIndex는 0부터 시작(0 = A열), number는 1부터 시작 */
    protected abstract Seat createSeat(int rowIndex, int number);

    public final Seat[][] createSeatMap() {
        Seat[][] map = new Seat[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                map[r][c] = createSeat(r, c + 1);
            }
        }
        return map;
    }

    protected char rowLabel(int rowIndex) {
        return (char) ('A' + rowIndex);
    }
}

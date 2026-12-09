package cinema.model;

import cinema.exception.CinemaException;
import cinema.model.layout.SeatLayout;
import cinema.model.seat.Seat;

import java.io.Serializable;
import java.util.Arrays;

/**
 * 상영관 하나의 좌석 배치도.
 * 좌석을 만들고, 찾고, 남은 좌석을 세는 일만 맡는다. (단일 책임)
 *
 * 배열의 타입은 부모 타입인 Seat[][] 이지만,
 * 실제로는 NormalSeat / PremiumSeat / CoupleSeat / VipSeat 객체가 섞여서 들어간다. (다형성)
 */
// [검토] 누가 만드나: Screening 생성자 → 회차마다 SeatMap을 하나씩 따로 가짐
//        그래서 14:00 회차의 A1과 17:00 회차의 A1은 서로 다른 좌석 객체 (한 회차 예약이 다른 회차에 영향 없음)
public class SeatMap implements Serializable {

    private static final long serialVersionUID = 1L;

    // [검토] public static final 상수 → 예매 화면(ReservationPanel)이 좌석 격자를 그릴 때 8×10 크기로 사용
    public static final int ROWS = 8;    // A ~ H
    public static final int COLS = 10;   // 1 ~ 10

    // [검토] private + 배열 자체를 돌려주는 getter 없음 → 밖에서 좌석을 바꿔 끼우거나 지울 수 없음 (은닉성)
    private final Seat[][] seats = new Seat[ROWS][COLS];

    /**
     * 어떤 자리에 어떤 좌석을 놓을지는 SeatLayout(배치 규칙)에게 맡긴다.
     * SeatMap은 구체적인 좌석 종류를 몰라도 된다.
     */
    // [검토] 과제 A 전: 이 자리에서 SeatMap이 직접 if문으로 좌석 종류를 정함
    //        과제 A 후: 생성자로 SeatLayout을 받아 칸마다 layout.createSeat()만 호출
    //        → 이 클래스에는 NormalSeat·VipSeat 같은 구체 클래스 이름이 하나도 없음 (import도 Seat뿐)
    // [검토] layout은 좌석을 만들 때만 쓰고 필드로 저장하지 않음 → SeatLayout은 Serializable이 아니어도 파일 저장에 문제 없음
    public SeatMap(SeatLayout layout) {
        for (int r = 0; r < ROWS; r++) {
            // [검토] 'A'에 0,1,2…를 더해 'A','B','C'… 행 이름을 만듦 (char도 내부적으로 숫자라서 가능)
            char rowName = (char) ('A' + r);
            for (int c = 0; c < COLS; c++) {
                // [검토] 배열은 0번부터, 좌석 번호는 1번부터라서 c + 1
                seats[r][c] = layout.createSeat(rowName, c + 1);
            }
        }
    }

    /** 화면에서 격자 위치(행, 열)로 좌석을 꺼낼 때 사용 */
    // [검토] 사용처: ReservationPanel이 8×10 좌석 버튼을 만들 때 칸마다 호출
    public Seat getSeat(int row, int col) {
        return seats[row][col];
    }

    /** 좌석 코드("A3")로 좌석 찾기 */
    // [검토] equalsIgnoreCase → "a3"으로 찾아도 됨. 없는 코드면 CinemaException
    //        사용처: FeatureTest (테스트에서 좌석을 코드로 꺼낼 때)
    public Seat findSeat(String code) {
        return Arrays.stream(seats)
                .flatMap(Arrays::stream)            // 2차원 배열 → 좌석 하나하나의 흐름으로 펼침
                .filter(seat -> seat.getCode().equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new CinemaException(code + " 좌석은 존재하지 않습니다."));
    }

    /** 남은(예약되지 않은) 좌석 수 */
    // [검토] 좌석 수를 따로 변수로 세지 않고 매번 seat.isReserved()를 물어봄
    //        → 예약·취소할 때 숫자를 따로 맞출 필요가 없어서 숫자가 틀어질 일이 없음
    //        사용처: 예매 화면 "잔여 ○석", 회차 목록(Screening.toString)
    public long countAvailable() {
        return Arrays.stream(seats)
                .flatMap(Arrays::stream)
                .filter(seat -> !seat.isReserved())
                .count();
    }

    public int getTotalCount() {
        return ROWS * COLS;
    }
}

package cinema.model;

import cinema.model.layout.SeatLayout;
import cinema.model.layout.StandardLayout;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * 상영 회차 하나. (어떤 영화를, 몇 시에, 어떤 형태로 상영하는지)
 * 회차마다 좌석 상태가 다르므로 회차가 자기 SeatMap을 하나씩 가진다.
 */
public class Screening implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final Movie movie;
    private final ScreenType screenType;
    private final LocalTime startTime;
    private final String hallName;   // 상영관 이름 (일반관, VIP관)
    private final SeatMap seatMap;

    /** 배치를 따로 정하지 않으면 일반관 배치를 쓴다. */
    public Screening(int id, Movie movie, ScreenType screenType, LocalTime startTime) {
        this(id, movie, screenType, startTime, new StandardLayout());
    }

    public Screening(int id, Movie movie, ScreenType screenType, LocalTime startTime, SeatLayout layout) {
        if (movie == null || screenType == null || startTime == null || layout == null) {
            throw new IllegalArgumentException("영화, 상영 형태, 시작 시간, 상영관을 모두 정해야 합니다.");
        }
        this.id = id;
        this.movie = movie;
        this.screenType = screenType;
        this.startTime = startTime;
        this.hallName = layout.getName();
        this.seatMap = new SeatMap(layout);
    }

    public String getHallName() {
        return hallName;
    }

    /**
     * 같은 상영관에서 다른 회차와 상영 시간이 겹치는지 확인한다.
     * 시간 정보는 Screening이 가지고 있으므로, 겹침 판단도 Screening이 직접 한다.
     * (두 구간 [시작, 끝)이 겹치려면: 내 시작 < 상대 끝 그리고 상대 시작 < 내 끝)
     */
    // [검토] 호출되는 곳: CinemaService.addScreening() (관리자 화면에서 회차 등록할 때)
    //        예) 기존 14:00~16:00 회차가 있으면 새 15:00 회차: 840 < 1020 && 900 < 960 → true(겹침)
    //            새 16:00 회차는 960 < 960 이 false → 끝나는 시각에 바로 시작하는 건 허용
    public boolean overlapsWith(String otherHall, LocalTime otherStart, int otherRunningTime) {
        if (!hallName.equals(otherHall)) {
            return false;   // 다른 상영관이면 시간이 같아도 괜찮다.
        }
        int start = startTime.toSecondOfDay() / 60;        // 0시부터 몇 분째인지
        int end = start + movie.getRunningTime();
        int otherStartMinute = otherStart.toSecondOfDay() / 60;
        int otherEnd = otherStartMinute + otherRunningTime;
        // 자정을 넘기는 경우: 상대 회차를 하루(1440분) 앞뒤로 옮겨서도 겹치는지 확인
        for (int shift : new int[]{0, 1440, -1440}) {
            if (start < otherEnd + shift && otherStartMinute + shift < end) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public ScreenType getScreenType() {
        return screenType;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public SeatMap getSeatMap() {
        return seatMap;
    }

    @Override
    public String toString() {
        return String.format("%s  [%s · %s]  %s  (잔여 %d/%d석)",
                startTime, screenType, hallName, movie.getTitle(),
                seatMap.countAvailable(), seatMap.getTotalCount());
    }
}

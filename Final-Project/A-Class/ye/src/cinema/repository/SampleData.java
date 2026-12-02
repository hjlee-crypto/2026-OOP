package cinema.repository;

import cinema.model.Movie;
import cinema.model.ScreenType;
import cinema.model.Screening;
import cinema.model.layout.VipLayout;

import java.time.LocalTime;

/** 처음 실행할 때 넣어 둘 예시 영화와 상영 회차 */
public class SampleData {

    public static CinemaData create() {
        CinemaData data = new CinemaData();

        Movie space = new Movie("우주 탐험대", 0, 110);
        Movie love = new Movie("첫사랑의 계절", 12, 118);
        Movie hero = new Movie("도시의 영웅", 15, 130);
        Movie chase = new Movie("한밤의 추격자", 19, 125);

        data.addMovie(space);
        data.addMovie(love);
        data.addMovie(hero);
        data.addMovie(chase);

        data.addScreening(new Screening(data.issueScreeningId(), space, ScreenType.TWO_D, LocalTime.of(8, 30)));    // 조조
        data.addScreening(new Screening(data.issueScreeningId(), space, ScreenType.THREE_D, LocalTime.of(11, 0), new VipLayout()));  // VIP관
        data.addScreening(new Screening(data.issueScreeningId(), hero, ScreenType.IMAX, LocalTime.of(14, 0)));
        data.addScreening(new Screening(data.issueScreeningId(), love, ScreenType.TWO_D, LocalTime.of(17, 30)));
        data.addScreening(new Screening(data.issueScreeningId(), chase, ScreenType.TWO_D, LocalTime.of(22, 30)));  // 심야

        return data;
    }
}

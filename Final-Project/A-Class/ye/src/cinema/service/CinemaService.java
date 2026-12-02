package cinema.service;

import cinema.exception.CinemaException;
import cinema.model.Movie;
import cinema.model.layout.SeatLayout;
import cinema.model.layout.StandardLayout;
import cinema.model.ScreenType;
import cinema.model.Screening;
import cinema.repository.CinemaData;
import cinema.repository.DataStore;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 영화와 상영 회차를 관리한다. (관리자 기능)
 */
public class CinemaService {

    private final CinemaData data;
    private final DataStore store;

    // [검토] 관리자 화면(AdminPanel)의 '영화 등록'·'회차 등록' 버튼이 이 클래스를 호출함
    public CinemaService(CinemaData data, DataStore store) {
        this.data = data;
        this.store = store;
    }

    public List<Movie> getMovies() {
        return data.getMovies();
    }

    /** 상영 회차를 시작 시간 순으로 정렬해서 돌려준다. */
    public List<Screening> getScreenings() {
        return data.getScreenings().stream()
                // [검토] 원본 리스트는 그대로 두고 정렬된 새 리스트를 만들어 돌려줌 (예매 화면 시간표 순서)
                .sorted(Comparator.comparing(Screening::getStartTime))
                .collect(Collectors.toList());
    }

    public Movie addMovie(String title, int ageLimit, int runningTime) {
        boolean duplicated = data.getMovies().stream()
                // [검토] 같은 제목의 영화가 하나라도 있으면 true → 중복 등록 막기
                .anyMatch(m -> m.getTitle().equals(title.trim()));
        if (duplicated) {
            throw new CinemaException("'" + title.trim() + "' 영화는 이미 등록되어 있습니다.");
        }
        Movie movie = new Movie(title, ageLimit, runningTime);   // 값 검사는 Movie 생성자가 한다.
        data.addMovie(movie);
        store.save(data);
        return movie;
    }

    /** 상영관을 정하지 않으면 일반관으로 등록한다. */
    public Screening addScreening(Movie movie, LocalTime startTime, ScreenType screenType) {
        // [검토] 메소드 오버로딩: 상영관을 안 넘기면 일반관으로 아래 메소드를 대신 호출
        return addScreening(movie, startTime, screenType, new StandardLayout());
    }

    public Screening addScreening(Movie movie, LocalTime startTime, ScreenType screenType, SeatLayout layout) {
        if (movie == null) {
            throw new CinemaException("영화를 선택하세요.");
        }
        // 같은 상영관에서 상영 시간(시작~종료)이 겹치는 회차가 있으면 등록할 수 없다.
        boolean overlapped = data.getScreenings().stream()
                // [검토] 설계 개선 ②: 예전엔 시작 시간이 '똑같은지'만 봐서 14:00 회차 상영 중인 14:30 등록이 통과됐음
                //        → 이제 기존 회차마다 overlapsWith()로 '같은 관 + 시작~끝 구간이 겹치는지'를 물어봄
                .anyMatch(s -> s.overlapsWith(layout.getName(), startTime, movie.getRunningTime()));
        if (overlapped) {
            throw new CinemaException(String.format("%s에 %s~%s 사이에 상영 중인 회차가 이미 있습니다.",
                    layout.getName(), startTime, startTime.plusMinutes(movie.getRunningTime())));
        }
        Screening screening = new Screening(data.issueScreeningId(), movie, screenType, startTime, layout);
        data.addScreening(screening);
        store.save(data);
        return screening;
    }
}

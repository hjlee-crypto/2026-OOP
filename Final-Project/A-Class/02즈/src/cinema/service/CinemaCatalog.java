package cinema.service;

import cinema.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

/** 영화와 상영 회차를 보관/조회한다. */
public class CinemaCatalog {
    private final List<Movie> movies = new ArrayList<>();
    private final List<Showtime> showtimes = new ArrayList<>();

    public void addMovie(Movie movie) {
        movies.add(movie);
    }

    public void addShowtime(Movie movie, Screen screen, LocalDateTime start) {
        showtimes.add(new Showtime(showtimes.size() + 1, movie, screen, start));
    }

    public List<Movie> getMovies() {
        return List.copyOf(movies);
    }

    public List<Showtime> getShowtimes() {
        return List.copyOf(showtimes);
    }

    public Optional<Showtime> findShowtime(int id) {
        return showtimes.stream().filter(s -> s.getId() == id).findFirst();
    }

    /** 상영 일정이 있는 날짜 목록 (오름차순) */
    public List<LocalDate> getDates() {
        TreeSet<LocalDate> dates = new TreeSet<>();
        for (Showtime s : showtimes) {
            dates.add(s.getStartTime().toLocalDate());
        }
        return new ArrayList<>(dates);
    }

    /** 특정 영화의 특정 날짜 상영 회차 (시작 시간순) */
    public List<Showtime> getShowtimes(Movie movie, LocalDate date) {
        List<Showtime> result = new ArrayList<>();
        for (Showtime s : showtimes) {
            if (s.getMovie() == movie && s.getStartTime().toLocalDate().equals(date)) {
                result.add(s);
            }
        }
        result.sort(Comparator.comparing(Showtime::getStartTime));
        return result;
    }

    /** 데모용 기본 데이터 (하루치). */
    public static CinemaCatalog withSampleData(LocalDate startDate) {
        return withSampleData(startDate, 1);
    }

    /** 데모용 기본 데이터: 영화 6편, 상영관 4개, startDate부터 days일치 상영 일정. */
    public static CinemaCatalog withSampleData(LocalDate startDate, int days) {
        CinemaCatalog c = new CinemaCatalog();

        Movie space = new Movie("우주 탐험대", 128, AgeRating.ALL, "SF · 어드벤처",
                "미지의 행성을 향해 떠난 탐사대가 우주 끝에서 마주한 거대한 비밀. 가족 모두가 즐길 수 있는 우주 어드벤처.",
                "space");
        Movie chase = new Movie("심야의 추격", 112, AgeRating.AGE_15, "범죄 · 액션",
                "새벽 세 시, 도시 전체가 추격전의 무대가 된다. 단 하룻밤 사이에 벌어지는 숨 막히는 추적극.",
                "chase");
        Movie moon = new Movie("붉은 달", 134, AgeRating.AGE_19, "스릴러 · 공포",
                "붉은 달이 뜨는 밤마다 마을에서 사람들이 사라진다. 진실에 다가갈수록 공포는 짙어진다.",
                "moon");
        Movie sea = new Movie("바다의 노래", 95, AgeRating.ALL, "애니메이션 · 가족",
                "파도의 노래를 들을 수 있는 소녀가 잃어버린 바다의 목소리를 찾아 떠나는 따뜻한 모험.",
                "sea");
        Movie summer = new Movie("마지막 여름", 108, AgeRating.AGE_12, "로맨스 · 드라마",
                "졸업을 앞둔 마지막 여름, 서로 다른 길을 앞둔 두 사람이 만들어가는 눈부신 일주일.",
                "summer");
        Movie mask = new Movie("철가면의 비밀", 122, AgeRating.AGE_15, "미스터리 · 사극",
                "왕의 얼굴을 가린 철가면. 그 뒤에 숨겨진 진실을 쫓는 이들의 운명이 얽힌다.",
                "mask");
        List.of(space, chase, moon, sea, summer, mask).forEach(c::addMovie);

        Screen hall1 = new NormalScreen("1관");
        Screen hall2 = new NormalScreen("2관");
        Screen imax = new ImaxScreen("IMAX관");
        Screen fourDx = new FourDxScreen("4DX관");

        record Slot(Screen screen, Movie movie, int hour, int minute) {
        }
        List<Slot> slots = List.of(
                new Slot(hall1, space, 9, 0), new Slot(hall1, sea, 11, 30), new Slot(hall1, summer, 13, 30),
                new Slot(hall1, mask, 15, 40), new Slot(hall1, space, 18, 10), new Slot(hall1, moon, 20, 40),
                new Slot(hall2, chase, 9, 30), new Slot(hall2, sea, 12, 0), new Slot(hall2, mask, 14, 0),
                new Slot(hall2, summer, 16, 30), new Slot(hall2, chase, 19, 0), new Slot(hall2, moon, 21, 20),
                new Slot(imax, space, 10, 30), new Slot(imax, mask, 13, 30), new Slot(imax, space, 16, 10),
                new Slot(imax, chase, 19, 0), new Slot(imax, moon, 21, 30),
                new Slot(fourDx, space, 11, 0), new Slot(fourDx, chase, 14, 0), new Slot(fourDx, mask, 16, 30),
                new Slot(fourDx, sea, 19, 10), new Slot(fourDx, chase, 21, 0));

        for (int d = 0; d < days; d++) {
            LocalDate date = startDate.plusDays(d);
            for (Slot s : slots) {
                c.addShowtime(s.movie(), s.screen(), LocalDateTime.of(date, LocalTime.of(s.hour(), s.minute())));
            }
        }
        return c;
    }
}

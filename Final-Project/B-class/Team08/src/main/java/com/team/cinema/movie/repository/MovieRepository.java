package com.team.cinema.movie.repository;

import com.team.cinema.movie.domain.Movie;
import com.team.cinema.movie.domain.Screening;
import com.team.cinema.movie.exception.MovieNotFoundException;
import com.team.cinema.seat.exception.ScreeningNotFoundException;
import com.team.cinema.seat.service.ScreeningProvider;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 영화·회차 저장소.
 * 은닉성: 내부 리스트는 숨기고 읽기 전용 리스트만 내보낸다.
 * ScreeningProvider 구현: 좌석 파트가 회차 ID로 Screening을 가져간다.
 *   (좌석 파트의 임시 구현 InMemoryScreeningProvider 대신 이 클래스가 쓰인다)
 */
@Repository
public class MovieRepository implements ScreeningProvider {
    private final List<Movie> movies = new ArrayList<>();
    private final List<Screening> screenings = new ArrayList<>();

    public MovieRepository() {
        SampleData.fill(this);
    }

    public void addMovie(Movie movie) { movies.add(movie); }
    public void addScreening(Screening screening) { screenings.add(screening); }

    public List<Movie> findAll() {
        return Collections.unmodifiableList(movies);
    }

    public Movie findMovieById(String id) {
        return movies.stream()
                .filter(m -> m.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new MovieNotFoundException("존재하지 않는 영화 ID입니다: " + id));
    }

    public List<Screening> findScreeningsByMovie(Movie movie) {
        return screenings.stream()
                .filter(s -> s.getMovie().equals(movie))
                .sorted(Comparator.comparing(Screening::getStartTime))
                .toList();
    }

    /** 좌석 파트와 같은 예외(ScreeningNotFoundException)를 써서 응답 형식을 맞춘다. */
    @Override
    public Screening get(Long screeningId) {
        return screenings.stream()
                .filter(s -> s.getId().equals(screeningId))
                .findFirst()
                .orElseThrow(() -> new ScreeningNotFoundException(screeningId));
    }
}

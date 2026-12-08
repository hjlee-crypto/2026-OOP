package com.team.cinema.movie.service;

import com.team.cinema.movie.domain.Movie;
import com.team.cinema.movie.domain.Screening;
import com.team.cinema.movie.exception.NoSearchResultException;
import com.team.cinema.movie.filter.MovieFilter;
import com.team.cinema.movie.repository.MovieRepository;
import com.team.cinema.movie.sort.MovieSortOrder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** 영화 선택 기능 묶음. 화면(HTML)과 주고받는 일은 MovieController가 맡는다. */
@Service
public class MovieSelectionService {
    private final MovieRepository repository;

    public MovieSelectionService(MovieRepository repository) {
        this.repository = repository;
    }

    /**
     * 1~3. 목록 조회 + 검색·필터 + 정렬.
     * 다형성: 어떤 필터가 들어있든 matches()만 호출한다. if-else 분기 없음.
     * 필터가 없으면 전체 목록이 된다.
     */
    public List<Movie> search(List<MovieFilter> filters, MovieSortOrder order) {
        List<Movie> result = repository.findAll().stream()
                .filter(movie -> filters.stream().allMatch(f -> f.matches(movie)))
                .sorted(order.comparator())
                .toList();
        if (result.isEmpty()) {
            throw new NoSearchResultException("조건에 맞는 영화가 없습니다.");
        }
        return result;
    }

    /** 4. 영화 상세 보기 */
    public Movie findMovieById(String movieId) {
        return repository.findMovieById(movieId);
    }

    public List<Screening> getScreenings(String movieId) {
        return repository.findScreeningsByMovie(repository.findMovieById(movieId));
    }

    /**
     * 5~6. 상영 회차 선택. 지난 회차면 예외.
     * 통과하면 화면이 회차 ID를 들고 좌석 예약 화면으로 넘어간다.
     * (관람등급 확인은 관람 인원을 고른 뒤 좌석 예약 때 Screening.ensureReservable()에서 한다)
     */
    public Screening selectScreening(Long screeningId, LocalDateTime now) {
        Screening screening = repository.get(screeningId);
        screening.ensureNotStarted(now);
        return screening;
    }
}

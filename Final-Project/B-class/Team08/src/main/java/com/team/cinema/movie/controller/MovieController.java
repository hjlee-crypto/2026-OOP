package com.team.cinema.movie.controller;

import com.team.cinema.movie.domain.AgeRating;
import com.team.cinema.movie.domain.Genre;
import com.team.cinema.movie.dto.MovieResponse;
import com.team.cinema.movie.dto.OptionResponse;
import com.team.cinema.movie.dto.OptionResponse.Option;
import com.team.cinema.movie.dto.ScreeningResponse;
import com.team.cinema.movie.filter.GenreFilter;
import com.team.cinema.movie.filter.MovieFilter;
import com.team.cinema.movie.filter.RatingFilter;
import com.team.cinema.movie.filter.TitleFilter;
import com.team.cinema.movie.service.MovieSelectionService;
import com.team.cinema.movie.sort.MovieSortOrder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
public class MovieController {
    private final MovieSelectionService service;

    public MovieController(MovieSelectionService service) { this.service = service; }

    /** 첫 화면은 영화 선택 화면으로 보낸다. */
    @GetMapping("/")
    public ResponseEntity<Void> home() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/movies.html").build();
    }

    /** 1~3. 목록 + 검색·필터 + 정렬. 입력한 조건만 필터 객체로 만든다. */
    @GetMapping("/api/movies")
    public List<MovieResponse> movies(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Genre genre,
                                      @RequestParam(required = false) AgeRating rating,
                                      @RequestParam(defaultValue = "RELEASE_DATE") MovieSortOrder sort) {
        List<MovieFilter> filters = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) filters.add(new TitleFilter(keyword));
        if (genre != null) filters.add(new GenreFilter(genre));
        if (rating != null) filters.add(new RatingFilter(rating));
        return service.search(filters, sort).stream().map(MovieResponse::from).toList();
    }

    /** 4. 영화 상세 */
    @GetMapping("/api/movies/{id}")
    public MovieResponse movie(@PathVariable String id) {
        return MovieResponse.from(service.findMovieById(id));
    }

    /** 5. 영화의 상영 회차 목록 */
    @GetMapping("/api/movies/{id}/screenings")
    public List<ScreeningResponse> screenings(@PathVariable String id) {
        LocalDateTime now = LocalDateTime.now();
        return service.getScreenings(id).stream().map(s -> ScreeningResponse.from(s, now)).toList();
    }

    /** 5~6. 회차 선택 (지난 회차면 400). 좌석 화면도 회차 정보를 보여 줄 때 이걸 쓴다. */
    @GetMapping("/api/screenings/{id}")
    public ScreeningResponse select(@PathVariable Long id) {
        LocalDateTime now = LocalDateTime.now();
        return ScreeningResponse.from(service.selectScreening(id, now), now);
    }

    /** 검색 화면 선택지 */
    @GetMapping("/api/movie-options")
    public OptionResponse options() {
        return new OptionResponse(
                Arrays.stream(Genre.values()).map(g -> new Option(g.name(), g.getLabel())).toList(),
                Arrays.stream(AgeRating.values()).map(r -> new Option(r.name(), r.getLabel())).toList(),
                Arrays.stream(MovieSortOrder.values()).map(o -> new Option(o.name(), o.getLabel())).toList());
    }
}

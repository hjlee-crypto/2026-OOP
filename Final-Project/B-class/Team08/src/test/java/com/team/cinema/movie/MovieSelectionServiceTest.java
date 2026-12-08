package com.team.cinema.movie;

import com.team.cinema.common.TheaterType;
import com.team.cinema.movie.domain.AgeRating;
import com.team.cinema.movie.domain.Genre;
import com.team.cinema.movie.domain.Movie;
import com.team.cinema.movie.domain.NormalTheater;
import com.team.cinema.movie.domain.Screening;
import com.team.cinema.movie.domain.Theater;
import com.team.cinema.movie.exception.*;
import com.team.cinema.movie.filter.GenreFilter;
import com.team.cinema.movie.filter.MovieFilter;
import com.team.cinema.movie.filter.RatingFilter;
import com.team.cinema.movie.filter.TitleFilter;
import com.team.cinema.movie.repository.MovieRepository;
import com.team.cinema.movie.service.MovieSelectionService;
import com.team.cinema.movie.sort.MovieSortOrder;
import com.team.cinema.seat.domain.Audience;
import com.team.cinema.seat.exception.ScreeningNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MovieSelectionServiceTest {
    MovieRepository repository;
    MovieSelectionService service;

    @BeforeEach
    void setUp() {
        repository = new MovieRepository();   // 샘플 영화 5편, 회차 21개, 상영관 5종
        service = new MovieSelectionService(repository);
    }

    @Test void 필터가_없으면_전체_목록() {
        assertEquals(5, service.search(List.of(), MovieSortOrder.RELEASE_DATE).size());
    }

    @Test void 여러_필터를_한번에_적용() {
        List<MovieFilter> filters = List.of(new GenreFilter(Genre.ANIMATION), new RatingFilter(AgeRating.ALL));
        List<Movie> result = service.search(filters, MovieSortOrder.TITLE);
        assertEquals(1, result.size());
        assertEquals("M003", result.get(0).getId());
    }

    @Test void 제목_키워드_검색() {
        assertEquals("궤도 이탈",
                service.search(List.of(new TitleFilter("궤도")), MovieSortOrder.SCORE).get(0).getTitle());
    }

    @Test void 평점순_정렬() {
        List<Movie> result = service.search(List.of(), MovieSortOrder.SCORE);
        assertEquals(9.1, result.get(0).getScore());
        assertEquals(7.4, result.get(result.size() - 1).getScore());
    }

    @Test void 가나다순_정렬() {
        assertEquals("검은 복도", service.search(List.of(), MovieSortOrder.TITLE).get(0).getTitle());
    }

    @Test void 검색_결과가_없으면_예외() {
        assertThrows(NoSearchResultException.class,
                () -> service.search(List.of(new TitleFilter("없는제목")), MovieSortOrder.TITLE));
    }

    @Test void 없는_영화_ID는_예외() {
        assertThrows(MovieNotFoundException.class, () -> service.findMovieById("M999"));
    }

    @Test void 없는_회차는_좌석파트와_같은_예외() {
        assertThrows(ScreeningNotFoundException.class, () -> repository.get(999L));
    }

    @Test void 지난_회차는_선택할_수_없다() {
        assertThrows(PastScreeningException.class,
                () -> service.selectScreening(0L, LocalDateTime.now()));
    }

    @Test void 청소년_관람불가_영화에_청소년이_있으면_예외() {
        Screening adultOnly = service.getScreenings("M004").get(3);   // 내일 회차
        assertThrows(AgeRestrictionException.class,
                () -> adultOnly.ensureReservable(Audience.of(1, 1), LocalDateTime.now()));
        assertDoesNotThrow(() -> adultOnly.ensureReservable(Audience.of(2, 0), LocalDateTime.now()));
    }

    @Test void 회차마다_좌석표가_따로_있다() {
        List<Screening> list = service.getScreenings("M001");
        assertNotSame(list.get(0).getSeats().get(0), list.get(1).getSeats().get(0));
    }

    @Test void 상영관_종류는_결제파트_TheaterType으로_알려준다() {
        assertEquals(TheaterType.RECLINER_2D, repository.get(1L).getTheaterType());
        assertEquals(TheaterType.DOLBY_ATMOS_2D, repository.get(5L).getTheaterType());
        assertEquals(TheaterType.FOUR_DX_3D, repository.get(9L).getTheaterType());
        assertEquals(TheaterType.NORMAL_2D, repository.get(13L).getTheaterType());
        assertEquals(TheaterType.FOUR_DX_2D, repository.get(17L).getTheaterType());
    }

    @Test void 상영관마다_좌석_배치가_다르다() {
        assertEquals(60, repository.get(13L).getSeats().size());   // 일반관 6x10
        assertEquals(32, repository.get(1L).getSeats().size());   // 리클라이너 4x8
        assertEquals(140, repository.get(5L).getSeats().size());  // 돌비 10x14
    }

    @Test void 조조와_평일_주말을_회차가_판단한다() {
        Movie movie = service.findMovieById("M001");
        Theater hall = new NormalTheater("1관");
        Screening saturdayMorning = new Screening(100L, movie, hall, LocalDateTime.of(2026, 12, 5, 9, 0));
        Screening mondayEvening = new Screening(101L, movie, hall, LocalDateTime.of(2026, 12, 7, 19, 0));
        assertTrue(saturdayMorning.isWeekend());
        assertTrue(saturdayMorning.isMorning());
        assertFalse(mondayEvening.isWeekend());
        assertFalse(mondayEvening.isMorning());
    }
}

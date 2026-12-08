package com.team.cinema.movie.dto;

import com.team.cinema.movie.domain.Movie;

import java.time.LocalDate;

/** 영화 목록·상세 응답 */
public record MovieResponse(String id, String title, String genre, String rating, boolean youthAllowed,
                            LocalDate releaseDate, double score, int runningTime, String synopsis) {
    public static MovieResponse from(Movie m) {
        return new MovieResponse(m.getId(), m.getTitle(), m.getGenre().getLabel(),
                m.getRating().getLabel(), m.getRating().allowsYouth(),
                m.getReleaseDate(), m.getScore(), m.getRunningTimeMinutes(), m.getSynopsis());
    }
}

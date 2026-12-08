package com.team.cinema.movie.dto;

import com.team.cinema.movie.domain.Screening;

import java.time.LocalDateTime;

/** 상영 회차 응답 */
public record ScreeningResponse(Long id, String movieId, String movieTitle, String rating, boolean youthAllowed,
                                String theaterName, String theaterTypeLabel, String theaterType,
                                boolean weekend, boolean morning,
                                LocalDateTime startTime, LocalDateTime endTime, boolean past) {
    public static ScreeningResponse from(Screening s, LocalDateTime now) {
        return new ScreeningResponse(s.getId(), s.getMovie().getId(), s.getMovieTitle(),
                s.getMovie().getRating().getLabel(), s.getMovie().getRating().allowsYouth(),
                s.getTheaterName(), s.getTheater().getTypeLabel(), s.getTheaterType().name(),
                s.isWeekend(), s.isMorning(),
                s.getStartTime(), s.getEndTime(), s.hasStartedBy(now));
    }
}

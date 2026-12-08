package com.team.cinema.movie.domain;

import java.time.LocalDate;
import java.util.Objects;
import com.team.cinema.movie.exception.AgeRestrictionException;
import com.team.cinema.seat.domain.Audience;
import com.team.cinema.common.AudienceType;

/**
 * 영화 한 편의 정보.
 * (상영관 종류·요금은 영화가 아니라 상영관(Theater)이 결정한다)
 * 은닉성: 모든 필드는 private final, setter 없음.
 *         관람 가능 여부는 외부가 아닌 Movie가 스스로 판단한다(isWatchableBy).
 */
public class Movie {
    private final String id;
    private final String title;
    private final Genre genre;
    private final AgeRating rating;
    private final LocalDate releaseDate;
    private final double score;          // 평점 (0.0 ~ 10.0)
    private final int runningTimeMinutes;
    private final String synopsis;

    public Movie(String id, String title, Genre genre, AgeRating rating,
                    LocalDate releaseDate, double score,
                    int runningTimeMinutes, String synopsis) {
        if (score < 0 || score > 10) throw new IllegalArgumentException("평점은 0~10 사이여야 합니다.");
        if (runningTimeMinutes <= 0) throw new IllegalArgumentException("러닝타임은 양수여야 합니다.");
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.genre = Objects.requireNonNull(genre);
        this.rating = Objects.requireNonNull(rating);
        this.releaseDate = Objects.requireNonNull(releaseDate);
        this.score = score;
        this.runningTimeMinutes = runningTimeMinutes;
        this.synopsis = Objects.requireNonNull(synopsis);
    }

    /** 은닉성: 나이 제한 판단을 객체 스스로 한다. */
    public boolean isWatchableBy(Audience audience) {
        return audience.getCount(AudienceType.YOUTH) == 0 || rating.allowsYouth();
    }

    /** 관람 불가면 예외. 좌석 예약 직전에 호출된다. */
    public void ensureWatchableBy(Audience audience) {
        if (!isWatchableBy(audience)) {
            throw new AgeRestrictionException(String.format(
                    "'%s'은(는) %s 영화라 청소년은 관람할 수 없습니다.", title, rating.getLabel()));
        }
    }

    public boolean isReleasedBy(LocalDate date) {
        return !releaseDate.isAfter(date);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public Genre getGenre() { return genre; }
    public AgeRating getRating() { return rating; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public double getScore() { return score; }
    public int getRunningTimeMinutes() { return runningTimeMinutes; }
    public String getSynopsis() { return synopsis; }

    @Override
    public String toString() { return "[" + id + "] " + title; }
}

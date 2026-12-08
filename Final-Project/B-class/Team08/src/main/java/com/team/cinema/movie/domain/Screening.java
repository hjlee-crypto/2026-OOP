package com.team.cinema.movie.domain;

import com.team.cinema.movie.exception.PastScreeningException;
import com.team.cinema.seat.domain.Audience;
import com.team.cinema.seat.domain.ReservableScreening;
import com.team.cinema.seat.domain.SeatHold;
import com.team.cinema.seat.domain.Seat;
import com.team.cinema.seat.domain.SeatMap;
import com.team.cinema.seat.policy.SeatSelectionPolicy;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import com.team.cinema.common.TheaterType;

/**
 * 상영 회차. 영화 파트가 만들고, 좌석 파트는 ScreeningProvider.get(id)로 가져가 쓴다.
 * 회차는 상영 일정(주말·조조 여부)만 알려 주고, 요금 타입은 알지 못한다.
 * 좌석표(SeatMap)는 회차마다 따로 가진다 → 같은 관이라도 회차가 다르면 예약이 따로 관리된다.
 */
public class Screening implements ReservableScreening {
    /** 이 시각 이전에 시작하면 조조 */
    public static final LocalTime MORNING_END = LocalTime.of(10, 0);

    private final Long id;
    private final Movie movie;
    private final Theater theater;
    private final LocalDateTime startTime;
    private final SeatMap seatMap;

    public Screening(Long id, Movie movie, Theater theater, LocalDateTime startTime) {
        this.id = Objects.requireNonNull(id);
        this.movie = Objects.requireNonNull(movie);
        this.theater = Objects.requireNonNull(theater);
        this.startTime = Objects.requireNonNull(startTime);
        this.seatMap = theater.createSeatMap();   // 다형성: 상영관 종류별 좌석 배치
    }

    public LocalDateTime getEndTime() {
        return startTime.plusMinutes(movie.getRunningTimeMinutes());
    }

    /** 은닉성: 지난 회차인지 회차 스스로 판단한다. */
    public boolean hasStartedBy(LocalDateTime now) {
        return !startTime.isAfter(now);
    }

    public void ensureNotStarted(LocalDateTime now) {
        if (hasStartedBy(now)) {
            throw new PastScreeningException("이미 시작했거나 지난 회차입니다.");
        }
    }

    /** 좌석 예약 직전 검사: 지난 회차가 아니고, 관람 인원이 이 영화를 볼 수 있어야 한다. */
    public void ensureReservable(Audience audience, LocalDateTime now) {
        ensureNotStarted(now);
        movie.ensureWatchableBy(audience);
    }

    // ----- 상영 일정 정보 (요금 타입으로 바꾸는 일은 결제 파트가 맡는다) -----

    /** 토·일이면 주말 (공휴일은 미반영) */
    public boolean isWeekend() {
        DayOfWeek d = startTime.getDayOfWeek();
        return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
    }

    /** MORNING_END 이전 시작이면 조조 */
    public boolean isMorning() {
        return startTime.toLocalTime().isBefore(MORNING_END);
    }

    // ----- 좌석: 좌석표는 밖에 내주지 않고 회차를 통해서만 다룬다 -----

    /** 검사(지난 회차·관람등급)를 통과하면 좌석표에 예약을 맡긴다. */
    public SeatHold reserveSeats(List<String> seatIds, Audience audience,
                                   List<SeatSelectionPolicy> policies, LocalDateTime now) {
        ensureReservable(audience, now);
        return seatMap.reserve(seatIds, audience, policies);
    }

    public List<Seat> getSeats() { return seatMap.getAllSeats(); }

    public TheaterType getTheaterType() { return theater.getTheaterType(); }

    public Long getId() { return id; }
    public String getMovieTitle() { return movie.getTitle(); }
    public LocalDateTime getStartTime() { return startTime; }

    public Movie getMovie() { return movie; }
    public Theater getTheater() { return theater; }
    public String getTheaterName() { return theater.getName(); }
}

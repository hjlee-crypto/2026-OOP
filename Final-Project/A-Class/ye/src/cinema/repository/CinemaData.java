package cinema.repository;

import cinema.model.Movie;
import cinema.model.Reservation;
import cinema.model.Screening;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 프로그램의 모든 데이터(영화, 상영 회차, 예약)를 한곳에 모아 둔 보관함.
 * 이 객체 하나를 통째로 파일에 저장하고 불러온다.
 *
 * 리스트를 그대로 내주지 않고 읽기 전용으로 내주며,
 * 추가·삭제는 메소드를 통해서만 가능하다. (은닉성)
 */
public class CinemaData implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Movie> movies = new ArrayList<>();
    private final List<Screening> screenings = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private int nextReservationNo = 1;
    private int nextScreeningNo = 1;

    // ----- 영화 -----
    public List<Movie> getMovies() {
        return Collections.unmodifiableList(movies);
    }

    public void addMovie(Movie movie) {
        movies.add(movie);
    }

    // ----- 상영 회차 -----
    public List<Screening> getScreenings() {
        return Collections.unmodifiableList(screenings);
    }

    public void addScreening(Screening screening) {
        screenings.add(screening);
    }

    public int issueScreeningId() {
        return nextScreeningNo++;
    }

    // ----- 예약 -----
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }

    public void removeReservation(Reservation reservation) {
        reservations.remove(reservation);
    }

    public Optional<Reservation> findReservation(String id) {
        return reservations.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
    }

    /** 예약번호 발급: R0001, R0002, ... */
    public String issueReservationId() {
        return String.format("R%04d", nextReservationNo++);
    }
}

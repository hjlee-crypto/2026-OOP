package com.team.cinema.seat.service;

import com.team.cinema.seat.domain.*;
import com.team.cinema.seat.exception.ReservationNotFoundException;
import com.team.cinema.seat.policy.SeatSelectionPolicy;
import com.team.cinema.seat.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** 예약/취소 흐름만 조율한다. 규칙은 Seat, SeatMap, Policy 가 각자 책임진다. */
@Service
public class ReservationService {
    private final ReservationRepository repository;
    private final ScreeningProvider screeningProvider;
    private final List<SeatSelectionPolicy> policies;

    public ReservationService(ReservationRepository repository,
                              ScreeningProvider screeningProvider,
                              List<SeatSelectionPolicy> policies) {
        this.repository = repository;
        this.screeningProvider = screeningProvider;
        this.policies = policies;
    }

    public List<Seat> getSeats(Long screeningId) {
        return screeningProvider.get(screeningId).getSeats();
    }

    public Reservation reserve(Long screeningId, List<String> seatIds, Audience audience) {
        ReservableScreening screening = screeningProvider.get(screeningId);
        SeatHold hold = screening.reserveSeats(seatIds, audience, policies, LocalDateTime.now());
        return repository.save(new Reservation(repository.nextId(), screening, hold, audience));
    }

    public Reservation cancel(Long reservationId) {
        Reservation r = find(reservationId);
        r.cancel(LocalDateTime.now());
        return repository.save(r);
    }

    public Reservation find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ReservationNotFoundException(id));
    }
}

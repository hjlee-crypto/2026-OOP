package domain;

import exception.InvalidSeatException;
import exception.SeatAlreadyReservedException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 영화의 한 회차 상영. 좌석 컬렉션을 소유하고 좌석 상태 변경을 전담한다. */
public class Screening {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Movie movie;
    private final int sequence;
    private final LocalDateTime startTime;
    private final Map<String, Seat> seatsByCode = new LinkedHashMap<>();

    public Screening(Movie movie, int sequence, LocalDateTime startTime, List<Seat> seats) {
        if (movie == null) {
            throw new IllegalArgumentException("영화 정보는 null일 수 없습니다.");
        }
        if (sequence <= 0) {
            throw new IllegalArgumentException("회차 번호는 1 이상이어야 합니다.");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("상영 시작 시간은 null일 수 없습니다.");
        }
        if (seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("좌석 목록은 비어 있을 수 없습니다.");
        }

        this.movie = movie;
        this.sequence = sequence;
        this.startTime = startTime;

        for (Seat seat : seats) {
            if (seat == null) {
                throw new IllegalArgumentException("좌석 목록에 null이 포함될 수 없습니다.");
            }
            if (seatsByCode.containsKey(seat.getSeatCode())) {
                throw new IllegalArgumentException("중복된 좌석 코드가 있습니다: " + seat.getSeatCode());
            }
            seatsByCode.put(seat.getSeatCode(), seat);
        }
    }

    public Movie getMovie() {
        return movie;
    }

    public int getSequence() {
        return sequence;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public Seat getSeat(String seatCode) {
        if (seatCode == null) {
            throw new IllegalArgumentException("좌석 코드가 null입니다.");
        }
        Seat seat = seatsByCode.get(seatCode.trim().toUpperCase());
        if (seat == null) {
            throw new InvalidSeatException("존재하지 않는 좌석 코드입니다: " + seatCode);
        }
        return seat;
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(new ArrayList<>(seatsByCode.values()));
    }

    public int getAvailableSeatCount() {
        int count = 0;
        for (Seat seat : seatsByCode.values()) {
            if (!seat.isReserved()) {
                count++;
            }
        }
        return count;
    }

    /**
     * 좌석 예매. 모든 좌석을 먼저 검증한 뒤 한꺼번에 확정하므로
     * 중간에 실패해도 일부 좌석만 예매되는 일이 없다.
     */
    public List<Seat> reserveSeats(List<String> seatCodes) {
        if (seatCodes == null || seatCodes.isEmpty()) {
            throw new IllegalArgumentException("예매할 좌석을 1개 이상 선택해야 합니다.");
        }
        List<Seat> targets = new ArrayList<>();
        for (String code : seatCodes) {
            Seat seat = getSeat(code);
            if (targets.contains(seat)) {
                throw new InvalidSeatException("한 번의 예매에 중복된 좌석 코드가 포함되었습니다: " + seat.getSeatCode());
            }
            if (seat.isReserved()) {
                throw new SeatAlreadyReservedException(seat.getSeatCode());
            }
            targets.add(seat);
        }
        for (Seat seat : targets) {
            seat.reserve();
        }
        return targets;
    }

    /** 예매 취소 시 좌석을 반환한다. */
    public void releaseSeats(List<Seat> seats) {
        for (Seat seat : seats) {
            if (seat.isReserved()) {
                seat.cancelReservation();
            }
        }
    }

    /** 선택한 좌석들의 정가 합계(할인 전). 좌석 등급별 요금을 Seat에 위임한다. */
    public int calculateListPrice(List<Seat> seats) {
        int total = 0;
        for (Seat seat : seats) {
            total += seat.calculateSeatPrice(movie.getBasePrice());
        }
        return Math.max(0, total);
    }

    @Override
    public String toString() {
        return String.format("%d회차 | %s | %s (잔여 %d/%d석)",
                sequence,
                movie.getTitle(),
                startTime.format(TIME_FORMATTER),
                getAvailableSeatCount(),
                seatsByCode.size());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Screening screening)) return false;
        return sequence == screening.sequence
                && Objects.equals(movie, screening.movie)
                && Objects.equals(startTime, screening.startTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(movie, sequence, startTime);
    }
}

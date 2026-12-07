import domain.CoupleSeat;
import domain.Movie;
import domain.PrimeSeat;
import domain.Screening;
import domain.Seat;
import domain.StandardSeat;
import policy.GroupDiscountPolicy;
import policy.MorningDiscountPolicy;
import reservation.ReservationService;
import ui.ConsoleUI;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 공통 요금 정책 등록: 새 정책은 여기에 한 줄만 추가하면 된다.
        ReservationService service = new ReservationService(
                List.of(new MorningDiscountPolicy(), new GroupDiscountPolicy()));

        Movie interstellar = new Movie("인터스텔라", 169, 13000);
        Movie elemental = new Movie("엘리멘탈", 109, 11000);

        LocalDate today = LocalDate.now();
        service.addScreening(new Screening(interstellar, 1, LocalDateTime.of(today, LocalTime.of(10, 0)), createSeats()));
        service.addScreening(new Screening(interstellar, 2, LocalDateTime.of(today, LocalTime.of(19, 30)), createSeats()));
        service.addScreening(new Screening(elemental, 1, LocalDateTime.of(today, LocalTime.of(11, 0)), createSeats()));

        new ConsoleUI(service).run();
    }

    /** A·B열 일반석, C열 프라임석, D열 커플석. 회차마다 새 좌석 객체를 만든다. */
    private static List<Seat> createSeats() {
        List<Seat> seats = new ArrayList<>();
        for (int n = 1; n <= 6; n++) seats.add(new StandardSeat("A" + n));
        for (int n = 1; n <= 6; n++) seats.add(new StandardSeat("B" + n));
        for (int n = 1; n <= 6; n++) seats.add(new PrimeSeat("C" + n));
        for (int n = 1; n <= 3; n++) seats.add(new CoupleSeat("D" + n));
        return seats;
    }
}

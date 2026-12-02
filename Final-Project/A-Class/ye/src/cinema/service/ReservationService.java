package cinema.service;

import cinema.exception.CinemaException;
import cinema.model.Movie;
import cinema.model.Reservation;
import cinema.model.Screening;
import cinema.model.Ticket;
import cinema.model.seat.Seat;
import cinema.policy.AudienceType;
import cinema.policy.PriceCalculator;
import cinema.repository.CinemaData;
import cinema.repository.DataStore;

import java.util.ArrayList;
import java.util.List;

/**
 * 예매·조회·취소의 흐름을 담당한다.
 * 실제 일은 각 객체에 맡긴다.
 *   - 가격 계산 → PriceCalculator
 *   - 좌석 상태 변경 → Seat.reserve() / Seat.cancel()
 *   - 관람 가능 여부 → AudienceType.canWatch()
 *   - 저장 → DataStore
 */
public class ReservationService {

    private final CinemaData data;
    // [검토] FileDataStore가 아니라 DataStore 인터페이스 타입으로 들고 있음
    //        → 실행할 땐 파일 저장, 테스트(FeatureTest)할 땐 메모리 저장을 넣어도 이 클래스는 그대로 (DIP)
    private final DataStore store;
    private final PriceCalculator calculator;

    // [검토] 필요한 객체를 직접 new 하지 않고 생성자로 받음 → 실제 조립은 Main.java에서 함
    public ReservationService(CinemaData data, DataStore store, PriceCalculator calculator) {
        this.data = data;
        this.store = store;
        this.calculator = calculator;
    }

    /**
     * 표를 만들어 가격만 계산한다. 좌석 상태는 바꾸지 않는다.
     * (화면의 '요금 확인'과 실제 예매가 같은 계산을 쓰도록 하기 위함)
     */
    // [검토] 호출되는 곳: ReservationPanel.updateSummary() (좌석·인원 바뀔 때마다 요금 미리보기)
    //        와 아래 reserve() 두 군데 → 미리보기 금액과 실제 결제 금액이 항상 같아짐
    public List<Ticket> createTickets(Screening screening, List<Seat> seats, List<AudienceType> audiences) {
        validate(screening, seats, audiences);

        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < seats.size(); i++) {
            Seat seat = seats.get(i);
            AudienceType audience = audiences.get(i);
            // [검토] i번째 좌석 ↔ i번째 관객 유형을 짝지어서 표 1장씩 만듦 (좌석 선택 순서대로 배정되는 이유)
            int price = calculator.calculate(screening, seat, audience);
            tickets.add(new Ticket(seat, audience, price));
        }
        return tickets;
    }

    /** 표 한 장의 가격 계산 과정을 문장으로 돌려준다. */
    public String explainPrice(Screening screening, Seat seat, AudienceType audience) {
        return calculator.explain(screening, seat, audience);
    }

    /** 예매 확정 */
    // [검토] 화면의 '예매하기' 버튼 → ReservationPanel.reserve() → 여기
    //        흐름: createTickets()(안에서 validate()) → seat.reserve() → Reservation 생성 → store.save()
    public Reservation reserve(Screening screening, List<Seat> seats, List<AudienceType> audiences) {
        // 1) 모든 조건을 먼저 검사하고 가격을 계산한다.
        List<Ticket> tickets = createTickets(screening, seats, audiences);

        // 2) 검사를 모두 통과한 뒤에야 좌석을 예약 상태로 바꾼다.
        //    (중간에 실패해서 일부 좌석만 예약되는 일을 막기 위함)
        for (Seat seat : seats) {
            seat.reserve();
        }

        // 3) 예약 객체를 만들어 보관하고 파일에 저장한다.
        Reservation reservation = new Reservation(data.issueReservationId(), screening, tickets);
        // [검토] 예약번호(R0001…)는 CinemaData가 발급 → 번호 관리를 한곳에서만 하도록
        data.addReservation(reservation);
        store.save(data);
        return reservation;
    }

    /** 예약번호로 조회 */
    public Reservation findReservation(String id) {
        if (id == null || id.isBlank()) {
            throw new CinemaException("예약번호를 입력하세요.");
        }
        // [검토] 사용자가 ' r0001 '처럼 공백/소문자로 입력해도 찾을 수 있게 정리
        String key = id.trim().toUpperCase();
        return data.findReservation(key)
                .orElseThrow(() -> new CinemaException("예약번호 '" + key + "'를 찾을 수 없습니다."));
    }

    /** 예약 취소: 좌석을 빈자리로 되돌리고 예약 목록에서 지운다. */
    // [검토] 조회·취소 화면(LookupPanel)의 '예매 취소' 버튼에서 호출됨
    //        좌석을 먼저 빈자리로 되돌리고 목록에서 지움 → 매출 통계에서도 자동으로 빠짐 (SalesService 참고)
    public Reservation cancel(String id) {
        Reservation reservation = findReservation(id);
        for (Ticket ticket : reservation.getTickets()) {
            ticket.getSeat().cancel();
        }
        data.removeReservation(reservation);
        store.save(data);
        return reservation;
    }

    public List<Reservation> getAllReservations() {
        return data.getReservations();
    }

    /** 예매 전에 확인해야 할 규칙들 */
    // [검토] 규칙을 어기면 CinemaException을 던짐 → 화면이 catch해서 메시지만 보여줌
    //        (화면은 규칙을 몰라도 되고, 규칙은 서비스 한곳에만 있음)
    private void validate(Screening screening, List<Seat> seats, List<AudienceType> audiences) {
        if (screening == null) {
            throw new CinemaException("상영 회차를 선택하세요.");
        }
        if (seats.isEmpty()) {
            throw new CinemaException("좌석을 1개 이상 선택하세요.");
        }
        if (seats.size() != audiences.size()) {
            throw new CinemaException(String.format(
                    "선택한 좌석 수(%d)와 인원 수(%d)가 같아야 합니다.", seats.size(), audiences.size()));
        }
        // [검토] distinct()로 중복을 지운 개수가 원래 개수와 다르면 같은 좌석이 두 번 들어온 것
        if (seats.stream().distinct().count() != seats.size()) {
            throw new CinemaException("같은 좌석을 두 번 선택할 수 없습니다.");
        }
        for (Seat seat : seats) {
            if (seat.isReserved()) {
                throw new CinemaException(seat.getCode() + " 좌석은 이미 예약되었습니다.");
            }
        }
        Movie movie = screening.getMovie();
        for (AudienceType audience : audiences) {
            // [검토] 여기서 'if (청소년이면)' 같은 분기를 안 씀 → 각 유형이 스스로 판단 (Youth만 19세 영화 false)
            if (!audience.canWatch(movie)) {   // 관객 유형마다 판단이 다르다 (다형성)
                throw new CinemaException(audience.getName() + "은(는) "
                        + movie.getAgeLabel() + " 관람가 영화를 예매할 수 없습니다.");
            }
        }
    }
}

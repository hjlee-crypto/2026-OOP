package airline.service;

import airline.domain.booking.PriceBreakdown;
import airline.domain.flight.Flight;
import airline.domain.passenger.ChildPassenger;
import airline.domain.passenger.Passenger;
import airline.domain.seat.CabinClass;
import airline.domain.seat.Seat;
import airline.util.Formats;

import java.time.LocalDateTime;

/**
 * 승객 한 명의 요금을 계산한다 (단일 책임).
 *
 * 운임 = 일반석 성인 운임 × 좌석 등급 배율 × (1 - 임박 예약 할인율) × 승객 유형 비율
 * 세금 = 공항이용료 + 유류할증료 (유아 제외)
 * 좌석 요금 = 좌석 종류별 추가 요금 (비상구석 등)
 * 수하물 요금 = 노선별 수하물 규정 × 추가 단위
 *
 * 승객·좌석·항공권(국내선/국제선) 종류를 if문으로 나누지 않고, 각 객체에게 값을 물어보기만 한다(다형성).
 */
public class FareCalculator {

    public PriceBreakdown calculate(Flight flight, CabinClass cabin, Passenger passenger,
                                    Seat seat, int extraBaggageUnits, LocalDateTime now) {
        long fare = Formats.round100(adultFare(flight, cabin, now) * passenger.getFareRate(flight));
        long tax = passenger.paysTax() ? flight.getTaxPerPassenger() : 0;
        long seatFee = (seat == null) ? 0 : seat.getExtraFee();
        long baggageFee = flight.getBaggagePolicy().calculateExtraFee(extraBaggageUnits);
        return new PriceBreakdown(fare, tax, seatFee, baggageFee);
    }

    /** 항공권 목록에 보여줄 성인 1인 요금 (운임 + 세금) */
    public long adultTotal(Flight flight, CabinClass cabin, LocalDateTime now) {
        return Formats.round100(adultFare(flight, cabin, now)) + flight.getTaxPerPassenger();
    }

    /** 승객 정보를 입력하기 전 인원수로 계산하는 한 구간의 예상 합계. */
    public long estimateLeg(Flight flight, SearchCriteria criteria, LocalDateTime now) {
        double adultFare = adultFare(flight, criteria.cabin(), now);
        long tax = flight.getTaxPerPassenger();
        long adult = Formats.round100(adultFare) + tax;
        long child = Formats.round100(adultFare * ChildPassenger.FARE_RATE) + tax;
        long infant = Formats.round100(adultFare * flight.getInfantFareRate());
        return adult * criteria.adults() + child * criteria.children() + infant * criteria.infants();
    }

    /**
     * 성인 1인 기준 운임을 계산한다. 일반석 운임 × 좌석 등급 배율 × (1 - 임박 예약 할인율).
     * 할인은 운임에만 적용하고 세금은 그대로 둔다.
     * 항공권 목록·달력 최저가·예상 합계·결제 금액이 모두 이 메서드를 거치므로 할인이 한 번에 반영된다.
     */
    private double adultFare(Flight flight, CabinClass cabin, LocalDateTime now) {
        double baseFare = flight.getAdultEconomyFare() * cabin.getFareMultiplier();
        return baseFare * (1 - lastMinuteDiscountRate(flight.getDepartureTime(), now));
    }

    /**
     * 출발까지 남은 시간에 따른 임박 예약 할인율을 반환한다. 해당하는 구간 중 가장 큰 할인율 하나만 적용한다.
     *   출발 24시간 이내 20% / 72시간 이내 10% / 7일(168시간) 이내 5% / 그 밖 0%
     */
    static double lastMinuteDiscountRate(LocalDateTime departure, LocalDateTime now) {
        if (!now.isBefore(departure.minusHours(24))) return 0.20;
        if (!now.isBefore(departure.minusHours(72))) return 0.10;
        if (!now.isBefore(departure.minusHours(168))) return 0.05;
        return 0;
    }
}

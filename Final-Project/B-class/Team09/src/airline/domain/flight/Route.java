package airline.domain.flight;

import java.time.Duration;
import java.util.Objects;

/**
 * 노선: 출발 공항과 도착 공항의 쌍.
 * 같은 노선(김포→제주)에 날짜·시간별 운항편(Flight)이 여러 개 생긴다.
 * 영화관 예매에서 "영화"와 "상영회차"를 나눈 것과 같은 구조다.
 */
public final class Route {

    private final Airport origin;
    private final Airport destination;
    private final Duration flightTime;
    private final long standardFare;     // 일반석 성인 기준 운임
    private final long fuelSurcharge;    // 유류할증료 (1인)

    /** 노선을 만든다. 출발지와 도착지가 같거나 비행 시간·운임이 올바르지 않으면 예외를 던진다. */
    public Route(Airport origin, Airport destination, int flightMinutes, long standardFare, long fuelSurcharge) {
        Objects.requireNonNull(origin);
        Objects.requireNonNull(destination);
        if (origin == destination) {
            throw new IllegalArgumentException("출발지와 도착지가 같은 노선은 만들 수 없습니다.");
        }
        if (flightMinutes <= 0 || standardFare <= 0 || fuelSurcharge < 0) {
            throw new IllegalArgumentException("노선 정보가 올바르지 않습니다.");
        }
        this.origin = origin;
        this.destination = destination;
        this.flightTime = Duration.ofMinutes(flightMinutes);
        this.standardFare = standardFare;
        this.fuelSurcharge = fuelSurcharge;
    }

    /** 국내선 노선인지 판단한다. 출발·도착 공항이 모두 국내이면 국내선이다. 국내선 판단은 이 메서드 한 곳에서만 한다. */
    public boolean isDomestic() {
        return origin.isInKorea() && destination.isInKorea();
    }

    /** 출발 공항을 반환한다. */
    public Airport getOrigin() {
        return origin;
    }

    /** 도착 공항을 반환한다. */
    public Airport getDestination() {
        return destination;
    }

    /** 비행 시간을 반환한다. */
    public Duration getFlightTime() {
        return flightTime;
    }

    /** 일반석 성인 기준 운임을 반환한다. */
    public long getStandardFare() {
        return standardFare;
    }

    /** 1인 유류할증료를 반환한다. */
    public long getFuelSurcharge() {
        return fuelSurcharge;
    }

    /** 화면 표시용 노선 문자열을 반환한다. 예) 서울/김포 → 제주 */
    @Override
    public String toString() {
        return origin.getCityName() + " → " + destination.getCityName();
    }
}

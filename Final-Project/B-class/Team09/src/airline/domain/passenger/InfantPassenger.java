package airline.domain.passenger;

import airline.domain.flight.Flight;
import airline.exception.InvalidPassengerException;

import java.time.LocalDate;

/**
 * 유아 승객: 만 2세 미만. 좌석 없이 보호자와 함께 탑승한다.
 * 운임은 국내선 무료, 국제선 성인 운임의 10%라서 Flight에게 비율을 물어본다.
 */
public class InfantPassenger extends Passenger {

    public static final int MAX_AGE_EXCLUSIVE = 2;
    public static final int MIN_DAYS_OLD = 7;   // 생후 7일부터 탑승 가능

    private AdultPassenger guardian;

    public InfantPassenger(String lastName, String firstName, Gender gender, LocalDate birthDate,
                          String passportNumber) throws InvalidPassengerException {
        super(lastName, firstName, gender, birthDate, passportNumber);
    }

    /** 승객 유형 INFANT를 반환한다. */
    @Override
    public PassengerType getType() {
        return PassengerType.INFANT;
    }

    /** 유아 운임 비율을 반환한다. 비율은 항공권이 정한다 (국내선 0, 국제선 0.1). */
    @Override
    public double getFareRate(Flight flight) {
        return flight.getInfantFareRate();
    }

    /** 탑승일 기준 만 2세 미만이고 생후 7일 이상인지 검사한다. 아니면 예외를 던진다. */
    @Override
    public void validateAge(Flight flight) throws InvalidPassengerException {
        LocalDate travelDate = flight.getDepartureDate();
        int age = ageOn(travelDate);
        if (age >= MAX_AGE_EXCLUSIVE) {
            throw ageMismatch(flight, age, "만 2세 미만 (좌석이 필요하면 소아로 예약)");
        }
        if (daysOldOn(travelDate) < MIN_DAYS_OLD) {
            throw new InvalidPassengerException(
                    getFullName() + " 유아는 탑승일 기준 생후 " + MIN_DAYS_OLD + "일이 지나야 탑승할 수 있습니다.");
        }
    }

    /** 유아는 좌석을 차지하지 않으므로 false를 반환한다. 좌석 선택 대상에서 빠진다. */
    @Override
    public boolean occupiesSeat() {
        return false;
    }

    /** 유아는 세금·유류할증료를 내지 않으므로 false를 반환한다. */
    @Override
    public boolean paysTax() {
        return false;
    }

    /** 연결된 보호자(성인)를 반환한다. 검증 전에는 null. */
    public AdultPassenger getGuardian() {
        return guardian;
    }

    /** AdultPassenger.attachInfant()에서만 호출한다 (같은 패키지에서만 접근 가능) */
    void setGuardian(AdultPassenger guardian) {
        this.guardian = guardian;
    }
}

package airline.domain.passenger;

import airline.domain.flight.Flight;
import airline.exception.InvalidPassengerException;

import java.time.LocalDate;

/** 소아 승객: 만 2세 이상 ~ 성인 기준 나이 미만. 성인 운임의 75%. */
public class ChildPassenger extends Passenger {

    public static final double FARE_RATE = 0.75;
    public static final int MIN_AGE = 2;

    public ChildPassenger(String lastName, String firstName, Gender gender, LocalDate birthDate,
                          String passportNumber) throws InvalidPassengerException {
        super(lastName, firstName, gender, birthDate, passportNumber);
    }

    /** 승객 유형 CHILD를 반환한다. */
    @Override
    public PassengerType getType() {
        return PassengerType.CHILD;
    }

    /** 소아 운임 비율(FARE_RATE, 75%)을 반환한다. */
    @Override
    public double getFareRate(Flight flight) {
        return FARE_RATE;
    }

    /** 탑승일 기준 나이가 만 2세 이상, 성인 기준 나이 미만인지 검사한다. 아니면 예외를 던진다. */
    @Override
    public void validateAge(Flight flight) throws InvalidPassengerException {
        int age = ageOn(flight.getDepartureDate());
        if (age < MIN_AGE || age >= flight.getAdultMinAge()) {
            throw ageMismatch(flight, age, "만 " + MIN_AGE + "세 이상 만 " + flight.getAdultMinAge() + "세 미만");
        }
    }
}

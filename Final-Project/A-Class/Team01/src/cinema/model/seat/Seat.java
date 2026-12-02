package cinema.model.seat;

import cinema.exception.CinemaException;

import java.io.Serializable;

/**
 * 모든 좌석의 공통 부모 (추상 클래스).
 *
 * - 공통 데이터(행, 번호, 예약 여부)와 공통 기능(예약, 취소)은 여기서 한 번만 구현한다. → 상속성
 * - 좌석마다 다른 것(기본 요금, 이름)은 추상 메소드로 선언만 하고 자식이 구현한다. → 추상성
 * - "그냥 좌석"은 존재하지 않으므로 new Seat()를 할 수 없게 abstract로 막았다.
 */
// [검토] 인터페이스가 아니라 추상 클래스인 이유: 모든 좌석이 행·번호·예약 여부라는 '데이터'와
//        reserve()/cancel()이라는 '동작'을 똑같이 가짐 → 이걸 한 번만 구현해서 물려주려면 추상 클래스가 필요
//        (인터페이스는 필드를 못 가지므로 자식 4개가 같은 코드를 각자 반복해야 함)
// [검토] Serializable: 좌석은 SeatMap → Screening → CinemaData 안에 들어 있어서,
//        FileDataStore가 CinemaData를 파일로 저장할 때 좌석도 같이 저장됨 (예약 상태 유지)
public abstract class Seat implements Serializable {

    // [검토] serialVersionUID: 저장 파일(cinema-data.dat)의 클래스 버전 번호.
    //        직접 정하지 않으면 컴파일러가 필드·메소드 구성으로 자동 계산해서, 클래스를 조금만 고쳐도 번호가 바뀜
    //        → 예전 파일을 못 읽고 예시 데이터로 초기화됨. 1L로 고정해 두면 필드 추가 정도는 기존 파일을 그대로 읽음
    //        (Serializable을 구현한 모든 클래스에 같은 이유로 넣음)
    private static final long serialVersionUID = 1L;

    // [검토] row·number는 final → 한 번 만들어진 좌석의 위치는 바뀌지 않음 (A3이 갑자기 B5가 되는 일 없음)
    private final char row;        // 행 (A, B, C ...)
    private final int number;      // 번호 (1, 2, 3 ...)

    // [검토] setter가 없어서 밖에서 reserved를 마음대로 못 바꿈
    //        → 예약은 꼭 reserve()를 거치고, 여기서 중복 예약을 막음 (은닉성)
    private boolean reserved;      // 예약 여부 - 외부에서 직접 바꾸지 못하게 private (은닉성)

    // [검토] protected 생성자: 같은 패키지·자식 클래스만 호출 가능
    //        → 자식(NormalSeat 등)은 super(row, number)로 이 생성자를 불러 행·번호를 초기화함
    //        (애초에 abstract라 new Seat()는 불가능 — 생성자는 자식을 위해서만 존재)
    protected Seat(char row, int number) {
        this.row = row;
        this.number = number;
        this.reserved = false;
    }

    /** 좌석 코드. 예) "A3" */
    // [검토] 행(char)과 번호(int)를 그냥 더하면 숫자 덧셈이 되므로 앞에 ""를 붙여 문자열로 이어 붙임
    //        사용처: 예매 화면 좌석 버튼, 영수증, 오류 메시지, SeatMap.findSeat("A3")
    public String getCode() {
        return "" + row + number;
    }

    public char getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    // [검토] getter는 열어 둠 → 상태를 '읽는' 건 누구나 가능, '바꾸는' 건 reserve()/cancel()로만 가능
    //        사용처: ReservationService.validate()(이미 예약됐는지 검사), SeatMap.countAvailable()(잔여 좌석)
    public boolean isReserved() {
        return reserved;
    }

    /**
     * 좌석을 예약 상태로 바꾼다.
     * setReserved(true) 같은 setter를 열어두지 않고, 규칙 검사를 거친 이 메소드로만 바꿀 수 있다.
     */
    // [검토] 호출되는 곳: ReservationService.reserve() — 모든 검사(validate)를 통과한 뒤에만 호출됨
    //        서비스에서 이미 검사하는데 여기서 또 검사하는 이유: 다른 코드가 실수로 바로 reserve()를 불러도
    //        좌석 스스로 중복 예약을 막음 (마지막 방어선). FeatureTest에서 두 번 호출 시 예외 나는 것 확인
    public void reserve() {
        if (reserved) {
            throw new CinemaException(getCode() + " 좌석은 이미 예약되었습니다.");
        }
        reserved = true;
    }

    /** 예약을 취소하여 빈 좌석으로 되돌린다. */
    // [검토] 호출되는 곳: ReservationService.cancel() — 예약 취소 시 표에 있는 좌석마다 호출
    //        빈 좌석을 또 취소하려 하면 예외 → 잘못된 상태 변경 차단
    public void cancel() {
        if (!reserved) {
            throw new CinemaException(getCode() + " 좌석은 예약된 상태가 아닙니다.");
        }
        reserved = false;
    }

    /** 좌석 종류별 기본 요금 - 자식 클래스가 반드시 구현해야 한다. */
    // [검토] abstract → 몸통 없이 선언만 함. 자식이 구현하지 않으면 컴파일 오류 (구현 강제)
    //        PriceCalculator.compute() ①에서 seat.getBasePrice()로 호출 → 실제 좌석 종류에 맞는 요금이 나옴 (다형성)
    public abstract int getBasePrice();

    /** 좌석 종류 이름 - 자식 클래스가 반드시 구현해야 한다. */
    // [검토] 사용처: 요금 계산 과정 문장, 영수증, 예매 화면 좌석 색 결정(ReservationPanel.SEAT_COLORS의 키)
    public abstract String getTypeName();

    // [검토] Object의 toString()을 오버라이딩 → 출력하면 "A3(일반석)"처럼 보임
    @Override
    public String toString() {
        return getCode() + "(" + getTypeName() + ")";
    }
}

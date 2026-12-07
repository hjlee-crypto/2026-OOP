package cinema.model;

import cinema.exception.SeatAlreadyReservedException;

/**
 * 좌석 추상 클래스.
 * - 은닉성: 예약 상태(reserved)는 private, reserve()/release()로만 변경
 * - 추상성: 좌석 등급별로 달라지는 추가요금/이름/표시기호를 추상 메소드로 규약화
 */
public abstract class Seat {
    private final char row;
    private final int number;
    private boolean reserved;

    protected Seat(char row, int number) {
        this.row = row;
        this.number = number;
    }

    public String getCode() {
        return "" + row + number;
    }

    public char getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    /** 화면 표시용 좌석 번호 (예: E05) */
    public String getDisplayCode() {
        return String.format("%c%02d", row, number);
    }

    public boolean isReserved() {
        return reserved;
    }

    public void reserve() {
        if (reserved) {
            throw new SeatAlreadyReservedException(getCode());
        }
        reserved = true;
    }

    public void release() {
        reserved = false;
    }

    /** 좌석 등급별 추가 요금 */
    public abstract int getSurcharge();

    /** 좌석 등급 이름 */
    public abstract String getTypeName();

    /** 좌석 배치도에 표시할 기호 */
    public abstract char getSymbol();
}

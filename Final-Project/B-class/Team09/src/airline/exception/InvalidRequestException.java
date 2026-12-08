package airline.exception;

/** 검색 조건이나 예약 요청이 올바르지 않을 때 (같은 출발·도착지, 좌석 미선택, 수하물 수량 초과 등) */
public class InvalidRequestException extends AirlineException {

    /** 오류 메시지를 지정해 예외를 만든다. */
    public InvalidRequestException(String message) {
        super(message);
    }

    /** 알림창 제목 "입력 확인"을(를) 반환한다. 부모 AirlineException.getTitle()을 재정의한다 (다형성). */
    @Override
    public String getTitle() {
        return "입력 확인";
    }
}

package cinema.exception;

/**
 * 영화관 업무 규칙을 어겼을 때 던지는 예외.
 * 예) 이미 예약된 좌석 선택, 청소년의 19세 영화 예매, 없는 예약번호 조회
 *
 * RuntimeException을 상속했기 때문에 메소드 선언부에 throws를 쓰지 않아도 되고,
 * 화면(UI)에서 한 번에 잡아서 메시지만 보여주면 된다.
 */
public class CinemaException extends RuntimeException {

    public CinemaException(String message) {
        super(message);
    }
}

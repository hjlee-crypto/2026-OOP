package cinema.exception;

/** 영화관 시스템에서 발생하는 모든 업무 예외의 최상위 클래스 (추상화된 예외 계층). */
public class CinemaException extends RuntimeException {
    public CinemaException(String message) {
        super(message);
    }
}

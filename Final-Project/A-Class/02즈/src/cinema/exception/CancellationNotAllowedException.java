package cinema.exception;

public class CancellationNotAllowedException extends CinemaException {
    public CancellationNotAllowedException(String message) {
        super(message);
    }
}

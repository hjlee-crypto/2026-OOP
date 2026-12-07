package cinema.model;

import cinema.exception.InvalidSeatException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 상영 회차: 영화 + 상영관 + 시작시간 + 이 회차의 좌석 상태. */
public class Showtime {
    private static final int MORNING_HOUR = 10;

    private final int id;
    private final Movie movie;
    private final Screen screen;
    private final LocalDateTime startTime;
    private final Seat[][] seats;

    public Showtime(int id, Movie movie, Screen screen, LocalDateTime startTime) {
        this.id = id;
        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.seats = screen.createSeatMap();
    }

    public int getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public Screen getScreen() {
        return screen;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return startTime.plusMinutes(movie.getRunningMinutes());
    }

    public boolean isMorning() {
        return startTime.getHour() < MORNING_HOUR;
    }

    public boolean hasStarted(LocalDateTime now) {
        return !startTime.isAfter(now);
    }

    /** 화면 표시용: 행/열 인덱스(0부터)로 좌석을 가져온다. */
    public Seat getSeatAt(int rowIndex, int colIndex) {
        return seats[rowIndex][colIndex];
    }

    public Seat getSeat(String code) {
        if (code == null || code.trim().length() < 2) {
            throw new InvalidSeatException("좌석 번호 형식이 올바르지 않습니다 (예: A1): " + code);
        }
        String c = code.trim().toUpperCase();
        int r = c.charAt(0) - 'A';
        int n;
        try {
            n = Integer.parseInt(c.substring(1));
        } catch (NumberFormatException e) {
            throw new InvalidSeatException("좌석 번호 형식이 올바르지 않습니다 (예: A1): " + code);
        }
        if (r < 0 || r >= screen.getRows() || n < 1 || n > screen.getCols()) {
            throw new InvalidSeatException("존재하지 않는 좌석입니다: " + c);
        }
        return seats[r][n - 1];
    }

    public int countAvailable() {
        int count = 0;
        for (Seat[] row : seats) {
            for (Seat s : row) {
                if (!s.isReserved()) count++;
            }
        }
        return count;
    }

    public int totalSeats() {
        return screen.getRows() * screen.getCols();
    }

    private boolean aisleAfter(int col1Based) {
        for (int a : screen.getAisleAfterCols()) {
            if (a == col1Based) return true;
        }
        return false;
    }

    /** 콘솔용 좌석 배치도 문자열 (O 일반, P 프리미엄, V VIP, X 예약됨) */
    public String renderSeatMap() {
        StringBuilder sb = new StringBuilder();
        sb.append("        [ SCREEN ]\n    ");
        for (int c = 1; c <= screen.getCols(); c++) {
            sb.append(String.format("%-3d", c));
            if (aisleAfter(c)) sb.append("  ");
        }
        sb.append('\n');
        for (int r = 0; r < screen.getRows(); r++) {
            sb.append(' ').append((char) ('A' + r)).append("  ");
            for (int c = 0; c < screen.getCols(); c++) {
                Seat s = seats[r][c];
                sb.append(s.isReserved() ? 'X' : s.getSymbol()).append("  ");
                if (aisleAfter(c + 1)) sb.append("  ");
            }
            sb.append('\n');
        }
        sb.append("O:일반  P:프리미엄(+2,000)  V:VIP(+5,000)  X:예약됨");
        return sb.toString();
    }

    public String summary() {
        return String.format("[%d] %s | %s | %s ~ %s | 잔여 %d/%d석",
                id, movie.getTitle(), screen.getName(),
                startTime.format(DateTimeFormatter.ofPattern("MM/dd HH:mm")),
                getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                countAvailable(), totalSeats());
    }
}

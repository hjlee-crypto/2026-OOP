package domain;

import java.util.Objects;

public class Movie {
    private final String title;
    private final int runningTimeMinutes;
    private final int basePrice;

    public Movie(String title, int runningTimeMinutes, int basePrice) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("영화 제목은 비어 있을 수 없습니다.");
        }
        if (runningTimeMinutes <= 0) {
            throw new IllegalArgumentException("상영 시간은 0보다 커야 합니다.");
        }
        if (basePrice < 0) {
            throw new IllegalArgumentException("기본 요금은 0원 이상이어야 합니다.");
        }
        this.title = title.trim();
        this.runningTimeMinutes = runningTimeMinutes;
        this.basePrice = basePrice;
    }

    public String getTitle() {
        return title;
    }

    public int getRunningTimeMinutes() {
        return runningTimeMinutes;
    }

    public int getBasePrice() {
        return basePrice;
    }

    @Override
    public String toString() {
        return String.format("%s (%d분, 기본 %d원)", title, runningTimeMinutes, basePrice);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movie movie)) return false;
        return runningTimeMinutes == movie.runningTimeMinutes
                && basePrice == movie.basePrice
                && Objects.equals(title, movie.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, runningTimeMinutes, basePrice);
    }
}

package cinema.model;

public class Movie {
    private final String title;
    private final int runningMinutes;
    private final AgeRating rating;
    private final String genre;
    private final String synopsis;
    private final String posterKey;

    public Movie(String title, int runningMinutes, AgeRating rating) {
        this(title, runningMinutes, rating, "", "", "default");
    }

    public Movie(String title, int runningMinutes, AgeRating rating, String genre, String synopsis) {
        this(title, runningMinutes, rating, genre, synopsis, "default");
    }

    public Movie(String title, int runningMinutes, AgeRating rating,
                 String genre, String synopsis, String posterKey) {
        if (title == null || title.isBlank() || runningMinutes <= 0) {
            throw new IllegalArgumentException("영화 정보가 올바르지 않습니다.");
        }
        this.title = title;
        this.runningMinutes = runningMinutes;
        this.rating = rating;
        this.genre = genre;
        this.synopsis = synopsis;
        this.posterKey = posterKey;
    }

    public String getTitle() {
        return title;
    }

    public int getRunningMinutes() {
        return runningMinutes;
    }

    public AgeRating getRating() {
        return rating;
    }

    public String getGenre() {
        return genre;
    }

    public String getSynopsis() {
        return synopsis;
    }

    /** 포스터를 찾는 키. posters/{키}.png 파일이 있으면 그 이미지를, 없으면 자동 생성 포스터를 쓴다. */
    public String getPosterKey() {
        return posterKey;
    }

    @Override
    public String toString() {
        return title + " (" + runningMinutes + "분, " + rating.getLabel() + ")";
    }
}

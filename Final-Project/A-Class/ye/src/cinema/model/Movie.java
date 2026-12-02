package cinema.model;

import java.io.Serializable;

/**
 * 영화 한 편의 정보.
 * 필드를 모두 private final로 두어 생성된 뒤에는 바뀌지 않게 했다. (은닉성)
 * 잘못된 값은 생성자에서 막는다.
 */
public class Movie implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String title;
    private final int ageLimit;     // 관람 등급: 0(전체), 12, 15, 19
    private final int runningTime;  // 상영 시간(분)

    public Movie(String title, int ageLimit, int runningTime) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("영화 제목을 입력해야 합니다.");
        }
        if (ageLimit != 0 && ageLimit != 12 && ageLimit != 15 && ageLimit != 19) {
            throw new IllegalArgumentException("관람 등급은 전체/12/15/19 중 하나여야 합니다.");
        }
        if (runningTime <= 0) {
            throw new IllegalArgumentException("상영 시간은 1분 이상이어야 합니다.");
        }
        this.title = title.trim();
        this.ageLimit = ageLimit;
        this.runningTime = runningTime;
    }

    public String getTitle() {
        return title;
    }

    public int getAgeLimit() {
        return ageLimit;
    }

    public int getRunningTime() {
        return runningTime;
    }

    /** 화면 표시용 등급 문자열 */
    public String getAgeLabel() {
        return ageLimit == 0 ? "전체" : ageLimit + "세";
    }

    @Override
    public String toString() {
        return title + " (" + getAgeLabel() + ", " + runningTime + "분)";
    }
}

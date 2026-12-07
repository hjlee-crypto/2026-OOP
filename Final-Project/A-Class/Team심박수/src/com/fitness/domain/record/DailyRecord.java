// 패키지 경로: src/com/fitness/domain/record/DailyRecord.java
package com.fitness.domain.record;

import com.fitness.domain.activity.Activity;
import com.fitness.domain.user.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 한 사용자의 하루치 활동(운동·식단) 기록.
 *
 * [SRP] 이 클래스의 책임은 "하루 기록을 담고, 정해진 방법으로만 추가·삭제하게 하는 것" 하나다.
 *       칼로리 합계·목표 판정(→ ReportService)이나 여러 날짜 기록의 보관·검색(→ RecordRepository)은
 *       하지 않는다. 그래서 리포트 기준이 바뀌거나 저장 방식이 바뀌어도 이 클래스는 수정하지 않는다.
 *
 * [캡슐화] 내부 리스트는 private이고 외부로 원본을 내보내지 않는다.
 *          getActivities()는 읽기 전용 뷰를 반환하므로, 받은 쪽에서 add/remove를 호출하면
 *          UnsupportedOperationException이 발생한다. 변경은 addActivity/removeActivity로만 가능하다.
 */
public class DailyRecord {

    private final User user;
    private final LocalDate date;
    private final List<Activity> activities = new ArrayList<>();

    public DailyRecord(User user, LocalDate date) {
        this.user = Objects.requireNonNull(user, "사용자는 null일 수 없습니다.");
        this.date = Objects.requireNonNull(date, "날짜는 null일 수 없습니다.");
    }

    public User getUser() { return user; }
    public LocalDate getDate() { return date; }

    /** 활동 추가 (null 거부) */
    public void addActivity(Activity activity) {
        activities.add(Objects.requireNonNull(activity, "활동은 null일 수 없습니다."));
    }

    /** 활동 삭제. 삭제에 성공하면 true */
    public boolean removeActivity(Activity activity) {
        return activities.remove(activity);
    }

    /** 읽기 전용 뷰 반환 — 외부에서 리스트를 직접 수정할 수 없다 */
    public List<Activity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    /**
     * 특정 타입의 활동만 골라서 반환 (예: Food.class, Workout.class, Cardio.class).
     * 새로 만든 리스트를 돌려주므로 원본에는 영향이 없다.
     */
    public <T extends Activity> List<T> getActivitiesOf(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Activity a : activities) {
            if (type.isInstance(a)) {
                result.add(type.cast(a));
            }
        }
        return Collections.unmodifiableList(result);
    }

    public int size() { return activities.size(); }
    public boolean isEmpty() { return activities.isEmpty(); }
}

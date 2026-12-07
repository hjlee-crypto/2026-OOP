// 패키지 경로: src/com/fitness/repository/RecordRepository.java
package com.fitness.repository;

import com.fitness.domain.record.DailyRecord;
import com.fitness.domain.user.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * 사용자별·날짜별 DailyRecord 보관소 (현재는 메모리 저장).
 *
 * [SRP] 이 클래스의 책임은 "기록을 저장하고 찾아 주는 것" 하나다.
 *       기록 안의 내용을 계산하거나 해석하지 않는다.
 *       나중에 파일이나 DB 저장으로 바꿔도 이 클래스만 교체하면 되고,
 *       DailyRecord와 ReportService는 그대로 쓸 수 있다.
 */
public class RecordRepository {

    // 사용자 → (날짜 → 기록). 날짜는 TreeMap으로 정렬 상태를 유지한다.
    private final Map<User, TreeMap<LocalDate, DailyRecord>> store = new HashMap<>();

    /** 해당 날짜 기록이 있으면 반환하고, 없으면 새로 만들어 저장한 뒤 반환한다. */
    public DailyRecord findOrCreate(User user, LocalDate date) {
        return store.computeIfAbsent(user, u -> new TreeMap<>())
                    .computeIfAbsent(date, d -> new DailyRecord(user, d));
    }

    /** 해당 날짜 기록 조회. 없으면 Optional.empty() */
    public Optional<DailyRecord> findByDate(User user, LocalDate date) {
        Map<LocalDate, DailyRecord> byDate = store.get(user);
        return Optional.ofNullable(byDate == null ? null : byDate.get(date));
    }

    /** 기간 조회 (시작일·종료일 포함), 날짜순 정렬 */
    public List<DailyRecord> findBetween(User user, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("시작일이 종료일보다 늦을 수 없습니다.");
        }
        TreeMap<LocalDate, DailyRecord> byDate = store.get(user);
        if (byDate == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(byDate.subMap(from, true, to, true).values()));
    }

    /** 해당 날짜 기록 삭제. 삭제에 성공하면 true */
    public boolean delete(User user, LocalDate date) {
        Map<LocalDate, DailyRecord> byDate = store.get(user);
        return byDate != null && byDate.remove(date) != null;
    }
}

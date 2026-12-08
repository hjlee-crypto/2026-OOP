
package Controllers.DataManager;

import Entities.Log.Log;
import Entities.Account.Account;

import java.time.LocalDateTime;
import java.util.List;

public abstract class LogDataManager<T extends Log>
        extends CommonDataManager<T> {

    // 사용자별 로그 조회
    public List<T> getLogsByUser(Account user) {
        return getData(log -> log.getUser().equals(user));
    }

    // 행동 종류별 로그 조회
    public List<T> getLogsByType(String type) {
        return getData(log ->
                log.getActionType().equalsIgnoreCase(type));
    }

    // 특정 시간 이후의 로그 조회
    public List<T> getLogsAfter(LocalDateTime timestamp) {
        return getData(log ->
                !log.getTimestamp().isBefore(timestamp));
    }

    // 특정 시간 이전의 로그 조회
    public List<T> getLogsBefore(LocalDateTime timestamp) {
        return getData(log ->
                !log.getTimestamp().isAfter(timestamp));
    }

    // 특정 기간의 로그 조회
    public List<T> getLogsBetween(
            LocalDateTime start,
            LocalDateTime end) {

        return getData(log ->
                !log.getTimestamp().isBefore(start)
                        && !log.getTimestamp().isAfter(end));
    }

    // 로그 내용 검색
    public List<T> searchLogs(String keyword) {
        return getData(log ->
                log.getContent().toLowerCase()
                        .contains(keyword.toLowerCase()));
    }

    // 가장 최근 로그 반환
    public T getLatestLog() {
        if (data.isEmpty())
            return null;

        T latest = data.get(0);

        for (T log : data) {
            if (log.getTimestamp().isAfter(latest.getTimestamp()))
                latest = log;
        }

        return latest;
    }
}

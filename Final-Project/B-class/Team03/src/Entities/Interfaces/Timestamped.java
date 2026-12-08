package Entities.Interfaces;

import java.time.LocalDateTime;

// 날짜 및 시간을 반환하는 인터페이스
public interface Timestamped {

    LocalDateTime getTimestamp();
}
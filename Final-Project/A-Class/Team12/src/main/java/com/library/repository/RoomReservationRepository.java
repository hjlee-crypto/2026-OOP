package com.library.repository;

import com.library.model.RoomReservation;

import java.time.LocalDate;
import java.util.List;

/** 공통 저장소 계약에 팀룸/날짜별, 회원별 이력 조회를 더한다. 취소 건도 포함한다. */
public interface RoomReservationRepository extends Repository<RoomReservation, String> {
    List<RoomReservation> findByRoomAndDate(String roomId, LocalDate date);
    List<RoomReservation> findByMemberId(String memberId);
}

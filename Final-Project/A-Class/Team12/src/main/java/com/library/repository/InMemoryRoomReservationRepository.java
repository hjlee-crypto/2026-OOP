package com.library.repository;

import com.library.model.RoomReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** 기존 메모리 저장소를 합성하여 삽입 순서·교체·스냅샷 계약을 재사용한다. 단일 스레드용. */
public final class InMemoryRoomReservationRepository implements RoomReservationRepository {
    private final Repository<RoomReservation, String> entries =
            new InMemoryRepository<>(RoomReservation::getReservationId);

    @Override public Optional<RoomReservation> findById(String id) { return entries.findById(id); }
    @Override public List<RoomReservation> findAll() { return entries.findAll(); }
    @Override public void save(RoomReservation reservation) { entries.save(reservation); }
    @Override public boolean deleteById(String id) { return entries.deleteById(id); }

    @Override
    public List<RoomReservation> findByRoomAndDate(String roomId, LocalDate date) {
        Objects.requireNonNull(roomId, "roomId");
        Objects.requireNonNull(date, "date");
        return entries.findAll().stream()
                .filter(r -> r.getRoomId().equals(roomId) && r.getDate().equals(date)).toList();
    }

    @Override
    public List<RoomReservation> findByMemberId(String memberId) {
        Objects.requireNonNull(memberId, "memberId");
        return entries.findAll().stream().filter(r -> r.getMemberId().equals(memberId)).toList();
    }
}

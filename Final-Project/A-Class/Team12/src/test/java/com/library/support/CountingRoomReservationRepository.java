package com.library.support;

import com.library.model.RoomReservation;
import com.library.repository.InMemoryRoomReservationRepository;
import com.library.repository.RoomReservationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** 실제 저장소에 위임하면서 조회 호출을 관찰하는 테스트 전용 대역. */
public final class CountingRoomReservationRepository implements RoomReservationRepository {
    private final InMemoryRoomReservationRepository delegate = new InMemoryRoomReservationRepository();
    private int roomDateQueries;
    private int allQueries;

    public int getRoomDateQueries() { return roomDateQueries; }
    public int getAllQueries() { return allQueries; }
    public void resetCounts() { roomDateQueries = 0; allQueries = 0; }

    @Override public List<RoomReservation> findByRoomAndDate(String roomId, LocalDate date) {
        roomDateQueries++;
        return delegate.findByRoomAndDate(roomId, date);
    }

    @Override public List<RoomReservation> findAll() {
        allQueries++;
        return delegate.findAll();
    }

    @Override public Optional<RoomReservation> findById(String id) { return delegate.findById(id); }
    @Override public List<RoomReservation> findByMemberId(String id) { return delegate.findByMemberId(id); }
    @Override public void save(RoomReservation reservation) { delegate.save(reservation); }
    @Override public boolean deleteById(String id) { return delegate.deleteById(id); }
}

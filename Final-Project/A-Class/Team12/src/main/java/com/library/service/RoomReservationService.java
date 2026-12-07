package com.library.service;

import com.library.model.Member;
import com.library.model.RoomReservation;
import com.library.model.RoomTimeSlotStatus;
import com.library.model.StudyRoom;
import com.library.repository.Repository;
import com.library.repository.RoomReservationRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** 팀원 C의 팀룸 예약 업무 정책을 담당하는 Service. */
public final class RoomReservationService {

    public static final LocalTime OPEN_TIME = LocalTime.of(9, 0);
    public static final LocalTime CLOSE_TIME = LocalTime.of(21, 0);
    public static final int SLOT_MINUTES = 30;
    public static final int MAX_DURATION_MINUTES = 180;

    private final Repository<StudyRoom, String> rooms;
    private final Repository<Member, String> members;
    private final RoomReservationRepository reservations;
    private final Clock clock;

    public RoomReservationService(
            Repository<StudyRoom, String> rooms,
            Repository<Member, String> members,
            RoomReservationRepository reservations) {
        this(rooms, members, reservations, Clock.systemDefaultZone());
    }

    public RoomReservationService(
            Repository<StudyRoom, String> rooms,
            Repository<Member, String> members,
            RoomReservationRepository reservations,
            Clock clock) {

        this.rooms = Objects.requireNonNull(rooms, "rooms");
        this.members = Objects.requireNonNull(members, "members");
        this.reservations = Objects.requireNonNull(reservations, "reservations");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<StudyRoom> getAllRooms() {
        return rooms.findAll();
    }

    public List<RoomReservation> getAllReservations() {
        return reservations.findAll();
    }

    public LocalDate getToday() {
        return LocalDate.now(clock);
    }

    public LocalTime getCurrentTime() {
        return LocalTime.now(clock);
    }

    public List<RoomReservation> getRoomReservations(
            String roomId,
            LocalDate date) {

        Objects.requireNonNull(roomId, "roomId");
        Objects.requireNonNull(date, "date");

        String validRoomId = requireText(
                roomId,
                "팀룸 ID를 입력하세요.");

        StudyRoom room = findRoom(validRoomId);

        return reservations.findByRoomAndDate(
                room.getRoomId(),
                date);
    }

    /** 팀룸을 등록한다. */
    public void registerRoom(StudyRoom room) {

        Objects.requireNonNull(room, "room");

        if (rooms.findById(room.getRoomId()).isPresent()) {
            throw new IllegalStateException(
                    "이미 등록된 팀룸 ID입니다.");
        }

        rooms.save(room);
    }

    /**
     * 기존 팀룸 정보를 수정한다.
     * 종료되지 않은 미취소 예약 인원보다 작은 수용 인원으로는 변경할 수 없다.
     */
    public void updateRoom(StudyRoom room) {

        Objects.requireNonNull(room, "room");

        StudyRoom existingRoom = findRoom(room.getRoomId());
        ZonedDateTime now = ZonedDateTime.now(clock);

        boolean hasTooManyParticipants = reservations.findAll().stream()
                .filter(reservation ->
                        reservation.getRoomId().equals(existingRoom.getRoomId()))
                .filter(reservation ->
                        !reservation.isCancelled())
                .filter(reservation -> reservation.getDate().atTime(reservation.getEndTime())
                        .isAfter(now.toLocalDateTime()))
                .anyMatch(reservation ->
                        reservation.getParticipants() > room.getCapacity());

        if (hasTooManyParticipants) {
            throw new IllegalStateException(
                    "현재 예약 인원보다 수용 인원을 작게 변경할 수 없습니다.");
        }

        rooms.save(
                existingRoom.withUpdatedInfo(
                        room.getName(),
                        room.getCapacity()));
    }

    /** 회원의 전체 예약 이력을 반환한다. 취소된 예약도 포함한다. */
    public List<RoomReservation> getMemberReservations(String memberId) {

        String validMemberId = requireText(
                memberId,
                "회원 ID를 입력하세요.");

        findMember(validMemberId);

        return reservations.findByMemberId(validMemberId);
    }

    /** 주어진 시간대에 팀룸을 예약할 수 있는지 확인한다. */
    public boolean isAvailable(
            String roomId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            int participants) {

        StudyRoom room = findRoom(
                requireText(roomId, "팀룸 ID를 입력하세요."));

        ZonedDateTime now = ZonedDateTime.now(clock);
        validateReservationRequest(
                date,
                start,
                end,
                participants,
                room,
                now);

        return !hasOverlap(reservations.findByRoomAndDate(room.getRoomId(), date), date, start, end);
    }

    /** 운영 시간 중 예약 가능한 시작 시각을 30분 단위로 반환한다. */
    public List<LocalTime> getAvailableStartTimes(
            String roomId,
            LocalDate date,
            int durationMinutes,
            int participants) {

        StudyRoom room = findRoom(
                requireText(roomId, "팀룸 ID를 입력하세요."));

        ZonedDateTime now = ZonedDateTime.now(clock);
        validateDate(date, now.toLocalDate());
        validateDuration(durationMinutes);
        validateParticipants(participants, room);

        List<RoomReservation> history = reservations.findByRoomAndDate(room.getRoomId(), date);
        LocalTime latestStart = CLOSE_TIME.minusMinutes(durationMinutes);

        List<LocalTime> availableTimes = new ArrayList<>();

        for (LocalTime start = OPEN_TIME;
             !start.isAfter(latestStart);
             start = start.plusMinutes(SLOT_MINUTES)) {

            if (isPastSlot(date, start, now)) {
                continue;
            }

            LocalTime end = start.plusMinutes(durationMinutes);

            if (!hasOverlap(history, date, start, end)) {
                availableTimes.add(start);
            }
        }

        return List.copyOf(availableTimes);
    }

    /**
     * 운영 시간의 카드 상태를 시각 순서의 불변 스냅샷으로 반환한다.
     * 날짜와 인원을 검증하고, 예약 목록과 현재 시각은 요청마다 한 번만 읽는다.
     */
    public Map<LocalTime, RoomTimeSlotStatus> getTimeSlotStates(
            String roomId, LocalDate date, int participants) {
        Objects.requireNonNull(roomId, "roomId");
        Objects.requireNonNull(date, "date");
        StudyRoom room = findRoom(requireText(roomId, "팀룸 ID를 입력하세요."));
        ZonedDateTime now = ZonedDateTime.now(clock);
        validateDate(date, now.toLocalDate());
        validateParticipants(participants, room);
        return buildTimeSlotStates(room.getRoomId(), date, true, now);
    }

    /**
     * 인원 입력 오류·과거 날짜에서도 지난 시간과 기존 예약 표시를 보존한다.
     * 빈 시간은 UNAVAILABLE이며, 이 결과로 예약 가능성을 승인하지 않는다.
     */
    public Map<LocalTime, RoomTimeSlotStatus> getUnavailableTimeSlotStates(String roomId, LocalDate date) {
        Objects.requireNonNull(roomId, "roomId");
        Objects.requireNonNull(date, "date");
        StudyRoom room = findRoom(requireText(roomId, "팀룸 ID를 입력하세요."));
        ZonedDateTime now = ZonedDateTime.now(clock);
        return buildTimeSlotStates(room.getRoomId(), date, false, now);
    }

    private Map<LocalTime, RoomTimeSlotStatus> buildTimeSlotStates(
            String roomId, LocalDate date, boolean availabilityEnabled, ZonedDateTime now) {
        List<RoomReservation> history = reservations.findByRoomAndDate(roomId, date);
        Map<LocalTime, RoomTimeSlotStatus> states = new LinkedHashMap<>();
        for (LocalTime start = OPEN_TIME; start.isBefore(CLOSE_TIME); start = start.plusMinutes(SLOT_MINUTES)) {
            LocalTime end = start.plusMinutes(SLOT_MINUTES);
            RoomTimeSlotStatus state;
            if (isPastSlot(date, start, now)) {
                state = RoomTimeSlotStatus.PAST;
            } else if (hasOverlap(history, date, start, end)) {
                state = RoomTimeSlotStatus.RESERVED;
            } else {
                state = availabilityEnabled ? RoomTimeSlotStatus.AVAILABLE : RoomTimeSlotStatus.UNAVAILABLE;
            }
            states.put(start, state);
        }
        return Collections.unmodifiableMap(states);
    }

    private boolean hasOverlap(List<RoomReservation> history, LocalDate date, LocalTime start, LocalTime end) {
        return history.stream().anyMatch(reservation -> reservation.overlaps(date, start, end));
    }

    private boolean isPastSlot(LocalDate date, LocalTime start, ZonedDateTime now) {
        return date.isBefore(now.toLocalDate())
                || (date.equals(now.toLocalDate()) && start.isBefore(now.toLocalTime()));
    }

    /** 예약 정책을 검증한 뒤 새 예약을 저장한다. */
    public RoomReservation reserveRoom(
            String roomId,
            String memberId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            int participants) {

        String validMemberId = requireText(
                memberId,
                "회원 ID를 입력하세요.");

        findMember(validMemberId);

        String validRoomId = requireText(
                roomId,
                "팀룸 ID를 입력하세요.");

        if (!isAvailable(
                validRoomId,
                date,
                start,
                end,
                participants)) {
            throw new IllegalStateException(
                    "해당 시간에는 팀룸을 예약할 수 없습니다.");
        }

        RoomReservation reservation = new RoomReservation(
                UUID.randomUUID().toString(),
                validRoomId,
                validMemberId,
                date,
                start,
                end,
                participants);

        reservations.save(reservation);

        return reservation;
    }

    /** 시작 전인 본인 예약만 취소 처리하고 취소 이력을 저장한다. */
    public RoomReservation cancelReservation(
            String reservationId,
            String memberId) {

        String validMemberId = requireText(
                memberId,
                "회원 ID를 입력하세요.");

        findMember(validMemberId);

        String validReservationId = requireText(
                reservationId,
                "예약 ID를 입력하세요.");

        RoomReservation reservation = reservations.findById(
                        validReservationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 예약입니다."));

        if (!reservation.getMemberId().equals(validMemberId)) {
            throw new IllegalArgumentException(
                    "본인이 등록한 예약만 취소할 수 있습니다.");
        }

        if (reservation.isCancelled()) {
            throw new IllegalStateException(
                    "이미 취소된 예약입니다.");
        }

        ZonedDateTime now = ZonedDateTime.now(clock);
        if (!reservation.getDate().atTime(reservation.getStartTime()).isAfter(now.toLocalDateTime())) {
            throw new IllegalStateException("예약 시작 시각부터는 취소할 수 없습니다.");
        }

        RoomReservation cancelledReservation =
                reservation.cancel();

        reservations.save(cancelledReservation);

        return cancelledReservation;
    }

    private StudyRoom findRoom(String roomId) {
        return rooms.findById(roomId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 팀룸입니다."));
    }

    private Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 회원입니다."));
    }

    private void validateReservationRequest(
            LocalDate date,
            LocalTime start,
            LocalTime end,
            int participants,
            StudyRoom room,
            ZonedDateTime now) {

        validateDate(date, now.toLocalDate());

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "예약 시작 및 종료 시각을 입력하세요.");
        }

        if (!isSlotAligned(start) || !isSlotAligned(end)) {
            throw new IllegalArgumentException(
                    "예약 시각은 초 단위 없이 " + SLOT_MINUTES + "분 단위로 입력해야 합니다.");
        }

        if (start.isBefore(OPEN_TIME) || end.isAfter(CLOSE_TIME)) {
            throw new IllegalArgumentException(
                    "예약은 " + OPEN_TIME + "부터 " + CLOSE_TIME + " 사이에 설정해야 합니다.");
        }

        if (start.equals(end)) {
            throw new IllegalArgumentException(
                    "예약 종료 시각은 시작 시각보다 늦어야 합니다.");
        }

        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "예약 시작 시각은 종료 시각보다 빨라야 합니다.");
        }

        long durationMinutes =
                Duration.between(start, end).toMinutes();

        validateDuration((int) durationMinutes);

        if (isPastSlot(date, start, now)) {
            throw new IllegalArgumentException(
                    "이미 지난 시각은 예약할 수 없습니다.");
        }

        validateParticipants(participants, room);
    }

    private void validateDate(LocalDate date, LocalDate today) {

        if (date == null) {
            throw new IllegalArgumentException(
                    "예약 날짜를 입력하세요.");
        }

        if (date.isBefore(today)) {
            throw new IllegalArgumentException(
                    "지난 날짜는 예약할 수 없습니다.");
        }
    }

    private void validateDuration(int durationMinutes) {

        if (durationMinutes < SLOT_MINUTES
                || durationMinutes > MAX_DURATION_MINUTES
                || durationMinutes % SLOT_MINUTES != 0) {
            throw new IllegalArgumentException(
                    "예약 시간은 " + SLOT_MINUTES + "분 단위로 최소 " + SLOT_MINUTES
                            + "분, 최대 " + MAX_DURATION_MINUTES + "분이어야 합니다.");
        }
    }

    private void validateParticipants(
            int participants,
            StudyRoom room) {

        if (participants < 1
                || participants > room.getCapacity()) {
            throw new IllegalArgumentException(
                    "예약 인원은 1명 이상이며 팀룸 수용 인원 이하여야 합니다.");
        }
    }

    private boolean isSlotAligned(LocalTime time) {
        return time.getMinute() % SLOT_MINUTES == 0
                && time.getSecond() == 0
                && time.getNano() == 0;
    }

    private String requireText(
            String value,
            String message) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }

        return value.strip();
    }
}

package com.library;

import com.library.controller.support.RoomTimeRangeSelection;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.function.BiConsumer;

import static com.library.controller.support.RoomTimeRangeSelection.Change.*;
import static org.junit.jupiter.api.Assertions.*;

class RoomTimeRangeSelectionTest {
    private final RoomTimeRangeSelection selection = new RoomTimeRangeSelection(30);
    private final BiConsumer<LocalTime, LocalTime> accept = (start, end) -> { };
    private final BiConsumer<LocalTime, LocalTime> mustNotValidate = (start, end) -> fail("시작 선택은 업무 검증을 호출하지 않는다");

    private static LocalTime t(int hour, int minute) { return LocalTime.of(hour, minute); }

    @Test
    void initialStateHasNoRangeAndCannotReportADuration() {
        assertNull(selection.getStart());
        assertNull(selection.getEnd());
        assertFalse(selection.isComplete());
        assertFalse(selection.isStartSlot(t(9, 0)));
        assertFalse(selection.isEndSlot(t(9, 0)));
        assertFalse(selection.contains(t(9, 0)));
        assertThrows(IllegalStateException.class, selection::getDurationMinutes);
    }

    @Test
    void firstClickChoosesOnlyTheStartWithoutCallingValidation() {
        assertEquals(STARTED, selection.click(t(10, 0), mustNotValidate));
        assertEquals(t(10, 0), selection.getStart());
        assertNull(selection.getEnd());
        assertTrue(selection.isStartSlot(t(10, 0)));
        assertFalse(selection.isComplete());
    }

    @Test
    void earlierClickMovesTheStartAndTheNextClickValidatesTheNewRange() {
        selection.click(t(10, 0), mustNotValidate);
        assertEquals(START_MOVED, selection.click(t(9, 0), mustNotValidate));
        assertEquals(t(9, 0), selection.getStart());
        assertEquals(COMPLETED, selection.click(t(9, 30), (start, end) -> {
            assertEquals(t(9, 0), start);
            assertEquals(t(10, 0), end);
        }));
        assertEquals(60, selection.getDurationMinutes());
    }

    @Test
    void clickingTheSameCardTwiceSelectsOneThirtyMinuteSlot() {
        selection.click(t(9, 0), mustNotValidate);
        selection.click(t(9, 0), accept);
        assertEquals(t(9, 30), selection.getEnd());
        assertEquals(30, selection.getDurationMinutes());
        assertTrue(selection.isStartSlot(t(9, 0)));
        assertTrue(selection.isEndSlot(t(9, 0)));
        assertTrue(selection.contains(t(9, 0)));
        assertFalse(selection.contains(t(9, 30)));
    }

    @Test
    void finalCardIsIncludedWhileTheEndTimeIsExclusive() {
        selection.click(t(9, 0), accept);
        selection.click(t(10, 0), accept);
        assertEquals(t(10, 30), selection.getEnd());
        assertEquals(90, selection.getDurationMinutes());
        assertTrue(selection.contains(t(9, 30)));
        assertTrue(selection.isEndSlot(t(10, 0)));
        assertFalse(selection.contains(t(10, 30)));
    }

    @Test
    void clickAfterCompletionStartsANewIncompleteRange() {
        selection.click(t(9, 0), accept);
        selection.click(t(10, 0), accept);
        assertEquals(STARTED, selection.click(t(14, 0), mustNotValidate));
        assertEquals(t(14, 0), selection.getStart());
        assertNull(selection.getEnd());
        assertFalse(selection.isComplete());
        assertFalse(selection.isStartSlot(t(9, 0)));
    }

    @Test
    void invalidRangeKeepsTheStartAndCanBeRetriedWithADifferentEnd() {
        selection.click(t(12, 0), accept);
        var rejection = new IllegalArgumentException("한 번에 최대 3시간까지 예약할 수 있습니다.");
        assertSame(rejection, assertThrows(IllegalArgumentException.class,
                () -> selection.click(t(15, 0), (start, end) -> { throw rejection; })));
        assertEquals(t(12, 0), selection.getStart());
        assertNull(selection.getEnd());
        assertFalse(selection.isComplete());
        assertEquals(COMPLETED, selection.click(t(14, 30), accept));
        assertEquals(180, selection.getDurationMinutes());
    }

    @Test
    void stateConflictAlsoKeepsTheStartAndPropagatesTheOriginalException() {
        selection.click(t(10, 0), accept);
        var rejection = new IllegalStateException("예약 충돌");
        assertSame(rejection, assertThrows(IllegalStateException.class,
                () -> selection.click(t(12, 0), (start, end) -> { throw rejection; })));
        assertTrue(selection.isStartSlot(t(10, 0)));
        assertNull(selection.getEnd());
        assertEquals(START_MOVED, selection.click(t(9, 0), mustNotValidate));
    }

    @Test
    void bookingDurationLimitsAreDelegatedRatherThanDuplicated() {
        selection.click(t(9, 0), accept);
        assertEquals(COMPLETED, selection.click(t(13, 0), (start, end) -> {
            assertEquals(t(9, 0), start);
            assertEquals(t(13, 30), end);
        }));
        assertEquals(270, selection.getDurationMinutes());
    }

    @Test
    void clearResetsBothEndpointsAndAllHighlightQueries() {
        selection.click(t(9, 0), accept);
        selection.click(t(10, 0), accept);
        selection.clear();
        assertNull(selection.getStart());
        assertNull(selection.getEnd());
        assertFalse(selection.isComplete());
        assertFalse(selection.isStartSlot(t(9, 0)));
        assertFalse(selection.isEndSlot(t(10, 0)));
        assertFalse(selection.contains(t(9, 30)));
    }

    @Test
    void nullArgumentsAreRejectedWithoutChangingTheSelection() {
        selection.click(t(9, 0), accept);
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> selection.click(null, accept)),
                () -> assertThrows(NullPointerException.class, () -> selection.click(t(10, 0), null)),
                () -> assertThrows(NullPointerException.class, () -> selection.isStartSlot(null)),
                () -> assertThrows(NullPointerException.class, () -> selection.isEndSlot(null)),
                () -> assertThrows(NullPointerException.class, () -> selection.contains(null)));
        assertEquals(t(9, 0), selection.getStart());
        assertNull(selection.getEnd());
    }

    @Test
    void lastOperatingCardAndGenericSlotLengthDoNotAddBookingPolicies() {
        selection.click(t(20, 30), accept);
        selection.click(t(20, 30), accept);
        assertEquals(t(21, 0), selection.getEnd());
        assertTrue(selection.isEndSlot(t(20, 30)));
        assertFalse(selection.contains(t(21, 0)));

        var other = new RoomTimeRangeSelection(15);
        other.click(t(6, 0), accept);
        other.click(t(6, 15), accept);
        assertEquals(t(6, 30), other.getEnd());
        assertEquals(30, other.getDurationMinutes());
        assertEquals(t(20, 30), selection.getStart(), "다른 선택 객체와 상태를 공유하지 않는다");
    }

    @Test
    void invalidSlotLengthsAndAnEndCrossingMidnightAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new RoomTimeRangeSelection(0));
        assertThrows(IllegalArgumentException.class, () -> new RoomTimeRangeSelection(-1));
        assertThrows(IllegalArgumentException.class, () -> new RoomTimeRangeSelection(1440));
        selection.click(t(23, 50), accept);
        assertThrows(IllegalArgumentException.class, () -> selection.click(t(23, 50), accept));
        assertEquals(t(23, 50), selection.getStart());
        assertNull(selection.getEnd());
    }
}

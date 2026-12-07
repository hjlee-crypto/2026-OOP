package com.library.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** 실제 대기 없이 요청 사이의 시간 경과와 요청 내부의 경계 통과를 재현한다. */
public final class AdjustableClock extends Clock {
    private final AtomicReference<Instant> current;
    private final AtomicInteger reads;
    private final ZoneId zone;
    private final Duration step;

    public AdjustableClock(Instant initial, ZoneId zone) {
        this(initial, zone, Duration.ZERO);
    }

    public AdjustableClock(Instant initial, ZoneId zone, Duration step) {
        this(new AtomicReference<>(initial), new AtomicInteger(), zone, step);
    }

    private AdjustableClock(AtomicReference<Instant> current, AtomicInteger reads, ZoneId zone, Duration step) {
        this.current = current;
        this.reads = reads;
        this.zone = zone;
        this.step = step;
    }

    public void setInstant(Instant instant) { current.set(instant); }
    public int getReads() { return reads.get(); }
    @Override public ZoneId getZone() { return zone; }
    @Override public Clock withZone(ZoneId zone) { return new AdjustableClock(current, reads, zone, step); }
    @Override public Instant instant() {
        reads.incrementAndGet();
        return current.getAndUpdate(instant -> instant.plus(step));
    }
}

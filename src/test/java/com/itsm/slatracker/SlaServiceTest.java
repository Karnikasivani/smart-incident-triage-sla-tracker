package com.itsm.slatracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.itsm.slatracker.Ticket;
import com.itsm.slatracker.SlaService;
import com.itsm.slatracker.SlaStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class SlaServiceTest {

    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-11-10T12:00:00Z"), ZoneOffset.UTC);
    private final SlaService slaService = new SlaService(fixedClock);

    private Ticket ticket(LocalDateTime created, LocalDateTime resolved, int targetHours) {
        Ticket t = new Ticket();
        ReflectionTestUtils.setField(t, "ticketId", "INC-TEST");
        ReflectionTestUtils.setField(t, "createdAt", created);
        ReflectionTestUtils.setField(t, "resolvedAt", resolved);
        ReflectionTestUtils.setField(t, "slaTargetHours", targetHours);
        return t;
    }

    @Test
    void resolvedWithinTargetIsMet() {
        var eval = slaService.evaluate(ticket(
                LocalDateTime.of(2026, 11, 10, 8, 0),
                LocalDateTime.of(2026, 11, 10, 10, 0),
                4
        ));
        assertEquals(SlaStatus.MET, eval.status());
    }

    @Test
    void resolvedPastTargetIsBreached() {
        var eval = slaService.evaluate(ticket(
                LocalDateTime.of(2026, 11, 10, 1, 0),
                LocalDateTime.of(2026, 11, 10, 10, 0),
                4
        ));
        assertEquals(SlaStatus.BREACHED, eval.status());
    }

    @Test
    void openBeforeTargetIsOpenWithinSla() {
        var eval = slaService.evaluate(ticket(
                LocalDateTime.of(2026, 11, 10, 10, 0),
                null,
                4
        ));
        assertEquals(SlaStatus.OPEN_WITHIN_SLA, eval.status());
    }

    @Test
    void openPastTargetIsOpenBreached() {
        var eval = slaService.evaluate(ticket(
                LocalDateTime.of(2026, 11, 10, 5, 0),
                null,
                4
        ));
        assertEquals(SlaStatus.OPEN_BREACHED, eval.status());
    }
}
package com.itsm.slatracker;

import com.itsm.slatracker.Ticket;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class SlaService {

    private final Clock clock;

    public SlaService(Clock clock) {
        this.clock = clock;
    }

    public record SlaEvaluation(SlaStatus status, double hoursElapsed) {}

    public SlaEvaluation evaluate(Ticket ticket) {
        LocalDateTime createdAt = ticket.getCreatedAt();
        LocalDateTime resolvedAt = ticket.getResolvedAt();
        int targetHours = ticket.getSlaTargetHours();

        boolean isResolved = resolvedAt != null;
        LocalDateTime endTime = isResolved ? resolvedAt : LocalDateTime.now(clock);

        Duration elapsed = Duration.between(createdAt, endTime);
        double rawHours = elapsed.toSeconds() / 3600.0;
        double roundedHours = BigDecimal.valueOf(rawHours)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        SlaStatus status;
        if (isResolved) {
            status = rawHours <= targetHours ? SlaStatus.MET : SlaStatus.BREACHED;
        } else {
            status = rawHours <= targetHours ? SlaStatus.OPEN_WITHIN_SLA : SlaStatus.OPEN_BREACHED;
        }

        return new SlaEvaluation(status, roundedHours);
    }
}
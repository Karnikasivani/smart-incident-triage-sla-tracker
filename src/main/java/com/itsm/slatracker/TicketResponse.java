package com.itsm.slatracker;

import com.itsm.slatracker.Ticket;
import com.itsm.slatracker.SlaService.SlaEvaluation;
import com.itsm.slatracker.SlaStatus;
import java.time.LocalDateTime;

public record TicketResponse(
        String ticketId,
        String priority,
        String category,
        String status,
        String assignmentGroup,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt,
        double slaTargetHours,
        double hoursElapsed,
        SlaStatus slaStatus
) {
    public static TicketResponse from(Ticket ticket, SlaEvaluation evaluation) {
        return new TicketResponse(
                ticket.getTicketId(),
                ticket.getPriority(),
                ticket.getCategory(),
                ticket.getStatus(),
                ticket.getAssignmentGroup(),
                ticket.getCreatedAt(),
                ticket.getResolvedAt(),
                ticket.getSlaTargetHours(),
                evaluation.hoursElapsed(),
                evaluation.status()
        );
    }
}
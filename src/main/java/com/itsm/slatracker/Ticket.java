package com.itsm.slatracker;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {
    @Id
    @Column(name = "ticket_id", nullable = false)
    private String ticketId;

    @Column(name = "priority")
    private String priority;

    @Column(name = "category")
    private String category;

    @Column(name = "status")
    private String status;

    @Column(name = "assignment_group")
    private String assignmentGroup;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "sla_target_hours", nullable = false)
    private int slaTargetHours;

    public String getTicketId() { return ticketId; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
    public String getStatus() { return status; }
    public String getAssignmentGroup() { return assignmentGroup; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public int getSlaTargetHours() { return slaTargetHours; }
}

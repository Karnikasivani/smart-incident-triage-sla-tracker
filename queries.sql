-- Smart Incident Triage and SLA Tracker
-- Day 1: Schema hardening, ticket_metrics view, and 8 core SLA queries

-- ---------------------------------------------------------------------------
-- 0. Schema Hardening
-- ---------------------------------------------------------------------------
-- Ensure created_at cannot be NULL so SLA calculations are always valid.
ALTER TABLE tickets
ALTER COLUMN created_at SET NOT NULL;

-- ---------------------------------------------------------------------------
-- View: ticket_metrics
-- Centralizes resolution_hours and 3-state SLA status (OPEN, BREACHED, MET)
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW ticket_metrics AS
SELECT
    t.*,
    ROUND(
        (EXTRACT(EPOCH FROM (t.resolved_at - t.created_at)) / 3600.0)::numeric,
        2
    ) AS resolution_hours,
    CASE
        WHEN t.resolved_at IS NULL THEN 'OPEN'
        WHEN EXTRACT(EPOCH FROM (t.resolved_at - t.created_at)) / 3600.0 > t.sla_target_hours THEN 'BREACHED'
        ELSE 'MET'
    END AS is_breached
FROM tickets t;

-- ---------------------------------------------------------------------------
-- 1. How many tickets per category, biggest first?
-- ---------------------------------------------------------------------------
SELECT
    category,
    COUNT(*) AS ticket_count
FROM tickets
GROUP BY category
ORDER BY ticket_count DESC;

-- ---------------------------------------------------------------------------
-- 2. How many tickets per priority and status?
-- ---------------------------------------------------------------------------
SELECT
    priority,
    status,
    COUNT(*) AS ticket_count
FROM tickets
GROUP BY priority, status
ORDER BY priority ASC, status ASC;

-- ---------------------------------------------------------------------------
-- 3. How many tickets are still open (no resolved_at)?
-- ---------------------------------------------------------------------------
SELECT
    COUNT(*) AS open_ticket_count
FROM tickets
WHERE resolved_at IS NULL;

-- ---------------------------------------------------------------------------
-- 4. Average resolution time in hours per category
-- ---------------------------------------------------------------------------
SELECT
    category,
    ROUND(AVG(resolution_hours), 2) AS avg_resolution_hours
FROM ticket_metrics
GROUP BY category
ORDER BY avg_resolution_hours DESC;

-- ---------------------------------------------------------------------------
-- 5. Which tickets breached their SLA?
-- ---------------------------------------------------------------------------
SELECT
    ticket_id,
    priority,
    assignment_group,
    sla_target_hours,
    resolution_hours
FROM ticket_metrics
WHERE is_breached = 'BREACHED'
ORDER BY resolution_hours DESC;

-- ---------------------------------------------------------------------------
-- 6. SLA compliance % per priority (resolved tickets, P1 first)
-- ---------------------------------------------------------------------------
SELECT
    priority,
    ROUND(
        (100.0 * COUNT(*) FILTER (WHERE is_breached = 'MET')
         / NULLIF(COUNT(*) FILTER (WHERE is_breached IN ('MET', 'BREACHED')), 0))::numeric,
        2
    ) AS sla_compliance_pct
FROM ticket_metrics
GROUP BY priority
ORDER BY priority ASC;

-- ---------------------------------------------------------------------------
-- 7. Top 5 busiest days by ticket volume
-- ---------------------------------------------------------------------------
SELECT
    DATE(created_at) AS ticket_day,
    COUNT(*) AS ticket_count
FROM tickets
GROUP BY DATE(created_at)
ORDER BY ticket_count DESC
LIMIT 5;

-- ---------------------------------------------------------------------------
-- 8. Which assignment group has the most breaches?
-- ---------------------------------------------------------------------------
SELECT
    assignment_group,
    COUNT(*) AS breach_count
FROM ticket_metrics
WHERE is_breached = 'BREACHED'
GROUP BY assignment_group
ORDER BY breach_count DESC;

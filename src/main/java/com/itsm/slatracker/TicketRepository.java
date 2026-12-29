package com.itsm.slatracker;

import com.itsm.slatracker.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, String> {

    @Query("""
        SELECT t FROM Ticket t
        WHERE (:category IS NULL OR t.category = :category)
          AND (:priority IS NULL OR t.priority = :priority)
          AND (:status IS NULL OR t.status = :status)
        """)
    Page<Ticket> findByFilters(
            @Param("category") String category,
            @Param("priority") String priority,
            @Param("status") String status,
            Pageable pageable
    );
}
package com.itsm.slatracker;

import com.itsm.slatracker.TicketResponse;
import com.itsm.slatracker.TicketService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public Page<TicketResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status,
            Pageable pageable
    ) {
        return ticketService.getTickets(category, priority, status, pageable);
    }

    @GetMapping("/{id}")
    public TicketResponse getById(@PathVariable String id) {
        return ticketService.getTicket(id);
    }

    @GetMapping("/breached")
    public List<TicketResponse> breached() {
        return ticketService.getBreachedTickets();
    }
}
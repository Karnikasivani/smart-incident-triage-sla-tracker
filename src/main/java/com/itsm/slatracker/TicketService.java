package com.itsm.slatracker;

import com.itsm.slatracker.TicketNotFoundException;
import com.itsm.slatracker.TicketResponse;
import com.itsm.slatracker.Ticket;
import com.itsm.slatracker.TicketRepository;
import com.itsm.slatracker.SlaService;
import com.itsm.slatracker.*;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final SlaService slaService;

    public TicketService(TicketRepository ticketRepository, SlaService slaService) {
        this.ticketRepository = ticketRepository;
        this.slaService = slaService;
    }

    public Page<TicketResponse> getTickets(String category, String priority, String status, Pageable pageable) {
        return ticketRepository
                .findByFilters(category, priority, status, pageable)
                .map(ticket -> TicketResponse.from(ticket, slaService.evaluate(ticket)));
    }

    public TicketResponse getTicket(String id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        return TicketResponse.from(ticket, slaService.evaluate(ticket));
    }

    public List<TicketResponse> getBreachedTickets() {
        return ticketRepository.findAll().stream()
                .map(ticket -> TicketResponse.from(ticket, slaService.evaluate(ticket)))
                .filter(r -> r.slaStatus() == SlaStatus.BREACHED || r.slaStatus() == SlaStatus.OPEN_BREACHED)
                .toList();
    }
}
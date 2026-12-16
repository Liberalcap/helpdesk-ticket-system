package com.helpdesk.service;

import com.helpdesk.entity.Ticket;
import com.helpdesk.repository.TicketRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTickets(String status, String keyword) {
        boolean hasStatus = status != null && !status.isBlank();
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (!hasKeyword) {
            return hasStatus
                    ? ticketRepository.findByStatusOrderByCreatedAtDesc(status)
                    : ticketRepository.findAllByOrderByCreatedAtDesc();
        }

        List<Ticket> matches =
                ticketRepository.findByTitleContainingIgnoreCaseOrReportedByContainingIgnoreCase(
                        keyword.trim(), keyword.trim());
        return matches.stream()
                .filter(ticket -> !hasStatus || Objects.equals(ticket.getStatus(), status))
                .sorted(Comparator.comparing(Ticket::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Transactional
    public Ticket saveTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with id: " + id));
    }

    @Transactional
    public void deleteTicket(Long id) {
        Ticket ticket = getTicketById(id);
        ticketRepository.delete(ticket);
    }

    @Transactional
    public Ticket updateTicketStatus(Long id, String status) {
        Ticket ticket = getTicketById(id);
        ticket.setStatus(status);
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public long getOpenCount() {
        return ticketRepository.countByStatus("OPEN");
    }

    @Transactional(readOnly = true)
    public long getInProgressCount() {
        return ticketRepository.countByStatus("IN_PROGRESS");
    }

    @Transactional(readOnly = true)
    public long getResolvedCount() {
        return ticketRepository.countByStatus("RESOLVED");
    }
}

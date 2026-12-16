package com.helpdesk.repository;

import com.helpdesk.entity.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByCreatedAtDesc();

    List<Ticket> findByStatusOrderByCreatedAtDesc(String status);

    List<Ticket> findByTitleContainingIgnoreCaseOrReportedByContainingIgnoreCase(
            String title, String reportedBy);

    long countByStatus(String status);
}

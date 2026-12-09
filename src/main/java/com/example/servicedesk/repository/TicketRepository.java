package com.example.servicedesk.repository;

import com.example.servicedesk.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByCreatedByOrderByCreatedAtDesc(String createdBy);
    List<Ticket> findByAssignedToOrderByCreatedAtDesc(String assignedTo);
}

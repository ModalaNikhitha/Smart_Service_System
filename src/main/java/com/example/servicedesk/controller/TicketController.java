package com.example.servicedesk.controller;

import com.example.servicedesk.dto.*;
import com.example.servicedesk.model.Ticket;
import com.example.servicedesk.repository.TicketRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class TicketController {
    private final TicketRepository repository;
    private static final Set<String> PRIORITIES = Set.of("LOW","MEDIUM","HIGH","CRITICAL");
    private static final Set<String> STATUSES = Set.of("OPEN","ASSIGNED","IN_PROGRESS","RESOLVED","CLOSED");
    public TicketController(TicketRepository repository) { this.repository = repository; }

    @GetMapping("/health") public String health() { return "Smart Service Desk API is running"; }

    @GetMapping("/tickets")
    public List<Ticket> all(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        if (role.equals("ROLE_ADMIN")) return repository.findAll();
        if (role.equals("ROLE_DEVELOPER")) return repository.findByAssignedToOrderByCreatedAtDesc(auth.getName());
        return repository.findByCreatedByOrderByCreatedAtDesc(auth.getName());
    }

    @PostMapping("/tickets")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket create(@Valid @RequestBody TicketRequest request, Authentication auth) {
        String priority = normalize(request.priority(), "MEDIUM");
        if (!PRIORITIES.contains(priority)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid priority");
        return repository.save(new Ticket(request.title(), request.description(), priority, "OPEN", auth.getName(), ""));
    }

    @PutMapping("/tickets/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public Ticket assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        Ticket ticket = getTicket(id);
        ticket.setAssignedTo(request.assignedTo().trim());
        ticket.setStatus("ASSIGNED");
        return repository.save(ticket);
    }

    @PutMapping("/tickets/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')")
    public Ticket updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request, Authentication auth) {
        Ticket ticket = getTicket(id);
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DEVELOPER"))
                && !auth.getName().equals(ticket.getAssignedTo()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can update only tickets assigned to you");
        String status = normalize(request.status(), "");
        if (!STATUSES.contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        ticket.setStatus(status);
        return repository.save(ticket);
    }

    @DeleteMapping("/tickets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { repository.delete(getTicket(id)); }

    private Ticket getTicket(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
    }
    private String normalize(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim().toUpperCase();
    }
}

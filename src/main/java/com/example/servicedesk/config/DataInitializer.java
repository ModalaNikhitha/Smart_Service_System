package com.example.servicedesk.config;

import com.example.servicedesk.model.Ticket;
import com.example.servicedesk.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner seedTickets(TicketRepository tickets) {
        return args -> {
            if (tickets.count() == 0) {
                tickets.save(new Ticket("Laptop cannot connect to office Wi-Fi",
                    "Connection drops after entering the network password.", "HIGH", "OPEN", "employee", ""));
                tickets.save(new Ticket("Request access to project repository",
                    "Need read access to the internal project repository.", "MEDIUM", "ASSIGNED", "employee", "developer"));
                tickets.save(new Ticket("Email application crashes on startup",
                    "The desktop email client closes immediately after launch.", "CRITICAL", "IN_PROGRESS", "employee", "developer"));
            }
        };
    }
}

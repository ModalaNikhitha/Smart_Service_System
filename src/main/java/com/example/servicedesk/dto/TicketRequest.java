package com.example.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketRequest(
    @NotBlank @Size(max = 140) String title,
    @NotBlank @Size(max = 2000) String description,
    String priority
) {
}
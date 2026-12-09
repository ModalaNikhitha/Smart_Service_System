package com.example.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignRequest(
    @NotBlank String assignedTo
) {
}
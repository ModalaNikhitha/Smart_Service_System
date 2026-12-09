package com.example.servicedesk.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(
    @NotBlank String status
) {
}
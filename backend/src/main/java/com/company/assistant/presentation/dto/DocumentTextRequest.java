package com.company.assistant.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record DocumentTextRequest(
        @NotBlank String title,
        String department,
        String category,
        String clientType,
        @NotBlank String text
) {
}

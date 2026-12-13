package com.company.smartprocedure.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DocumentUploadRequest(
        @NotBlank String title,
        String department,
        String category,
        String clientType,
        @NotBlank String text
) {
}

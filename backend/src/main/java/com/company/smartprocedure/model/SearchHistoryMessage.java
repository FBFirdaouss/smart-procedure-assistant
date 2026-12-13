package com.company.smartprocedure.model;

import java.time.Instant;

public record SearchHistoryMessage(String role, String content, Instant createdAt) {
}

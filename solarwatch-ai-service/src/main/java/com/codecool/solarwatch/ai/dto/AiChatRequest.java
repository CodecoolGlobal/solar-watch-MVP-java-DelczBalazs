package com.codecool.solarwatch.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiChatRequest(
        @Size(max = 100, message = "city must be at most 100 characters") String city,
        @NotBlank(message = "question is required")
        @Size(max = 1000, message = "question must be at most 1000 characters") String question
) {}

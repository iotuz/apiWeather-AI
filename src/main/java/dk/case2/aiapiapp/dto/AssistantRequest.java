package dk.case2.aiapiapp.dto;

import jakarta.validation.constraints.NotBlank;

public record AssistantRequest(
    @NotBlank(message = "Question is required")
    String question,

    @NotBlank(message = "City is required")
    String city
) {
}

package dk.case2.aiapiapp.dto;

public record AssistantResponse(
    String answer,
    String weatherSummary,
    String sourceCity,
    String generatedAt
) {
}

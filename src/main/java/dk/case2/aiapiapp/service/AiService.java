package dk.case2.aiapiapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class AiService {

    private final RestClient aiClient;
    private final String apiKey;
    private final String model;

    public AiService(
        RestClient.Builder restClientBuilder,
        @Value("${ai.base-url}") String baseUrl,
        @Value("${ai.api-key}") String apiKey,
        @Value("${ai.model}") String model
    ) {
        this.aiClient = restClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.model = model;
    }

    public String ask(String userPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return "AI API key is not configured. Set AI_API_KEY and try again.";
        }

        Map<String, Object> request = Map.of(
            "model", model,
            "temperature", 0.2,
            "messages", List.of(
                Map.of(
                    "role", "system",
                    "content", "You are a concise assistant. Use the supplied external API data directly in your answer."
                ),
                Map.of("role", "user", "content", userPrompt)
            )
        );

        JsonNode response;
        try {
            response = aiClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .body(request)
                .retrieve()
                .body(JsonNode.class);
        } catch (HttpClientErrorException.TooManyRequests ex) {
            return "AI service quota exceeded (429). Check your API plan/billing, then try again.";
        } catch (HttpClientErrorException.Unauthorized ex) {
            return "AI API key is invalid or unauthorized. Verify AI_API_KEY and try again.";
        } catch (HttpClientErrorException ex) {
            return "AI request failed: " + ex.getStatusCode() + ". Check API key, model, and billing settings.";
        } catch (Exception ex) {
            return "AI service is temporarily unavailable. Please try again in a moment.";
        }

        if (response == null) {
            return "AI service returned an empty response. Please try again.";
        }

        JsonNode content = response.path("choices").path(0).path("message").path("content");
        if (content.isMissingNode() || content.asText().isBlank()) {
            return "AI service response did not include message content. Please try again.";
        }

        return content.asText();
    }
}

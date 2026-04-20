package dk.case2.aiapiapp.controller;

import dk.case2.aiapiapp.dto.AssistantRequest;
import dk.case2.aiapiapp.dto.AssistantResponse;
import dk.case2.aiapiapp.dto.WeatherSnapshot;
import dk.case2.aiapiapp.service.AiService;
import dk.case2.aiapiapp.service.WeatherService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.Instant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final WeatherService weatherService;
    private final AiService aiService;

    public AssistantController(WeatherService weatherService, AiService aiService) {
        this.weatherService = weatherService;
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<AssistantResponse> ask(
        @Valid @RequestBody AssistantRequest request,
        Principal principal
    ) {
        WeatherSnapshot weather = weatherService.fetchCurrentWeather(request.city());

        String combinedPrompt = """
            Authenticated user: %s
            Question: %s

            External weather data:
            %s

            Give a practical answer to the question and explicitly reference the weather data above.
            """.formatted(
            principal.getName(),
            request.question(),
            weather.summary()
        );

        String answer = aiService.ask(combinedPrompt);

        AssistantResponse response = new AssistantResponse(
            answer,
            weather.summary(),
            weather.city(),
            Instant.now().toString()
        );

        return ResponseEntity.ok(response);
    }
}

package dk.case2.aiapiapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import dk.case2.aiapiapp.dto.WeatherSnapshot;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WeatherService {

    private final RestClient geocodingClient;
    private final RestClient weatherClient;

    public WeatherService(RestClient.Builder restClientBuilder) {
        this.geocodingClient = restClientBuilder.baseUrl("https://geocoding-api.open-meteo.com").build();
        this.weatherClient = restClientBuilder.baseUrl("https://api.open-meteo.com").build();
    }

    public WeatherSnapshot fetchCurrentWeather(String cityInput) {
        JsonNode geocode = geocodingClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/v1/search")
                .queryParam("name", cityInput)
                .queryParam("count", 1)
                .queryParam("language", "en")
                .queryParam("format", "json")
                .build()
            )
            .retrieve()
            .body(JsonNode.class);

        if (geocode == null || geocode.path("results").isMissingNode() || geocode.path("results").isEmpty()) {
            throw new IllegalArgumentException("Could not find city: " + cityInput);
        }

        JsonNode place = geocode.path("results").get(0);
        String city = place.path("name").asText(cityInput);
        String country = place.path("country").asText("");
        double latitude = place.path("latitude").asDouble();
        double longitude = place.path("longitude").asDouble();

        JsonNode forecast = weatherClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/v1/forecast")
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("current", "temperature_2m,weather_code,wind_speed_10m")
                .build()
            )
            .retrieve()
            .body(JsonNode.class);

        if (forecast == null || forecast.path("current").isMissingNode()) {
            throw new IllegalStateException("Weather API did not return current weather data");
        }

        JsonNode current = forecast.path("current");
        double temp = current.path("temperature_2m").asDouble();
        double wind = current.path("wind_speed_10m").asDouble();
        int weatherCode = current.path("weather_code").asInt();

        String location = country.isBlank() ? city : city + ", " + country;
        String summary = String.format(
            "Current weather in %s: %.1f C, wind %.1f km/h, weather code %d.",
            location,
            temp,
            wind,
            weatherCode
        );

        return new WeatherSnapshot(city, latitude, longitude, temp, wind, weatherCode, summary);
    }
}

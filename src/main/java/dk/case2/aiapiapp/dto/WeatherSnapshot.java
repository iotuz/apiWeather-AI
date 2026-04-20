package dk.case2.aiapiapp.dto;

public record WeatherSnapshot(
    String city,
    double latitude,
    double longitude,
    double temperatureC,
    double windSpeed,
    int weatherCode,
    String summary
) {
}

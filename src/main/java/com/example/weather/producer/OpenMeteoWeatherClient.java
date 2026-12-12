package com.example.weather.producer;

import com.example.weather.model.WeatherReading;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

/**
 * Retrieves geocoded locations and current weather from the Open-Meteo public APIs.
 */
@Component
public class OpenMeteoWeatherClient {
    private final RestClient restClient;

    /**
     * Builds the HTTP client used for all Open-Meteo requests.
     *
     * @param restClientBuilder Spring REST client builder
     */
    public OpenMeteoWeatherClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Finds a city and fetches its current temperature and humidity.
     *
     * @param city city name to resolve
     * @param tenantId tenant requesting the weather data
     * @return a weather reading stamped with the local capture time
     * @throws IllegalArgumentException if the city cannot be geocoded
     * @throws IllegalStateException if Open-Meteo returns no current weather
     */
    public WeatherReading fetchByCity(String city, String tenantId) {
        // Resolve the user-provided city name to geographic coordinates.
        GeocodingResponse geocoding = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("geocoding-api.open-meteo.com")
                        .path("/v1/search")
                        .queryParam("name", city)
                        .queryParam("count", 1)
                        .queryParam("language", "en")
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .body(GeocodingResponse.class);

        if (geocoding == null || geocoding.results() == null || geocoding.results().isEmpty()) {
            throw new IllegalArgumentException("City not found: " + city);
        }

        Location location = geocoding.results().get(0);
        // Use the resolved coordinates to request the current forecast fields.
        ForecastResponse forecast = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("api.open-meteo.com")
                        .path("/v1/forecast")
                        .queryParam("latitude", location.latitude())
                        .queryParam("longitude", location.longitude())
                        .queryParam("current", "temperature_2m,relative_humidity_2m")
                        .build())
                .retrieve()
                .body(ForecastResponse.class);

        if (forecast == null || forecast.current() == null) {
            throw new IllegalStateException("Open-Meteo returned no current weather for " + city);
        }

        return new WeatherReading(
                tenantId,
                location.name(),
                forecast.current().temperature2m(),
                forecast.current().relativeHumidity2m(),
                Instant.now()
        );
    }

    /** Response containing geocoding matches. */
    private record GeocodingResponse(List<Location> results) {}

    /** Geographic location returned by the geocoding API. */
    private record Location(
            String name,
            double latitude,
            double longitude
    ) {}

    /** Forecast API envelope containing the current weather section. */
    private record ForecastResponse(CurrentWeather current) {}

    /** Current weather fields mapped from Open-Meteo JSON names. */
    private record CurrentWeather(
            @JsonProperty("temperature_2m") double temperature2m,
            @JsonProperty("relative_humidity_2m") double relativeHumidity2m
    ) {}
}
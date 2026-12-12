package com.example.weather.producer;

import com.example.weather.model.WeatherReading;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

@Component
public class OpenMeteoWeatherClient {
    private final RestClient restClient;

    public OpenMeteoWeatherClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public WeatherReading fetchByCity(String city, String tenantId) {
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

    private record GeocodingResponse(List<Location> results) {}

    private record Location(
            String name,
            double latitude,
            double longitude
    ) {}

    private record ForecastResponse(CurrentWeather current) {}

    private record CurrentWeather(
            @JsonProperty("temperature_2m") double temperature2m,
            @JsonProperty("relative_humidity_2m") double relativeHumidity2m
    ) {}
}

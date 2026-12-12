package com.example.weather.model;

import java.time.Instant;

public record WeatherReading(
        String tenantId,
        String city,
        double temperatureC,
        double humidity,
        Instant capturedAt
) {
}
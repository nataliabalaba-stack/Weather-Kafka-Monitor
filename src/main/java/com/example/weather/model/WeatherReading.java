package com.example.weather.model;

import java.time.Instant;

/**
 * Immutable weather observation associated with a tenant and city.
 *
 * @param tenantId identifier of the tenant that requested or owns the reading
 * @param city city name returned by the weather provider
 * @param temperatureC temperature in degrees Celsius
 * @param humidity relative humidity percentage
 * @param capturedAt timestamp when the observation was captured locally
 */
public record WeatherReading(
        String tenantId,
        String city,
        double temperatureC,
        double humidity,
        Instant capturedAt
) {
}
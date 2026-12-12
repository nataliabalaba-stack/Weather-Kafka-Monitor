package com.example.weather.producer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for starting and stopping weather polling.
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherFetchController {
    private final WeatherProducer producer;

    /**
     * Creates the controller with the weather publishing service.
     *
     * @param producer service that manages scheduled weather polling
     */
    public WeatherFetchController(WeatherProducer producer) {
        this.producer = producer;
    }

    /**
     * Configures a city and tenant, then starts periodic weather fetching.
     *
     * @param city city to monitor
     * @param tenantId tenant identifier included in readings
     * @return HTTP 200 response after polling is enabled
     */
    @PostMapping("/fetch")
    public ResponseEntity<Void> fetchAndStartPolling(
            @RequestParam String city,
            @RequestParam(defaultValue = "open-meteo") String tenantId) {
        producer.startPolling(city, tenantId);
        return ResponseEntity.ok().build();
    }

    /**
     * Stops periodic weather fetching and clears the configured location.
     *
     * @return HTTP 204 response after polling is stopped
     */
    @DeleteMapping("/poll")
    public ResponseEntity<Void> stopPolling() {
        producer.stopPolling();
        return ResponseEntity.noContent().build();
    }
}
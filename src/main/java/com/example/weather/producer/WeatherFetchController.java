package com.example.weather.producer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weather")
public class WeatherFetchController {
    private final WeatherProducer producer;

    public WeatherFetchController(WeatherProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/fetch")
    public ResponseEntity<Void> fetchAndStartPolling(
            @RequestParam String city,
            @RequestParam(defaultValue = "open-meteo") String tenantId) {
        producer.startPolling(city, tenantId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/poll")
    public ResponseEntity<Void> stopPolling() {
        producer.stopPolling();
        return ResponseEntity.noContent().build();
    }
}
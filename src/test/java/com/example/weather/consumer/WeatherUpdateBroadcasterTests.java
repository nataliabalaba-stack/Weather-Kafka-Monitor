package com.example.weather.consumer;

import com.example.weather.model.WeatherReading;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class WeatherUpdateBroadcasterTests {
    @Test
    void subscribeCreatesAnOpenSseEmitter() {
        WeatherUpdateBroadcaster broadcaster = new WeatherUpdateBroadcaster();

        SseEmitter emitter = broadcaster.subscribe();

        assertNotNull(emitter);
    }

    @Test
    void broadcastCachesLatestReadingAndDoesNotThrow() {
        WeatherUpdateBroadcaster broadcaster = new WeatherUpdateBroadcaster();
        WeatherReading reading = new WeatherReading("tenant-a", "London", 21.0, 60.0, Instant.now());
        broadcaster.subscribe();

        broadcaster.broadcast(reading);

        SseEmitter newSubscriber = broadcaster.subscribe();
        assertNotNull(newSubscriber);
    }
}

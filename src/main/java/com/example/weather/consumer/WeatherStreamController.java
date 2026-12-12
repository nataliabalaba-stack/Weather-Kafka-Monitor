package com.example.weather.consumer;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Exposes a server-sent event endpoint for live weather updates.
 */
@RestController
public class WeatherStreamController {
    private final WeatherUpdateBroadcaster broadcaster;

    /**
     * Creates the stream controller with the shared update broadcaster.
     *
     * @param broadcaster component that manages active SSE subscriptions
     */
    public WeatherStreamController(WeatherUpdateBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    /**
     * Opens an SSE connection for a browser or API client.
     *
     * @return an emitter that receives future weather updates
     */
    @GetMapping(value = "/api/weather/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return broadcaster.subscribe();
    }
}
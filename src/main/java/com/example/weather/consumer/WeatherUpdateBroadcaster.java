package com.example.weather.consumer;

import com.example.weather.model.WeatherReading;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tracks connected SSE clients and broadcasts the latest weather reading to them.
 */
@Component
public class WeatherUpdateBroadcaster {
    // Copy-on-write permits subscriptions and broadcasts to be handled safely across threads.
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private volatile WeatherReading latestReading;

    /**
     * Registers a new SSE client and immediately sends it the latest reading if available.
     *
     * @return the emitter that represents the client connection
     */
    public SseEmitter subscribe() {
        // Zero timeout keeps the HTTP stream open until the client disconnects.
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(error -> emitters.remove(emitter));

        WeatherReading reading = latestReading;
        if (reading != null) {
            send(emitter, reading); // Replay the cached reading for a newly opened stream.
        }

        return emitter;
    }

    /**
     * Stores a reading and sends it to every active subscriber.
     *
     * @param reading weather data to distribute
     */
    public void broadcast(WeatherReading reading) {
        latestReading = reading;

        // Remove failed emitters while broadcasting to keep the subscription list clean.
        emitters.removeIf(emitter -> !send(emitter, reading));
    }

    /**
     * Sends one weather-reading event to an SSE client.
     *
     * @param emitter target client connection
     * @param reading weather data to send
     * @return true when the event was sent, false when the connection failed
     */
    private boolean send(SseEmitter emitter, WeatherReading reading) {
        try {
            emitter.send(SseEmitter.event()
                    .name("weather")
                    .data(reading));
            return true;
        } catch (Exception exception) {
            emitter.completeWithError(exception);
            return false;
        }
    }
}
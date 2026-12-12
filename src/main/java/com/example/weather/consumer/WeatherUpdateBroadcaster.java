package com.example.weather.consumer;

import com.example.weather.model.WeatherReading;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class WeatherUpdateBroadcaster {
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private volatile WeatherReading latestReading;

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(error -> emitters.remove(emitter));

        WeatherReading reading = latestReading;
        if (reading != null) {
            send(emitter, reading);
        }

        return emitter;
    }

    public void broadcast(WeatherReading reading) {
        latestReading = reading;

        emitters.removeIf(emitter -> !send(emitter, reading));
    }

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
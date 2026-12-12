package com.example.weather.consumer;

import com.example.weather.model.WeatherReading;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class WeatherConsumerTests {
    @Test
    void consumeBroadcastsReading() {
        WeatherUpdateBroadcaster broadcaster = mock(WeatherUpdateBroadcaster.class);
        WeatherConsumer consumer = new WeatherConsumer(broadcaster);
        WeatherReading reading = new WeatherReading("tenant-a", "London", 18.0, 65.0, Instant.now());

        consumer.consume(new ConsumerRecord<>("weather-readings", 0, 0L, "London", reading));

        verify(broadcaster).broadcast(reading);
    }

    @Test
    void consumeProcessesHotAndColdReadings() {
        WeatherUpdateBroadcaster broadcaster = mock(WeatherUpdateBroadcaster.class);
        WeatherConsumer consumer = new WeatherConsumer(broadcaster);
        WeatherReading hot = new WeatherReading("tenant-a", "Dubai", 35.0, 20.0, Instant.now());
        WeatherReading cold = new WeatherReading("tenant-a", "Oslo", -5.0, 80.0, Instant.now());

        consumer.consume(new ConsumerRecord<>("weather-readings", 0, 0L, "Dubai", hot));
        consumer.consume(new ConsumerRecord<>("weather-readings", 0, 1L, "Oslo", cold));

        verify(broadcaster).broadcast(hot);
        verify(broadcaster).broadcast(cold);
    }
}

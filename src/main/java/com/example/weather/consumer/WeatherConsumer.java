package com.example.weather.consumer;

import com.example.weather.config.KafkaTopicConfig;
import com.example.weather.model.WeatherReading;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes weather readings from Kafka and forwards them to connected web clients.
 */
@Component
public class WeatherConsumer {
    private static final Logger log = LoggerFactory.getLogger(WeatherConsumer.class);
    private final WeatherUpdateBroadcaster broadcaster;

    /**
     * Creates a weather consumer with the broadcaster used for server-sent events.
     *
     * @param broadcaster component that sends readings to browser subscribers
     */
    public WeatherConsumer(WeatherUpdateBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    /**
     * Processes one weather-reading record and reports temperature alerts.
     *
     * @param record Kafka record containing the weather reading
     */
    @KafkaListener(topics = KafkaTopicConfig.WEATHER_TOPIC, groupId = "weather-monitor")
    public void consume(ConsumerRecord<String, WeatherReading> record) {
        WeatherReading reading = record.value();
        broadcaster.broadcast(reading); // Notify live SSE subscribers immediately.

        // Use temperature thresholds to create useful warning or normal log messages.
        if (reading.temperatureC() >= 30) {
            log.warn("HOT ALERT {}: {}°C in {}", reading.tenantId(), reading.temperatureC(), reading.city());
        } else if (reading.temperatureC() <= 0) {
            log.warn("COLD ALERT {}: {}°C in {}", reading.tenantId(), reading.temperatureC(), reading.city());
        } else {
            log.info("Weather update {}: {}°C, {}% humidity in {}",
                    reading.tenantId(), reading.temperatureC(), reading.humidity(), reading.city());
        }
    }
}
package com.example.weather.consumer;

import com.example.weather.config.KafkaTopicConfig;
import com.example.weather.model.WeatherReading;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class WeatherConsumer {
    private static final Logger log = LoggerFactory.getLogger(WeatherConsumer.class);
    private final WeatherUpdateBroadcaster broadcaster;

    public WeatherConsumer(WeatherUpdateBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @KafkaListener(topics = KafkaTopicConfig.WEATHER_TOPIC, groupId = "weather-monitor")
    public void consume(ConsumerRecord<String, WeatherReading> record) {
        WeatherReading reading = record.value();
        broadcaster.broadcast(reading);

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
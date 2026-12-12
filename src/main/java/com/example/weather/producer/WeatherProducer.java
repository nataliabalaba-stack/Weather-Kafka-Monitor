package com.example.weather.producer;

import com.example.weather.config.KafkaTopicConfig;
import com.example.weather.model.WeatherReading;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class WeatherProducer {
    private final KafkaTemplate<String, WeatherReading> kafkaTemplate;
    private final OpenMeteoWeatherClient weatherClient;

    private volatile boolean pollingEnabled;
    private volatile String city;
    private volatile String tenantId;

    public WeatherProducer(KafkaTemplate<String, WeatherReading> kafkaTemplate,
                           OpenMeteoWeatherClient weatherClient) {
        this.kafkaTemplate = kafkaTemplate;
        this.weatherClient = weatherClient;
    }

    public void publish(WeatherReading reading) {
        kafkaTemplate.send(KafkaTopicConfig.WEATHER_TOPIC, reading.city(), reading);
    }

    public void startPolling(String city, String tenantId) {
        this.city = city;
        this.tenantId = tenantId;
        this.pollingEnabled = true;
    }

    public void stopPolling() {
        pollingEnabled = false;
        city = null;
        tenantId = null;
    }

    @Scheduled(fixedRate = 15000)
    public void fetchAndPublishWeather() {
        if (!pollingEnabled) {
            return;
        }

        String configuredCity = city;
        String configuredTenantId = tenantId;

        if (configuredCity == null || configuredTenantId == null) {
            return;
        }

        WeatherReading reading = weatherClient.fetchByCity(configuredCity, configuredTenantId);
        publish(reading);
    }
}
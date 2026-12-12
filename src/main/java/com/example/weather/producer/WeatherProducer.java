package com.example.weather.producer;

import com.example.weather.config.KafkaTopicConfig;
import com.example.weather.model.WeatherReading;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Schedules weather fetches and publishes readings to the Kafka weather topic.
 */
@Service
public class WeatherProducer {
    private final KafkaTemplate<String, WeatherReading> kafkaTemplate;
    private final OpenMeteoWeatherClient weatherClient;

    // Volatile fields allow REST requests to safely update scheduler settings.
    private volatile boolean pollingEnabled;
    private volatile String city;
    private volatile String tenantId;

    /**
     * Creates the producer with Kafka and Open-Meteo dependencies.
     *
     * @param kafkaTemplate Kafka template for publishing readings
     * @param weatherClient client used to retrieve current weather
     */
    public WeatherProducer(KafkaTemplate<String, WeatherReading> kafkaTemplate,
                           OpenMeteoWeatherClient weatherClient) {
        this.kafkaTemplate = kafkaTemplate;
        this.weatherClient = weatherClient;
    }

    /**
     * Publishes one reading to Kafka using the city as the message key.
     *
     * @param reading weather observation to publish
     */
    public void publish(WeatherReading reading) {
        kafkaTemplate.send(KafkaTopicConfig.WEATHER_TOPIC, reading.city(), reading);
    }

    /**
     * Configures polling and enables the scheduled weather fetch.
     *
     * @param city city to monitor
     * @param tenantId tenant identifier to include in each reading
     */
    public void startPolling(String city, String tenantId) {
        this.city = city;
        this.tenantId = tenantId;
        this.pollingEnabled = true;
    }

    /**
     * Disables polling and clears the active city and tenant configuration.
     */
    public void stopPolling() {
        pollingEnabled = false;
        city = null;
        tenantId = null;
    }

    /**
     * Fetches and publishes weather every 15 seconds while polling is enabled.
     */
    @Scheduled(fixedRate = 15000)
    public void fetchAndPublishWeather() {
        // Do nothing until polling has been started by the REST API.
        if (!pollingEnabled) {
            return;
        }

        // Capture volatile settings once to keep one fetch consistent.
        String configuredCity = city;
        String configuredTenantId = tenantId;

        if (configuredCity == null || configuredTenantId == null) {
            return;
        }

        WeatherReading reading = weatherClient.fetchByCity(configuredCity, configuredTenantId);
        publish(reading);
    }
}
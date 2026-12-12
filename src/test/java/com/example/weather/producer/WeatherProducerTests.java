package com.example.weather.producer;

import com.example.weather.config.KafkaTopicConfig;
import com.example.weather.model.WeatherReading;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;

import static org.mockito.Mockito.*;

class WeatherProducerTests {
    private KafkaTemplate<String, WeatherReading> kafkaTemplate;
    private OpenMeteoWeatherClient weatherClient;
    private WeatherProducer producer;

    @BeforeEach
    void setUp() {
        kafkaTemplate = mock(KafkaTemplate.class);
        weatherClient = mock(OpenMeteoWeatherClient.class);
        producer = new WeatherProducer(kafkaTemplate, weatherClient);
    }

    @Test
    void publishSendsReadingToWeatherTopic() {
        WeatherReading reading = reading("London", 20.0);

        producer.publish(reading);

        verify(kafkaTemplate).send(KafkaTopicConfig.WEATHER_TOPIC, "London", reading);
    }

    @Test
    void scheduledFetchPublishesWeatherWhenPollingIsEnabled() {
        WeatherReading reading = reading("Paris", 22.0);
        producer.startPolling("Paris", "tenant-a");
        when(weatherClient.fetchByCity("Paris", "tenant-a")).thenReturn(reading);

        producer.fetchAndPublishWeather();

        verify(weatherClient).fetchByCity("Paris", "tenant-a");
        verify(kafkaTemplate).send(KafkaTopicConfig.WEATHER_TOPIC, "Paris", reading);
    }

    @Test
    void scheduledFetchDoesNothingWhenPollingIsDisabled() {
        producer.fetchAndPublishWeather();

        verifyNoInteractions(weatherClient, kafkaTemplate);
    }

    @Test
    void stopPollingClearsConfigurationAndDisablesFetches() {
        producer.startPolling("Berlin", "tenant-b");
        producer.stopPolling();

        producer.fetchAndPublishWeather();

        verifyNoInteractions(weatherClient, kafkaTemplate);
    }

    private WeatherReading reading(String city, double temperature) {
        return new WeatherReading("tenant-test", city, temperature, 55.0, Instant.now());
    }
}

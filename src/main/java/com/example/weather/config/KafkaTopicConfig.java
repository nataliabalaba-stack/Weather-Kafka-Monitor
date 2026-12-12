package com.example.weather.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Defines the Kafka topic and its partitions used by the weather application.
 */
@Configuration
public class KafkaTopicConfig {
    /** Topic name for published weather readings. */
    public static final String WEATHER_TOPIC = "weather-readings";

    /**
     * Creates the weather-readings topic with local development settings.
     *
     * @return the Kafka topic configuration
     */
    @Bean
    public NewTopic weatherReadingsTopic() {
        return TopicBuilder.name(WEATHER_TOPIC)
                // Three partitions allow multiple consumer instances to share work.
                .partitions(3)
                // A single replica is suitable for the local Docker Kafka setup.
                .replicas(1)
                .build();
    }
}
package com.example.weather.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    public static final String WEATHER_TOPIC = "weather-readings";

    @Bean
    public NewTopic weatherReadingsTopic() {
        return TopicBuilder.name(WEATHER_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
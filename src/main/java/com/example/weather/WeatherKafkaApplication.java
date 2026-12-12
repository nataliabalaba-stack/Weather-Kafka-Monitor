package com.example.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the weather Kafka monitoring application.
 * Enables scheduled polling and Spring Boot component discovery.
 */
@EnableScheduling
@SpringBootApplication
public class WeatherKafkaApplication {
    /**
     * Starts the Spring application context.
     *
     * @param args command-line arguments passed to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(WeatherKafkaApplication.class, args);
    }
}
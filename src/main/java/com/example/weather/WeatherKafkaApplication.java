package com.example.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class WeatherKafkaApplication {
    public static void main(String[] args) {
        SpringApplication.run(WeatherKafkaApplication.class, args);
    }
}
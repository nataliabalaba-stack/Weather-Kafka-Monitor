# Weather Kafka Monitor

A simple Spring Boot application containing both a Kafka producer and consumer.

## Start Kafka

```powershell
cd {project folder}\weather-kafka
docker compose up -d
```

## Run the application

```powershell
mvn spring-boot:run
```

## Publish a reading

```powershell
Invoke-RestMethod `
  -Uri http://localhost:8080/api/weather `
  -Method Post `
  -ContentType application/json `
  -Body '{"tenantId":"acme","city":"Seattle","temperatureC":22.4,"humidity":61.0,"capturedAt":"2026-12-10T12:00:00Z"}'
```

Try temperatures at or above 30 for a hot alert, or at or below 0 for a cold alert.

## Fetch weather from Open-Meteo

Fetch the current weather for a city, then publish it to Kafka:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/weather/fetch?city=Seattle&tenantId=acme" `
  -Method Post
```

Open-Meteo geocoding is used to find the city coordinates, followed by the forecast API for current temperature and humidity.

## Stop Kafka

```powershell
docker compose down
```


## Use Case Message Flow

![UseCase sequence diagram](UseCase.png)

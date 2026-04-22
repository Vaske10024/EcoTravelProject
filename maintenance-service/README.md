Maintenance Service

Port: 8082

 Tehnička svrha

Maintenance servis upravlja radnim nalozima, radnicima, maintenance zadacima i istorijom intervencija. U ovoj verziji servis koristi **OpenFeign** da bi preuzimao DTO podatke iz `accommodation-service` mikroservisa.

 OpenFeign metode

AccommodationClient poziva tri različita endpoint-a drugog mikroservisa:

1. getUnitSummary(...)
2. checkAvailability(...)
3. getPricePreview(...)

Resilience4j

Svaki Feign poziv ide kroz:

@Retry(name = "accommodationClient")
@CircuitBreaker(name = "accommodationClient", fallbackMethod = ...)

Fallback metode vraćaju degradirane DTO odgovore umesto server greške.

 Dizajn paterni

Factory Method – AssignmentStrategyFactory
Strategy – AssignmentValidationStrategY i konkretne implementacije

Složeni upiti

/api/analytics/workers/load
/api/analytics/units/maintenance-summary

Monitoring

/actuator/health
/actuator/circuitbreakers
/actuator/circuitbreakerevents
/actuator/retries
/actuator/retryevents

Swagger

http://localhost:8082/swagger-ui.html

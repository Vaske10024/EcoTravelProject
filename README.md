
Mikroservisni projekat  za eco-travel


Ideja projekta:
 - accomomodation-service cuva smestajne jedinice, cene dodatne sadrzaje i dostupnost
 - booking service radi goste, rezervacije i statuse rezervacije
 - finance service radi racune palcanja i poreske stope
 - auth service proverava API kljuc pri slanju zahteva i vraca uloge korisnika
 - gateway service je ulazna tacka i preko nejga idu svi requestovi
 - maintenance service prati odrzavanje smestaja
 - config server cuva kofiguracije za sve servise
 - e2e tests - testovi 


Tehnologije koje se koriste
- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Validation
- Spring Cloud Config
- Spring Cloud Gateway
- OpenFeign
- Resilience4j
- OpenAPI / Swagger
- H2 i MySQL
- JUnit + MockMvc + Mockito
- Rest Assured za live testove


Kako moduli saradjuju

- gateway-service prima spoljne zahteve
- gateway-service zove auth-service da proveri API key i role
- booking-service cita smestaj iz accommodation-service
- finance-service cita booking podatke iz booking-service
- maintenance-service cita unit podatke iz accommodation-service
- config-server daje konfiguraciju svima
Accommodation Service

Port: 8081

Tehnička svrha

Accommodation servis upravlja smeštajnim jedinicama, cenovnicima, sadržajima i kalendarom raspoloživosti. Za potrebe internog sistema izlaže posebne DTO-only integracione endpoint-e koje koristi maintainance-service.

Interni endpoint-i

GET /api/internal/units/{id}/summary
GET /api/internal/units/{id}/availability
GET /api/internal/units/{id}/price-preview
POST /api/internal/simulation/failure/{enabled}

Simulacija kvara

Korišćenjem endpoint-a za simulaciju kvara možeš da pokažeš kako maintenance-service ostaje funkcionalan i kada accommodation-service nije dostupan.

Swagger

http://localhost:8081/swagger-ui.html

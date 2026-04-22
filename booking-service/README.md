Ovaj modul sluzi za rezervacije, prati ko je rezervisao, kada, pod koim statusom i cenu.

Servis je za upravljanje gostima, otkazivanjima, rezervacijama, dodatnim uslugama uz rezervaciju,
istorijom promena statusa rezerviacje

ukratko:
- kreira booking ako je dostupan
- - cita price preview iz accomodation- service
- sabira cenu smestaja i add on iteme
- vodi status rezervacije 
- cuva status log za svaku promenu statusa

glavne klase:

-Bookingcontroller.java - glavni booking endpointi
-GuestController.java - guest endpointi
CancellationPolicycontroller- politike otkazivanja
InternalBookingController.java - interni endpointi za druge servise

BookingService - logika za bookking
GuestService- logika za goste
CancelationPolicyService - logika za policy
AccommodationIntegrationFacade.java - pozivi ka accommodation-service sa retry/circuit breaker logikom

AccomodationClient.java - Feign Client

Glavni entiteti:
-Guest
-CancellationPolicy
-Booking
-AddOnItem
-BookingStatusLog
-BookingStatus



Endpointi:

Gosti
- POST /api/guests
- GET /api/guests
- GET /api/guests/{id}
- PUT /api/guests/{id}
- DELETE /api/guests/{id}

Cancellation policy
- POST /api/cancellation-policies
- GET /api/cancellation-policies
- GET /api/cancellation-policies/{id}
- PUT /api/cancellation-policies/{id}
- DELETE /api/cancellation-policies/{id}

Booking
- POST /api/bookings
- GET /api/bookings
- GET /api/bookings/{id}
- PUT /api/bookings/{id}
- PATCH /api/bookings/{id}/status
- DELETE /api/bookings/{id}

Interni endpoint-i
- GET /api/internal/bookings/{id}/summary
- GET /api/internal/bookings/{id}/financial-details
- GET /api/internal/bookings/{id}/exists

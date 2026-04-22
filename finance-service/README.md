Ovaj modul radi finansijski deo aplikacije
Ovde su racuni, porezi, metode placanja i transakcije.

Najvise ima smisla kad booking ve cpostoji, er invoice ne moze da se napravi bbez bookinga


Servis sluzi za:
- kreiranje invoice-a za booking
- cuvanje tax rate podataka
- cuvanje payment method podataka
- registraciju uplata kroz transakcije
- pracenje koliko je placeno i koliko je jos ostalo
- menjanje statusa invoice-a na osnovu uplata i roka dospeca

Sta radi ukratko

Glavne stvari:
- proverava booking preko booking-service
- za invoice racuna `totalAmount` iz `subtotal + porez`
- cuva transakcije nad invoice-om
- menja status invoice-a u `PENDING`, `PARTIALLY_PAID`, `PAID` ili `OVERDUE`
- vraca balance pregled za invoice
- ima retry/circuit breaker logiku za booking-service



Glavni fajlovi

- InvoiceController.java - invoice endpointi
- PaymentMethodController.java -metode placanja
- TaxRateController.java - poreske stope
- InvoiceService.java - glavna invoice logika

- TransactionService.java- Registracija uplata
- PaymentMethodService - payment CRUD
- InvoiceStatusResolver -racuna stvarni status invoice
- BookingClient - Feign Client
- BookingClientFeignConfig - header propagacija i error decoder

Glavni entiteti

-Invoice
-TaxRate
-PaymentMethod
-Transaction
-InvoiceStatus


Endpointi


Invoice
- POST /api/invoices
- GET /api/invoices
- GET /api/invoices/{id}
- GET /api/invoices/{id}/balance
- PUT /api/invoices/{id}
- DELETE /api/invoices/{id}
- POST /api/invoices/{id}/transactions

Payment method
- POST /api/payment-methods
- GET /api/payment-methods
- GET /api/payment-methods/{id}
- PUT /api/payment-methods/{id}
- PATCH /api/payment-methods/{id}/status
- DELETE /api/payment-methods/{id}
Tax rate
- POST /api/tax-rates
- GET /api/tax-rates
- GET /api/tax-rates/{id}
- PUT /api/tax-rates/{id}
- DELETE /api/tax-rates/{id}

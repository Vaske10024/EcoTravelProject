INSERT INTO tax_rates (tax_name, percentage)
VALUES ('PDV', 20.00),
       ('Boravisna taksa', 5.00);

INSERT INTO payment_methods (method_name, is_active)
VALUES ('Kartica', TRUE),
       ('Gotovina', TRUE),
       ('Kripto', FALSE);
INSERT INTO address (city, zip_code, street_address) VALUES ('Zlatibor', '31315', 'Planinska 12');
INSERT INTO address (city, zip_code, street_address) VALUES ('Tara', '31250', 'Jezerska 7');

INSERT INTO facilities (name, extra_cost) VALUES ('Private pool', 20.00);
INSERT INTO facilities (name, extra_cost) VALUES ('Parking', 5.00);
INSERT INTO facilities (name, extra_cost) VALUES ('Breakfast', 12.00);

INSERT INTO units (name, unit_type, base_price_per_night, address_id) VALUES ('Eco Cabin Tara', 'CABIN', 85.00, 1);
INSERT INTO units (name, unit_type, base_price_per_night, address_id) VALUES ('Forest Tent Zlatibor', 'TENT', 45.00, 2);

INSERT INTO price_tiers (unit_id, name, multiplier, start_date, end_date) VALUES (1, 'Summer', 1.50, DATE '2026-07-01', DATE '2026-08-31');
INSERT INTO price_tiers (unit_id, name, multiplier, start_date, end_date) VALUES (2, 'Holiday', 1.25, DATE '2026-12-20', DATE '2027-01-10');

INSERT INTO availability_calendar (unit_id, start_date, end_date, reason) VALUES (1, DATE '2026-08-10', DATE '2026-08-15', 'Regular maintenance');
INSERT INTO availability_calendar (unit_id, start_date, end_date, reason) VALUES (2, DATE '2026-07-20', DATE '2026-07-22', 'Private event');

INSERT INTO unit_facilities (unit_id, facility_id) VALUES (1, 1);
INSERT INTO unit_facilities (unit_id, facility_id) VALUES (1, 2);
INSERT INTO unit_facilities (unit_id, facility_id) VALUES (2, 2);
INSERT INTO unit_facilities (unit_id, facility_id) VALUES (2, 3);
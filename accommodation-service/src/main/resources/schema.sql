CREATE TABLE IF NOT EXISTS address (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    city VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    street_address VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS facilities (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    extra_cost DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS units (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    unit_type VARCHAR(30) NOT NULL,
    base_price_per_night DECIMAL(10,2) NOT NULL,
    address_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_units_address FOREIGN KEY (address_id) REFERENCES address(id)
);

CREATE TABLE IF NOT EXISTS price_tiers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    unit_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    multiplier DECIMAL(5,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    CONSTRAINT fk_price_tiers_unit FOREIGN KEY (unit_id) REFERENCES units(id)
);

CREATE TABLE IF NOT EXISTS availability_calendar (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    unit_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(255) NOT NULL,
    CONSTRAINT fk_availability_unit FOREIGN KEY (unit_id) REFERENCES units(id)
);

CREATE TABLE IF NOT EXISTS unit_facilities (
    unit_id BIGINT NOT NULL,
    facility_id BIGINT NOT NULL,
    PRIMARY KEY (unit_id, facility_id),
    CONSTRAINT fk_unit_facilities_unit FOREIGN KEY (unit_id) REFERENCES units(id),
    CONSTRAINT fk_unit_facilities_facility FOREIGN KEY (facility_id) REFERENCES facilities(id)
);

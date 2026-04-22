DROP TABLE IF EXISTS booking_status_logs;
DROP TABLE IF EXISTS add_on_items;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS cancellation_policies;
DROP TABLE IF EXISTS guests;

CREATE TABLE guests (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        first_name VARCHAR(100) NOT NULL,
                        last_name VARCHAR(100) NOT NULL,
                        email VARCHAR(150) NOT NULL UNIQUE,
                        phone_number VARCHAR(30) NOT NULL
);

CREATE TABLE cancellation_policies (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       policy_name VARCHAR(150) NOT NULL UNIQUE,
                                       refund_percentage INT NOT NULL,
                                       CONSTRAINT chk_refund_percentage CHECK (refund_percentage BETWEEN 0 AND 100)
);

CREATE TABLE bookings (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          unit_id BIGINT NOT NULL,
                          guest_id BIGINT NOT NULL,
                          policy_id BIGINT NOT NULL,
                          start_date DATE NOT NULL,
                          end_date DATE NOT NULL,
                          total_price DECIMAL(12,2) NOT NULL,
                          status VARCHAR(30) NOT NULL,
                          CONSTRAINT fk_booking_guest FOREIGN KEY (guest_id) REFERENCES guests(id),
                          CONSTRAINT fk_booking_policy FOREIGN KEY (policy_id) REFERENCES cancellation_policies(id),
                          CONSTRAINT chk_booking_dates CHECK (end_date > start_date)
);

CREATE TABLE add_on_items (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              booking_id BIGINT NOT NULL,
                              service_name VARCHAR(120) NOT NULL,
                              price DECIMAL(12,2) NOT NULL,
                              CONSTRAINT fk_addon_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
                              CONSTRAINT chk_addon_price CHECK (price >= 0)
);

CREATE TABLE booking_status_logs (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     booking_id BIGINT NOT NULL,
                                     old_status VARCHAR(30),
                                     new_status VARCHAR(30) NOT NULL,
                                     changed_at TIMESTAMP NOT NULL,
                                     CONSTRAINT fk_log_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);
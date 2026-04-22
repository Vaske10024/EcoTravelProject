DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS payment_methods;
DROP TABLE IF EXISTS tax_rates;

CREATE TABLE tax_rates (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           tax_name VARCHAR(100) NOT NULL UNIQUE,
                           percentage DECIMAL(5,2) NOT NULL,
                           CONSTRAINT chk_tax_percentage CHECK (percentage BETWEEN 0 AND 100)
);

CREATE TABLE payment_methods (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 method_name VARCHAR(80) NOT NULL UNIQUE,
                                 is_active BOOLEAN NOT NULL
);

CREATE TABLE invoices (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          booking_id BIGINT NOT NULL,
                          tax_rate_id BIGINT NOT NULL,
                          subtotal DECIMAL(12,2) NOT NULL,
                          total_amount DECIMAL(12,2) NOT NULL,
                          due_date DATE NOT NULL,
                          status VARCHAR(30) NOT NULL,
                          CONSTRAINT fk_invoice_tax FOREIGN KEY (tax_rate_id) REFERENCES tax_rates(id),
                          CONSTRAINT chk_invoice_subtotal CHECK (subtotal > 0),
                          CONSTRAINT chk_invoice_total CHECK (total_amount > 0)
);

CREATE TABLE transactions (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              invoice_id BIGINT NOT NULL,
                              payment_method_id BIGINT NOT NULL,
                              amount DECIMAL(12,2) NOT NULL,
                              transaction_date TIMESTAMP NOT NULL,
                              external_transaction_id VARCHAR(150) UNIQUE,
                              CONSTRAINT fk_transaction_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
                              CONSTRAINT fk_transaction_method FOREIGN KEY (payment_method_id) REFERENCES payment_methods(id),
                              CONSTRAINT chk_transaction_amount CHECK (amount > 0)
);
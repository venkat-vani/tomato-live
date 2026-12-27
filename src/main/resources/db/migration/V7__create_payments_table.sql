
CREATE TABLE payments (
                          id BIGINT NOT NULL AUTO_INCREMENT,

                          payment_reference VARCHAR(100) NOT NULL,

                          order_id BIGINT NOT NULL,

                          amount DECIMAL(10, 2) NOT NULL,

                          payment_method VARCHAR(30) NOT NULL,

                          payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                          provider_transaction_id VARCHAR(150),

                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          PRIMARY KEY (id),

                          CONSTRAINT uk_payment_reference
                              UNIQUE (payment_reference),

                          CONSTRAINT uk_provider_transaction
                              UNIQUE (provider_transaction_id),

                          CONSTRAINT fk_payment_order
                              FOREIGN KEY (order_id)
                                  REFERENCES orders(id),

                          CONSTRAINT chk_payment_amount
                              CHECK (amount > 0)
);

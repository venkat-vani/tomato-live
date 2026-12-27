CREATE TABLE payment_webhook_events (
                                        id BIGINT NOT NULL AUTO_INCREMENT,
                                        event_id VARCHAR(150) NOT NULL,
                                        payment_reference VARCHAR(100) NOT NULL,
                                        provider_transaction_id VARCHAR(150) NOT NULL,
                                        event_status VARCHAR(30) NOT NULL,
                                        received_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                        PRIMARY KEY (id),

                                        CONSTRAINT uk_webhook_event_id
                                            UNIQUE (event_id),

                                        CONSTRAINT fk_webhook_payment
                                            FOREIGN KEY (payment_reference)
                                                REFERENCES payments(payment_reference)
);
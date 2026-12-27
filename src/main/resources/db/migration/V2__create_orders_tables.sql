
CREATE TABLE orders (
                        id BIGINT NOT NULL AUTO_INCREMENT,

                        order_code VARCHAR(255) NOT NULL,
                        customer_id BIGINT NOT NULL,

                        total_amount DECIMAL(10, 2) NOT NULL,

                        status VARCHAR(255) NOT NULL,

                        idempotency_key VARCHAR(100) NOT NULL,

                        created_at DATETIME(6),
                        updated_at DATETIME(6),

                        PRIMARY KEY (id),

                        CONSTRAINT uk_orders_order_code
                            UNIQUE (order_code),

                        CONSTRAINT uk_orders_customer_idempotency
                            UNIQUE (customer_id, idempotency_key)
);

CREATE TABLE order_items (
                             id BIGINT NOT NULL AUTO_INCREMENT,

                             order_id BIGINT NOT NULL,

                             food_item_id BIGINT NOT NULL,
                             food_name VARCHAR(255) NOT NULL,

                             quantity INT NOT NULL,

                             price DECIMAL(10, 2) NOT NULL,

                             PRIMARY KEY (id),

                             CONSTRAINT fk_order_items_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id)
                                     ON DELETE CASCADE
);

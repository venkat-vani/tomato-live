
CREATE TABLE food_items (
                            id BIGINT NOT NULL AUTO_INCREMENT,
                            name VARCHAR(255) NOT NULL,
                            description VARCHAR(500),
                            price DECIMAL(10, 2) NOT NULL,
                            available BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at DATETIME(6),
                            PRIMARY KEY (id)
);

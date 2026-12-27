
CREATE TABLE riders (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        name VARCHAR(255) NOT NULL,
                        phone VARCHAR(20) NOT NULL UNIQUE,
                        email VARCHAR(255) UNIQUE,
                        status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
                        created_at DATETIME(6),
                        PRIMARY KEY (id)
);

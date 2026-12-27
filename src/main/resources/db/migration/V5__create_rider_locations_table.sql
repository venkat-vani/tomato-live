
CREATE TABLE rider_locations (
                                 id BIGINT NOT NULL AUTO_INCREMENT,
                                 rider_id BIGINT NOT NULL,
                                 latitude DOUBLE NOT NULL,
                                 longitude DOUBLE NOT NULL,
                                 updated_at DATETIME(6),

                                 PRIMARY KEY (id),

                                 CONSTRAINT uk_rider_locations_rider
                                     UNIQUE (rider_id),

                                 CONSTRAINT fk_rider_locations_rider
                                     FOREIGN KEY (rider_id)
                                         REFERENCES riders(id)
);

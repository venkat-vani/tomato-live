
CREATE TABLE order_assignments (
                                   id BIGINT NOT NULL AUTO_INCREMENT,
                                   order_id BIGINT NOT NULL,
                                   rider_id BIGINT NOT NULL,
                                   status VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
                                   assigned_at DATETIME(6) NOT NULL,
                                   created_at DATETIME(6) NOT NULL,
                                   updated_at DATETIME(6) NOT NULL,

                                   PRIMARY KEY (id),

                                   CONSTRAINT uk_assignment_order
                                       UNIQUE (order_id),

                                   CONSTRAINT fk_assignment_order
                                       FOREIGN KEY (order_id)
                                           REFERENCES orders(id),

                                   CONSTRAINT fk_assignment_rider
                                       FOREIGN KEY (rider_id)
                                           REFERENCES riders(id),

                                   INDEX idx_assignment_rider (rider_id),
                                   INDEX idx_assignment_status (status)
);

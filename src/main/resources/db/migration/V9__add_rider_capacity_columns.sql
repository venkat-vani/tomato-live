ALTER TABLE riders
    ADD COLUMN max_capacity INT NOT NULL DEFAULT 3;

ALTER TABLE riders
    ADD COLUMN current_order_count INT NOT NULL DEFAULT 0;

ALTER TABLE riders
    ADD CONSTRAINT chk_rider_max_capacity
        CHECK (max_capacity >= 1);

ALTER TABLE riders
    ADD CONSTRAINT chk_rider_current_order_count
        CHECK (current_order_count >= 0);

ALTER TABLE riders
    ADD CONSTRAINT chk_rider_capacity_limit
        CHECK (current_order_count <= max_capacity);
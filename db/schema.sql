CREATE TABLE branch_locations (
    branch_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    city        VARCHAR(100) NOT NULL
);

CREATE TABLE customers (
    customer_id    INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    license_no     VARCHAR(50)  NOT NULL UNIQUE,
    license_expiry DATE         NOT NULL
);

CREATE TABLE fleet_vehicles (
    vehicle_id    VARCHAR(50)   PRIMARY KEY,
    plate_number  VARCHAR(20)   NOT NULL UNIQUE,
    branch_id     INT           NOT NULL REFERENCES branch_locations(branch_id),
    vehicle_type  VARCHAR(20)   NOT NULL,
    daily_rate    DECIMAL(10,2) NOT NULL CHECK (daily_rate > 0),
    state         VARCHAR(20)   NOT NULL DEFAULT 'AVAILABLE',
    trunk_size    INT,
    seats         INT,
    is_4wd        BOOLEAN,
    CONSTRAINT chk_vehicle_type CHECK (vehicle_type IN ('SEDAN','SUV')),
    CONSTRAINT chk_state CHECK (state IN ('AVAILABLE','HELD','RENTED','MAINTENANCE')),
    CONSTRAINT chk_subclass_fields CHECK (
        (vehicle_type = 'SEDAN' AND trunk_size IS NOT NULL)
        OR
        (vehicle_type = 'SUV' AND seats IS NOT NULL AND is_4wd IS NOT NULL)
    )
);

CREATE TABLE customer_rentals (
    rental_id     INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id    VARCHAR(50)   NOT NULL REFERENCES fleet_vehicles(vehicle_id),
    customer_id   INT           NOT NULL REFERENCES customers(customer_id),
    start_date    DATE          NOT NULL,
    end_date      DATE          NOT NULL,
    total_cost    DECIMAL(10,2),
    rental_status VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_period CHECK (end_date >= start_date),
    CONSTRAINT chk_rental_status CHECK (rental_status IN ('ACTIVE','COMPLETED','CANCELLED'))
);

CREATE TABLE inspection_records (
    inspection_id     INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id        VARCHAR(50) NOT NULL REFERENCES fleet_vehicles(vehicle_id),
    inspection_date   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    inspection_result VARCHAR(20) NOT NULL,
    notes             TEXT,
    CONSTRAINT chk_inspection_result CHECK (inspection_result IN ('PASS','FAIL','NEEDS_REPAIR'))
);

CREATE INDEX idx_rentals_vehicle  ON customer_rentals(vehicle_id);
CREATE INDEX idx_rentals_customer ON customer_rentals(customer_id);
CREATE INDEX idx_vehicles_branch  ON fleet_vehicles(branch_id);
CREATE INDEX idx_inspections_vehicle ON inspection_records(vehicle_id);

-- Seed data
INSERT INTO branch_locations (name, city) VALUES
('Main Branch', 'Tripoli'), ('Airport Branch', 'Tripoli'), ('East Branch', 'Benghazi');

INSERT INTO customers (name, license_no, license_expiry) VALUES
('Ahmed Ali', 'LIC-1001', '2028-05-01'),
('Sara Omar', 'LIC-1002', '2027-09-15');

INSERT INTO fleet_vehicles (vehicle_id, plate_number, branch_id, vehicle_type, daily_rate, state, trunk_size, seats, is_4wd) VALUES
('V001', 'LY-1234', 1, 'SEDAN', 40.00, 'AVAILABLE', 450, NULL, NULL),
('V002', 'LY-5678', 1, 'SUV',   70.00, 'AVAILABLE', NULL, 7, TRUE),
('V003', 'LY-9012', 2, 'SEDAN', 45.00, 'MAINTENANCE', 500, NULL, NULL);
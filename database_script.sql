-- Create the database if it doesn't exist
-- Note: This command must be run as a superuser or a user with CREATE DATABASE privileges
-- Connect to postgres database first
-- \c postgres

CREATE DATABASE vehicle_registry
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Connect to the newly created database
-- \c vehicle_registry

-- Create the vehicles table
CREATE TABLE vehicles (
    id BIGSERIAL PRIMARY KEY,
    license_plate VARCHAR(17),
    chassis_number VARCHAR(17),
    entry_date DATE NOT NULL,
    checkout_date DATE,
    operation_code INTEGER NOT NULL CHECK (operation_code BETWEEN 1 AND 4),
    client_vat_number VARCHAR(15),
    description VARCHAR(50),
    note VARCHAR(50),
    sequence_number VARCHAR(255) UNIQUE,
    
    -- Ensure either license_plate or chassis_number is provided
    CONSTRAINT either_license_or_chassis CHECK (
        (license_plate IS NOT NULL AND license_plate <> '') OR 
        (chassis_number IS NOT NULL AND chassis_number <> '')
    )
);

-- Create indexes for frequently queried fields
CREATE INDEX idx_vehicles_license_plate ON vehicles(license_plate);
CREATE INDEX idx_vehicles_chassis_number ON vehicles(chassis_number);
CREATE INDEX idx_vehicles_entry_date ON vehicles(entry_date);
CREATE INDEX idx_vehicles_operation_code ON vehicles(operation_code);
CREATE INDEX idx_vehicles_client_vat_number ON vehicles(client_vat_number);
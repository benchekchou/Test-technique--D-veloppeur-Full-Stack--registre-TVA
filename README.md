# Vehicle Registry System

## Overview
The Vehicle Registry System is a Spring Boot application that manages vehicle entries in a registry. It provides a RESTful API for registering vehicles, checking them out, and retrieving vehicle information.

## Features
- Register new vehicles
- Checkout vehicles
- Retrieve vehicle information by various criteria
- Sequence number generation for vehicles
- Comprehensive validation

## Technologies
- Java 17
- Spring Boot 3.5.4
- Spring Data JPA
- PostgreSQL
- Lombok
- SpringDoc OpenAPI (Swagger)

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven
- PostgreSQL

### Database Setup
1. Create a PostgreSQL database named `vehicle_registry`
2. Update the database connection details in `application.properties` if needed
3. Execute the following SQL script to set up the database schema:

```sql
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
```

Note: The application uses Hibernate with `spring.jpa.hibernate.ddl-auto=update`, which can automatically create or update the schema. The script above is provided for manual setup or reference.

### Running the Application
1. Clone the repository
2. Navigate to the project directory
3. Run the application using Maven:
   ```
   mvn spring-boot:run
   ```
4. The application will start on port 8080

## API Documentation

### Swagger UI
The API documentation is available via Swagger UI at:
```
http://localhost:8080/swagger-ui/index.html
```

### OpenAPI Specification
The OpenAPI specification is available at:
```
http://localhost:8080/v3/api-docs
```

## API Endpoints

### Vehicle Operations
- `POST /vehicles/register` - Register a new vehicle
- `GET /vehicles` - Get all vehicles
- `GET /vehicles/{id}` - Get a vehicle by ID
- `PATCH /vehicles/{id}/checkout` - Checkout a vehicle
- `DELETE /vehicles/{id}` - Delete a vehicle

### Additional Endpoints
- `GET /vehicles/license-plate/{licensePlate}` - Find a vehicle by license plate
- `GET /vehicles/chassis-number/{chassisNumber}` - Find a vehicle by chassis number
- `GET /vehicles/operation-code/{operationCode}` - Find vehicles by operation code
- `GET /vehicles/vat-number/{clientVatNumber}` - Find vehicles by client VAT number
- `GET /vehicles/entered-after?date=yyyy-MM-dd` - Find vehicles entered after a specific date
- `GET /vehicles/entered-on?date=yyyy-MM-dd` - Find vehicles entered on a specific date

## License
This project is licensed under the Apache License 2.0 - see the LICENSE file for details.
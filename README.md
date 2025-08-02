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
# Car Rental & Fleet Availability Manager (Topic T11)

A multithreaded Client–Server Java application for multi-branch fleet vehicle sharing, rental booking, and maintenance management, backed by PostgreSQL.

---

## Project Progress

- [x] **Database Schema (`db/schema.sql`)**: Normalized relational schema (5 tables, FKs, constraints, indexes, seed data).
- [x] **Domain Models & Custom Exceptions (`src/model/`)**: `Vehicle` (`Sedan`, `SUV`), `Branch`, `Customer`, `Rental`, `InspectionRecord`, and custom checked exceptions (`VehicleNotAvailableException`, `InvalidRentalPeriodException`, `DriverLicenseInvalidException`).
- [x] **JDBC DAO Layer (`src/dao/`)**: `PreparedStatement` queries, atomic state updates, and JDBC transactions with `commit` / `rollback`.
- [x] **Service & Concurrency Layer (`src/service/`)**: Synchronized vehicle state machine (`AVAILABLE -> HELD -> RENTED -> MAINTENANCE -> AVAILABLE`) using `ConcurrentHashMap` per-vehicle locks (`synchronized`) to prevent race conditions.
- [x] **Multithreaded TCP Server & Protocol (`src/server/`)**: `ServerSocket` with `ExecutorService` thread pool, `AtomicInteger` client counter, custom `Serializable` `Request`/`Response` protocol, `RequestRouter`, and `java.util.logging` (`server.log` + console).
- [x] **Testing Clients (`src/client/`)**: Interactive `ApiTester` and multithreaded `ConcurrencyTest`.
- [ ] **Desktop GUI (`src/client/`)**: Swing / JavaFX frontend *(in progress)*.

---

## Project Structure

```text
car-rental-system/
├── db/
│   └── schema.sql            # PostgreSQL DDL & seed data
├── lib/
│   └── postgresql-42.7.5.jar # PostgreSQL JDBC driver
└── src/
    ├── model/                # Vehicle hierarchy (Sedan, SUV), entities & custom exceptions
    ├── dao/                  # JDBC DAOs (PreparedStatement & Transactions)
    ├── service/              # Business logic & synchronized state machine
    ├── server/               # Multithreaded TCP Server, Router, Protocol & Logger
    └── client/               # API tester, Concurrency test & GUI client
```

---

## Key Technical Highlights

- **Client–Server**: Multithreaded TCP `ServerSocket` (port `8000`) + fixed `ExecutorService` thread pool + `ObjectInputStream`/`ObjectOutputStream` serialized `Request`/`Response` objects.
- **Concurrency**: Per-vehicle intrinsic locks stored in `ConcurrentHashMap` (`computeIfAbsent`) + `synchronized` critical blocks + `AtomicInteger` client tracking + atomic SQL state transitions (`WHERE vehicle_id = ? AND state = ?`).
- **Database Integrity**: Normalized PostgreSQL tables (`branch_locations`, `customers`, `fleet_vehicles`, `customer_rentals`, `inspection_records`) with `PreparedStatement` and transactional `confirmRentalTransaction` / `returnVehicleTransaction` (`commit`/`rollback`).
- **Logging & Exceptions**: Custom exception hierarchy routed cleanly to client `Response` objects, with `java.util.logging` output to both console and `server.log`.

---

## System Diagrams

### 1. System Architecture
```mermaid
flowchart LR
    C["Desktop Client / ApiTester"] <-->|"TCP Socket (Serialized Request/Response)"| S["RentalServer (ServerSocket + Thread Pool)"]
    S --> H["ClinetHandeler (Runnable Thread)"]
    H --> R["RequestRouter"]
    R --> FS["FleetService (ConcurrentHashMap + synchronized)"]
    R --> CS["CustomerService"]
    R --> BS["BranchService"]
    FS --> DAO["DAO Layer (JDBC PreparedStatement + Transactions)"]
    CS --> DAO
    BS --> DAO
    DAO <--> DB[("PostgreSQL (car_rental)")]
    S -.-> LOG["ServerLogger (server.log)"]
```

### 2. UML Class Diagram (Domain & Inheritance)
```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        -String vehicleId
        -String plateNumber
        -int branchId
        -double dailyRate
        -String state
        +isAvailable() boolean
        +calculateRentalCost(int days) double
    }
    class Sedan {
        -int trunkSize
    }
    class SUV {
        -int seats
        -boolean is4wd
    }
    class Branch {
        -int branchId
        -String name
        -String city
    }
    class Customer {
        -int customerId
        -String name
        -String licenseNo
        -LocalDate licenseExpiry
        +isLicenseValid(LocalDate onDate) boolean
    }
    class Rental {
        -int rentalId
        -String vehicleId
        -int customerId
        -LocalDate startDate
        -LocalDate endDate
        -double totalCost
        -String rentalStatus
        +isValidPeriod() boolean
    }
    class InspectionRecord {
        -int recordId
        -String vehicleId
        -LocalDate inspectionDate
        -String notes
        -boolean passed
    }
    class Exception
    class VehicleNotAvailableException
    class InvalidRentalPeriodException
    class DriverLicenseInvalidException

    Vehicle <|-- Sedan
    Vehicle <|-- SUV
    Branch "1" --> "*" Vehicle : hosts
    Vehicle "1" --> "*" Rental : booked in
    Customer "1" --> "*" Rental : rents
    Vehicle "1" --> "*" InspectionRecord : inspected by
    Exception <|-- VehicleNotAvailableException
    Exception <|-- InvalidRentalPeriodException
    Exception <|-- DriverLicenseInvalidException
```

### 3. Database ER Diagram
```mermaid
erDiagram
    branch_locations {
        int branch_id PK
        varchar name
        varchar city
    }
    fleet_vehicles {
        varchar vehicle_id PK
        varchar plate_number UK
        int branch_id FK
        varchar vehicle_type
        decimal daily_rate
        varchar state
        int trunk_size
        int seats
        boolean is_4wd
    }
    customers {
        int customer_id PK
        varchar name
        varchar license_no UK
        date license_expiry
    }
    customer_rentals {
        int rental_id PK
        varchar vehicle_id FK
        int customer_id FK
        date start_date
        date end_date
        decimal total_cost
        varchar rental_status
    }
    inspection_records {
        int inspection_id PK
        varchar vehicle_id FK
        date inspection_date
        boolean passed
        text notes
    }

    branch_locations ||--o{ fleet_vehicles : "contains"
    fleet_vehicles ||--o{ customer_rentals : "rented_in"
    customers ||--o{ customer_rentals : "makes"
    fleet_vehicles ||--o{ inspection_records : "has"
```

---

## How to Run

### 1. Database Setup (PostgreSQL)
```powershell
psql -U postgres -c "CREATE DATABASE car_rental;"
psql -U postgres -d car_rental -f db/schema.sql
```
*(Configure credentials via `DB_URL`, `DB_USER`, `DB_PASSWORD` environment variables or `src/dao/DBConnection.java`.)*

### 2. Compile
```powershell
javac -d out src/model/*.java src/dao/*.java src/service/*.java src/server/*.java src/client/*.java
```

### 3. Run Server (Terminal 1)
```powershell
java -cp "out;lib/*" server.RentalServer
```

### 4. Test API & Concurrency (Terminal 2)
```powershell
# Interactive API tester (CRUD + full rental lifecycle)
java -cp "out;lib/*" client.ApiTester

# Simultaneous multi-clerk booking race-condition test
java -cp "out;lib/*" client.ConcurrencyTest
```

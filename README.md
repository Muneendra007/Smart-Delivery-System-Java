# Smart Delivery System

A Java-based logistics and delivery management system designed to handle the end-to-end lifecycle of package delivery. Built with a clean Model-DAO-Service architecture, it manages customers, packages, warehouses, delivery agents, route optimization, and dispatch workflows.

## Features

* **Package Management & Tracking:** Register packages, generate tracking IDs, and manage delivery status transitions.
* **Intelligent Routing:** Computes shortest paths across city networks using Dijkstra's algorithm and BFS traversal.
* **Dynamic Cost Calculation:** Calculates delivery fees from route distance, package weight, vehicle type, and priority.
* **Warehouse & Inventory Management:** Selects the nearest warehouse with available capacity and tracks rack/section allocations.
* **Delivery Agent Dispatch:** Assigns queued packages to available couriers using JDBC transactions and FIFO queue ordering.
* **Customer Notifications & Invoices:** Logs dispatch alerts and generates UTF-8 text invoices asynchronously via a thread pool.
* **Authentication:** Role-based login (`ADMIN`, `CUSTOMER`, `AGENT`, `EMPLOYEE`) with BCrypt password hashing.

## Architecture

The codebase follows a layered **Model-DAO-Service** structure:

* `com.sds`: CLI entry point (`Main`).
* `com.sds.model`: Domain entities (`User`, `Customer`, `Package`, `DeliveryAgent`, `Warehouse`, `Inventory`, `Route`, `PackageTracking`).
* `com.sds.dao`: MySQL JDBC Data Access Objects for CRUD and transactional operations.
* `com.sds.service`: Business logic, graph routing algorithms, cost calculation, dispatch queue, and reporting.
* `com.sds.util`: Externalized database connection provider, thread-safe LRU cache, thread pool executor, file export/invoice utilities, and logging.
* `src/main/resources`: Database schema (`schema.sql`) and configuration template (`db.properties.example`).

## Technology Stack

* **Language:** Java (JDK 11+)
* **Database:** MySQL (JDBC)
* **Security:** jBCrypt
* **Build & Testing:** Maven (`pom.xml`), JUnit 5

## Setup & Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Muneendra007/Smart-Delivery-System-Java.git
   cd Smart-Delivery-System-Java
   ```

2. **Database Setup:**
   * Ensure MySQL is installed and running.
   * Execute `src/main/resources/schema.sql` in your MySQL instance to create the `SmartDeliveryDB` schema and seed sample routes and warehouses.
   * Configure your database credentials using either option:
     * Copy `src/main/resources/db.properties.example` to `db.properties` (or `src/main/resources/db.properties`) and update `db.url`, `db.user`, and `db.password` (`db.properties` is gitignored).
     * Or set environment variables `SDS_DB_URL`, `SDS_DB_USER`, and `SDS_DB_PASSWORD`.

3. **Build & Run Tests:**
   ```bash
   mvn clean test
   ```

4. **Run the Application:**
   ```bash
   mvn exec:java
   ```

## License

This project is licensed under the [MIT License](LICENSE).

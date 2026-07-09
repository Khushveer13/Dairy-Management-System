# Dairy Management System

A full-stack, enterprise-ready web application for managing dairy farm operations. It features cattle registry profiles, milk production tracking, vaccination schedules, expense logging, and real-time financial profitability analytics.

---

## Features

- **Dashboard**: High-level visual indicators including active cow counts, daily yields, vaccination alerts, monthly expenditures, and estimated net profit.
- **Animal Registry**: Manage cow profiles (breed, age, weight, status) and print ear tags containing dynamic QR codes.
- **Milk Yields**: Log daily morning and evening milk production per cow. Visualizes production trends over time.
- **Vaccination Calendar**: Track healthcare histories, upcoming booster shots, and receive warning banners for overdue vaccinations.
- **Financial Analysis**: Ledger of operational expenditures (feed, medical, labor, utilities) and monthly audited net profit growth calculations.
- **Offline Fallback Mode**: Sandbox demo fallbacks loaded into React memory if the backend service is offline.

---

## Tech Stack

- **Backend**: Spring Boot REST API, Java JDK 25, JPA / Hibernate, PostgreSQL database.
- **Frontend**: React (TypeScript, Vite, TailwindCSS), Chart.js (Data Visualizations), Lucide Icons.

---

## Prerequisites

Ensure you have the following installed locally:
- **Java Development Kit (JDK 25)**
- **Node.js (v20+) & NPM**
- **PostgreSQL Database** running on port `2178` (configured in `application.yml`)

---

## Installation & Setup

### 1. Database Initialization
Create the database and import the default tables and mock testing records:
```bash
# Connect to PostgreSQL and create the database
psql -U postgres -h localhost -p 2178 -c "CREATE DATABASE dairy_db;"

# Import schema and seed data
psql -U postgres -h localhost -p 2178 -d dairy_db -f database/schema.sql
psql -U postgres -h localhost -p 2178 -d dairy_db -f database/seeds.sql
```

### 2. Run the Backend REST API
Open a terminal in the `backend/` directory:
```bash
# Build the project classes and copy dependencies
mvn clean compile
mvn dependency:copy-dependencies

# Run the Spring Boot application (compiled on JDK 25)
java -cp "target/classes;target/dependency/*" com.dairy.DairyApplication
```
*The backend API will start running at [http://localhost:8080/](http://localhost:8080/).*

### 3. Run the Frontend Client
Open a terminal in the `frontend/` directory:
```bash
# Install dependencies
npm install

# Launch the Vite development server
npm run dev
```
*The React UI client will be served at [http://localhost:3000/](http://localhost:3000/).*

---

## API Endpoints Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| **GET** | `/api/cows` | Retrieves all cow profiles |
| **POST** | `/api/cows` | Registers a new cow |
| **GET** | `/api/cows/{id}/qr-code` | Streams a PNG ear-tag QR code for a cow |
| **GET** | `/api/milk-records` | Retrieves milk production yield logs |
| **POST** | `/api/milk-records` | Logs morning/evening production yields |
| **GET** | `/api/vaccinations` | Retrieves vaccination schedules |
| **GET** | `/api/expenses` | Retrieves expense logs |
| **GET** | `/api/profits/analytics` | Computes monthly cost allocation per cow |

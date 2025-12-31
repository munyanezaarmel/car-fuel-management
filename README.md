# Car Management & Fuel Tracking System

## Project Structure

```
car-management-parent/
├── backend/                 
│   └── src/main/java/
│       └── com/carmanagement/backend/
│           ├── model/       
│           ├── service/     
│           ├── handler/     
│           ├── servlet/     
│           └── BackendApplication.java
└── cli-client/              
    └── src/main/java/
        └── com/carmanagement/cli/
            ├── ApiClient.java
            └── CliApplication.java
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## How to Build and Run

### Step 1: Build the entire project

From the project root directory:

```bash
mvn clean package
```

This will compile both the backend and CLI client modules.

### Step 2: Start the Backend Server

Open a terminal and run:

```bash
cd backend
java -jar target/backend-1.0-SNAPSHOT.jar
```

You should see:
```
Starting backend server on http://localhost:8080
API Endpoints:
  POST   http://localhost:8080/api/cars
  GET    http://localhost:8080/api/cars
  POST   http://localhost:8080/api/cars/{id}/fuel
  GET    http://localhost:8080/api/cars/{id}/fuel/stats
Servlet Endpoint:
  GET    http://localhost:8080/servlet/fuel-stats?carId={id}
```

### Step 3: Use the CLI Client

Open a **new terminal** (keep the backend running) and navigate to the cli-client directory:

```bash
cd cli-client
```

#### Create a car:
```bash
java -jar target/cli-client-1.0-SNAPSHOT.jar create-car --brand Toyota --model Corolla --year 2018
```

#### Add fuel entries:
```bash
java -jar target/cli-client-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 40 --price 52.5 --odometer 45000
java -jar target/cli-client-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 45 --price 60.0 --odometer 45500
java -jar target/cli-client-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 35 --price 47.5 --odometer 45900
```

#### View fuel statistics:
```bash
java -jar target/cli-client-1.0-SNAPSHOT.jar fuel-stats --carId 1
```

## Testing the API with curl

You can also test the API directly:

### Create a car:
```bash
curl -X POST http://localhost:8080/api/cars \
  -H "Content-Type: application/json" \
  -d '{"brand":"Honda","model":"Civic","year":2020}'
```

### List all cars:
```bash
curl http://localhost:8080/api/cars
```

### Add fuel entry:
```bash
curl -X POST http://localhost:8080/api/cars/1/fuel \
  -H "Content-Type: application/json" \
  -d '{"liters":40,"price":52.5,"odometer":45000}'
```

### Get fuel statistics (REST API):
```bash
curl http://localhost:8080/api/cars/1/fuel/stats
```

### Get fuel statistics (Manual Servlet):
```bash
curl http://localhost:8080/servlet/fuel-stats?carId=1
```

## Architecture Overview

### Backend Components

1. **Models** (`model/`)
   - `Car`: Represents a car with brand, model, year, and fuel entries
   - `FuelEntry`: Represents a single fuel entry (liters, price, odometer)
   - `FuelStats`: Contains calculated statistics (total fuel, cost, avg consumption)

2. **Service Layer** (`service/`)
   - `CarService`: Singleton service managing in-memory storage (ConcurrentHashMap)
   - Handles all business logic and calculations
   - Thread-safe with concurrent collections

3. **Handler Layer** (`handler/`)
   - `CarHandler`: Processes HTTP requests and delegates to service
   - Handles JSON parsing and validation
   - Manages error responses

4. **Servlets** (`servlet/`)
   - `ApiServlet`: REST API endpoints using servlet lifecycle
   - `FuelStatsServlet`: Manual servlet demonstrating HttpServlet knowledge

5. **Main Application**
   - `BackendApplication`: Sets up Jetty embedded server
   - Configures servlet mappings

### CLI Client

- `ApiClient`: HTTP client using `java.net.http.HttpClient`
- `CliApplication`: Command-line interface with argument parsing
- Completely separate from backend (different module)

## Key Design Decisions

1. **In-Memory Storage**: ConcurrentHashMap for thread-safety
2. **Singleton Pattern**: CarService ensures single shared instance
3. **RESTful Design**: Clean URL structure and HTTP methods
4. **Error Handling**: Proper HTTP status codes (404, 400, 201, 200)
5. **Separation of Concerns**: Clear layer separation (model, service, handler, servlet)
6. **Multi-Module Maven**: Backend and CLI are separate modules

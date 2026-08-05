# CycleNest Orchestrator

A RESTful web service built in Java (JAX-RS) that allows users to search for rentable items, check distances to items, and submit rental requests. Built as part of the Service-Oriented Architecture module at Nottingham Trent University.

---

## Technology Stack

- **Java** with JAX-RS (Jersey 2.39)
- **Jackson 2.17** for JSON serialization/deserialization
- **SQLite** for persistent storage
- **Apache Tomcat 9** as the application server
- **OSRM** (Open Source Routing Machine) as the external API for distance calculation
- **Apache JMeter 5.6.3** for QoS testing

---

## How to Run

### Prerequisites
- Java JDK 17
- Apache Tomcat 9
- Apache Maven

### Steps

1. Clone the repository:
```
git clone https://olympus.ntu.ac.uk/n1222659/CycleNestOrchestratorNew.git
```

2. Build the project using Maven or NetBeans (Clean and Build):
```
cd CycleNestOrchestrator
mvn clean package
```

3. Copy the generated WAR file to Tomcat's webapps folder:
```
cp target/CycleNestOrchestrator.war <TOMCAT_HOME>/webapps/
```

4. Start Tomcat:
```
<TOMCAT_HOME>/bin/startup.bat
```

5. The service will be available at:
```
http://localhost:9090/CycleNestOrchestrator/api/
```

---

## API Endpoints

### Items

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/items` | Search all items |
| GET | `/api/items?location=Nottingham` | Filter by location |
| GET | `/api/items?category=Fitness` | Filter by category |
| GET | `/api/items?maxPrice=10` | Filter by max daily rate |
| GET | `/api/items?available=true` | Filter by availability |
| GET | `/api/items/{itemId}/distance?userLat=52.9&userLon=-1.1` | Get driving distance to item via OSRM |

### Requests

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/requests` | Create a new rental request (status: pending) |
| GET | `/api/requests` | List all requests |
| GET | `/api/requests/{id}` | Get a single request |
| PUT | `/api/requests/{id}/cancel` | Cancel a request (status: cancelled) |
| DELETE | `/api/requests/{id}` | Delete a request |

### Users

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | List all users |
| GET | `/api/users/{id}` | Get a single user |

---

## Example curl Commands

**Search all items:**
```
curl http://localhost:9090/CycleNestOrchestrator/api/items
```

**Filter by location and price:**
```
curl "http://localhost:9090/CycleNestOrchestrator/api/items?location=Nottingham&maxPrice=15"
```

**Get distance to an item:**
```
curl "http://localhost:9090/CycleNestOrchestrator/api/items/i00001/distance?userLat=52.9548&userLon=-1.1581"
```

**Create a rental request:**
```
curl -X POST "http://localhost:9090/CycleNestOrchestrator/api/requests" -H "Content-Type: application/json" -d "{\"itemId\":\"i00001\",\"renterId\":\"u123\",\"daysRequested\":3}"
```

**Cancel a request:**
```
curl -X PUT "http://localhost:9090/CycleNestOrchestrator/api/requests/{requestId}/cancel"
```

---

## Part B — External API Integration

The service integrates with the **OSRM Route API** (`https://router.project-osrm.org/route/v1/driving/`) to calculate driving distance and duration between a user's location and an item's location.

The Route service was chosen over Nearest or Table because it returns both distance (metres) and duration (seconds) for a single origin-destination pair, which is exactly what renters need.

Error handling covers:
- Network failure → 503
- OSRM timeout → 503
- Invalid JSON response → 502
- Missing coordinates → 422

---

## Part C — QoS Testing

JMeter testing was performed with:
- **20 concurrent users**
- **10 second ramp-up**
- **10 loops per user**

**Results:**
- Average response time: 17ms
- Error rate: 0%
- Throughput: 41 requests/second

A **60-second in-memory TTL cache** was implemented for `GET /items` to reduce SQLite read contention under concurrent load. Evidence files (`.jmx` and screenshots) are in the `evidence/` folder.

---

## Part D — Security

Three security mitigations were implemented:

1. **InputValidator** — strict regex for itemId, lat/lon range checks, maxPrice bounds, text length limits
2. **ApiExceptionMapper** — global exception handler that prevents stack traces leaking to clients (OWASP A05:2021)
3. **SecurityHeadersFilter** — adds `X-Content-Type-Options`, `X-Frame-Options`, and `Cache-Control` headers to all responses

---

## Repository Structure

```
├── CycleNestOrchestrator/
│   ├── src/
│   │   ├── main/java/com/mycompany/cyclenestorchestrator/
│   │   │   ├── db/          # DAOs and database initialisation
│   │   │   ├── model/       # Jackson-annotated POJOs
│   │   │   ├── resources/   # REST endpoints
│   │   │   ├── security/    # Input validation and security filters
│   │   │   ├── services/    # OSRM client
│   │   │   └── store/       # JSON seeding
│   │   └── main/resources/
│   │       ├── items.json   # Item seed data
│   │       └── user.json    # User seed data
│   └── pom.xml
├── evidence/                # JMeter .jmx file and screenshots
└── README.md
```

---

## Author

Mujeedat Adeyemi — N1222659
Nottingham Trent University

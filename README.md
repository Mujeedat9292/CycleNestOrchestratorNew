# CycleNest Orchestrator

A Java-based RESTful web service for a bicycle and equipment rental platform. CycleNest Orchestrator allows users to search for rentable items, filter listings, calculate driving distances, and submit and manage rental requests.

Developed as part of the Service-Oriented Architecture module at Nottingham Trent University, the project demonstrates REST API development, persistent data storage, external service integration, performance testing, and API security.

## Key Features

- **Item search and filtering:** Retrieve rental items and filter by location, category, daily price, and availability.
- **Distance calculation:** Calculate driving distance and estimated journey duration using the OSRM Route API.
- **Rental request management:** Create, retrieve, cancel, and delete rental requests.
- **User management:** Retrieve user records through REST endpoints.
- **Persistent storage:** Store application data using SQLite.
- **Performance optimisation:** Use an in-memory 60-second TTL cache for item listings.
- **API security:** Validate incoming data, handle exceptions centrally, and apply HTTP security headers.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| JAX-RS / Jersey 2.39 | REST API implementation |
| Jackson 2.17 | JSON serialisation and deserialisation |
| SQLite | Persistent database storage |
| Apache Tomcat 9 | Application server |
| Apache Maven | Project build and dependency management |
| OSRM Route API | Driving distance and duration calculations |
| Apache JMeter 5.6.3 | Performance and QoS testing |

## Getting Started

### Prerequisites

- Java JDK 17
- Apache Tomcat 9
- Apache Maven

### Installation and Setup

1. Clone the repository:

```bash
git clone https://github.com/Mujeedat9292/CycleNestOrchestratorNew.git
```

2. Navigate to the project directory:

```bash
cd CycleNestOrchestrator
```

3. Build the application:

```bash
mvn clean package
```

Alternatively, open the project in NetBeans and select **Clean and Build**.

4. Deploy the generated WAR file to the Tomcat `webapps` directory:

```bash
cp target/CycleNestOrchestrator.war <TOMCAT_HOME>/webapps/
```

On Windows, you can copy the WAR file into the `webapps` folder using File Explorer.

5. Start Apache Tomcat:

```bat
<TOMCAT_HOME>\bin\startup.bat
```

6. Access the API:

```text
http://localhost:9090/CycleNestOrchestrator/api/
```

The port and application context path should match your Tomcat configuration and deployed WAR filename.

## API Documentation

### Items

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/items` | Retrieve all items |
| GET | `/api/items?location=Nottingham` | Filter items by location |
| GET | `/api/items?category=Fitness` | Filter items by category |
| GET | `/api/items?maxPrice=10` | Filter by maximum daily rate |
| GET | `/api/items?available=true` | Filter by availability |
| GET | `/api/items/{itemId}/distance?userLat=52.9&userLon=-1.1` | Calculate driving distance to an item |

### Rental Requests

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/requests` | Create a rental request |
| GET | `/api/requests` | Retrieve all rental requests |
| GET | `/api/requests/{id}` | Retrieve a specific request |
| PUT | `/api/requests/{id}/cancel` | Cancel a rental request |
| DELETE | `/api/requests/{id}` | Delete a rental request |

### Users

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | Retrieve all users |
| GET | `/api/users/{id}` | Retrieve a specific user |

## Example API Requests

**Retrieve all items**

```bash
curl http://localhost:9090/CycleNestOrchestrator/api/items
```

**Filter items by location and price**

```bash
curl "http://localhost:9090/CycleNestOrchestrator/api/items?location=Nottingham&maxPrice=15"
```

**Calculate driving distance**

```bash
curl "http://localhost:9090/CycleNestOrchestrator/api/items/i00001/distance?userLat=52.9548&userLon=-1.1581"
```

**Create a rental request**

```bash
curl -X POST "http://localhost:9090/CycleNestOrchestrator/api/requests" \
-H "Content-Type: application/json" \
-d "{\"itemId\":\"i00001\",\"renterId\":\"u123\",\"daysRequested\":3}"
```

**Cancel a rental request**

```bash
curl -X PUT "http://localhost:9090/CycleNestOrchestrator/api/requests/{requestId}/cancel"
```

## External API Integration — OSRM

The application integrates with the **Open Source Routing Machine (OSRM) Route API** to calculate driving distances and estimated journey durations between a user's location and a rental item's location.

The Route service was selected because it provides both distance, in metres, and duration, in seconds, for an origin-destination pair.

The integration includes error handling for:

- Network failures — HTTP 503
- OSRM timeouts — HTTP 503
- Invalid JSON responses — HTTP 502
- Missing coordinates — HTTP 422

## Quality of Service (QoS) Testing

Performance testing was conducted using Apache JMeter.

### Test Configuration

- Concurrent users: 20
- Ramp-up period: 10 seconds
- Loops per user: 10

### Reported Results

| Metric | Result |
|---|---:|
| Average response time | 17 ms |
| Error rate | 0% |
| Throughput | 41 requests/second |

### Performance Optimisation

A 60-second in-memory Time-to-Live (TTL) cache was implemented for `GET /items` to reduce repeated SQLite reads and improve performance under concurrent requests.

JMeter test plans (`.jmx`) and screenshots are available in the `evidence/` directory.

*These figures represent the results of the documented test configuration.*

## Security Implementation

Three security measures were implemented:

**1. InputValidator**

- Validates item IDs using strict regular expressions.
- Checks latitude and longitude ranges.
- Enforces maximum price boundaries.
- Limits input text length.

**2. ApiExceptionMapper**

- Provides centralised exception handling.
- Prevents internal stack traces from being exposed to API clients.
- Addresses OWASP A05:2021 — Security Misconfiguration.

**3. SecurityHeadersFilter**

Adds HTTP security headers to responses:

- `X-Content-Type-Options`
- `X-Frame-Options`
- `Cache-Control`

## Project Structure

```text
CycleNestOrchestrator/
├── src/
│   └── main/
│       ├── java/com/mycompany/cyclenestorchestrator/
│       │   ├── db/          # Database access and initialisation
│       │   ├── model/       # Data models and POJOs
│       │   ├── resources/   # REST API endpoints
│       │   ├── security/    # Validation and security filters
│       │   ├── services/    # External OSRM API client
│       │   └── store/       # JSON data seeding
│       └── resources/
│           ├── items.json
│           └── user.json
├── evidence/                # JMeter test plans and screenshots
├── pom.xml
└── README.md
```

## Skills Demonstrated

- Java application development
- RESTful API design and implementation
- JSON data handling
- Relational database integration with SQLite
- External API integration
- Input validation and exception handling
- API security implementation
- Performance testing with Apache JMeter
- Caching and performance optimisation
- Maven-based project builds and deployment

## Author

**Mujeedat Adeyemi**

Computer Science Graduate  
Nottingham Trent University

[GitHub Profile](https://github.com/Mujeedat9292)

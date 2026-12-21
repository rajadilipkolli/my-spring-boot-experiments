# Spring Boot Reactive MongoDB and Elasticsearch Integration

A reactive Spring Boot application demonstrating seamless integration between MongoDB and Elasticsearch, featuring real-time search capabilities including geospatial queries, full-text search, and aggregations.

---

## Highlights

- **Reactive Streams Approach**: Uses Spring Data's reactive driver for both MongoDB and Elasticsearch.
- **Advanced Queries**: Demonstrates geospatial searches, text-indexed searches, and filtering in near real-time.
- **Scalable Architecture**: Docker-compose-based environment for local testing.

---

## Architecture

```mermaid
flowchart LR
    Client([Client / API]) -->|Writes| MC[RestaurantController]
    MC -->|Reactive save| MR[(MongoDB 9.x)]
    MR -->|Change Stream| CSL[ChangeStreamStartupListener]
    CSL -->|Batch Index / Sync| ES[(Elasticsearch 9.x)]
    Client -->|Search & Aggregations| SC[SearchController]
    SC -->|Query DSL / kNN / Scripted Aggs| ES
```

Detailed component interaction using Spring WebFlux:

```mermaid
flowchart TB
    %% Definitions
    Client([Client / Web Browser])
    
    subgraph SpringBoot [Spring Boot Application]
        direction TB
        Controllers[WebFlux Controllers\nRestaurant / Search API]
        Services[Business Logic Services\nReactive Mono/Flux]
        
        subgraph DataAccess [Data Access Layer]
            MongoRepo[(MongoDB \n Reactive Repo)]
            ESRepo[(Elasticsearch \n Reactive Repo)]
            Listener[ChangeStream\nStartup Listener]
        end
        
        Controllers --> |Process Request| Services
        Services --> |Save Primary Data| MongoRepo
        Services --> |Execute Search| ESRepo
        Listener -.-> |Sync Docs| ESRepo
    end
    
    subgraph Infrastructure [Data Infrastructure]
        direction LR
        MongoDB[(MongoDB\nReplica Set)]
        Elastic[(Elasticsearch 9.x)]
        
        MongoDB -.-> |Emit Change Streams| Listener
    end
    
    %% Connections
    Client <--> |HTTP/REST| Controllers
    MongoRepo <--> |Reactive Driver| MongoDB
    ESRepo <--> |Reactive client| Elastic
    
    classDef primary fill:#e1f5fe,stroke:#01579b,stroke-width:2px;
    classDef secondary fill:#f3e5f5,stroke:#4a148c,stroke-width:2px;
    classDef db fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px;
    
    class SpringBoot primary;
    class Infrastructure secondary;
    class MongoDB,Elastic db;
```
---

## Key Features
- Reactive API endpoints using Spring WebFlux and reactive drivers
- **Real-time Synchronization**: MongoDB change streams to Elasticsearch
- MongoDB for primary data storage
- Advanced Search Capabilities:
  - Full-text search
  - Geospatial queries
  - Aggregation operations
- Comprehensive validation
- Exception handling
- **API Documentation**: OpenAPI/Swagger UI integration

---

## Sequence Diagrams

### Restaurant Creation Flow
```mermaid
sequenceDiagram
    participant C as Client
    participant RC as RestaurantController
    participant RS as RestaurantService
    participant MR as MongoRepository
    participant ER as ESRepository
    
    C->>RC: POST /api/restaurant
    RC->>RC: Validate Request
    RC->>RS: createRestaurant()
    RS->>MR: save()
    MR-->>RS: Restaurant
    RS->>ER: index()
    ER-->>RS: Success
    RS-->>RC: Restaurant
    RC-->>C: 201 Created
```

### Search Operation Flow
```mermaid
sequenceDiagram
    participant C as Client
    participant SC as SearchController
    participant SS as SearchService
    participant ER as ESRepository
    
    C->>SC: GET /api/search
    SC->>SC: Validate Parameters
    SC->>SS: search()
    SS->>ER: search()
    ER-->>SS: SearchResults
    SS-->>SC: SearchPage
    SC-->>C: 200 OK
```
---

## Data Flow

```mermaid
flowchart LR
    Client --> RestController
    RestController --> Service
    Service --> MongoDB
    MongoDB --> ChangeStream
    ChangeStream --> Elasticsearch
    Service --> Elasticsearch
```
---
## Configuration Notes

### MongoDB
- Uses replica set for change streams
- Transaction support with `ReactiveMongoTransactionManager`
- Default database: mongoes

## Getting Started

### Prerequisites
- JDK 25+
- Docker and Docker Compose
- Maven 3.10+

---

### Running Locally
1. Start the infrastructure:
```bash
docker compose -f docker/docker-compose.yml up -d
```

2. Run the application:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### Running Tests
```bash
./mvnw clean verify
```

---

## API Documentation
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI Spec: http://localhost:8080/v3/api-docs

## Monitoring
- Actuator: http://localhost:8080/actuator
- Prometheus: http://localhost:9090

## Development Tools
- Kibana (Dev Tools Console): http://localhost:15601/app/dev_tools#/console
- Kibana (Home): http://localhost:15601/app/home
- Elasticsearch: http://localhost:9200
- Mongo Express: http://localhost:8081

### Accessing Data & Logs in Kibana (9.x)
> Note: Port `15601` is used because Windows may reserve `5601` in its excluded TCP port range.

1. **Dev Tools Console (run Elasticsearch queries):**
   - Open http://localhost:15601/app/dev_tools#/console (or click the menu **☰** → **Management** → **Dev Tools**).
   - Run queries like:
     ```
     GET _cat/indices?v
     GET /restaurant/_count
     GET /restaurant/_search
     GET /restaurant/_mapping
     ```
2. **Discover (browse application logs & indexed documents):**
   - Open http://localhost:15601/app/discover#/ (or click the menu **☰** → **Analytics** → **Discover**).
   - If shown on first load, dismiss the **Welcome to Elastic** overlay by clicking **Explore on my own**.
   - **Important (Kibana 9.x default ES|QL mode):** By default, Discover opens in **ES|QL** mode querying `FROM logs*,-logstash*,filebeat-* | SORT @timestamp DESC`, which fails with `Unknown column [@timestamp]` because logs are stored under `boot-mongodb-elasticsearch-logs-*`.
   - **Option A — Classic Discover (recommended):**
     1. Click **Switch to Classic**.
     2. In the **Data view** dropdown, select **`boot-mongodb-elasticsearch-logs`** (if it doesn't exist yet, click **Create a data view** with Name `boot-mongodb-elasticsearch-logs`, Index pattern `boot-mongodb-elasticsearch-logs-*`, Timestamp field `@timestamp`, and click **Save data view to Kibana**).
     3. Adjust the time range (top-right, e.g., **Last 15 minutes** or wider) and click **Refresh**.
   - **Option B — ES|QL mode:**
     - Replace the query with:
       ```sql
       FROM boot-mongodb-elasticsearch-logs-* | SORT @timestamp DESC
       ```

## Useful Elasticsearch Commands
- Count documents: `GET /restaurant/_count`
- Search all: `GET /restaurant/_search`
- View mapping: `GET /restaurant/_mapping`

## Configuration Properties
Key application properties:
```properties
spring.mongodb.database=mongoes
spring.mongodb.uri=mongodb://localhost:27017/mongoes?replicaSet=rs0&readPreference=primary&directConnection=true
spring.elasticsearch.uris=localhost:9200
spring.elasticsearch.socket-timeout=10s
```

## Exception Handling
The application includes global exception handling for:
- Validation errors
- Duplicate entries
- Resource not found
- General server errors

### Reference
- https://medium.com/geekculture/elastic-search-queries-hands-on-examples-fe5b2bc10c0e

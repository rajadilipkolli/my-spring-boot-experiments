# 🚀 My Spring Boot Experiments

**A comprehensive, hands-on catalog of Spring Boot integrations, architecture patterns, data access strategies, observability stacks, and high-throughput designs.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](https://opensource.org/licenses/MIT)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Reactive](https://img.shields.io/badge/Project_Reactor-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://projectreactor.io/)

---

## ✨ What This Repository Is About

Every module in this repository lives in its own standalone directory on the `main` branch. Each project isolates **one real-world engineering problem**—complete with working configuration, runnable Docker Compose setups (where needed), and focused tests—so you can explore, learn, and reuse patterns without wading through a monolith.

### 🧭 Quick Navigation

| Category | Modules | Focus Area |
| :--- | :---: | :--- |
| [🏗️ Core & Architecture](#core-architecture) | 3 | ArchUnit, Strategy Pattern, Feature Flags |
| [🗄️ Data, Databases & Search](#data-databases-search) | 5 | MongoDB, Elasticsearch, OpenSearch, jOOQ, Postgres, Redis |
| [🧩 JPA & Hibernate](#jpa-hibernate) | 10 | Envers, L2 Cache, Locks, Read Replicas, Keyset Pagination |
| [🏢 Multi-Tenancy](#multi-tenancy) | 4 | DB, Schema, Partition & Multi-DataSource Isolation |
| [⚡ Reactive (R2DBC)](#reactive-r2dbc) | 5 | Non-blocking SQL, JSON/ENUM, NOTIFY/LISTEN, Redis Cache |
| [🔺 GraphQL](#graphql) | 3 | QueryDSL, WebFlux, WebMVC |
| [🌐 HTTP & RPC Clients](#http-rpc-clients) | 5 | RestClient, WebClient, gRPC, HTTP Proxy |
| [📨 Messaging, Batch & Scheduling](#messaging-batch-scheduling) | 5 | Spring Batch 5, RabbitMQ, JobRunr, Quartz, ShedLock |
| [📊 API Docs & Observability](#api-docs-observability) | 3 | OpenAPI/Swagger, REST Docs PDF, Grafana LGTM |
| [🔥 Performance & Resilience](#performance-resilience) | 3 | 100k RPS Blueprint, Chaos Monkey, JMH |

---

## 🏗️ Core & Architecture {#core-architecture}

*Enforce clean boundaries, swap behavior cleanly at runtime, and safely roll out new features.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [ArchUnit Implementation](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-api-archunit-sample) | Write automated tests that prevent package cycles, enforce layering rules, and keep naming conventions consistent as the codebase grows. | ![ArchUnit](https://img.shields.io/badge/ArchUnit-Testing-blue?style=flat-square) `Layering Rules` `CI Guardrails` |
| [Strategy Design Pattern](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-strategy-plugin) | Replace brittle `if/else` chains with a clean, Spring-managed Strategy/Plugin registry—and compile it into a fast GraalVM native image. | ![GraalVM](https://img.shields.io/badge/GraalVM-Native-orange?style=flat-square) `Plugin Registry` `Strategy Pattern` |
| [Feature Toggles](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-togglz-sample) | Flip features on or off dynamically at runtime without redeploying, complete with a built-in toggle console. | ![Togglz](https://img.shields.io/badge/Togglz-Feature_Flags-green?style=flat-square) `Runtime Toggles` `Canary Rollouts` |

---

## 🗄️ Data, Databases & Search {#data-databases-search}

*Move beyond basic CRUD into real-time synchronization, geospatial search, type-safe SQL, and advanced caching.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [MongoDB & Elasticsearch (Reactive)](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-mongodb-elasticsearch) | Store primary documents in MongoDB and sync changes in real time to Elasticsearch using **Change Streams**. Supports full-text, geospatial, kNN/hybrid vector search, aggregations, and a full Docker stack (**ELK + Logstash + Mongo Express**). | ![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=flat-square&logo=mongodb&logoColor=white) ![Elasticsearch](https://img.shields.io/badge/Elasticsearch-005571?style=flat-square&logo=elasticsearch&logoColor=white) ![Kibana](https://img.shields.io/badge/Kibana-005571?style=flat-square&logo=kibana&logoColor=white) `Change Streams` `Logstash` |
| [OpenSearch Integration](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-opensearch-sample) | Index documents and run fast geospatial and full-text search queries against OpenSearch. | ![OpenSearch](https://img.shields.io/badge/OpenSearch-005EB8?style=flat-square&logo=opensearch&logoColor=white) `Geo Search` `Indexing` |
| [jOOQ Spring Sample](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-jooq-spring-sample) | Build compile-time checked, type-safe SQL queries using jOOQ integrated smoothly with Spring Boot. | ![jOOQ](https://img.shields.io/badge/jOOQ-SQL-00758F?style=flat-square) `Type-Safe SQL` `DSLContext` |
| [Ultimate Postgres](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-ultimate-postgres) | Use PostgreSQL as a Swiss Army knife: caching, lightweight job queues, and Pub/Sub messaging alongside relational storage. | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white) `Queue` `Cache` `Pub/Sub` |
| [Ultimate Redis](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-ultimate-redis) | Configure multiple Redis caches with custom per-cache TTLs and compare interaction patterns. | ![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white) `TTL Strategies` `Spring Cache` |

---

## 🧩 JPA & Hibernate {#jpa-hibernate}

*Deep-dive into ORM performance, auditing, concurrency control, scaling reads, and efficient pagination.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [Custom Sequence & LazyConnectionDataSourceProxy](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-data-customsequence) | Generate custom formatted IDs and delay JDBC connection borrowing until a SQL statement actually runs. | `Sequence Generators` `LazyConnectionDataSourceProxy` |
| [Hibernate Envers](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-data-envers) | Automatically audit and query historical revisions of your JPA entities with zero manual history tables. | `Auditing` `Entity History` `Envers` |
| [Multiple Data Sources](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-data-multipledatasources) | Wire multiple independent SQL databases in one app with dedicated HikariCP pools plus **Liquibase** and **Flyway** migrations. | `Multi-DataSource` `HikariCP` `Liquibase` `Flyway` |
| [Hibernate 2nd Level Cache (Redis)](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-hibernate2ndlevelcache-sample) | Offload repeated entity lookups to Redis L2 cache and verify actual SQL savings with automated query counting. | ![Redis](https://img.shields.io/badge/Redis-L2_Cache-DC382D?style=flat-square&logo=redis&logoColor=white) `Query Counting` |
| [JNDI Sample](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-jndi-sample) | Configure and consume JNDI-bound DataSources with embedded Tomcat and HikariCP. | `JNDI` `Tomcat` `HikariCP` |
| [JPA with jOOQ](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-jpa-jooq-sample) | Use JPA for domain writes and jOOQ for complex, high-performance read queries inside the same service. | `JPA` `jOOQ` `CQRS-Style` |
| [JPA Locks](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-jpa-locks) | Explore optimistic locking (`@Version`), pessimistic locks, and transaction isolation levels under contention. | `Optimistic/Pessimistic Locks` `Isolation Levels` |
| [Read Replica Postgres](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-read-replica-postgresql) | Direct writes to a primary PostgreSQL instance and route read-only transactions to a replica. | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Replica-4169E1?style=flat-square&logo=postgresql&logoColor=white) `Read/Write Split` |
| [Keyset Pagination (Blaze Persistence)](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/keyset-pagination/blaze-persistence) | Eliminate slow `OFFSET` queries using keyset pagination and dynamic filtering via Blaze Persistence. | `Keyset Pagination` `Blaze Persistence` |
| [Keyset Pagination (Spring Data JPA)](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/keyset-pagination/boot-data-window-pagination) | Implement stable, fast window/keyset pagination natively with Spring Data JPA. | `WindowIterator` `Spring Data JPA` |

---

## 🏢 Multi-Tenancy {#multi-tenancy}

*Compare the three classic SaaS tenant-isolation strategies side by side—plus hybrid multi-datasource routing.*

| Strategy | Sample | Trade-off Summary |
| :--- | :--- | :--- |
| 🗄️ **Database per Tenant** | [Database-Based Multi-Tenancy](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/multitenancy/multitenancy-db) | Highest isolation & easiest per-tenant backup; higher infra overhead. |
| 📂 **Schema per Tenant** | [Schema-Based Multi-Tenancy](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/multitenancy/schema) | Good balance of logical isolation and shared DB resources. |
| 🧩 **Shared Table (Partition)** | [Partition-Based Multi-Tenancy](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/multitenancy/partition) | Lowest cost & highest tenant density; relies on tenant discriminator filtering. |
| 🔀 **Multi-DataSource Hybrid** | [Multi-DataSource Multi-Tenancy](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/multitenancy/multidatasource-multitenancy) | Combines multiple strategies and dynamic DataSource routing in one app. |

---

## ⚡ Reactive (R2DBC) {#reactive-r2dbc}

*Build fully non-blocking, backpressure-aware database services using Spring WebFlux and R2DBC.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [Reactive Application](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-sample) | End-to-end non-blocking CRUD API from WebFlux controller down to R2DBC repository. | `WebFlux` `R2DBC` `Project Reactor` |
| [Reactive SQL with jOOQ](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-jooq-r2dbc-sample) | Write type-safe, non-blocking SQL queries combining jOOQ DSL with R2DBC drivers. | `jOOQ` `R2DBC` `Non-Blocking` |
| [PostgreSQL JSON & ENUM Columns](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-json-column) | Map PostgreSQL `JSON`/`JSONB` and custom `ENUM` types cleanly in reactive entities. | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-JSON%2FENUM-4169E1?style=flat-square&logo=postgresql&logoColor=white) `R2DBC` |
| [PostgreSQL NOTIFY/LISTEN](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-notify-listen) | Stream database change events in real time using PostgreSQL's native `NOTIFY`/`LISTEN`. | `R2DBC` `Event Streaming` |
| [Reactive Cache with Redis](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-reactive-cache) | Speed up reactive endpoints with non-blocking Redis read-through caching. | ![Redis](https://img.shields.io/badge/Redis-Reactive-DC382D?style=flat-square&logo=redis&logoColor=white) `WebFlux` |

---

## 🔺 GraphQL {#graphql}

*Compare synchronous, reactive, and QueryDSL-powered GraphQL APIs.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [GraphQL with QueryDSL](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/graphql/boot-graphql-querydsl) | Auto-wire flexible GraphQL filters directly to QueryDSL predicates for dynamic database queries. | ![GraphQL](https://img.shields.io/badge/GraphQL-E10098?style=flat-square&logo=graphql&logoColor=white) `QueryDSL` |
| [GraphQL with WebFlux](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/graphql/boot-graphql-webflux) | Serve GraphQL queries and mutations on the non-blocking reactive WebFlux runtime. | ![GraphQL](https://img.shields.io/badge/GraphQL-WebFlux-E10098?style=flat-square&logo=graphql&logoColor=white) `Reactive` |
| [GraphQL with WebMVC](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/graphql/boot-graphql-webmvc) | Build classic synchronous GraphQL APIs on top of Spring MVC. | ![GraphQL](https://img.shields.io/badge/GraphQL-WebMVC-E10098?style=flat-square&logo=graphql&logoColor=white) `Spring MVC` |

---

## 🌐 HTTP & RPC Clients {#http-rpc-clients}

*Modern ways to communicate with downstream services—REST, reactive HTTP, proxies, and binary gRPC.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [HTTP Proxy](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/httpClients/boot-http-proxy) | Forward, route, and manage HTTP requests through a Spring Boot proxy layer. | `HTTP Proxy` `Request Routing` |
| [RestClient](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/httpClients/boot-restclient) | Use Spring's modern fluent `RestClient` as a clean replacement for `RestTemplate`. | `RestClient` `HTTP Interfaces` |
| [Spring gRPC](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/httpClients/boot-spring-grpc) | Build high-performance binary RPC services and clients with Spring gRPC and Protobuf. | `gRPC` `Protocol Buffers` |
| [WebClient (MVC)](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/httpClients/boot-web-client-mvc) | Consume external APIs using `WebClient` inside a traditional Spring MVC app. | `WebClient` `Spring MVC` |
| [WebClient (WebFlux)](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/httpClients/boot-web-client-webflux) | Chain non-blocking outbound HTTP calls seamlessly in a reactive WebFlux stack. | `WebClient` `WebFlux` |

---

## 📨 Messaging, Batch & Scheduling {#messaging-batch-scheduling}

*Reliable asynchronous workflows, bulk data processing, and distributed background jobs.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [Spring Batch](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/batch-boot-jpa-sample) | Configure Spring Batch 5 jobs with JPA and manage batch metadata tables using Liquibase. | `Spring Batch 5` `Liquibase` `JPA` |
| [RabbitMQ](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-rabbitmq-thymeleaf) | Handle publisher confirms, consumer acknowledgments, Dead Letter Queues (DLQ), and inspect messages via a Thymeleaf UI. | ![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=flat-square&logo=rabbitmq&logoColor=white) `DLQ` `Thymeleaf` |
| [JobRunr Scheduler](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/scheduler/boot-scheduler-jobrunr) | Enqueue, monitor, and retry background jobs with [JobRunr](https://www.jobrunr.io/en/) and its dashboard. | `JobRunr` `Background Jobs` |
| [Quartz Scheduler](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/scheduler/boot-scheduler-quartz) | Configure robust cron-based and triggered scheduling with [Quartz](https://www.quartz-scheduler.org/). | `Quartz` `Cron Jobs` |
| [ShedLock Scheduler](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/scheduler/boot-scheduler-shedlock) | Prevent duplicate scheduled job execution across clustered instances using database-backed distributed locks. | `ShedLock` `Distributed Locking` |

---

## 📊 API Docs & Observability {#api-docs-observability}

*Document APIs clearly and gain deep visibility into logs, metrics, and distributed traces.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [OpenAPI / Swagger](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/open-api-spring-boot) | Generate OpenAPI 3 specs automatically and serve an interactive Swagger UI. | ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=flat-square&logo=swagger&logoColor=black) `OpenAPI 3` `SpringDoc` |
| [Spring REST Docs](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-rest-docs-sample) | Produce accurate, test-verified API documentation exported directly to PDF. | `Spring REST Docs` `PDF Export` |
| [Grafana LGTM Stack](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/observability/boot-grafana-lgtm) | Run a complete observability stack with **Loki** (logs), **Grafana** (dashboards), **Tempo** (traces), and **Mimir** (metrics). | ![Grafana](https://img.shields.io/badge/Grafana-F46800?style=flat-square&logo=grafana&logoColor=white) `Loki` `Tempo` `Mimir` `OpenTelemetry` |

---

## 🔥 Performance & Resilience {#performance-resilience}

*Push throughput, validate fault tolerance, and benchmark code scientifically.*

| Sample | What You'll Learn | Stack & Concepts |
| :--- | :--- | :--- |
| [High-RPS Blueprint](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-high-rps-sample) | Simplified **"100,000 RPS with Spring Boot 4"** architecture: Virtual Threads, Redis + Caffeine hot-path reads, Kafka Streams pre-aggregation, and async PostgreSQL durability writes. | ![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=flat-square&logo=apache-kafka&logoColor=white) `Virtual Threads` `Caffeine` `Redis` |
| [Chaos Engineering](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-chaos-monkey) | Inject controlled latency and exceptions with Chaos Monkey for Spring Boot to verify resilience under failure. | `Chaos Monkey` `Fault Injection` |
| [JMH Benchmark](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jmh-benchmark) | Write accurate Java microbenchmarks with JMH to measure real performance differences. | `JMH` `Benchmarking` |

---

## 🛠️ Technologies Used

| Technology | How It's Used | Featured Project(s) |
| :--- | :--- | :--- |
| ![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white) | Caching, TTL policies, L2 Cache, Reactive Cache, Hot-Path Reads | [Ultimate Redis](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-ultimate-redis), [L2 Cache](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-hibernate2ndlevelcache-sample), [Reactive Cache](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-reactive-cache), [High-RPS Blueprint](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-high-rps-sample) |
| ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white) | Relational DB, Read Replicas, JSON/ENUM, NOTIFY/LISTEN, Queues & Pub/Sub | [Ultimate Postgres](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-ultimate-postgres), [Read Replica](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-read-replica-postgresql), [JSON & ENUM](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-json-column), [NOTIFY/LISTEN](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-r2dbc-notify-listen) |
| ![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=flat-square&logo=mongodb&logoColor=white) | Primary document store with replica set & Change Streams | [MongoDB & Elasticsearch](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-mongodb-elasticsearch) |
| ![Elasticsearch](https://img.shields.io/badge/Elasticsearch-005571?style=flat-square&logo=elasticsearch&logoColor=white) | Full-text, geospatial, kNN/hybrid search & aggregations | [MongoDB & Elasticsearch](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-mongodb-elasticsearch), [OpenSearch](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-opensearch-sample) |
| ![Kafka](https://img.shields.io/badge/Kafka-231F20?style=flat-square&logo=apache-kafka&logoColor=white) ![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=flat-square&logo=rabbitmq&logoColor=white) | Async event pipelines, Kafka Streams, DLQ & publisher confirms | [High-RPS Blueprint](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-high-rps-sample), [RabbitMQ](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-rabbitmq-thymeleaf) |
| ![Grafana](https://img.shields.io/badge/Grafana-F46800?style=flat-square&logo=grafana&logoColor=white) ![Kibana](https://img.shields.io/badge/Kibana-005571?style=flat-square&logo=kibana&logoColor=white) | Logs, metrics, distributed traces & dashboards | [Grafana LGTM Stack](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/observability/boot-grafana-lgtm), [MongoDB & Elasticsearch](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-mongodb-elasticsearch) |
| **jOOQ & QueryDSL** | Type-safe SQL & dynamic query construction | [jOOQ Spring](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/boot-jooq-spring-sample), [JPA + jOOQ](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-jpa-jooq-sample), [R2DBC + jOOQ](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/r2dbc/boot-jooq-r2dbc-sample), [GraphQL + QueryDSL](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/graphql/boot-graphql-querydsl) |
| **Liquibase & Flyway** | Repeatable database schema migrations | [Multiple Data Sources](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/jpa/boot-data-multipledatasources), [Spring Batch](https://github.com/rajadilipkolli/my-spring-boot-experiments/tree/main/batch-boot-jpa-sample) |

---

## ⚙️ Build Tools & CI/CD

![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apache-maven&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat-square&logo=github-actions&logoColor=white)
![CircleCI](https://img.shields.io/badge/CircleCI-343434?style=flat-square&logo=circleci&logoColor=white)
![Jenkins](https://img.shields.io/badge/Jenkins-D24939?style=flat-square&logo=jenkins&logoColor=white)

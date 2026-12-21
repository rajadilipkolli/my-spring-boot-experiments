[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

# Spring Boot Integration Experiments

A collection of focused sample projects and experiments showcasing Spring Boot integrations, architecture patterns, and best practices—each in its own standalone module.

🌐 **Browse the full catalog on GitHub Pages:** [https://rajadilipkolli.github.io/my-spring-boot-experiments/](https://rajadilipkolli.github.io/my-spring-boot-experiments/)

---

## Table of Contents

- [Overview](#overview)
- [Projects](#projects)
  - [Core & Architecture](#core--architecture)
  - [Data, Databases & Search](#data-databases--search)
  - [JPA & Hibernate](#jpa--hibernate)
  - [Multi-Tenancy](#multi-tenancy)
  - [Reactive (R2DBC)](#reactive-r2dbc)
  - [GraphQL](#graphql)
  - [HTTP & RPC Clients](#http--rpc-clients)
  - [Messaging, Batch & Scheduling](#messaging-batch--scheduling)
  - [API Docs & Observability](#api-docs--observability)
  - [Performance & Resilience](#performance--resilience)
- [Tech Stack](#tech-stack)
- [Useful Docker Commands](#useful-docker-commands)
- [Useful Git Commands](#useful-git-commands)

---

## Overview

Each subdirectory in this repository isolates a specific Spring Boot topic so you can explore, run, and adapt it independently:

- **Wide Range of Integrations**: PostgreSQL, MySQL, Oracle, MongoDB, Elasticsearch, OpenSearch, Redis, RabbitMQ, and Kafka.
- **Observability & Monitoring**: Samples featuring Prometheus, Grafana, Loki, Tempo, Mimir, and Kibana.
- **Scalability & Resilience**: Virtual threads, high-RPS caching/streaming, Chaos Monkey, and multi-database architectures.

For individual setup instructions and endpoints, refer to each module's own `README.md`.

---

## Projects

### Core & Architecture

| Project | Description |
| :--- | :--- |
| [ArchUnit Implementation](./boot-api-archunit-sample) | Enforces architectural constraints in a Spring Boot project using ArchUnit. |
| [Strategy Design Pattern](./boot-strategy-plugin) | Implements the Strategy Pattern in Spring Boot and builds a native image. |
| [Feature Toggles](./boot-togglz-sample) | Toggles application features on or off at runtime using Togglz. |

### Data, Databases & Search

| Project | Description |
| :--- | :--- |
| [MongoDB & Elasticsearch (Reactive)](./boot-mongodb-elasticsearch) | Stores data in MongoDB and syncs it to reactive Elasticsearch via change streams. |
| [OpenSearch Integration](./boot-opensearch-sample) | Demonstrates indexing data and performing geospatial searches with OpenSearch. |
| [jOOQ Spring Sample](./boot-jooq-spring-sample) | Demonstrates type-safe SQL querying with jOOQ in a Spring Boot application. |
| [Ultimate Postgres](./boot-ultimate-postgres) | Explores PostgreSQL patterns including Cache, Queue, and Pub/Sub integrations. |
| [Ultimate Redis](./boot-ultimate-redis) | Explores Redis usage patterns with varying time-to-live (TTL) settings. |

### JPA & Hibernate

| Project | Description |
| :--- | :--- |
| [Custom Sequence & LazyConnectionDataSourceProxy](./jpa/boot-data-customsequence) | Creates custom sequence generators and optimizes database connections. |
| [Hibernate Envers](./jpa/boot-data-envers) | Tracks entity revisions using Hibernate Envers and Spring Data JPA. |
| [Multiple Data Sources](./jpa/boot-data-multipledatasources) | Configures multiple SQL databases within a single Spring Boot application. |
| [Hibernate 2nd Level Cache (Redis)](./jpa/boot-hibernate2ndlevelcache-sample) | Configures and tests Hibernate second-level caching backed by Redis. |
| [JNDI Sample](./jpa/boot-jndi-sample) | Demonstrates JNDI usage with embedded Tomcat and Hikari DataSource. |
| [JPA with jOOQ](./jpa/boot-jpa-jooq-sample) | Combines JPA and jOOQ in the same application for database operations. |
| [JPA Locks](./jpa/boot-jpa-locks) | Demonstrates database locking mechanisms and transaction isolation levels. |
| [Read Replica Postgres](./jpa/boot-read-replica-postgresql) | Writes to a primary PostgreSQL database and reads from a replica. |
| [Keyset Pagination (Blaze Persistence)](./jpa/keyset-pagination/blaze-persistence) | Implements keyset pagination and dynamic search with Blaze Persistence. |
| [Keyset Pagination (Spring Data JPA)](./jpa/keyset-pagination/boot-data-window-pagination) | Implements keyset pagination and dynamic search with Spring Data JPA. |

### Multi-Tenancy

| Project | Description |
| :--- | :--- |
| [Multi-DataSource Multi-Tenancy](./jpa/multitenancy/multidatasource-multitenancy) | Runs multi-tenant applications under multiple strategies and data sources. |
| [Database-Based Multi-Tenancy](./jpa/multitenancy/multitenancy-db) | Isolates tenants into separate databases while sharing one codebase. |
| [Partition-Based Multi-Tenancy](./jpa/multitenancy/partition) | Shares a single database and table across tenants using partitioning. |
| [Schema-Based Multi-Tenancy](./jpa/multitenancy/schema) | Isolates tenants by allocating a separate schema per tenant. |

### Reactive (R2DBC)

| Project | Description |
| :--- | :--- |
| [Reactive Application](./r2dbc/boot-r2dbc-sample) | End-to-end reactive CRUD workflow in Spring Boot using R2DBC. |
| [Reactive SQL with jOOQ](./r2dbc/boot-jooq-r2dbc-sample) | Reactive CRUD operations in Spring Boot using jOOQ and R2DBC. |
| [PostgreSQL JSON & ENUM Columns](./r2dbc/boot-r2dbc-json-column) | Demonstrates PostgreSQL JSON and ENUM column support in a reactive app. |
| [PostgreSQL NOTIFY/LISTEN](./r2dbc/boot-r2dbc-notify-listen) | Implements PostgreSQL `NOTIFY`/`LISTEN` messaging using R2DBC. |
| [Reactive Cache with Redis](./r2dbc/boot-r2dbc-reactive-cache) | Caches reactive database operations in Redis to improve performance. |

### GraphQL

| Project | Description |
| :--- | :--- |
| [GraphQL with QueryDSL](./graphql/boot-graphql-querydsl) | Integrates GraphQL with QueryDSL for flexible database querying. |
| [GraphQL with WebFlux](./graphql/boot-graphql-webflux) | Uses GraphQL alongside reactive Spring WebFlux for asynchronous processing. |
| [GraphQL with WebMVC](./graphql/boot-graphql-webmvc) | Uses GraphQL with traditional Spring MVC for synchronous processing. |

### HTTP & RPC Clients

| Project | Description |
| :--- | :--- |
| [HTTP Proxy](./httpClients/boot-http-proxy) | Implements HTTP proxy functionality for routing and managing requests. |
| [RestClient](./httpClients/boot-restclient) | Uses Spring's `RestClient` as a modern alternative to `WebClient`/`RestTemplate`. |
| [Spring gRPC](./httpClients/boot-spring-grpc) | Demonstrates gRPC communication with external services using Spring gRPC. |
| [WebClient (MVC)](./httpClients/boot-web-client-mvc) | Uses `WebClient` with Spring MVC for HTTP operations. |
| [WebClient (WebFlux)](./httpClients/boot-web-client-webflux) | Uses `WebClient` with Spring WebFlux for reactive HTTP operations. |

### Messaging, Batch & Scheduling

| Project | Description |
| :--- | :--- |
| [Spring Batch](./batch-boot-jpa-sample) | Demonstrates Spring Batch 5 with a straightforward JPA configuration. |
| [RabbitMQ](./boot-rabbitmq-thymeleaf) | Covers RabbitMQ producer acknowledgments, Dead Letter Queues, and Thymeleaf UI. |
| [JobRunr Scheduler](./scheduler/boot-scheduler-jobrunr) | Background job scheduling using [JobRunr](https://www.jobrunr.io/en/). |
| [Quartz Scheduler](./scheduler/boot-scheduler-quartz) | Job scheduling capabilities using the [Quartz Scheduler](https://www.quartz-scheduler.org/). |
| [ShedLock Scheduler](./scheduler/boot-scheduler-shedlock) | Distributed-lock scheduling ensuring only one active job runs at a time. |

### API Docs & Observability

| Project | Description |
| :--- | :--- |
| [OpenAPI / Swagger](./open-api-spring-boot) | OpenAPI specification generation and interactive Swagger UI documentation. |
| [Spring REST Docs](./boot-rest-docs-sample) | Generates PDF documentation for RESTful APIs using Spring REST Docs. |
| [Grafana LGTM Stack](./observability/boot-grafana-lgtm) | Full observability stack with Loki, Grafana, Tempo, and Mimir. |

### Performance & Resilience

| Project | Description |
| :--- | :--- |
| [High-RPS Blueprint](./boot-high-rps-sample) | Virtual threads, Redis + Caffeine hot-path reads, Kafka Streams pre-aggregation, and async DB writes. |
| [Chaos Engineering](./boot-chaos-monkey) | Applies Chaos Engineering principles with Chaos Monkey and performance tests. |
| [JMH Benchmark](./jmh-benchmark) | Microbenchmarking Java and Spring code performance using JMH. |

---

## Tech Stack

- **Languages**: Java, JavaScript, SQL
- **Frameworks**: Spring Boot, Spring Data, Spring Security, Spring WebFlux, Project Reactor
- **Data & Search**: PostgreSQL, MySQL, Oracle, MongoDB, Redis, Elasticsearch, OpenSearch
- **SQL Tooling & Migrations**: jOOQ, QueryDSL, Liquibase, Flyway
- **Messaging & Streaming**: RabbitMQ, Kafka, Kafka Streams
- **Containerization & CI/CD**: Docker, Docker Compose, GitHub Actions, CircleCI, Jenkins
- **Build Tools**: Maven, Gradle

---

## Useful Docker Commands

Start Postgres and pgAdmin:
```shell
docker compose up postgres pgadmin4
```

List running containers:
```shell
docker container ls
```

Reclaim unused volumes:
```shell
docker volume prune
```

Clean up all unused containers, images, and volumes:
```shell
docker system prune -a -f --volumes
```

---

## Useful Git Commands

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:ae3106185a849d9124bc054a5480cf2d106c247ef90ca38afdde77d280930ee7 -->

Reset local `main` to match `origin/main`. Run this only while on `main`.

**Warning:** This discards local commits on `main` that are not in `origin/main`, discards tracked changes, and deletes untracked files and directories.

```shell
test "$(git branch --show-current)" = main &&
  git fetch origin &&
  git reset --hard origin/main &&
  git clean -fd
```

<!-- /coderabbit-ai-generated:v1 -->

Stash local changes and pull from remote:
```shell
git stash
git pull
```

Revert a commit that has already been pushed to remote:
```shell
git revert $hash
```

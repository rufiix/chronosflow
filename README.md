# ChronosFlow: A Decentralized Event Streaming Platform

ChronosFlow is a highly scalable, resilient, and performant real-time event streaming and processing platform built in Java. It is designed as a multi-module Maven monorepo, following an event-driven microservices architecture.

## Architecture

The platform is composed of several microservices that communicate asynchronously via Apache Kafka.

```mermaid
graph TD
    A[Client] --> B(chronos-gateway);
    B --> C(chronos-ingestor);
    C -- events.raw --> D((Kafka));
    D -- events.raw --> E(chronos-validator);
    E -- events.validated --> D;
    E -- events.dead-letter --> D;
    D -- events.validated --> F(chronos-enricher);
    F -- events.enriched --> D;
    D -- events.enriched --> G(chronos-fraud-detector);
    D -- events.enriched --> H(chronos-storage-writer);
    G -- events.fraud-alerts --> D;
    H --> I(Elasticsearch);
    J(chronos-query-api) --> I;
    B --> J;
    K(Dashboard) -- WebSocket --> J;

    subgraph "Spring Cloud"
        L(chronos-registry);
        M(chronos-config-server);
    end

    B -.-> L;
    C -.-> L;
    E -.-> L;
    F -.-> L;
    G -.-> L;
    H -.-> L;
    J -.-> L;
```

### Services

*   **chronos-ingestor**: High-throughput, asynchronous endpoint for ingesting events.
*   **chronos-validator**: Validates and normalizes incoming events.
*   **chronos-enricher**: Enriches events with Geo-IP and User-Agent data.
*   **chronos-fraud-detector**: Real-time fraud detection using Kafka Streams.
*   **chronos-storage-writer**: Persists enriched events to Elasticsearch.
*   **chronos-query-api**: Exposes a REST API for querying events and a WebSocket for real-time fraud alerts.
*   **chronos-registry**: Service discovery using Netflix Eureka.
*   **chronos-config-server**: Centralized configuration management.
*   **chronos-gateway**: API Gateway for routing, security, and load balancing.

## Security

The `chronos-gateway` and `chronos-query-api` services are secured using OAuth2 and JWT. The default configuration in `application.yml` points to a placeholder authentication server: `https://your-auth-server.com/.well-known/jwks.json`.

To run the application, you have two options:

1.  **Use a real authentication server**:
    *   Set up an OAuth2 and OpenID Connect compliant server, such as [Keycloak](https://www.keycloak.org/).
    *   Update the `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` property in the `application.yml` files of the `chronos-gateway` and `chronos-query-api` services to point to your server's JWKS URI.

2.  **Run without security (for local development)**:
    *   Activate the `dev-unsecured` Spring profile. This can be done by setting the `SPRING_PROFILES_ACTIVE=dev-unsecured` environment variable when running the services. This profile disables the security configurations.

## Prerequisites

### GeoIP Database

The `chronos-enricher` service uses the MaxMind GeoLite2 City database to enrich events with geolocation data. This file is not included in the repository and must be downloaded manually.

1.  Download the `GeoLite2-City.mmdb` file from the [MaxMind website](httpshttps://www.maxmind.com/en/geolite2/signup).
2.  Place the downloaded file in the `chronos-enricher/src/main/resources/` directory.

## Running Locally

To run the entire platform locally, you will need Docker and Docker Compose installed.

1.  **Build the project**:
    ```bash
    mvn clean install
    ```
2.  **Start the services**:
    ```bash
    docker-compose up -d
    ```

## API Endpoints

*   **Ingest Event**: `POST /api/v1/events`
*   **Search Events**: `GET /api/v1/events/search?userId={userId}`
*   **Fraud Alerts WebSocket**: `ws://localhost:8085/api/v1/analytics/realtime`

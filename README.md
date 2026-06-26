# 🚖 UberSystem Backend - Distributed Ride-Sharing Core

An enterprise-grade, highly scalable distributed system mimicking core ride-sharing workflows. Designed using a **Microservices Architecture**, this ecosystem transitions traditional monolithic bottleneck capabilities into decoupled, autonomous services capable of independent scaling, deployment, and failure isolation.

---

## 🏗️ System Architecture Overview

The ecosystem operates on a decoupled design pattern where internal cluster services are completely isolated from the public network. Client requests are intercepted, authorized, and routed through a reactive boundary.

```text
                  [ CLIENT REQUESTS ]
                           │
                           ▼
              ┌─────────────────────────┐
              │   Spring Cloud Gateway  │ (Port: 8080)
              │  (Reactive Routing/JWT) │
              └────────────┬────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│ Discovery Svc │  │  Driver Svc   │  │   Rider Svc   │
│ (Eureka Core) │  │  (PostgreSQL) │  │  (PostgreSQL) │
│ (Port: 8761)  │  │ (Port: 8011)  │  │ (Port: 8012)  │
└───────▲───────┘  └───────▲───────┘  └───────▲───────┘
        │                  │                  │
        └──────────────────┼──────────────────┘
                           │ (Fetches Configuration)
                 ┌─────────┴─────────┐
                 │    Config Server  │ (Port: 8888)
                 │ (Git-Backed Cloud)│
                 └───────────────────┘

UberSystem/
│
├── .gitignore                         # Master control file excluding target artifacts & local configurations
├── README.md                          # Production-grade infrastructure blueprint (This file)
│
├── api-gateway/                       # Reactive edge proxy routing layer (Port: 8080)
│   ├── src/main/java/.../filter/     # Custom global reactive web security configuration
│   └── src/main/resources/            # Standard bootstrapping pointers pointing to Config Server
│
├── config-server/                     # Distributed runtime external profiles manager (Port: 8888)
│   └── src/main/resources/            # Configuration pointing directly to the Git repository properties
│
├── discovery-service/                 # Decentralized Netflix Eureka service discovery tier (Port: 8761)
│
├── Driver-Service/                    # Domain boundary governing driver state metrics (Port: 8011)
│   ├── src/main/java/.../controller/  # Driver REST endpoints
│   ├── src/main/java/.../service/     # Core database transaction processing boundaries
│   └── src/main/java/.../repository/  # JPA integration mapping layers to PostgreSQL
│
├── Rider-Service/                     # Domain boundary controlling client workflow layers (Port: 8012)
│
└── Location-Service/                  # Telemetry parsing layer tracking coordinates engine

⚙️ What Was Implemented: Point-by-Point Deep Dive
1. Centralized External Cloud Configuration (config-server)
Problem Solved: Hardcoding database credentials and service endpoints inside individual standalone jars makes modification tedious and leaks sensitive data.
Implementation: Built a Git-backed Spring Cloud Config Server. When any service boots up (Driver-Service, api-gateway), it queries the configuration server at runtime. The configuration server pulls profiles securely from a specialized Git repository to dynamically serve database URLs and server configurations.

2. Elastic Service Discovery Integration (discovery-service)
Problem Solved: In a cloud native space, container IPs fluctuate constantly. Hardcoding base URLs will result in immediate network failure.
Implementation: Configured a Netflix Eureka Registry Engine. Every microservice registers itself with its service name when initialized. Services dynamically track the health status and network ports of sibling components via heartbeat parameters without absolute address dependency.


3. Edge Proxy Routing & JWT Security Offloading (api-gateway)
Problem Solved: Having every internal service independently deserialize cryptography tokens wastes computational clock cycles and introduces an architectural vulnerability vector.
Implementation: Executed the Gateway Offloading Pattern built with a non-blocking reactive thread strategy:
The proxy intercepts incoming requests (Bearer <Token>).
A custom reactive filter decodes and signs the JSON Web Token.
If validated, the gateway performs Header Enrichment—extracting user claims and inserting an X-User-Id directly into the downstream proxy header.
Internal microservices read X-User-Id safely without duplicating expensive crypto-computation routines.

4. Decoupled Persistence Domain (Driver-Service & Rider-Service)
Problem Solved: Database coupling blocks horizontal scaling.
Implementation: Designed individual database per service topology.
Driver Domain: Houses persistence models capturing operational states (Available, On-Trip, Offline), profile details, and vehicle telemetry mappings backed by transactional integrity rules via JPA.
Rider Domain: Orchestrates identity parsing, profile variables, and history caching workflows entirely split from the driver logic layers.


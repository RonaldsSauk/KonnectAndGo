# KonnectAndGo

**Social travel coordination platform** — plan trips together, chat in real time, share your live location, and compare routes by public transport (De Lijn) or car.

Built as a team project (5 students) at Karel de Grote University of Applied Sciences and Arts, Antwerp.

![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-6DB33F?style=flat&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat&logo=docker&logoColor=white)
![Google Cloud](https://img.shields.io/badge/Google_Cloud-4285F4?style=flat&logo=googlecloud&logoColor=white)
![GitLab CI](https://img.shields.io/badge/GitLab_CI-FC6D26?style=flat&logo=gitlab&logoColor=white)

<p align="center">
  <img src="docs/login.png" width="230" alt="Login" />
  <img src="docs/map.png" width="230" alt="Event map" />
  <img src="docs/events.png" width="230" alt="Events" />
</p>

---

## Features

- **Real-time group chat** over WebSockets (STOMP/SockJS)
- **Live location sharing** with session management and automatic expiry
- **Public transport routing** — real-time De Lijn departures and route planning
- **Car routing and geocoding** via OSRM and Nominatim, shown on Leaflet maps
- **Google OAuth2 login**
- Multiple transport types implemented with the Strategy pattern
- TTL caching for external API calls
- Admin dashboard, moderator roles and a CO₂ savings tracker

## Tech stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Security (OAuth2), Spring Data JPA, WebSockets, MapStruct, Lombok |
| Frontend | Thymeleaf, Bootstrap 5, JavaScript, Leaflet.js + OpenStreetMap |
| Database | PostgreSQL |
| External APIs | De Lijn, OSRM, Nominatim |
| DevOps | Docker, GitLab CI/CD, Google Cloud (Compute Engine + Cloud SQL) |

## Architecture

![Architecture](docs/architecture.png)

## Database model

![ER diagram](docs/erd.png)

## CI/CD

The GitLab pipeline runs **provision → build → test → deploy → destroy**: it provisions the GCP infrastructure, builds and tests with Gradle, pushes a Docker image, and deploys it to a Compute Engine VM backed by Cloud SQL.

## Run locally

Requires Java 21 and Docker.

```bash
# 1. Start PostgreSQL
docker-compose up -d

# 2. Build and run
./gradlew build
./gradlew bootRun
```

The app runs at http://localhost:8080.

## Team

Ronalds Saukums · Mykola Senchurin · Alexander Sorodoc · Calin Vasilica · Maxim Cepoi

**My contributions:** frontend, De Lijn API integration, routing (OSRM/Nominatim) and map features.

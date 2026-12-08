# springboot-microservices-demo

[![CI](https://github.com/hendisantika/springboot-microservices-demo/actions/workflows/ci.yml/badge.svg)](https://github.com/hendisantika/springboot-microservices-demo/actions/workflows/ci.yml)
[![Dependabot](https://img.shields.io/badge/dependabot-enabled-025E8C?logo=dependabot)](.github/dependabot.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-6DB33F?logo=spring)

Spring Boot Microservices Demo: service discovery with **Netflix Eureka** and client-side load balancing with
**Spring Cloud LoadBalancer**.

## Architecture

```
                 ┌──────────────────────────┐
                 │     discovery-server     │
                 │  Eureka Server  :1111    │
                 └──────────▲───────▲───────┘
                  register  │       │  register / fetch registry
                            │       │
┌───────────────────────────┴──┐  ┌─┴──────────────────────────────┐
│ profile-microservice-producer│  │ profile-microservice-consumer  │
│ REST API            :2222    │◄─┤ Web UI (JSP)          :8080    │
│                              │  │ @LoadBalanced RestTemplate     │
└──────────────────────────────┘  └────────────────────────────────┘
```

| Service                         | Port | Description                                                                                   |
|---------------------------------|------|-----------------------------------------------------------------------------------------------|
| `discovery-server`              | 1111 | Eureka registry server                                                                        |
| `profile-microservice-producer` | 2222 | REST API exposing profile data, registered as `profiles-microservice-producer`                |
| `profile-microservice-consumer` | 8080 | JSP web client that calls the producer through Eureka (`http://profiles-microservice-producer`) |

## Tech Stack

- Java **25**
- Spring Boot **4.2.0**
- Spring Cloud **2026.0.0** (Netflix Eureka Server/Client, Spring Cloud LoadBalancer)
- Spring Web MVC, JSP + Jakarta JSTL (consumer is packaged as an executable **WAR**)
- JUnit Jupiter
- Maven Wrapper (Maven 3.9.16)

## Prerequisites

- JDK 25 (e.g. Temurin or Corretto)
- No local Maven installation needed: each service ships its own `mvnw`

## Build & Test

Each service is an independent Maven project:

```bash
cd discovery-server && ./mvnw verify && cd ..
cd profile-microservice-producer && ./mvnw verify && cd ..
cd profile-microservice-consumer && ./mvnw verify && cd ..
```

## Running

Start the services **in this order**, each in its own terminal:

```bash
# 1. Eureka server
cd discovery-server && ./mvnw spring-boot:run

# 2. Producer (REST API)
cd profile-microservice-producer && ./mvnw spring-boot:run

# 3. Consumer (Web UI)
cd profile-microservice-consumer && ./mvnw spring-boot:run
```

Or run the packaged artifacts:

```bash
java -jar discovery-server/target/discovery-server-0.0.1-SNAPSHOT.jar
java -jar profile-microservice-producer/target/profile-microservice-producer-0.0.1-SNAPSHOT.jar
java -jar profile-microservice-consumer/target/profile-microservice-consumer-0.0.1-SNAPSHOT.war
```

> The consumer fetches the Eureka registry every 30 seconds, so the first requests right after start-up may return
> `No instances available for profiles-microservice-producer` until the producer appears in its local registry.

## Endpoints

| URL                                        | Description                            |
|--------------------------------------------|----------------------------------------|
| http://localhost:1111                      | Eureka dashboard                       |
| http://localhost:2222/profiles             | All profiles (JSON)                    |
| http://localhost:2222/profiles/{id}        | Profile by id (JSON), e.g. `1000`      |
| http://localhost:8080                      | Consumer home page                     |
| http://localhost:8080/userProfiles         | Profile list rendered via JSP          |
| http://localhost:8080/userDetails?id=1000  | Profile details rendered via JSP       |
| http://localhost:8080/actuator/health      | Consumer health check                  |

Sample producer response:

```json
[{"userId":"1000","name":"Ajit"},{"userId":"2000","name":"Amay"},{"userId":"3000","name":"Dinesh"}]
```

## CI/CD

[GitHub Actions](.github/workflows/ci.yml) builds and tests each service in a matrix on **JDK 25 (Temurin)** for every
push and pull request to `master`, and uploads the resulting JAR/WAR as build artifacts.

## Dependency Updates

[Dependabot](.github/dependabot.yml) checks weekly (Monday 07:00 WIB) for:

- **Maven** dependencies of all three services, grouped into `spring-boot`, `spring-cloud`, `maven-plugins` and
  `jakarta` updates (major Spring Boot / Spring Cloud upgrades are handled manually)
- **GitHub Actions** versions, grouped into a single PR

## Author

**Hendi Santika**

- Email: hendisantika@gmail.com
- Telegram: [@hendisantika34](https://t.me/hendisantika34)
- Link: [s.id/hendisantika](https://s.id/hendisantika)

# HireConnect — Spring Boot Microservices Backend

A production-grade, distributed backend architecture powering the HireConnect platform, built with Spring Boot, Spring Cloud, and Docker.

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Framework** | Spring Boot 3.x / Java 17+ |
| **API Gateway** | Spring Cloud Gateway |
| **Service Discovery**| Netflix Eureka |
| **Database** | MySQL 8.0 |
| **Caching/Session** | Redis (Alpine) |
| **Containerization** | Docker & Docker Compose |
| **Code Quality** | SonarQube (backed by PostgreSQL 15) |
| **Build Tool** | Maven |

## Microservices Architecture

| Microservice | Base Route (via Gateway) | Internal Port / Notes |
| :--- | :--- | :--- |
| **api-gateway** | `(port 8080)` | Entry point for all frontend requests |
| **discovery-server**| N/A | `http://localhost:8761` (Eureka Dashboard) |
| **auth-service** | `/api/v1/auth` | JWT Auth, GitHub OAuth, Redis sessions |
| **profile-service** | `/api/v1/profiles` | Candidate & Recruiter profiles |
| **job-service** | `/api/v1/jobs` | Job postings and catalog |
| **application-service**| `/api/v1/applications` | Job applications tracking |
| **interview-service**| `/api/v1/interviews` | Interview scheduling |
| **notification-service**| `/api/v1/notifications`| Email & in-app notifications |
| **subscription-service**| `/api/v1/subscriptions`| Razorpay payment integration |
| **analytics-service**| `/api/v1/analytics` | Recruiter metrics and analytics |

## Quick Start

### Prerequisites
- Docker & Docker Compose installed
- JDK 17+ and Maven (if running locally without Docker)

### Running with Docker Compose

1. **Configure Environment Variables**
   Copy the sample environment file and fill in the required credentials:
   ```bash
   cp env.sample .env
   ```

2. **Start the Infrastructure & Services**
   Run the entire stack (Databases, Redis, Eureka, Gateway, and all Microservices):
   ```bash
   docker-compose up -d --build
   ```

3. **Verify Services**
   - Eureka Dashboard: [http://localhost:8761](http://localhost:8761)
   - API Gateway: `http://localhost:8080`
   - SonarQube: `http://localhost:9000`

### Running via PowerShell Script (Local Dev)
If you prefer running the services locally via Maven:
```powershell
./run_all.ps1
```
*(This script will sequentially clean, compile, and start all microservices using Maven)*

## Folder Structure

```text
microservice-architecture/
├── api-gateway/            # Routes incoming requests to the appropriate service
├── discovery-server/       # Eureka server for service registry
├── auth-service/           # Handles user registration, login, and JWT generation
├── profile-service/        # Manages candidate and recruiter profiles
├── job-service/            # Manages job listings
├── application-service/    # Manages job applications
├── interview-service/      # Handles interview scheduling and updates
├── notification-service/   # Sends emails and platform alerts
├── subscription-service/   # Handles Razorpay payments and plan upgrades
├── analytics-service/      # Aggregates data for recruiter dashboards
├── docker-compose.yml      # Orchestrates all services, MySQL, Redis, and SonarQube
├── build_and_dockerize.ps1 # Helper script to build and push Docker images
└── run_all.ps1             # Helper script to launch all services locally
```

## Infrastructure Components

- **MySQL**: The primary relational database. Each microservice automatically creates its own logical database on startup (e.g., `hireconnect_auth`, `hireconnect_jobs`).
- **Redis**: Used by `auth-service` for fast token/session verification and caching.
- **SonarQube**: Integrated for continuous code quality inspection.

## Third-Party Integrations
- **GitHub OAuth**: Configured in `auth-service` for social login.
- **Razorpay**: Integrated in `subscription-service` for handling premium recruiter plan payments.
- **JavaMailSender**: Utilized in `notification-service` for sending automated OTPs and alerts.

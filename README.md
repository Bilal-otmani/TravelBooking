# Elsewhere Travel

A Java 17 and Spring Boot microservices travel-booking platform with an Angular 20 client. The implementation follows the AWS EKS stack from the supplied project brief: Spring Cloud Gateway, Eureka, Config Server, OpenFeign, Resilience4j, PostgreSQL, Redis, and Kafka; Terraform, Helm, Jenkins, Prometheus, Grafana, Alertmanager, and cert-manager support deployment.

## Services

| Service | Port | Responsibility |
| --- | ---: | --- |
| Angular frontend | 4200 locally / 80 in the cluster | Flight and hotel discovery, bookings |
| API Gateway | 8080 | Entry point, service routes, circuit-breaker fallback |
| Eureka discovery | 8761 | Service registration |
| Config Server | 8888 | Centralized, native-profile configuration |
| User Service | 3001 | Registration and authentication endpoints |
| Search Service | 3002 | Flight and stay catalog, Redis cache |
| Booking Service | 3003 | Booking lifecycle and Kafka booking events |
| Payment Service | 3004 | Payment intent and status |
| Notification Service | 3005 | Kafka booking-event consumer |
| PostgreSQL | 5432 | Separate database per business service |
| Redis / Kafka | 6379 / 9092 | Search cache and asynchronous events |

## Local development

Prerequisites: Docker Desktop with its Linux engine enabled, Compose, Java 17, Maven 3.9+, Node 22 LTS, and Chrome/Chromium for the Angular browser tests. Copy `.env.example` to `.env`, replace local secrets, then run:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open <http://localhost:8080>. The Angular experience includes flight/stay search and sample destination cards. The backend APIs are routed under `/api/users`, `/api/search`, `/api/bookings`, `/api/payments`, and `/api/notifications`. Local demo catalog data is intentionally illustrative; connect a travel inventory provider before accepting real reservations or payments.

Run the frontend alone during UI work with `npm start --prefix frontend`. From the repository root, run `mvn test` for the Spring reactor and `npm run build --prefix frontend` for the Angular production build.

Account endpoints are `POST /api/users/register` and `POST /api/users/login`; passwords are hashed with BCrypt and login returns a short-lived JWT. The demo booking screen uses a guest identity and the payment service marks requests as `SIMULATED_SUCCEEDED`; this starter does not charge cards or provide production authorization policies.

## Backend guarantees

Business tables are mapped from JPA entities and managed by Hibernate; there is no checked-in table schema. `database/init.sql` only creates the separate local databases. Each service controls its own persistence model.

Login and registration plus the read-only search catalog are the only anonymous API routes. Other business APIs require `Authorization: Bearer <token>`. Booking creation also requires an `Idempotency-Key`; retries with the same key and payload return the original booking, while reusing it for different input returns `409 Conflict`. Hibernate's `@Version` rejects stale concurrent booking updates. A unique payment per booking and a booking-stable processor idempotency key prevent duplicate payment attempts. The included payment processor is simulated and can be replaced through the `PaymentProcessor` interface.

GitHub Actions runs the Maven verification suite, Angular browser tests and production build, Helm lint, and Terraform format/validation on pushes and pull requests to `main`.

To stop the local stack, run `docker compose down`. To remove local database volumes too, run `docker compose down -v`.

## AWS deployment

1. Configure AWS credentials and initialize `terraform/aws` with an S3 backend for team use (the checked-in backend is intentionally local).
2. Apply the Terraform VPC, EKS, managed node group, and ECR resources.
3. Build and push service images to ECR, then install the Helm chart in `travelbooking`.
4. Install AWS Load Balancer Controller and the Prometheus Operator. Apply monitoring rules and cert-manager resources.
5. Set the DNS name, email, and an ACM certificate ARN or use the included Let's Encrypt issuer before exposing the ingress.

See `terraform/aws/README.md` and `helm/travelbooking/README.md`. Cloud resources can incur charges; review Terraform plans and AWS pricing before applying.

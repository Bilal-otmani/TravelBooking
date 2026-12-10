# Local databases

`docker compose` starts PostgreSQL and initializes one logical database per business service: `userdb`, `searchdb`, `bookingdb`, `paymentdb`, and `notificationdb`. Each service connects only to its own database. For production AWS environments, use private, encrypted RDS databases and credentials from AWS Secrets Manager rather than the local Compose passwords.

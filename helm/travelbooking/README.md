# Helm chart

The chart deploys the nine Spring/Angular workloads, ClusterIP services, CPU-based HPAs, a single-node local PostgreSQL/Kafka/Redis data tier, and an HTTPS Ingress for the app and API. Install an ingress-nginx controller and cert-manager with a `letsencrypt-prod` ClusterIssuer before enabling public ingress.

```powershell
helm lint helm/travelbooking
helm upgrade --install travelbooking helm/travelbooking `
  --namespace travelbooking --create-namespace `
  --set global.imageRegistry=123456789012.dkr.ecr.us-east-1.amazonaws.com/travelbooking-eks `
  --set global.imageTag=1.0.0 `
  --set global.domain=travel.example.com `
  --set global.postgresPassword='REPLACE_ME' `
  --set global.jwtSecret='REPLACE_WITH_A_RANDOM_SECRET_OF_32_CHARS' `
  --wait
```

For production, disable the in-cluster data tier and use private, encrypted AWS RDS, ElastiCache and MSK. The included single-replica databases are a demonstrator, not an HA or disaster-recovery design. Supply secrets through External Secrets Operator/Secrets Manager, not plaintext Helm values. Apply a valid DNS name and ACME email before requesting certificates.

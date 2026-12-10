# AWS EKS infrastructure

Terraform provisions a three-AZ VPC, private EKS managed nodes, an EKS control plane, and scanned immutable ECR repositories for the platform services. The cluster endpoint is not open to the internet by default: its public CIDR allowlist defaults to loopback only. Set `cluster_endpoint_public_access_cidrs` to your trusted admin IP ranges before using `kubectl` remotely.

```powershell
terraform init
terraform fmt -check -recursive
terraform validate
terraform plan -out travelbooking.tfplan
terraform apply travelbooking.tfplan
```

The starter uses local Terraform state. For shared or production use, migrate state to an encrypted, versioned S3 bucket with DynamoDB locking before applying. Review the plan and AWS costs carefully; NAT Gateway, EKS control plane, and EC2 nodes incur ongoing charges. Database, Kafka, Redis and public ingress are deployed separately by the Helm chart in this starter; a production environment should prefer managed RDS, MSK and ElastiCache with private networking and AWS Load Balancer Controller.

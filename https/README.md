# HTTPS

Install ingress-nginx and cert-manager on EKS, update `https/cluster-issuer.yaml` with an operational email, and create the issuer. Point the domain in Helm values at the ingress load balancer DNS name before enabling the chart Ingress. cert-manager will issue and renew the Let's Encrypt certificate through HTTP-01.

```powershell
kubectl apply -f https/cluster-issuer.yaml
kubectl get clusterissuer letsencrypt-prod
kubectl -n travelbooking get certificate,challenge
```

Keep the ingress load balancer reachable on ports 80 and 443 for ACME validation and HTTP-to-HTTPS redirection. For production AWS edge TLS termination, use ACM with AWS Load Balancer Controller instead and do not expect an ALB to consume cert-manager's Kubernetes TLS Secret directly.

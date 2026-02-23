# Kubernetes Deployment Pack (Simple + Detailed)

This folder gives you a practical Kubernetes starter for your full project:

- Infra: MongoDB, MySQL (order + inventory), ZooKeeper, Kafka, Schema Registry, Keycloak DB, Keycloak
- Apps: product-service, inventory-service, order-service, notification-service, api-gateway
- Networking: Services + Ingress (`microservices.local`)

## 1) What you must do before deploy

1. Build and push your service images (or update image names in `30-34` YAML files).
2. Have a Kubernetes cluster running.
3. Have NGINX Ingress Controller installed.
4. Have `kubectl` configured to your cluster.

Image names currently expected:
- `13tashu/new-product-service:1.0.0`
- `13tashu/new-inventory-service:1.0.0`
- `13tashu/new-order-service:1.0.0`
- `13tashu/new-notification-service:1.0.0`
- `13tashu/new-api-gateway:1.0.0`

## 2) Deploy command

From repo root:

```powershell
./k8s/deploy.ps1
```

What this script does:
- Creates namespace `microservices`
- Creates/updates Keycloak realm configmap from your existing `api-gateway/docker/keycloak/realms/realm-export.json`
- Applies all manifests in order
- Waits for deployments to roll out

## 3) Access

- Internal gateway service: `api-gateway.microservices.svc.cluster.local:9000`
- Ingress host: `http://microservices.local`

If local testing with ingress, add host entry:
- `microservices.local -> <ingress-controller-ip>`

## 4) Why these changes were needed

- Your code had `localhost` assumptions that break in Kubernetes.
  - Fixed by using service URLs from env/properties.
- Kubernetes needs service discovery by DNS names (`product-service`, `inventory-service`, etc.).
- JWT issuer and Kafka/schema registry also need in-cluster endpoints.

## 5) Important production notes

This is a strong starter, not final production hardening.
Next production steps:
1. Move plaintext secrets to a secure secret manager.
2. Add proper persistent storage classes + backups.
3. Add resource requests/limits tuned per service.
4. Add HPA/autoscaling and PodDisruptionBudgets.
5. Add TLS cert management for ingress.
6. Add Kafka/DB operators or managed services.

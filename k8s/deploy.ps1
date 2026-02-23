param(
  [string]$Namespace = "microservices"
)

$ErrorActionPreference = "Stop"

Write-Host "Applying namespace..."
kubectl apply -f "$PSScriptRoot/00-namespace.yaml"

Write-Host "Creating/updating Keycloak realm configmap from existing realm export..."
kubectl -n $Namespace create configmap keycloak-realm `
  --from-file=realm-export.json="$PSScriptRoot/../api-gateway/docker/keycloak/realms/realm-export.json" `
  --dry-run=client -o yaml | kubectl apply -f -

Write-Host "Applying all Kubernetes manifests..."
Get-ChildItem "$PSScriptRoot/*.yaml" |
  Where-Object { $_.Name -ne "00-namespace.yaml" } |
  Sort-Object Name |
  ForEach-Object { kubectl apply -f $_.FullName }

Write-Host "Waiting for key deployments..."
$deployments = @(
  "mongo", "mysql-order", "mysql-inventory", "zookeeper", "kafka", "schema-registry",
  "keycloak-db", "keycloak", "product-service", "inventory-service", "order-service",
  "notification-service", "api-gateway"
)

foreach ($d in $deployments) {
  kubectl -n $Namespace rollout status deployment/$d --timeout=240s
}

Write-Host "Done. If using local machine DNS, map microservices.local to your ingress IP in hosts file."

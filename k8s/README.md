# Data Tier (Kubernetes)

This folder defines the **Data Tier** when running on Kubernetes:

- **PostgreSQL**: `postgres-statefulset.yaml` + `postgres-service.yaml`
  - data persisted via a PVC (volumeClaimTemplates: `pgdata`)
  - credentials from `postgres-configmap.yaml` and `postgres-secret.yaml`
- **/media storage**: `media-pvc.yaml` — a PersistentVolumeClaim to be mounted into the **application tier** at `/media`.

> Note: `/media` is **storage**, not a pod. It is mounted into the backend deployment via a volume.

## Deploy
```bash
kubectl apply -f postgres-secret.yaml
kubectl apply -f postgres-configmap.yaml
kubectl apply -f postgres-statefulset.yaml
kubectl apply -f postgres-service.yaml

kubectl apply -f media-pvc.yaml
```

Your backend deployment should set:
- `SPRING_PROFILES_ACTIVE=k8s`
- DB env vars pointing to `postgres` service (host) and `5432` (port).

Deploy (Docker Compose & Kubernetes)

1) Deploy via Docker Compose (recommended for testing / small infra)

- Build and run locally (or on a remote server with Docker):

```bash
# from repo root
docker compose up -d --build
```

- Environment notes:
  - PostgreSQL and MinIO are included in `docker-compose.yml`.
  - Access API at `http://<host>:8080`.
  - MinIO console: `http://<host>:9001` (user/minioadmin by default).

- To update image from registry and restart:

```bash
docker compose pull
docker compose up -d
```

2) Deploy to Kubernetes (basic guideline)

- Build image and push to registry (GHCR or Docker Hub), then create Kubernetes manifests.
- Example manifests are not included; quick steps:

```bash
# push image to GHCR or Docker Hub with tag
# then on cluster
kubectl create namespace music-api
kubectl apply -f k8s/postgres-deployment.yaml
kubectl apply -f k8s/minio-deployment.yaml
kubectl apply -f k8s/music-api-deployment.yaml
kubectl apply -f k8s/music-api-service.yaml
```

- Consider using `Helm` for templating and secrets management (sealed-secrets or external vault).

3) Configuration & Secrets

- In production, never store credentials in plain `docker-compose.yml` — use environment variables from a secrets manager or Docker secrets.
- For Kubernetes use `Secrets` and mount them as env vars.

4) Health & Readiness

- The API exposes actuator endpoints to be used by orchestrators for liveness/readiness checks.

5) Scaling

- For horizontal scaling, ensure MinIO and Postgres are configured with persistent storage and replication as required.


If you want, eu crio manifests mínimos `k8s/` para rodar em um cluster local (Kind / Minikube) usando o image publishado no GHCR. Diga se quer que eu gere esses manifests agora.

Kubernetes manifests (minimal)

Apply all manifests:

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/postgres-deployment.yaml
kubectl apply -f k8s/minio-deployment.yaml
kubectl apply -f k8s/music-api-deployment.yaml
```

Notes:
- Edit `k8s/music-api-deployment.yaml` and replace `<REPO_OWNER>` with your GitHub org/user or image registry path (or use the image you published via the workflow).
- On local clusters (Kind/Minikube) the `LoadBalancer` service may map to a NodePort; use `minikube service music-api -n music-api --url` or `kubectl port-forward` to access.
- Secrets are created with sensible defaults; update `k8s/secrets.yaml` before applying for production.

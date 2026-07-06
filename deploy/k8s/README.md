# DataHub K8s 部署说明

本目录提供 DataHub 在 Kubernetes 上的部署清单（YAML）。所有资源部署在 `datahub` 命名空间下。

## 文件清单

| 文件 | 用途 |
| --- | --- |
| `namespace.yaml` | 创建 datahub 命名空间 |
| `configmap.yaml` | 应用非敏感配置（中间件服务名、端口等） |
| `secret.yaml` | 敏感信息（密码、密钥、API Key），base64 编码占位值 |
| `postgres-statefulset.yaml` | PostgreSQL StatefulSet + Service + PVC(10Gi) |
| `redis-statefulset.yaml` | Redis StatefulSet + Service + PVC(5Gi) |
| `milvus-deployment.yaml` | Milvus standalone + etcd + minio |
| `backend-deployment.yaml` | 后端 Deployment(2副本) + Service(8080) + 探针 |
| `ai-service-deployment.yaml` | AI 服务 Deployment(2副本) + Service(8081) + 探针 |
| `frontend-deployment.yaml` | 前端 Deployment(2副本) + Service(80) + nginx ConfigMap |
| `ingress.yaml` | 统一入口路由：/ → frontend、/api → backend、/ai → ai-service |

## 前置条件

1. 已有 K8s 集群（1.20+），且已安装 Ingress 控制器（nginx-ingress 或 traefik）。
2. 集群支持动态 PV 供给（StatefulSet 的 PVC 会自动绑定），或手动创建 PV。
3. 已构建并推送应用镜像到镜像仓库，并替换以下文件中的镜像名：
   - `backend-deployment.yaml`：`datahub/backend:latest`
   - `ai-service-deployment.yaml`：`datahub/ai-service:latest`
   - `frontend-deployment.yaml`：`datahub/frontend:latest`
4. **务必修改** `secret.yaml` 中的占位值为真实密钥（用 `echo -n '真实值' | base64` 生成）。

## 部署步骤（按顺序执行）

```bash
cd deploy/k8s

# 1. 创建命名空间
kubectl apply -f namespace.yaml

# 2. 创建配置与密钥
kubectl apply -f configmap.yaml
kubectl apply -f secret.yaml

# 3. 部署中间件（Postgres / Redis / Milvus）
kubectl apply -f postgres-statefulset.yaml
kubectl apply -f redis-statefulset.yaml
kubectl apply -f milvus-deployment.yaml

# 等待中间件就绪
kubectl -n datahub rollout status statefulset/postgres
kubectl -n datahub rollout status statefulset/redis
kubectl -n datahub rollout status deployment/milvus

# 4. 部署应用
kubectl apply -f backend-deployment.yaml
kubectl apply -f ai-service-deployment.yaml
kubectl apply -f frontend-deployment.yaml

# 5. 部署 Ingress
kubectl apply -f ingress.yaml
```

## 验证

```bash
# 查看所有资源
kubectl -n datahub get all

# 查看 Pod 状态
kubectl -n datahub get pods -o wide

# 访问测试（将 datahub.local 加入 hosts，或直接用 NodePort/端口转发）
kubectl -n datahub port-forward svc/frontend 8080:80
# 浏览器访问 http://localhost:8080
```

## 清理

```bash
kubectl delete namespace datahub
```

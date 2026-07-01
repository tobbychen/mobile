# Matrix Synapse K8s 部署指南

## 概述

本配置用于在 K8s + Istio 环境中部署 Matrix Synapse 服务器。

## 版本信息

- Synapse: `matrixdotorg/synapse:v1.99.0`
- PostgreSQL: `postgres:15-alpine`
- Redis: `redis:7-alpine`

## 部署顺序

```bash
# 1. 创建 namespace 和基础配置
kubectl apply -f 00-namespace.yaml
kubectl apply -f 01-configmap.yaml
kubectl apply -f 02-secret.yaml

# 2. 创建数据库和缓存
kubectl apply -f 03-postgres.yaml
kubectl apply -f 04-redis.yaml

# 等待数据库就绪
kubectl wait --for=condition=available pod/synapse-db-0 -n matrix --timeout=120s

# 3. 创建 Synapse 服务
kubectl apply -f 05-synapse.yaml

# 4. 创建 Istio 路由
kubectl apply -f 06-istio.yaml
kubectl apply -f 07-auth.yaml
```

## 访问地址

部署成功后，通过以下地址访问：

| 服务 | 地址 |
|------|------|
| Matrix Client API | `http://matrix.testdns.com:80` (通过Istio) |
| Matrix Federation | `matrix.testdns.com:8448` (需额外配置) |

## 前置要求

1. Istio IngressGateway 已部署并运行
2. `keycloak.testdns.com:8888` 可访问 (用于 OIDC 认证)
3. 域名解析已配置:
   ```
   127.0.0.1 matrix.testdns.com
   ```

## Keycloak 配置

部署前需要在 Keycloak 中创建客户端：

1. 进入 Keycloak 管理控制台: `http://keycloak.testdns.com:8888`
2. 选择 realm: `istio`
3. 创建客户端:
   - Client ID: `matrix-synapse`
   - Client Protocol: `openid-connect`
   - Access Type: `confidential`
   - Valid Redirect URIs: `https://matrix.company.internal:8448/_oidc/callback`
4. 获取客户端密钥并更新 `02-secret.yaml`

## 验证部署

```bash
# 检查 Pod 状态
kubectl get pods -n matrix

# 查看 Synapse 日志
kubectl logs -n matrix -l app=synapse -f

# 测试 API
curl http://matrix.testdns.com/_matrix/client/versions
```

## 清理

```bash
kubectl delete -n matrix -f .
```

## 注意事项

1. **mTLS**: 当前配置使用 PERMISSIVE 模式，开发环境可正常访问
2. **存储**: 使用 local-path-provisioner 的默认存储类
3. **密码**: 生产环境请修改 `02-secret.yaml` 中的密码

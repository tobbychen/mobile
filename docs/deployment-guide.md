# 企业移动端安全 VPN+IM 系统 - 后端部署文档

## 文档信息
- 版本: v1.0
- 日期: 2026-06-15
- 适用环境: K8s dev 环境 + WSL2

## 部署概览

系统由三个核心组件构成：

| 组件 | 部署位置 | 作用 | 端口 |
|------|---------|------|------|
| OpenVPN | WSL2 | VPN 服务端 | UDP 1194 |
| Keycloak | K8s (default ns) | SSO 身份提供者 | HTTPS 8443 |
| Synapse | K8s (matrix ns) | Matrix IM 服务 | HTTP 8008 |

## 部署顺序

```
1. Keycloak 部署 (在 K8s 中)
   ↓
2. OpenVPN 部署 (在 WSL 中)
   ↓
3. Synapse 部署 (在 K8s 中, 依赖 Keycloak)
   ↓
4. 端到端验证
```

**重要：** 部署顺序很重要。Keycloak 必须先于 Synapse，因为 Synapse 在启动时会调用 Keycloak 的 OIDC endpoint。

---

## 第一步: Keycloak 部署

### 1.1 准备工作

#### 1.1.1 生成自签名证书 (支持多域名)

```bash
# 创建证书目录
mkdir -p /tmp/keycloak-certs
cd /tmp/keycloak-certs

# 生成证书和私钥，包含所有需要的 SAN
openssl req -x509 -newkey rsa:2048 -nodes -days 365 \
  -keyout keycloak-https.key \
  -out keycloak-https.crt \
  -subj "/CN=keycloak.testdns.com/O=Company/C=CN" \
  -addext "subjectAltName=DNS:keycloak.testdns.com,DNS:keycloak.default.svc.cluster.local,DNS:keycloak.default.svc.cluster,DNS:keycloak.default,DNS:keycloak,IP:127.0.0.1,IP:10.96.91.65"

# 验证 SAN
openssl x509 -in keycloak-https.crt -text -noout | grep -A1 "Subject Alternative"
```

**重要：** 证书必须包含 `keycloak.default.svc.cluster.local` 作为 SAN，否则 Synapse 在容器内部使用集群 DNS 访问 Keycloak 时会因主机名不匹配导致证书验证失败。

#### 1.1.2 创建 K8s Secret 和 ConfigMap

```bash
# 创建 Keycloak TLS Secret
kubectl create secret tls keycloak-tls-secret -n default \
  --cert=/tmp/keycloak-certs/keycloak-https.crt \
  --key=/tmp/keycloak-certs/keycloak-https.key

# 创建 Synapse 用的 CA ConfigMap (在 matrix 命名空间)
kubectl create namespace matrix --dry-run=client -o yaml | kubectl apply -f -
kubectl create configmap keycloak-ca -n matrix \
  --from-file=ca.crt=/tmp/keycloak-certs/keycloak-https.crt
```

### 1.2 部署 Keycloak

```bash
# 创建数据持久化 PVC (在 default 命名空间)
cat << 'EOF' | kubectl apply -f -
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: keycloak-data
  namespace: default
spec:
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 1Gi
EOF

# 创建 Keycloak 凭据 Secret
kubectl create secret generic keycloak -n default \
  --from-literal=KEYCLOAK_ADMIN=admin \
  --from-literal=KEYCLOAK_ADMIN_PASSWORD=admin \
  --dry-run=client -o yaml | kubectl apply -f -
```

应用 Keycloak Deployment 和 Service：

```yaml
# /tmp/keycloak-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: keycloak
  namespace: default
spec:
  replicas: 1
  selector:
    matchLabels:
      app: keycloak
  template:
    metadata:
      labels:
        app: keycloak
    spec:
      containers:
        - name: keycloak
          image: quay.io/keycloak/keycloak:23.0
          args:
            - start-dev
            - --https-certificate-file=/etc/x509/https/tls.crt
            - --https-certificate-key-file=/etc/x509/https/tls.key
            - --https-port=8443
            - --hostname=keycloak.testdns.com
            - --hostname-strict=false
            - --hostname-strict-https=false
          envFrom:
            - secretRef:
                name: keycloak
          ports:
            - name: https
              containerPort: 8443
          volumeMounts:
            - name: keycloak-certs
              mountPath: /etc/x509/https
              readOnly: true
            - name: keycloak-data
              mountPath: /opt/keycloak/data
      volumes:
        - name: keycloak-certs
          secret:
            secretName: keycloak-tls-secret
        - name: keycloak-data
          persistentVolumeClaim:
            claimName: keycloak-data
---
apiVersion: v1
kind: Service
metadata:
  name: keycloak
  namespace: default
spec:
  type: ClusterIP
  selector:
    app: keycloak
  ports:
    - name: https
      port: 8443
      targetPort: 8443
```

```bash
kubectl apply -f /tmp/keycloak-deployment.yaml

# 等待 Keycloak 就绪 (大约需要 60-90 秒)
kubectl wait --for=condition=ready pod -l app=keycloak -n default --timeout=180s
```

### 1.3 配置 Keycloak Realm 和 Client

通过 port-forward 访问 Keycloak 管理界面：

```bash
kubectl port-forward -n default svc/keycloak 9443:8443 &
```

访问 `https://localhost:9443`，使用 admin/admin 登录。

#### 1.3.1 创建 Realm

1. 左侧菜单点击 "Create Realm"
2. Realm name: `istio`
3. Enabled: ON
4. 点击 "Create"

#### 1.3.2 创建 OIDC Client

1. 在 `istio` realm 中，导航到 "Clients" → "Create client"
2. General Settings:
   - Client type: OpenID Connect
   - Client ID: `matrix-synapse`
   - Name: Matrix Synapse
   - 点击 "Next"
3. Capability config:
   - Client authentication: ON
   - Standard flow: ON
   - Direct access grants: OFF
   - 点击 "Next"
4. Login settings:
   - Root URL: `https://matrix.company.internal:8448`
   - Valid redirect URIs: `https://matrix.company.internal:8448/_oidc/callback`
   - Valid post logout redirect URIs: `+`
   - Web origins: `+`
   - 点击 "Save"

5. 记录 Client Secret (在 "Credentials" 标签页)

```bash
# 更新 Secret 以包含 OIDC client secret
kubectl create secret generic synapse-secrets -n matrix \
  --from-literal=OIDC_CLIENT_SECRET=<从Keycloak获取的secret> \
  --dry-run=client -o yaml | kubectl apply -f -
```

#### 1.3.3 创建测试用户

1. 导航到 "Users" → "Add user"
2. Username: testuser
3. Email: testuser@company.com
4. First name: Test
5. Last name: User
6. Email verified: ON
7. 点击 "Create"
8. 在 "Credentials" 标签页设置密码: Test123!

### 1.4 验证 Keycloak

```bash
# 测试从 WSL 访问 (需要 /etc/hosts 包含 keycloak.testdns.com → 127.0.0.1)
echo "127.0.0.1 keycloak.testdns.com" | sudo tee -a /etc/hosts

# 验证
curl -k https://localhost:9443/realms/istio/.well-known/openid-configuration | python3 -m json.tool | head -20
```

---

## 第二步: OpenVPN 部署 (WSL)

### 2.1 部署脚本

部署脚本位于 `scripts/deploy-openvpn-wsl.sh`。

```bash
sudo bash scripts/deploy-openvpn-wsl.sh
```

### 2.2 启动和管理

```bash
# 启动 OpenVPN
sudo openvpn --config /opt/openvpn/data/server.conf --daemon

# 检查状态
ps aux | grep openvpn | grep -v grep

# 查看日志
tail -f /var/log/openvpn.log

# 查看连接状态
cat /var/log/openvpn-status.log
```

### 2.3 生成客户端配置

客户端配置位于 `/opt/openvpn/data/client.conf`，包含：
- 服务器地址 (WSL IP)
- CA 证书
- TLS-Auth 密钥

**注意：** WSL 重启后需要手动重启 OpenVPN 服务。

---

## 第三步: Synapse 部署

### 3.1 部署基础设施

```bash
# 应用 namespace、ConfigMap、Secret、Postgres、Redis
cd k8s/synapse
kubectl apply -f 00-namespace.yaml
kubectl apply -f 01-configmap.yaml
kubectl apply -f 02-secret.yaml
kubectl apply -f 03-postgres.yaml
kubectl apply -f 04-redis.yaml
```

### 3.2 关键: 修改 Synapse Deployment 以支持 Keycloak CA

**重要：** Synapse 使用 Twisted 异步 HTTP 客户端，不读取 `REQUESTS_CA_BUNDLE` 环境变量。必须在容器启动时将 Keycloak CA 证书安装到系统 CA 存储。

修改 `k8s/synapse/05-synapse.yaml`，在 Synapse container 中添加：

```yaml
spec:
  template:
    spec:
      containers:
        - name: synapse
          image: matrixdotorg/synapse:v1.99.0
          command:
            - sh
            - -c
            - |
              cp /etc/synapse/ca-bundle/ca.crt /etc/ssl/certs/keycloak-ca.pem
              update-ca-certificates 2>&1
              exec python3 -m synapse.app.homeserver --config-path /etc/synapse/homeserver.yaml
          volumeMounts:
            - name: synapse-config
              mountPath: /etc/synapse
              readOnly: true
            - name: synapse-data
              mountPath: /var/lib/synapse
            - name: ca-bundle
              mountPath: /etc/synapse/ca-bundle
              readOnly: true
      volumes:
        - name: synapse-config
          configMap:
            name: synapse-config
        - name: synapse-data
          emptyDir: {}
        - name: ca-bundle
          configMap:
            name: keycloak-ca
```

### 3.3 应用 Synapse

```bash
kubectl apply -f 05-synapse.yaml
kubectl apply -f 06-istio.yaml
kubectl apply -f 07-auth.yaml

# 等待 Synapse 就绪
kubectl wait --for=condition=ready pod -l app=synapse -n matrix --timeout=120s
```

### 3.4 验证 OIDC 初始化成功

```bash
# 检查日志中是否有 OIDC 成功初始化的信息
kubectl logs -n matrix -l app=synapse -c synapse | grep -i "openid-configuration"
# 应该看到: Received response to GET ...openid-configuration: 200
```

---

## 第四步: 端口转发 (开发测试用)

```bash
# 启动 port-forward (在后台运行)
kubectl port-forward -n matrix svc/synapse 8008:8008 &
kubectl port-forward -n default svc/keycloak 9443:8443 &
kubectl port-forward -n istio-system svc/istio-ingressgateway 8888:80 &

# 验证
curl -k https://localhost:9443/realms/istio/.well-known/openid-configuration | head
curl http://localhost:8008/_matrix/client/versions
```

---

## 第五步: 端到端验证

### 5.1 网络连通性测试

```bash
# 从 WSL 测试
curl -k https://keycloak.testdns.com:9443/realms/istio/.well-known/openid-configuration | head
curl http://localhost:8008/_matrix/client/versions
```

### 5.2 OIDC 登录测试

1. 浏览器访问 `https://keycloak.testdns.com:9443/realms/istio/account`
2. 使用 testuser / Test123! 登录
3. 验证登录成功

### 5.3 Synapse OIDC 集成测试

1. 浏览器访问 `https://matrix.company.internal:8448/_matrix/client/r0/login/sso/redirect/idp_id?redirectUrl=https://matrix.company.internal:8448/`
2. 验证重定向到 Keycloak
3. 使用 testuser / Test123! 登录
4. 验证重定向回 Synapse 并创建用户

---

## 常见问题排查

### Q1: Synapse 启动超时 "RequestTimedOutError"

**原因：** 证书验证失败
**解决：** 检查 `keycloak-ca` ConfigMap 中的证书是否包含正确的 SAN。

### Q2: 证书主机名不匹配

**错误信息：** `Hostname mismatch, certificate is not valid for 'keycloak.default.svc.cluster.local'`
**解决：** 重新生成证书，确保 SAN 包含所有需要的域名。

### Q3: Twisted 客户端证书验证失败

**原因：** Twisted 不读取 `REQUESTS_CA_BUNDLE`
**解决：** 使用 `update-ca-certificates` 将 CA 证书安装到系统存储。

### Q4: OIDC 超时但手动测试正常

**原因：** 容器内网络问题或 DNS 解析问题
**解决：** 检查 Pod 的 DNS 配置和网络策略。

---

## 关键配置摘要

### Keycloak 证书 SAN 要求

```
DNS:keycloak.testdns.com
DNS:keycloak.default.svc.cluster.local
DNS:keycloak.default.svc.cluster
DNS:keycloak.default
DNS:keycloak
IP:127.0.0.1
IP:10.96.91.65 (Keycloak ClusterIP)
```

### Synapse OIDC 配置

```yaml
oidc_providers:
  - idp_id: keycloak
    issuer: https://keycloak.default.svc.cluster.local:8443/realms/istio
    client_id: matrix-synapse
    client_secret: <from-keycloak>
    callback_url: https://matrix.company.internal:8448/_oidc/callback
    scopes:
      - openid
      - profile
      - email
```

### Keycloak Client 配置

- Client ID: `matrix-synapse`
- Valid redirect URIs: `https://matrix.company.internal:8448/_oidc/callback`
- Web origins: `+`
- Standard flow: ON
- Client authentication: ON

---

## 端口分配

| 服务 | 内部端口 | 外部访问 (WSL) |
|------|---------|---------------|
| Synapse | 8008 | localhost:8008 (port-forward) |
| Keycloak | 8443 | localhost:9443 (port-forward) |
| OpenVPN | 1194/UDP | WSL IP:1194 |
| Istio Gateway | 80/443 | localhost:8888 (port-forward) |

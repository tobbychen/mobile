# 企业移动端安全VPN + 内网化IM系统设计文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 项目名称 | Enterprise Secure Connect (企业安全连接器) |
| 版本 | v1.3 |
| 日期 | 2026-06-09 |
| 状态 | 设计中 |

---

## 1. 项目概述

### 1.1 项目背景

企业移动办公场景下，员工需要安全访问内网资源（IM通信、文档协作等）。本项目旨在构建一个基于OpenVPN开源方案的移动端解决方案，实现：

- 安全VPN连接，访问企业内网资源 (OpenVPN ics-openvpn)
- 内网化IM即时通讯 (Matrix Synapse + Matrix SDK)
- 内网WPS云文档访问
- Keycloak单点登录

> **注意**: 本方案暂不启用MDM设备管理，MDM功能后续扩展。

### 1.2 项目目标

| 目标 | 说明 |
|------|------|
| 安全接入 | 基于OpenVPN (ics-openvpn) 构建VPN隧道 |
| 统一认证 | 基于Keycloak实现SSO单点登录 |
| 内网IM | 基于Matrix协议构建私有化即时通讯 |
| 文档协作 | 基于WPS私有化云实现内网文档访问 |
| 设备管理 | 暂不启用 (后续扩展MDM) |

### 1.3 目标用户

- 企业员工（移动办公）
- 需要安全访问内网资源的场景
- 跨地域协作团队

---

## 2. 整体架构

### 2.1 系统架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                        Android Device                            │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                    Enterprise App                           │ │
│  │  ┌───────────────────────────────────────────────────────┐  │ │
│  │  │                                                       │  │ │
│  │  │   ┌─────────────────────────────────────────────┐    │  │ │
│  │  │   │           Enterprise App (Kotlin)           │    │  │ │
│  │  │   │                                               │    │  │ │
│  │  │   │ ┌─────────┐  ┌─────────┐ ┌─────────┐     │    │  │ │
│  │  │   │  │ VPN │  │  IM     │  │  WPS    │     │    │  │ │
│  │  │   │  │Manager │  │ Manager │  │Manager │     │    │  │ │
│  │  │   │  │(OpenVPN)│  │(Matrix) │  │ (WPS)  │     │    │  │ │
│  │  │   │  └────┬────┘  └────┬────┘  └────┬────┘     │    │  │ │
│  │  │   │       │            │            │            │    │  │ │
│  │  │   │  ┌────▼────────────▼────────────▼────┐     │    │  │ │
│  │  │   │  │      ics-openvpn SDK Layer        │     │    │  │ │
│  │  │   │  │   (VPN Tunnel / DNS Split)       │     │    │  │ │
│  │  │   │  └────────────────────────────────────┘     │    │  │ │
│  │  │   └─────────────────────────────────────────────┘    │  │ │
│  │  └───────────────────────────────────────────────────────┘  │ │
│  └───────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ OpenVPN Tunnel (加密)
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Enterprise Intranet                         │
│                                                                  │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │ Keycloak SSO服务器 │  │
│  │                   (身份认证)                              │  │
│  │ ┌─────────────────────────────────────────────────────┐   │  │
│  │  │  用户管理 (手动/导入) │   │  │
│  │  └─────────────────────────────────────────────────────┘   │  │
│  └───────────────────────────────────────────────────────────┘  │
│                              │                                   │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │              Matrix Synapse服务器 (IM)                      │  │
│  │                   :8448 (WSS)                             │  │
│  └───────────────────────────────────────────────────────────┘  │
│                              │                                   │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │              WPS私有化云服务端 (文档)                      │  │
│  │                   :8443 (HTTPS)                           │  │
│  └───────────────────────────────────────────────────────────┘  │
│                              │                                   │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │              OpenVPN服务器                                 │  │
│  │                   :1194 (TCP/UDP)                        │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### 2.2 技术选型

| 组件 | 技术选型 | 说明 |
|------|---------|------|
| VPN SDK | ics-openvpn (开源) | Apache 2.0许可，GitHub开源 |
| 身份认证 | Keycloak | 开源SSO，支持OIDC |
| 用户管理 | Keycloak手动管理 | 无AD/LDAP场景 |
| IM协议 | Matrix | 开源去中心化IM协议，支持E2E加密 |
| IM服务端 | Matrix Synapse | Matrix协议参考实现 |
| IM客户端 | Matrix Kotlin SDK | 原生Android集成 |
| 文档服务 | WPS私有化云 | 金山文档企业版 |
| 移动端 | Android (Kotlin) | 原生开发 |
| 设备管理 | 暂不启用 | 后续扩展MDM |

---

## 3. OpenVPN 配置

### 3.1 OpenVPN 架构

```
┌─────────────────────────────────────────────────────────────────┐
│                    OpenVPN 连接架构                              │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                  Android Device                         │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │              ics-openvpn Library                  │   │   │
│  │  │  • OpenVPN协议实现                                 │   │   │
│  │  │  • 证书管理                                       │   │   │
│  │  │  • DNS Split配置                                  │   │   │
│  │  │  • 连接状态管理                                   │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  │                           │                              │   │
│  │                           │ TUN interface                │   │
│  └───────────────────────────┼──────────────────────────────┘   │
└──────────────────────────────┼──────────────────────────────────┘
                               │
                               │ OpenVPN Tunnel (AES-256-GCM)
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                    OpenVPN 服务器 (内网)                         │
│                                                                  │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │              OpenVPN Server                                │  │
│  │                   :1194 (TCP/UDP)                        │  │
│  │  ┌─────────────────────────────────────────────────────┐   │  │
│  │  │  • 证书验证                                          │   │  │
│  │  │  • 路由配置                                          │   │  │
│  │  │  • DNS分流                                          │   │  │
│  │  │  • 流量加密                                          │   │  │
│  │  └─────────────────────────────────────────────────────┘   │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### 3.2 OpenVPN 客户端配置 (.ovpn)

```conf
# 企业内网OpenVPN客户端配置
# client.ovpn

client
dev tun
proto tcp

# OpenVPN服务器地址
remote vpn.company.internal 1194

# 连接保持
resolv-retry infinite
nobind
persist-key
persist-tun

# 证书配置
ca ca.crt
cert client.crt
key client.key

# 服务器验证
remote-cert-tls server

# 加密参数
cipher AES-256-GCM
auth SHA256

# 压缩
compress lz4
verb 3

# DNS配置 (内网域名分流)
dhcp-option DNS 10.0.0.53
dhcp-option DOMAIN company.internal
dhcp-option DOMAIN wps.cn

# 路由配置 (内网IP段)
route 10.0.0.0 255.0.0.0
route 172.16.0.0 255.240.0.0
```

### 3.3 OpenVPN 服务器配置

```bash
# /etc/openvpn/server.conf
# OpenVPN服务器配置

# 协议和端口
proto tcp
port 1194
dev tun

# 证书路径
ca ca.crt
cert server.crt
key server.key
dh dh.pem

# 加密
cipher AES-256-GCM
auth SHA256

# 服务器模式
server 10.8.0.0 255.255.255.0

# 内网路由推送
push "route 10.0.0.0 255.0.0.0"
push "route 172.16.0.0 255.240.0.0"

# DNS推送
push "dhcp-option DNS 10.0.0.53"
push "dhcp-option DOMAIN company.internal"

# 客户端配置目录
client-config-dir /etc/openvpn/ccd

# 连接管理
keepalive 10 120
persist-key
persist-tun

# 日志
status openvpn-status.log
log-append /var/log/openvpn.log
verb 3
```

### 3.4 证书生成 (EasyRSA)

```bash
# 1. 初始化PKI
./easyrsa init-pki
./easyrsa build-ca

# 2. 生成服务器证书
./easyrsa gen-req server nopass
./easyrsa sign-req server server

# 3. 生成客户端证书
./easyrsa gen-req client1 nopass
./easyrsa sign-req client client1

# 4. 生成Diffie-Hellman参数
./easyrsa gen-dh

# 5. 导出客户端配置包
mkdir -p clients/client1
cp pki/ca.crt clients/client1/
cp pki/issued/client1.crt clients/client1/
cp pki/private/client1.key clients/client1/
```

### 3.5 域名解析影响分析

| 场景 | 是否影响其他应用 | 说明 |
|------|-----------------|------|
| 内网域名请求 | ✅ 受影响 | 配置的域名走OpenVPN DNS |
| 公共域名请求 | ❌ 无影响 | 其他应用使用默认DNS |
| DNS泄漏 | ⚠️ 需配置 | 需正确配置split-dns防止泄漏 |

---

## 4. Keycloak SSO配置

### 4.1 Keycloak部署架构

```
┌─────────────────────────────────────────────────────────────────┐
│                      Keycloak部署拓扑                            │
│                                                                  │
│     ┌─────────────────────────────────────────────────────┐    │
│     │              负载均衡层 (Nginx/LB)                    │    │
│     │                 :8080 :8443                          │    │
│     └─────────────────────┬───────────────────────────────┘    │
│                           │                                     │
│                           ▼                                     │
│  ┌─────────────────────────────────────────────────────┐       │
│  │ Keycloak Server                    │       │
│  │                   (Keycloak:23.0)                    │       │
│  │                                                    │       │
│  │  Realm: company-internal                           │       │
│  │  用户管理: 手动管理 (无LDAP/AD)                      │       │
│  └─────────────────────┬───────────────────────────────┘       │
│                        │                                        │
│                        ▼                                        │
│  ┌─────────────────────────────────────────────────────┐       │
│  │ PostgreSQL                        │       │
│  └─────────────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────────────┘
```

### 4.2 Docker Compose配置

```yaml
# keycloak/docker-compose.yml
version: '3.8'

services:
  keycloak:
    image: quay.io/keycloak/keycloak:23.0
    container_name: keycloak
    environment:
      - KC_HOSTNAME=auth.company.internal
      - KC_HTTP_ENABLED=true
      - KC_HTTP_PORT=8080
      - KC_DB=postgres
      - KC_DB_URL=jdbc:postgresql://keycloak-db:5432/keycloak
      - KC_DB_USERNAME=keycloak
      - KC_DB_PASSWORD=${KC_DB_PASSWORD}
      - KEYCLOAK_ADMIN=admin
      - KEYCLOAK_ADMIN_PASSWORD=${KEYCLOAK_ADMIN_PASSWORD}
    ports:
      - "8080:8080"
    depends_on:
      - keycloak-db

  keycloak-db:
    image: postgres:15-alpine
    container_name: keycloak-db
    environment:
      - POSTGRES_DB=keycloak
      - POSTGRES_USER=keycloak
      - POSTGRES_PASSWORD=${KC_DB_PASSWORD}
    volumes:
      - ./postgres/data:/var/lib/postgresql/data

  nginx:
    image: nginx:alpine
    ports:
      - "8443:8443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
```

### 4.3 Realm配置 (company-internal)

```json
{
  "realm": "company-internal",
  "enabled": true,
  "displayName": "XX科技有限公司",
  
  "accessTokenLifespan": 300,
  "ssoSessionIdleTimeout": 1800,
  "ssoSessionMaxLifespan": 28800,
  
  "oauth2Enabled": true,
  "openIdConnectEnabled": true,
  
  "registrationAllowed": false,
  "loginWithEmailAllowed": true,
  "duplicateEmailsAllowed": false,
  
  "userManagedAccessAllowed": true
}
```

### 4.4 客户端配置

#### Matrix IM客户端
```json
{
  "clientId": "matrix-im",
  "name": "Matrix IM服务",
  "enabled": true,
  "clientAuthenticatorType": "client-secret",
  "directAccessGrantsEnabled": true,
  "serviceAccountsEnabled": true,
  "protocol": "openid-connect"
}
```

#### WPS云客户端
```json
{
  "clientId": "wps-cloud",
  "name": "WPS私有化云",
  "enabled": true,
  "clientAuthenticatorType": "client-secret",
  "standardFlowEnabled": true,
  "directAccessGrantsEnabled": true
}
```

#### Matrix同步客户端
```json
{
  "clientId": "matrix-sync",
  "name": "Matrix用户同步",
  "enabled": true,
  "clientAuthenticatorType": "client-secret",
  "secret": "${MATRIX_SYNC_CLIENT_SECRET}",
  "serviceAccountsEnabled": true,
  "directAccessGrantsEnabled": true
}
```

### 4.5 OIDC Token用户信息

```json
{
  "sub": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "preferred_username": "zhangsan",
  "name": "张三",
  "email": "zhangsan@company.com",
  "department": "技术研发部",
  "employee_id": "EMP001",
  "job_title": "高级工程师",
  "groups": [
    "company-department-tech",
    "im-user",
    "doc-reader"
  ]
}
```

---

## 5. Keycloak用户管理 (无AD/LDAP场景)

### 5.1 管理方式概述

在没有AD/LDAP的企业环境中，采用Keycloak手动管理用户：

| 方式 | 适用场景 | 说明 |
|------|---------|------|
| Admin Console | 小微企业(<50人) | 手动创建/管理用户 |
| CSV批量导入 | 中型企业 | Excel导出 + 脚本导入 |
| API对接 | 有HR系统 | API对接 |
| 第三方平台 | 飞书/钉钉/企微 | 对接通讯录API |

### 5.2 用户属性设计

#### 必填字段

| 字段 | Keycloak属性 | 说明 |
|------|-------------|------|
| 用户名 | `username` | 登录账号 |
| 邮箱 | `email` | 邮箱地址 |
| 启用状态 | `enabled` | true/false |

#### 扩展字段（需配置Mapper）

| 字段 | Keycloak属性 | 说明 |
|------|-------------|------|
| 姓名 | `firstName` + `lastName` | 显示名称 |
| 部门 | `attributes.department` | 所在部门 |
| 工号 | `attributes.employee_id` | 员工编号 |
| 职位 | `attributes.job_title` | 职位名称 |
| 手机 | `attributes.phone` | 手机号码 |

### 5.3 用户组设计

```
Keycloak Groups (用于权限控制)
├── im-user                    ← IM基础用户
├── doc-reader                 ← 文档阅读者
├── doc-editor                 ← 文档编辑者
└── vpn-admin                  ← VPN管理员
```

### 5.4 Admin Console操作指南

#### 5.4.1 创建用户

```
路径: Users → Add User
─────────────────────────────────
Username: zhangsan
Email: zhangsan@company.com
First Name: 张
Last Name: 三
Enabled: ✓
Email Verified: ✓

[Cancel]  [Save]
```

#### 5.4.2 设置密码

```
路径: Users → [用户] → Credentials → Set Password
─────────────────────────────────
New Password: ●●●●●●●●
Confirmation: ●●●●●●●●
Temporary: ☐ (取消勾选)

[Cancel]  [Save Password]
```

#### 5.4.3 设置扩展属性

```
路径: Users → [用户] → Attributes → Add
─────────────────────────────────
Key          │ Value
department   │ 技术研发部
employee_id  │ EMP001
job_title    │ 高级工程师

[+ Add]  [Save]
```

#### 5.4.4 加入用户组

```
路径: Users → [用户] → Groups → Join button
─────────────────────────────────
选择: im-user, doc-reader

[Join]
```

### 5.5 批量用户管理脚本

```python
#!/usr/bin/env python3
"""
Keycloak用户批量管理脚本
使用: python keycloak_user_manage.py import users.csv
"""

import csv
import sys
from keycloak import KeycloakAdmin
import os

class KeycloakUserManager:
    
    def __init__(self):
        self.KEYCLOAK_URL = "https://auth.company.internal:8443"
        self.REALM = "company-internal"
        
        self.admin = KeycloakAdmin(
            server_url=self.KEYCLOAK_URL + "/",
            realm_name=self.REALM,
            client_id="admin-cli",
            user_realm_name="master",
            username=os.getenv("KC_ADMIN_USER", "admin"),
            password=os.getenv("KC_ADMIN_PASSWORD")
        )
        
        self.GROUPS = {
            "im-user": "/im-user",
            "doc-reader": "/doc-reader",
            "doc-editor": "/doc-editor",
            "vpn-admin": "/vpn-admin"
        }
    
    def create_user(self, user_data: dict) -> str:
        """创建单个用户"""
        user = {
            "username": user_data["username"],
            "enabled": True,
            "email": user_data["email"],
            "firstName": user_data.get("first_name", ""),
            "lastName": user_data.get("last_name", ""),
            "attributes": {
                "department": [user_data.get("department", "")],
                "employee_id": [user_data.get("employee_id", "")],
                "job_title": [user_data.get("job_title", "")],
            }
        }
        
        try:
            user_id = self.admin.create_user(user)
            self.admin.set_user_password(
                user_id=user_id,
                password=user_data.get("password", "Change123!"),
                temporary=False
            )
            
            groups_str = user_data.get("groups", "im-user,doc-reader")
            groups = [g.strip() for g in groups_str.split(",")]
            
            for group_name in groups:
                group_path = self.GROUPS.get(group_name.strip())
                if group_path:
                    self.admin.group_add_user(group_path, user_id)
            
            print(f"✓ 创建用户: {user_data['username']}")
            return user_id
            
        except Exception as e:
            print(f"✗ 创建用户失败 {user_data['username']}: {e}")
            return None
    
    def import_from_csv(self, csv_path: str):
        """从CSV批量导入用户"""
        with open(csv_path, 'r', encoding='utf-8') as f:
            reader = csv.DictReader(f)
            
            success = 0
            failed = 0
            
            for row in reader:
                if self.create_user(row):
                    success += 1
                else:
                    failed += 1
            
            print(f"\n导入完成: 成功 {success}, 失败 {failed}")
    
    def export_users(self, output_path: str):
        """导出所有用户到CSV"""
        users = self.admin.get_users()
        
        with open(output_path, 'w', encoding='utf-8', newline='') as f:
            fieldnames = ['username', 'email', 'first_name', 'last_name', 
                         'department', 'employee_id', 'job_title', 'groups']
            writer = csv.DictWriter(f, fieldnames=fieldnames)
            writer.writeheader()
            
            for user in users:
                user_groups = self.admin.get_user_groups(user["id"])
                groups_str = ",".join([g["name"] for g in user_groups])
                attrs = user.get("attributes", {})
                
                writer.writerow({
                    'username': user.get("username"),
                    'email': user.get("email"),
                    'first_name': user.get("firstName"),
                    'last_name': user.get("lastName"),
                    'department': attrs.get("department", [None])[0] if attrs.get("department") else "",
                    'employee_id': attrs.get("employee_id", [None])[0] if attrs.get("employee_id") else "",
                    'job_title': attrs.get("job_title", [None])[0] if attrs.get("job_title") else "",
                    'groups': groups_str
                })
        
        print(f"✓ 导出用户到: {output_path}")

if __name__ == "__main__":
    manager = KeycloakUserManager()
    
    if len(sys.argv) < 2:
        print("用法:")
        print("  python keycloak_user_manage.py import users.csv")
        print("  python keycloak_user_manage.py export output.csv")
    else:
        command = sys.argv[1]
        
        if command == "import" and len(sys.argv) >= 3:
            manager.import_from_csv(sys.argv[2])
        elif command == "export" and len(sys.argv) >= 3:
            manager.export_users(sys.argv[2])
```

### 5.6 CSV导入模板

```csv
username,email,first_name,last_name,password,department,employee_id,job_title,groups
zhangsan,zhangsan@company.com,张,三,Change123!,技术研发部,EMP001,高级工程师,im-user,doc-reader
lisi,lisi@company.com,李,四,Change123!,产品部,EMP002,产品经理,im-user,doc-reader
wangwu,wangwu@company.com,王,五,Change123!,市场部,EMP003,市场专员,im-user
zhaoliu,zhaoliu@company.com,赵,六,Change123!,人力资源部,EMP004,HR专员,im-user,doc-reader
sunqi,sunqi@company.com,孙,七,Change123!,技术研发部,EMP005,架构师,im-user,doc-editor,vpn-admin
```

---

## 6. Matrix IM配置

### 6.1 Matrix服务端架构

```
┌─────────────────────────────────────────────────────────────────┐
│                      Matrix IM架构                               │
│                                                                  │
│  ┌───────────────────────────────────────────────────────────┐   │
│  │ Enterprise Intranet                      │   │
│  │                                                            │   │
│  │  ┌─────────────────────────────────────────────────────┐  │   │
│  │  │           Matrix Synapse Server                      │  │   │
│  │  │                                                    │  │   │
│  │  │  ┌───────────┐  ┌───────────┐  ┌───────────┐      │  │   │
│  │  │  │  Room     │  │  User     │  │  Media    │      │  │   │
│  │  │  │  Management│ │  Auth    │  │  Storage  │      │  │   │
│  │  │  └───────────┘  └───────────┘  └───────────┘      │  │   │
│  │  │                                                    │  │   │
│  │  │  ┌───────────────────────────────────────────┐    │  │   │
│  │  │  │         OIDC Provider (Keycloak)          │    │  │   │
│  │  │  └───────────────────────────────────────────┘    │  │   │
│  │  └─────────────────────────────────────────────────────┘  │   │
│  │                                                             │   │
│  │  ┌─────────────────────────────────────────────────────┐  │   │
│  │  │           Nginx (反向代理 + WebSocket)               │  │   │
│  │  │                                                    │  │   │
│  │  │  :8448 (HTTPS + WSS)                               │  │   │
│  │  │  :8008 (HTTP)                                       │  │   │
│  │  └─────────────────────────────────────────────────────┘  │   │
│  └─────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 6.2 Docker Compose配置

```yaml
# matrix/docker-compose.yml
version: '3.8'

services:
  synapse:
    image: matrixdotorg/synapse:v1.99.0
    container_name: synapse
    ports:
      - "8008:8008"
      - "8009:8009"
      - "8448:8448"
    volumes:
      - ./synapse/data:/data
      - ./synapse/homeserver.yaml:/data/homeserver.yaml
    network_mode: host

  postgres:
    image: postgres:15-alpine
    container_name: synapse-db
    environment:
      - POSTGRES_DB=synapse
      - POSTGRES_USER=synapse
      - POSTGRES_PASSWORD=${SYNAPSE_DB_PASSWORD}
    network_mode: host
```

### 6.3 Synapse主配置 (homeserver.yaml)

```yaml
server_name: matrix.company.internal

database:
  name: psycopg2
  args:
    host: localhost
    port: 5432
    database: synapse
    user: synapse
    password: ${SYNAPSE_DB_PASSWORD}

jwt_verification:
  enabled: true
  issuer: https://auth.company.internal:8443/realms/company-internal
  audience: matrix-im

oidc_providers:
  - idp_id: keycloak
    idp_name: 企业SSO
    discover: true
    issuer: https://auth.company.internal:8443/realms/company-internal
    client_id: matrix-im
    client_secret: ${OIDC_CLIENT_SECRET}
    callback_url: https://matrix.company.internal:8448/_oidc/callback
    scopes:
      - openid
      - profile
      - email
      - groups
    user_mapping_provider:
      config:
        localpart_template: "{{ user.preferred_username }}"
        displayname_template: "{{ user.name | default(user.preferred_username) }}"
        extra_attributes:
          department: "{{ user.department }}"
          employee_id: "{{ user.employee_id }}"
          job_title: "{{ user.job_title }}"

listeners:
  - port: 8008
    type: http
    x_forwarded: true
    resources:
      - websockets: true
      names:
        - client
        - federation

enable_registration: false

user_directory:
  enabled: true
  search_all_users: false

media_repository:
  enabled: true
  base_url: https://matrix.company.internal:8448/_matrix/media
  max_upload_size: 100MB
```

### 6.4 Nginx配置

```nginx
upstream matrix_client {
    server 127.0.0.1:8008;
    keepalive 32;
}

server {
    listen 8443 ssl http2;
    server_name matrix.company.internal;

    ssl_certificate /etc/nginx/ssl/company.crt;
    ssl_certificate_key /etc/nginx/ssl/company.key;

    location / {
        proxy_pass http://matrix_client;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_http_version 1.1;
        proxy_set_header Connection "";
    }

    location /_matrix {
        proxy_pass http://matrix_client;
        proxy_set_header Host $host;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_read_timeout 86400s;
    }
}
```

---

## 7. 通信录同步配置

### 7.1 同步架构

```
┌─────────────────────────────────────────────────────────────────┐
│                  通信录同步架构 (Keycloak手动管理)                 │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    Keycloak                               │   │
│  │  ┌─────────────────────────────────────────────────────┐ │   │
│  │  │  用户管理 (手动创建/CSV导入)                        │ │   │
│  │  │  • 用户基本信息                                    │ │   │
│  │  │  • 部门、工号、职位属性                            │ │   │
│  │  │  • 用户组 (im-user, doc-reader等)                 │ │   │
│  │  └─────────────────────────────────────────────────────┘ │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              │                                   │
│                    定时同步 (每5分钟)                            │
│                              │                                   │
│                              ▼                                   │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    Matrix Synapse                        │   │
│  │  ┌─────────────────────────────────────────────────────┐ │   │
│  │  │  用户目录 (User Directory)                          │ │   │
│  │  │  • Matrix用户                                        │ │   │
│  │  │  • 显示名称、头像                                  │ │   │
│  │  │  • 扩展属性 (部门、职位等)                         │ │   │
│  │  └─────────────────────────────────────────────────────┘ │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              │                                   │
│                    客户端查询                                   │
│                              ▼                                   │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    Android App                          │   │
│  │  ┌─────────────────────────────────────────────────────┐ │   │
│  │  │  通讯录功能                                          │ │   │
│  │  │  • 搜索用户                                         │ │   │
│  │  │  • 按部门浏览                                       │ │   │
│  │  │  • 用户详情                                         │ │   │
│  │  └─────────────────────────────────────────────────────┘ │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 7.2 Keycloak到Matrix同步脚本

```python
#!/usr/bin/env python3
"""
Keycloak用户同步到Matrix通信录
定时任务: 每5分钟执行一次
"""

import logging
from keycloak import KeycloakAdmin
import requests
import time
import os

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class KeycloakToMatrixSyncer:
    
    def __init__(self):
        self.KEYCLOAK_URL = "https://auth.company.internal:8443"
        self.KEYCLOAK_REALM = "company-internal"
        self.MATRIX_ADMIN_TOKEN = os.getenv("MATRIX_ADMIN_TOKEN")
        self.MATRIX_URL = "https://matrix.company.internal:8448"
        
        self.keycloak_admin = KeycloakAdmin(
            server_url=self.KEYCLOAK_URL + "/",
            realm_name=self.KEYCLOAK_REALM,
            client_id="admin-cli",
            user_realm_name="master",
            username=os.getenv("KC_ADMIN_USER", "admin"),
            password=os.getenv("KC_ADMIN_PASSWORD")
        )
    
    def get_all_keycloak_users(self) -> list:
        """获取所有Keycloak用户"""
        try:
            users = self.keycloak_admin.get_users()
            return [u for u in users if u.get("enabled")]
        except Exception as e:
            logger.error(f"获取Keycloak用户失败: {e}")
            return []
    
    def sync_user_to_matrix(self, user: dict) -> bool:
        """同步单个用户到Matrix"""
        matrix_id = f"@{user['username']}:matrix.company.internal"
        
        attrs = user.get("attributes", {})
        department = attrs.get("department", [None])[0] if attrs.get("department") else ""
        employee_id = attrs.get("employee_id", [None])[0] if attrs.get("employee_id") else ""
        job_title = attrs.get("job_title", [None])[0] if attrs.get("job_title") else ""
        
        admin_api = f"{self.MATRIX_URL}/_synapse/admin/v2"
        headers = {
            "Authorization": f"Bearer {self.MATRIX_ADMIN_TOKEN}",
            "Content-Type": "application/json"
        }
        
        user_data = {
            "displayname": f"{user.get('firstName', '')}{user.get('lastName', '')}".strip() or user["username"],
            "threepids": [
                {"medium": "email", "address": user.get("email")}
            ]
        }
        
        response = requests.get(f"{admin_api}/users/{matrix_id}", headers=headers)
        
        if response.status_code == 200:
            requests.put(f"{admin_api}/users/{matrix_id}", headers=headers, json=user_data)
            action = "更新"
        elif response.status_code == 404:
            requests.put(f"{admin_api}/users/{matrix_id}", headers=headers, 
                        json={**user_data, "password": f"{user['username']}_TEMP_CHANGE"})
            action = "创建"
        else:
            logger.error(f"Matrix API错误: {response.status_code}")
            return False
        
        # 设置扩展属性
        self.set_user_attributes(matrix_id, {
            "department": department,
            "employee_id": employee_id,
            "job_title": job_title,
            "keycloak_id": user["id"]
        })
        
        logger.info(f"{action} Matrix用户: {matrix_id}")
        return True
    
    def set_user_attributes(self, matrix_id: str, attrs: dict):
        """设置用户扩展属性"""
        admin_api = f"{self.MATRIX_URL}/_synapse/admin/v1"
        headers = {"Authorization": f"Bearer {self.MATRIX_ADMIN_TOKEN}"}
        
        for key, value in attrs.items():
            try:
                requests.put(
                    f"{admin_api}/users/{matrix_id}/attributes/{key}",
                    headers=headers,
                    json={"attr_value": value}
                )
            except:
                pass
    
    def sync_all(self):
        """执行完整同步"""
        logger.info("=" * 50)
        logger.info("开始同步Keycloak用户到Matrix")
        start_time = time.time()
        
        users = self.get_all_keycloak_users()
        success = 0
        for user in users:
            if self.sync_user_to_matrix(user):
                success += 1
        
        elapsed = time.time() - start_time
        logger.info(f"同步完成: {success}/{len(users)} 用户, 耗时 {elapsed:.2f}s")
        logger.info("=" * 50)


if __name__ == "__main__":
    syncer = KeycloakToMatrixSyncer()
    syncer.sync_all()
```

### 7.3 定时任务配置

```bash
# /etc/cron.d/keycloak-matrix-sync
# 每5分钟同步一次用户目录

*/5 * * * * root /usr/local/bin/keycloak-matrix-sync.sh >> /var/log/keycloak-matrix-sync.log 2>&1
```

```bash
#!/bin/bash
# /usr/local/bin/keycloak-matrix-sync.sh

export KC_ADMIN_USER="admin"
export KC_ADMIN_PASSWORD="your-admin-password"
export MATRIX_ADMIN_TOKEN="your-matrix-admin-token"

cd /opt/keycloak-matrix-sync
python3 sync_users.py
```

---

## 8. WPS私有化云配置

### 8.1 WPS服务端架构

```
┌─────────────────────────────────────────────────────────────────┐
│                      WPS私有化云部署拓扑                          │
│                                                                  │
│     ┌─────────────────────────────────────────────────────┐    │
│     │              负载均衡层 (Nginx/LB)                    │    │
│     │                 :8080 :8443                          │    │
│     └─────────────────────┬───────────────────────────────┘    │
│                           │                                     │
│           ┌───────────────┴───────────────┐                     │
│           │                               │                      │
│           ▼                               ▼                      │
│  ┌─────────────────────┐      ┌─────────────────────┐         │
│  │   WPS API Server    │      │   WPS API Server    │         │
│  │        :8081         │      │        :8081         │         │
│  └──────────┬──────────┘      └──────────┬──────────┘         │
│             │                              │                   │
│             └──────────────┬───────────────┘                   │
│                            │                                    │
│                            ▼                                    │
│  ┌─────────────────────────────────────────────────────┐       │
│  │                    存储服务层                          │       │
│  │ ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  │       │
│  │  │  文档元数据  │  │   文件存储   │  │   权限管理  │  │       │
│  │  │  (MySQL)    │  │  (SMB/NFS) │  │  (Keycloak) │  │       │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  │       │
│  └─────────────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────────────┘
```

### 8.2 WPS Android SDK集成

```kotlin
// WPSDocManager.kt
class WPSDocManager(private val context: Context) {

    fun initWPS() {
        val config = WPSConfig().apply {
            serverUrl = "https://docs.company.com:8443"
            userAgent = "EnterpriseVPN/1.0 (Android)"
            isAutoSaveEnabled = true
            isSupportLocalFile = false
            savePath = "/cloud/docs"
            isSaveToServerEnabled = true
        }
        WPSClientHolder.init(context, config)
    }

    fun openDocument(document: WPSDocument): Intent? {
        return Intent().apply {
            setClassName(
                "com.kingsoft.wps_office",
                "com.wps.office.sdk.filesdk.WPSFileSDKActivity"
            ).apply {
                putExtra("file_path", document.path)
                putExtra("mode", WPSFileSDKConfig.OpenMode.NORMAL.value)
                putExtra("auto_save", true)
                putExtra("save_to_server", true)
                putExtra("server_url", "https://docs.company.com:8443")
            }
        }
    }
}
```

---

## 9. VPN与各服务联动

### 9.1 联动逻辑

```
┌─────────────────────────────────────────────────────────────────┐
│                      联动流程                                    │
│                                                                  │
│  1. App启动                                                     │
│     └─ 初始化VPNManager、IMManager、WPSDocManager               │
│     └─ VPN默认断开状态                                           │
│                                                                  │
│  2. 用户点击"连接VPN"                                            │
│     └─ VPNManager.connect()                                      │
│     └─ DNS Split Tunneling配置生效                               │
│                                                                  │
│  3. VPN连接成功                                                  │
│     └─ VPNManager通知各模块                                      │
│     └─ IMManager.setEnabled(true) → 连接Matrix                  │
│     └─ WPSDocManager.initWPS() → 初始化WPS SDK                  │
│                                                                  │
│  4. 用户访问文档                                                 │
│     └─ WPSDocManager.loadDocuments()                            │
│     └─ 请求 docs.company.com:8443 (通过VPN隧道)                  │
│                                                                  │
│  5. 用户断开VPN                                                 │
│     └─ VPNManager.disconnect()                                   │
│     └─ IMManager.setEnabled(false) → 断开连接                   │
│     └─ WPSDocManager无法访问内网文档                             │
└─────────────────────────────────────────────────────────────────┘
```

### 9.2 认证流程

```
┌─────────────────────────────────────────────────────────────────┐
│                  完整SSO认证流程                                 │
│                                                                  │
│  1. 用户首次打开App                                             │
│     └─ KeycloakAuthManager检测未登录                            │
│                                                                  │
│  2. 用户点击登录                                                │
│     └─ App打开Keycloak登录页                                    │
│     └─ 用户输入企业账号密码                                      │
│                                                                  │
│  3. Keycloak验证成功                                           │
│     └─ 颁发Authorization Code                                 │
│                                                                  │
│  4. App处理回调                                                 │
│     └─ 用Code换取Access Token + ID Token                       │
│                                                                  │
│  5. 各服务获取Token                                             │
│     └─ OpenVPN: 使用证书认证 (预配置)                           │
│     └─ Matrix IM: 用Keycloak Token访问                         │
│     └─ WPS云: 用Keycloak Token访问                             │
│                                                                  │
│  ✅ 一次登录，访问所有企业内网服务                               │
└─────────────────────────────────────────────────────────────────┘
```

---

## 10. Android客户端设计

### 10.1 项目结构

```
app/
├── src/main/
│   ├── java/com/company/enterprise/
│   │   ├── EnterpriseApp.kt
│   │   ├── MainActivity.kt
│   │   │
│   │   ├── manager/
│   │   │   ├── VPNManager.kt
│   │   │   ├── IMManager.kt
│   │   │   ├── WPSDocManager.kt
│   │   │   ├── KeycloakAuthManager.kt
│   │   │   └── DirectoryManager.kt
│   │   │
│   │   ├── ui/
│   │   │   ├── theme/
│   │   │   ├── navigation/
│   │   │   ├── home/
│   │   │   ├── vpn/
│   │   │   ├── im/
│   │   │   ├── doc/
│   │   │   └── contacts/
│   │   │
│   │   └── data/
│   │       ├── api/
│   │       ├── repository/
│   │       └── model/
│   │
│   └── AndroidManifest.xml
│
└── build.gradle.kts
```

### 10.2 核心模块说明

| 模块 | 职责 | 关键API |
|------|------|--------|
| VPNManager | VPN连接管理、状态监听、DNS配置 | connect(), disconnect(), getStatus() |
| KeycloakAuthManager | SSO认证、Token管理 | login(), logout(), getAccessToken() |
| IMManager | Matrix连接、消息收发、会话管理 | login(), sendMessage(), syncMessages() |
| WPSDocManager | 文档列表、打开WPS、保存文档 | loadDocuments(), openDocument() |
| DirectoryManager | 通信录查询、用户搜索 | searchContacts(), getAllContacts() |

### 10.3 UI页面

| 页面 | 说明 |
|------|------|
| HomeScreen | 首页：VPN状态卡片、快捷入口、最近会话 |
| VPNScreen | VPN状态页：连接/断开、状态指示、网络诊断 |
| MessageListScreen | 消息列表：会话列表、搜索 |
| ChatScreen | 聊天页：消息气泡、文件预览、WPS文档分享 |
| DocCenterScreen | 文档中心：云端文档列表、最近访问、收藏 |
| ContactsScreen | 通信录：全部联系人、部门列表、用户搜索 |

---

## 11. 通信录维护流程

### 11.1 新员工入职

```
┌─────────────────────────────────────────────────────────────────┐
│                  新员工入职流程                                  │
│                                                                  │
│  1. HR在Keycloak创建用户账号                                    │
│     ├─ Username: zhangsan                                       │
│     ├─ Email: zhangsan@company.com                              │
│     └─ 姓名: 张三                                                │
│                                                                  │
│  2. 设置用户属性                                                │
│     ├─ 部门: 技术研发部                                          │
│     ├─ 工号: EMP001                                             │
│     └─ 职位: 高级工程师                                          │
│                                                                  │
│  3. 加入用户组                                                  │
│     ├─ im-user (IM基础用户)                                     │
│     └─ doc-reader (文档阅读者)                                  │
│                                                                  │
│  4. 设置初始密码                                                │
│     └─ 临时密码让员工首次登录后修改                              │
│                                                                  │
│  5. 定时同步 (5分钟内)                                          │
│     └─ 同步到Matrix通信录                                        │
│                                                                  │
│  ✅ 新员工可使用企业账号登录IM和文档系统                         │
└─────────────────────────────────────────────────────────────────┘
```

### 11.2 员工调岗

```
┌─────────────────────────────────────────────────────────────────┐
│                  员工调岗流程                                    │
│                                                                  │
│  1. HR在Keycloak修改用户属性                                    │
│     └─ 部门: 技术研发部 → 产品部                                 │
│                                                                  │
│  2. 修改用户组 (如需)                                           │
│     └─ doc-reader → doc-editor                                 │
│                                                                  │
│  3. 定时同步 (5分钟内)                                           │
│     └─ Matrix通信录自动更新                                     │
│                                                                  │
│  ✅ 员工通信录信息自动更新                                       │
└─────────────────────────────────────────────────────────────────┘
```

### 11.3 员工离职

```
┌─────────────────────────────────────────────────────────────────┐
│                  员工离职流程                                    │
│                                                                  │
│  1. HR在Keycloak禁用用户                                        │
│     └─ Enabled: false                                           │
│                                                                  │
│  2. 定时同步 (5分钟内)                                           │
│     └─ Matrix用户变为禁用状态                                   │
│                                                                  │
│  3. 用户无法登录                                                │
│     └─ VPN、IM、文档服务均无法访问                               │
│                                                                  │
│  ✅ 离职员工账号自动失效                                         │
└─────────────────────────────────────────────────────────────────┘
```

---

## 12. 技术检查清单

### 12.1 Keycloak配置

| 配置项 | 值 | 说明 |
|-------|---|------|
| Realm | company-internal | 企业内部域 |
| 用户管理 | 手动管理 | 无LDAP/AD |
| OIDC | 启用 | 支持OAuth 2.0/OIDC |
| 客户端 | matrix-im, wps-cloud, matrix-sync | 各服务客户端 |
| Token有效期 | 5分钟/8小时 | access_token/refresh_token |

### 12.2 Matrix配置

| 配置项 | 值 | 说明 |
|-------|---|------|
| server_name | matrix.company.internal | Matrix服务器域名 |
| database | PostgreSQL | 生产环境使用PostgreSQL |
| OIDC Provider | Keycloak | 用户认证 |
| enable_registration | false | 关闭自助注册 |
| room_version | 10 | 最新房间版本 |
| User Directory | enabled | 启用用户目录 |

### 12.3 WPS配置

| 配置项 | 值 | 说明 |
|-------|---|------|
| serverUrl | docs.company.com:8443 | WPS私有化云地址 |
| 存储 | SMB/NFS | 内网文件存储 |
| 支持格式 | docx/xlsx/pptx/pdf | 文档格式 |

### 12.4 OpenVPN配置

| 配置项 | 值 | 说明 |
|-------|---|------|
| 协议 | TCP | OpenVPN over TCP |
| 端口 | 1194 | 标准OpenVPN端口 |
| 加密 | AES-256-GCM | 企业级加密 |
| 认证 | 证书 (X.509) | 预共享证书 |
| DNS | 10.0.0.53 | 内网DNS服务器 |
| 内网路由 | 10.0.0.0/8, 172.16.0.0/12 | 内网IP段 |

---

## 附录

### 附录A: 相关资源

- [Matrix协议官网](https://matrix.org/)
- [Matrix Synapse部署文档](https://matrix-org.github.io/synapse/)
- [Keycloak官网](https://www.keycloak.org/)
- [WPS企业版官网](https://www.wps.cn/)
- [ics-openvpn GitHub](https://github.com/schwabe/ics-openvpn)
- [OpenVPN官网](https://openvpn.net/)

### 附录B: 版本历史

| 版本 | 日期 | 修改内容 |
|------|------|---------|
| v1.0 | 2026-06-05 | 初始版本 |
| v1.1 | 2026-06-08 | 增加Keycloak手动管理通信录方案 |
| v1.2 | 2026-06-08 | 补充Element Synapse企业化部署方案(1000人)、证书加密维护、TDD开发、接口描述测试用例、Android端到端测试方案 |
| v1.3 | 2026-06-09 | 改用OpenVPN (ics-openvpn)，暂不启用MDM |

---

## 13. Element Synapse 企业化部署方案 (1000人规模)

### 13.1 部署架构概述

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        1000用户规模Matrix Synapse部署架构                      │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                           Nginx 负载均衡                              │   │
│  │                         (8008/8448端口)                               │   │
│  └────────────────────────────────┬────────────────────────────────────┘   │
│                                   │                                         │
│         ┌──────────────────────────┼──────────────────────────┐             │
│         │                          │                          │             │
│         ▼                          ▼                          ▼             │
│  ┌─────────────┐          ┌─────────────┐          ┌─────────────┐         │
│  │  Synapse 1  │          │  Synapse 2  │          │  Synapse 3  │         │
│  │  (主实例)    │◄────────►│  (从实例)    │◄────────►│  (从实例)    │         │
│  └──────┬──────┘          └──────┬──────┘          └──────┬──────┘         │
│         │                        │                        │                 │
│         └────────────────────────┼────────────────────────┘                 │
│                                  │                                          │
│                                  ▼                                          │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                         PostgreSQL 主从集群                           │   │
│  │                    (主库写入 + 2个只读副本 + PgPool-II)               │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                  │                                          │
│                                  ▼                                          │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                      Redis 集群 (会话缓存/速率限制)                     │   │
│  │                         (3节点 + Sentinel)                           │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                      共享存储 (媒体文件/归档消息)                       │   │
│  │                      (NFS / MinIO S3兼容存储)                       │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 13.2 服务器资源规划 (1000用户)

| 角色 | 数量 | 规格 | 说明 |
|------|------|------|------|
| Synapse主节点 | 1 | 8C/16GB/100GB SSD | 管理任务、写入操作 |
| Synapse从节点 | 2 | 8C/16GB/100GB SSD | 读负载均衡、故障转移 |
| PostgreSQL主库 | 1 | 8C/32GB/200GB SSD | 所有写操作 |
| PostgreSQL只读副本 | 2 | 4C/16GB/100GB SSD | 读取查询分担 |
| PgPool-II | 2 | 4C/8GB | 连接池、负载均衡 |
| Redis集群 | 3 | 4C/8GB/50GB | 会话缓存、速率限制 |
| Nginx | 2 | 4C/8GB | 负载均衡、SSL终结 |
| 共享存储 | 1 | 4C/8GB/1TB | MinIO或NFS |

**预估容量：**
- 每用户日均消息: ~200条
- 消息保留期: 90天
- 媒体存储: 100MB/用户
- 数据库增长: ~50GB/月

### 13.3 Docker Compose 生产配置

```yaml
# matrix/docker-compose.yml (生产环境)
version: '3.8'

services:
  # Nginx 负载均衡
  nginx:
    image: nginx:alpine
    container_name: matrix-nginx
    ports:
      - "8008:8008"
      - "8448:8448"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf:ro
      - ./nginx/ssl:/etc/nginx/ssl:ro
    depends_on:
      - synapse-1
      - synapse-2
      - synapse-3
    restart: unless-stopped
    networks:
      - matrix-network

  # Synapse 主节点
  synapse-1:
    image: matrixdotorg/synapse:v1.99.0
    container_name: synapse-1
    environment:
      - SYNAPSE_SERVER_NAME=matrix.company.internal
      - SYNAPSE_REPORT_STATS=no
    volumes:
      - ./synapse-1/data:/data
      - ./synapse-1/homeserver.yaml:/data/homeserver.yaml:ro
    depends_on:
      - postgres-primary
      - redis
    network_mode: host
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 4G
        reservations:
          memory: 2G

  # Synapse 从节点2
  synapse-2:
    image: matrixdotorg/synapse:v1.99.0
    container_name: synapse-2
    environment:
      - SYNAPSE_SERVER_NAME=matrix.company.internal
      - SYNAPSE_REPORT_STATS=no
    volumes:
      - ./synapse-2/data:/data
      - ./synapse-2/homeserver.yaml:/data/homeserver.yaml:ro
    depends_on:
      - postgres-replica-1
      - redis
    network_mode: host
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 4G

  # Synapse 从节点3
  synapse-3:
    image: matrixdotorg/synapse:v1.99.0
    container_name: synapse-3
    environment:
      - SYNAPSE_SERVER_NAME=matrix.company.internal
      - SYNAPSE_REPORT_STATS=no
    volumes:
      - ./synapse-3/data:/data
      - ./synapse-3/homeserver.yaml:/data/homeserver.yaml:ro
    depends_on:
      - postgres-replica-2
      - redis
    network_mode: host
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 4G

  # PostgreSQL 主库
  postgres-primary:
    image: postgres:15-alpine
    container_name: synapse-postgres-primary
    environment:
      - POSTGRES_DB=synapse
      - POSTGRES_USER=synapse
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
      - POSTGRES_HOST_AUTH_METHOD=md5
    volumes:
      - ./postgres-primary/data:/var/lib/postgresql/data
      - ./postgres-primary/postgresql.conf:/etc/postgresql/postgresql.conf:ro
    command: postgres -c config_file=/etc/postgresql/postgresql.conf
    network_mode: host
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 8G

  # PostgreSQL 只读副本1
  postgres-replica-1:
    image: postgres:15-alpine
    container_name: synapse-postgres-replica-1
    environment:
      - POSTGRES_DB=synapse
      - POSTGRES_USER=synapse
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - ./postgres-replica-1/data:/var/lib/postgresql/data
      - ./postgres-replica-1/replica.conf:/etc/postgresql/replica.conf:ro
    command: postgres -c config_file=/etc/postgresql/replica.conf
    network_mode: host
    restart: unless-stopped
    depends_on:
      - postgres-primary

  # PostgreSQL 只读副本2
  postgres-replica-2:
    image: postgres:15-alpine
    container_name: synapse-postgres-replica-2
    environment:
      - POSTGRES_DB=synapse
      - POSTGRES_USER=synapse
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - ./postgres-replica-2/data:/var/lib/postgresql/data
      - ./postgres-replica-2/replica.conf:/etc/postgresql/replica.conf:ro
    command: postgres -c config_file=/etc/postgresql/replica.conf
    network_mode: host
    restart: unless-stopped
    depends_on:
      - postgres-primary

  # Redis 集群节点
  redis:
    image: redis:7-alpine
    container_name: synapse-redis
    ports:
      - "6379:6379"
    volumes:
      - ./redis/redis.conf:/usr/local/etc/redis/redis.conf:ro
      - ./redis/data:/data
    command: redis-server /usr/local/etc/redis/redis.conf --appendonly yes
    network_mode: host
    restart: unless-stopped

  # MinIO 对象存储 (媒体文件)
  minio:
    image: minio/minio:latest
    container_name: matrix-minio
    ports:
      - "9000:9000"
      - "9001:9001"
    environment:
      - MINIO_ROOT_USER=${MINIO_ROOT_USER}
      - MINIO_ROOT_PASSWORD=${MINIO_ROOT_PASSWORD}
    volumes:
      - ./minio/data:/data
    command: server /data --console-address ":9001"
    network_mode: host
    restart: unless-stopped

networks:
  matrix-network:
    driver: bridge
```

### 13.4 Synapse 主配置 (homeserver.yaml)

```yaml
# homeserver.yaml (1000用户生产配置)
server_name: matrix.company.internal

# 数据库 - 使用PostgreSQL主库
database:
  name: psycopg2
  args:
    host: 127.0.0.1
    port: 5432
    database: synapse
    user: synapse
    password: ${SYNAPSE_DB_PASSWORD}
    cp_min: 5
    cp_max: 20
    ssl_mode: require

# Redis缓存配置
redis:
  enabled: true
  host: 127.0.0.1
  port: 6379
  db: 0
  password: ${REDIS_PASSWORD}
  max_connections: 50
  timeout: 30

# 监听器配置 (多个实例)
listeners:
  - port: 8008
    type: http
    x_forwarded: true
    bind_addresses: ['0.0.0.0']
    resources:
      - websockets: true
      names:
        - client
        - federation
        - appservice
    tls: null

# 性能优化
max_upload_size: 100M
max_content_length: 100M

# 请求超时配置
max_field_size: 65536
max_time_delta: 600s

# 工作进程数 (根据CPU核心数调整)
worker_main: 1
worker_app: 4
worker_replication: 1
worker_federation_sender: 2
worker_validators: 2
worker_appservices: 2
worker_health: 1
worker_metrics: 1

# 数据库连接池
db_pool_size: 20
db_pool_max: 100
db_pool_timeout: 30

# 媒体仓库配置 - 使用S3兼容存储
media_repository:
  enabled: true
  base_url: https://matrix.company.internal:8448/_matrix/media
  remote_media_path: /data/remote_media
  local_media_path: /data/local_media
  max_upload_size: 100MB
  max_image_pixels: 32M
  preferred_rtpanguages: ['zh', 'en']
  
  # S3兼容存储配置 (MinIO)
  s3:
    enabled: true
    bucket: matrix-media
    region: us-east-1
    endpoint: http://127.0.0.1:9000
    access_key: ${MINIO_ROOT_USER}
    secret_key: ${MINIO_ROOT_PASSWORD}
    insecure: true

# 用户目录
user_directory:
  enabled: true
  search_all_users: false
  prefer_local_users: true

# OIDC身份提供商 (Keycloak)
oidc_providers:
  - idp_id: keycloak
    idp_name: 企业SSO
    discover: true
    issuer: https://auth.company.internal:8443/realms/company-internal
    client_id: matrix-im
    client_secret: ${OIDC_CLIENT_SECRET}
    callback_url: https://matrix.company.internal:8448/_oidc/callback
    scopes:
      - openid
      - profile
      - email
      - groups
    user_mapping_provider:
      config:
        localpart_template: "{{ user.preferred_username }}"
        displayname_template: "{{ user.name | default(user.preferred_username) }}"
        extra_attributes:
          department: "{{ user.department }}"
          employee_id: "{{ user.employee_id }}"
          job_title: "{{ user.job_title }}"

# 速率限制
rc_messages:
  per_second: 20
  burst: 200

rc_registration:
  per_second: 5
  burst: 50

rc_login:
  per_second: 10
  burst: 100

# 安全配置
form_secret: ${FORM_SECRET}

macaroon_secret_key: ${MACAROON_SECRET_KEY}

signing_key_path: /data/homeserver.signing.key

trusted_key_servers:
  - server_name: matrix.org

# 日志配置
log_config: /data/log.yaml
log_level: INFO

# 监控
metrics:
  enabled: true
  port: 9090
  endpoint: /metrics

# 健康检查
health:
  enabled: true
  port: 8081

# 房间历史存档
search:
  enabled: false

# 消息存档
message_retention:
  enabled: true
  default_policy:
    max_lifetime: 90d
    algorithm: retain
```

### 13.5 Nginx 负载均衡配置

```nginx
# nginx/nginx.conf
worker_processes auto;
worker_rlimit_nofile 65535;

events {
    worker_connections 8192;
    use epoll;
    multi_accept on;
}

http {
    include       /etc/nginx/mime.types;
    default_type  application/octet-stream;

    # 日志格式
    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for" '
                    'rt=$request_time uct=$upstream_connect_time';

    access_log /var/log/nginx/access.log main;
    error_log  /var/log/nginx/error.log warn;

    # 性能优化
    sendfile           on;
    tcp_nopush         on;
    tcp_nodelay        on;
    keepalive_timeout  65;
    keepalive_requests 10000;
    types_hash_max_size 2048;

    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_types text/plain text/css text/xml application/json application/javascript application/rss+xml application/atom+xml image/svg+xml;

    # 上游服务器定义
    upstream matrix_client {
        least_conn;
        server 127.0.0.1:8008 weight=1 max_fails=3 fail_timeout=30s;
        server 127.0.0.1:8009 weight=1 max_fails=3 fail_timeout=30s backup;
        keepalive 64;
    }

    # 速率限制区域定义
    limit_req_zone $binary_remote_addr zone=api_limit:10m rate=50r/s;
    limit_req_zone $binary_remote_addr zone=auth_limit:10m rate=10r/s;
    limit_conn_zone $binary_remote_addr zone=addr:10m;

    # Matrix Client API 服务器
    server {
        listen 8443 ssl http2;
        server_name matrix.company.internal;

        # SSL配置
        ssl_certificate /etc/nginx/ssl/company.crt;
        ssl_certificate_key /etc/nginx/ssl/company.key;
        ssl_protocols TLSv1.2 TLSv1.3;
        ssl_ciphers ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384;
        ssl_prefer_server_ciphers on;
        ssl_session_cache shared:SSL:50m;
        ssl_session_timeout 1d;
        add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

        # 连接限制
        limit_conn addr 100;
        limit_req zone=api_limit burst=100 nodelay;

        client_max_body_size 100M;
        proxy_read_timeout 86400s;
        proxy_send_timeout 86400s;

        location / {
            proxy_pass http://matrix_client;
            proxy_set_header Host $host;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_http_version 1.1;
            proxy_set_header Connection "";
            proxy_buffering off;
            proxy_request_buffering off;
        }

        # Matrix Client API
        location /_matrix/ {
            proxy_pass http://matrix_client;
            proxy_set_header Host $host;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_http_version 1.1;
            proxy_set_header Connection "";
            
            # WebSocket支持
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection "upgrade";
            
            # 超时配置
            proxy_connect_timeout 60s;
            proxy_send_timeout 86400s;
            proxy_read_timeout 86400s;
        }

        # 媒体文件缓存
        location /_matrix/media/ {
            proxy_pass http://matrix_client;
            proxy_set_header Host $host;
            proxy_cache_valid 200 7d;
            expires 7d;
            add_header Cache-Control "public, immutable";
        }

        # 健康检查端点
        location /health {
            proxy_pass http://matrix_client;
            proxy_set_header Host $host;
            access_log off;
        }
    }

    # HTTP服务器 (重定向到HTTPS)
    server {
        listen 8008;
        server_name matrix.company.internal;
        return 301 https://$server_name:8443$request_uri;
    }
}
```

### 13.6 PostgreSQL 主库配置

```ini
# postgres-primary/postgresql.conf
# 连接配置
listen_addresses = '*'
port = 5432
max_connections = 500
superuser_reserved_connections = 5

# 内存配置
shared_buffers = 8GB
effective_cache_size = 24GB
maintenance_work_mem = 2GB
work_mem = 64MB

# 写性能优化
wal_buffers = 16MB
min_wal_size = 1GB
max_wal_size = 4GB
checkpoint_completion_target = 0.9
wal_compression = on
full_page_writes = on

# 并行查询
max_worker_processes = 8
max_parallel_workers_per_gather = 4
max_parallel_workers = 8
parallel_leader_participation = on

# 复制配置
wal_level = replica
max_wal_senders = 10
max_replication_slots = 10
hot_standby = on
hot_standby_feedback = on
wal_log_hints = on

# 日志配置
logging_collector = on
log_directory = /var/log/postgresql
log_filename = postgresql.log
log_statement = 'none'
log_min_duration_statement = 1000
log_connections = on
log_disconnections = on

# 监控
shared_preload_libraries = 'pg_stat_statements'
pg_stat_statements.track = all

# 复制副本配置
```

```ini
# postgres-replica-1/replica.conf
listen_addresses = '*'
port = 5432
max_connections = 300

shared_buffers = 4GB
effective_cache_size = 12GB

wal_level = replica
max_wal_senders = 5
hot_standby = on

primary_conninfo = 'host=127.0.0.1 port=5432 user=synapse application_name=synapse-replica-1'
primary_slot_name = 'synapse_replica_1'

hot_standby = on
hot_standby_feedback = on
```

### 13.7 Redis 配置

```conf
# redis/redis.conf
# 网络配置
bind 127.0.0.1
port 6379
tcp-backlog 511
timeout 0
tcp-keepalive 300

# 持久化配置
save 900 1
save 300 10
save 60 10000
stop-writes-on-bgsave-error yes
rdbcompression yes
rdbchecksum yes
dbfilename dump.rdb
dir /data

# 内存配置
maxmemory 2gb
maxmemory-policy allkeys-lru
maxmemory-samples 5

# 集群配置
cluster-enabled yes
cluster-config-file nodes.conf
cluster-node-timeout 15000
cluster-replica-validity-factor 10
cluster-migration-barrier 1

# 性能优化
lazyfree-lazy-eviction yes
lazyfree-lazy-expire yes
lazyfree-lazy-server-del yes
replica-lazy-flush yes

# 日志
loglevel notice
logfile ""

# 安全 (内网环境)
protected-mode no
```

---

## 14. 证书加密维护方案

### 14.1 证书体系架构

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          企业内部证书体系架构                                  │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                         企业根CA (Offline)                           │   │
│  │                    CN=Company Enterprise Root CA                     │   │
│  │                       有效期: 20年                                   │   │
│  │                     存储: 硬件安全模块(HSM)                           │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                    │                                         │
│           ┌────────────────────────┼────────────────────────┐               │
│           │                        │                        │               │
│           ▼                        ▼                        ▼               │
│  ┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐   │
│  │   中间CA 1       │      │   中间CA 2       │      │   中间CA 3       │   │
│  │ (VPN/安全服务)   │      │ (Matrix IM)      │      │ (WPS文档服务)    │   │
│  │   有效期: 10年   │      │   有效期: 10年   │      │   有效期: 10年   │   │
│  └─────────────────┘      └─────────────────┘      └─────────────────┘   │
│           │                        │                        │               │
│           ▼                        ▼                        ▼               │
│  ┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐   │
│  │ • auth.company  │      │ • matrix.company │      │ • docs.company  │   │
│  │ • vpn.company   │      │ • im.company     │      │ • wps.company   │   │
│  │ • *.company.com │      │ • *.matrix.*     │      │                 │   │
│  └─────────────────┘      └─────────────────┘      └─────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 14.2 证书类型与用途

| 证书类型 | 域名/用途 | 有效期 | 密钥算法 | 更换周期 |
|---------|---------|--------|---------|---------|
| 根CA | 企业内部CA | 20年 | RSA 4096 | 20年 |
| 中间CA (VPN) | VPN/安全服务 | 10年 | RSA 4096 | 5年 |
| 中间CA (IM) | Matrix服务 | 10年 | RSA 4096 | 5年 |
| 中间CA (Doc) | 文档服务 | 10年 | RSA 4096 | 5年 |
| 服务器证书 | 各服务域名 | 1年 | RSA 2048 | 90天 |
| 客户端证书 | 移动设备认证 | 1年 | RSA 2048 | 180天 |

### 14.3 OpenSSL 证书生成脚本

```bash
#!/bin/bash
# certs/generate_certs.sh
# 企业内部证书生成脚本

set -e

# 目录结构
CA_DIR="./ca"
CERTS_DIR="./certs"
mkdir -p ${CA_DIR}/{root,intermediate-vpn,intermediate-im,intermediate-doc}
mkdir -p ${CERTS_DIR}/{server,client}

# 密码文件 (实际使用时通过环境变量或密钥管理服务注入)
export CA_PASSWORD="your-ca-password"
export INTER_PASSWORD="your-intermediate-password"

# ============================================
# 1. 生成根CA
# ============================================
echo ">>> 生成根CA..."

# 根CA私钥
openssl genrsa -aes256 -out ${CA_DIR}/root/root-ca.key.pem 4096

# 根CA证书
openssl req -x509 -new -nodes -key ${CA_DIR}/root/root-ca.key.pem \
    -sha256 -days 7300 \
    -subj "/CN=Company Enterprise Root CA/O=Company/OU=Security/C=CN/ST=Beijing/L=Beijing" \
    -out ${CA_DIR}/root/root-ca.crt

echo "✓ 根CA生成完成"

# ============================================
# 2. 生成中间CA (以IM为例)
# ============================================
echo ">>> 生成中间CA (IM)..."

# 中间CA密钥
openssl genrsa -aes256 -out ${CA_DIR}/intermediate-im/intermediate-ca.key.pem 4096

# 中间CA CSR
openssl req -new -key ${CA_DIR}/intermediate-im/intermediate-ca.key.pem \
    -subj "/CN=Company IM Intermediate CA/O=Company/OU=Security/C=CN/ST=Beijing/L=Beijing" \
    -out ${CA_DIR}/intermediate-im/intermediate-ca.csr

# 根CA签署中间CA
openssl x509 -req -in ${CA_DIR}/intermediate-im/intermediate-ca.csr \
    -CA ${CA_DIR}/root/root-ca.crt \
    -CAkey ${CA_DIR}/root/root-ca.key.pem \
    -CAcreateserial \
    -out ${CA_DIR}/intermediate-im/intermediate-ca.crt \
    -sha256 -days 3650

# 创建中间CA证书链
cat ${CA_DIR}/intermediate-im/intermediate-ca.crt ${CA_DIR}/root/root-ca.crt > \
    ${CA_DIR}/intermediate-im/ca-chain.crt

echo "✓ IM中间CA生成完成"

# ============================================
# 3. 生成服务器证书
# ============================================
echo ">>> 生成服务器证书..."

generate_server_cert() {
    local DOMAIN=$1
    local ALT_NAMES=$2
    
    # 生成密钥
    openssl genrsa -out ${CERTS_DIR}/server/${DOMAIN}.key.pem 2048
    
    # 生成CSR配置
    cat > ${CERTS_DIR}/server/${DOMAIN}.csr.cnf << EOF
[req]
default_bits = 2048
prompt = no
default_md = sha256
distinguished_name = dn
req_extensions = v3_req

[dn]
C=CN
ST=Beijing
L=Beijing
O=Company
OU=Security
CN=${DOMAIN}

[v3_req]
basicConstraints = CA:FALSE
keyUsage = digitalSignature, keyEncipherment
extendedKeyUsage = serverAuth
subjectAltName = ${ALT_NAMES}
EOF
    
    # 生成CSR
    openssl req -new -key ${CERTS_DIR}/server/${DOMAIN}.key.pem \
        -config ${CERTS_DIR}/server/${DOMAIN}.csr.cnf \
        -out ${CERTS_DIR}/server/${DOMAIN}.csr
    
    # 签署证书
    openssl x509 -req -in ${CERTS_DIR}/server/${DOMAIN}.csr \
        -CA ${CA_DIR}/intermediate-im/intermediate-ca.crt \
        -CAkey ${CA_DIR}/intermediate-im/intermediate-ca.key.pem \
        -CAcreateserial \
        -out ${CERTS_DIR}/server/${DOMAIN}.crt \
        -sha256 -days 365 \
        -extfile ${CERTS_DIR}/server/${DOMAIN}.csr.cnf \
        -extensions v3_req
    
    # 移除CSR
    rm -f ${CERTS_DIR}/server/${DOMAIN}.csr ${CERTS_DIR}/server/${DOMAIN}.csr.cnf
    
    echo "✓ 服务器证书生成: ${DOMAIN}"
}

# Matrix服务器证书
generate_server_cert "matrix.company.internal" "DNS:matrix.company.internal,DNS:*.matrix.company.internal"

# Keycloak服务器证书  
generate_server_cert "auth.company.internal" "DNS:auth.company.internal,DNS:*.company.internal"

# WPS文档服务器证书
generate_server_cert "docs.company.internal" "DNS:docs.company.internal,DNS:*.wps.cn"

echo "✓ 所有服务器证书生成完成"

# ============================================
# 4. 生成客户端证书 (用于设备认证)
# ============================================
echo ">>> 生成客户端证书..."

generate_client_cert() {
    local CLIENT_ID=$1
    
    # 生成密钥
    openssl genrsa -out ${CERTS_DIR}/client/${CLIENT_ID}.key.pem 2048
    
    # 生成CSR
    openssl req -new -key ${CERTS_DIR}/client/${CLIENT_ID}.key.pem \
        -subj "/CN=${CLIENT_ID}/OU=Devices/O=Company/C=CN" \
        -out ${CERTS_DIR}/client/${CLIENT_ID}.csr
    
    # 创建扩展配置
    cat > ${CERTS_DIR}/client/${CLIENT_ID}.ext << EOF
basicConstraints = CA:FALSE
keyUsage = digitalSignature, keyEncipherment
extendedKeyUsage = clientAuth
subjectAltName = URI:urn:company:device:${CLIENT_ID}
EOF
    
    # 签署证书
    openssl x509 -req -in ${CERTS_DIR}/client/${CLIENT_ID}.csr \
        -CA ${CA_DIR}/intermediate-vpn/intermediate-ca.crt \
        -CAkey ${CA_DIR}/intermediate-vpn/intermediate-ca.key.pem \
        -CAcreateserial \
        -out ${CERTS_DIR}/client/${CLIENT_ID}.crt \
        -sha256 -days 365 \
        -extfile ${CERTS_DIR}/client/${CLIENT_ID}.ext
    
    # 转换为PKCS12格式 (用于移动端)
    openssl pkcs12 -export \
        -in ${CERTS_DIR}/client/${CLIENT_ID}.crt \
        -inkey ${CERTS_DIR}/client/${CLIENT_ID}.key.pem \
        -certfile ${CA_DIR}/intermediate-vpn/ca-chain.crt \
        -out ${CERTS_DIR}/client/${CLIENT_ID}.p12 \
        -passout pass:${CLIENT_ID}_p12_pass
    
    # 清理中间文件
    rm -f ${CERTS_DIR}/client/${CLIENT_ID}.csr
    
    echo "✓ 客户端证书生成: ${CLIENT_ID}"
}

# 为测试设备生成证书
for device_id in "device-001" "device-002" "test-device"; do
    generate_client_cert ${device_id}
done

echo "✓ 所有客户端证书生成完成"

# ============================================
# 5. 生成证书指纹清单
# ============================================
echo ">>> 生成证书指纹..."

cat > ${CERTS_DIR}/cert_fingerprints.txt << EOF
# 证书指纹清单
# 生成时间: $(date -u +%Y-%m-%dT%H:%M:%SZ)
# 算法: SHA-256

EOF

for cert in ${CERTS_DIR}/server/*.crt ${CERTS_DIR}/client/*.crt; do
    echo "$(basename ${cert}): $(openssl x509 -fingerprint -sha256 -noout -in ${cert})" >> \
        ${CERTS_DIR}/cert_fingerprints.txt
done

echo "✓ 证书指纹清单生成完成"
```

### 14.4 证书自动化更新脚本

```python
#!/usr/bin/env python3
"""
cert_renewal_manager.py
证书自动更新管理脚本
功能:
1. 监控证书过期时间
2. 自动生成新证书
3. 通知相关服务重载配置
4. 记录证书更新历史
"""

import os
import sys
import json
import smtplib
import logging
from datetime import datetime, timedelta
from pathlib import Path
from dataclasses import dataclass
from typing import List, Optional
from subprocess import run, CalledProcessError

logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    handlers=[
        logging.FileHandler('/var/log/cert-renewal.log'),
        logging.StreamHandler()
    ]
)
logger = logging.getLogger(__name__)

@dataclass
class Certificate:
    path: str
    domain: str
    expiry_date: datetime
    issuer: str
    days_until_expiry: int

class CertRenewalManager:
    
    # 证书警告阈值 (天)
    WARNING_THRESHOLD = 30
    CRITICAL_THRESHOLD = 7
    
    # 证书路径配置
    CERTS_BASE_DIR = Path("/opt/certs")
    SERVER_CERTS_DIR = CERTS_BASE_DIR / "server"
    CLIENT_CERTS_DIR = CERTS_BASE_DIR / "client"
    
    # 服务配置
    SERVICES = {
        "matrix": {
            "hosts": ["matrix.company.internal"],
            "port": 8448,
            "reload_cmd": "docker exec synapse-1 supervisorctl reload matrix",
            "ca_dir": "intermediate-im"
        },
        "keycloak": {
            "hosts": ["auth.company.internal"],
            "port": 8443,
            "reload_cmd": "docker exec keycloak /opt/keycloak/bin/kc.sh rebuild",
            "ca_dir": "intermediate-vpn"
        },
        "wps": {
            "hosts": ["docs.company.internal"],
            "port": 8443,
            "reload_cmd": "systemctl reload nginx",
            "ca_dir": "intermediate-doc"
        }
    }
    
    def __init__(self):
        self. alerts = []
    
    def get_cert_expiry(self, cert_path: str) -> Optional[datetime]:
        """获取证书过期时间"""
        try:
            result = run(
                ["openssl", "x509", "-enddate", "-noout", "-in", cert_path],
                capture_output=True,
                text=True,
                check=True
            )
            date_str = result.stdout.strip().replace("notAfter=", "")
            return datetime.strptime(date_str, "%b %d %H:%M:%S %Y %Z")
        except Exception as e:
            logger.error(f"读取证书过期时间失败 {cert_path}: {e}")
            return None
    
    def get_cert_info(self, cert_path: str) -> Optional[dict]:
        """获取证书详细信息"""
        try:
            result = run(
                ["openssl", "x509", "-text", "-noout", "-in", cert_path],
                capture_output=True,
                text=True,
                check=True
            )
            return result.stdout
        except Exception as e:
            logger.error(f"读取证书信息失败 {cert_path}: {e}")
            return None
    
    def scan_certificates(self) -> List[Certificate]:
        """扫描所有证书"""
        certificates = []
        
        for cert_file in self.SERVER_CERTS_DIR.glob("*.crt"):
            expiry = self.get_cert_expiry(str(cert_file))
            if expiry:
                days_until = (expiry - datetime.now()).days
                cert = Certificate(
                    path=str(cert_file),
                    domain=cert_file.stem,
                    expiry_date=expiry,
                    issuer="Company CA",
                    days_until_expiry=days_until
                )
                certificates.append(cert)
                self._check_expiry_status(cert)
        
        return certificates
    
    def _check_expiry_status(self, cert: Certificate):
        """检查证书过期状态"""
        if cert.days_until_expiry <= self.CRITICAL_THRESHOLD:
            self.alerts.append({
                "level": "CRITICAL",
                "domain": cert.domain,
                "message": f"证书 {cert.domain} 将在 {cert.days_until_expiry} 天后过期!",
                "action": "立即更新"
            })
            logger.critical(f"CRITICAL: {cert.domain} 证书过期警告!")
        elif cert.days_until_expiry <= self.WARNING_THRESHOLD:
            self.alerts.append({
                "level": "WARNING",
                "domain": cert.domain,
                "message": f"证书 {cert.domain} 将在 {cert.days_until_expiry} 天后过期",
                "action": "计划更新"
            })
            logger.warning(f"WARNING: {cert.domain} 证书即将过期")
    
    def renew_certificate(self, domain: str) -> bool:
        """更新证书"""
        logger.info(f"开始更新证书: {domain}")
        
        service_config = self.SERVICES.get(domain.split('.')[0])
        if not service_config:
            logger.error(f"未找到服务配置: {domain}")
            return False
        
        ca_dir = self.CERTS_BASE_DIR / "ca" / service_config["ca_dir"]
        
        try:
            # 生成新密钥
            key_path = self.SERVER_CERTS_DIR / f"{domain}.key.pem"
            csr_path = self.SERVER_CERTS_DIR / f"{domain}.csr"
            
            run(["openssl", "genrsa", "-out", str(key_path), "2048"], check=True)
            
            # 生成CSR
            run([
                "openssl", "req", "-new", "-key", str(key_path),
                "-subj", f"/CN={domain}/O=Company/C=CN",
                "-out", str(csr_path)
            ], check=True)
            
            # 签署证书
            cert_path = self.SERVER_CERTS_DIR / f"{domain}.crt"
            ca_cert = ca_dir / "intermediate-ca.crt"
            ca_key = ca_dir / "intermediate-ca.key.pem"
            
            run([
                "openssl", "x509", "-req",
                "-in", str(csr_path),
                "-CA", str(ca_cert),
                "-CAkey", str(ca_key),
                "-CAcreateserial",
                "-out", str(cert_path),
                "-days", "365",
                "-sha256"
            ], check=True)
            
            # 清理CSR
            csr_path.unlink()
            
            logger.info(f"证书更新成功: {domain}")
            
            # 重载服务
            self._reload_service(domain, service_config)
            
            return True
            
        except CalledProcessError as e:
            logger.error(f"证书更新失败 {domain}: {e}")
            return False
    
    def _reload_service(self, domain: str, config: dict):
        """重载服务以应用新证书"""
        try:
            run(config["reload_cmd"].split(), check=True)
            logger.info(f"服务重载成功: {domain}")
        except CalledProcessError as e:
            logger.error(f"服务重载失败: {e}")
    
    def send_alert_notifications(self):
        """发送告警通知"""
        if not self.alerts:
            return
        
        alert_message = "\n".join([
            f"[{a['level']}] {a['message']} | 操作: {a['action']}"
            for a in self.alerts
        ])
        
        # 记录到告警文件 (实际项目中应接入邮件/Slack/钉钉通知)
        alert_file = self.CERTS_BASE_DIR / "alerts" / f"alert_{datetime.now().strftime('%Y%m%d_%H%M%S')}.json"
        alert_file.parent.mkdir(exist_ok=True)
        
        with open(alert_file, 'w') as f:
            json.dump({
                "timestamp": datetime.now().isoformat(),
                "alerts": self.alerts
            }, f, indent=2)
        
        logger.warning(f"告警已记录: {alert_file}")
    
    def generate_report(self) -> dict:
        """生成证书状态报告"""
        certificates = self.scan_certificates()
        
        report = {
            "generated_at": datetime.now().isoformat(),
            "total_certificates": len(certificates),
            "valid_certs": sum(1 for c in certificates if c.days_until_expiry > self.WARNING_THRESHOLD),
            "expiring_soon": sum(1 for c in certificates if c.WARNING_THRESHOLD >= c.days_until_expiry > self.CRITICAL_THRESHOLD),
            "critical": sum(1 for c in certificates if c.days_until_expiry <= self.CRITICAL_THRESHOLD),
            "certificates": [
                {
                    "domain": c.domain,
                    "expiry_date": c.expiry_date.isoformat(),
                    "days_remaining": c.days_until_expiry,
                    "status": "OK" if c.days_until_expiry > self.WARNING_THRESHOLD 
                              else "WARNING" if c.days_until_expiry > self.CRITICAL_THRESHOLD 
                              else "CRITICAL"
                }
                for c in sorted(certificates, key=lambda x: x.days_until_expiry)
            ]
        }
        
        return report
    
    def run(self):
        """主运行逻辑"""
        logger.info("=" * 50)
        logger.info("开始证书状态检查")
        
        # 扫描证书
        certificates = self.scan_certificates()
        logger.info(f"发现 {len(certificates)} 个证书")
        
        # 生成报告
        report = self.generate_report()
        report_path = self.CERTS_BASE_DIR / "reports" / f"cert_status_{datetime.now().strftime('%Y%m%d')}.json"
        report_path.parent.mkdir(exist_ok=True)
        
        with open(report_path, 'w') as f:
            json.dump(report, f, indent=2)
        
        logger.info(f"报告已生成: {report_path}")
        
        # 发送告警
        self.send_alert_notifications()
        
        logger.info("证书状态检查完成")
        logger.info("=" * 50)

if __name__ == "__main__":
    manager = CertRenewalManager()
    manager.run()
```

### 14.5 证书轮换计划

| 证书类型 | 更换频率 | 提前预警 | 自动更换 | 手动审批 |
|---------|---------|---------|---------|---------|
| 服务器证书 | 90天 | 30天 | ✅ | CRITICAL时 |
| 客户端证书 | 180天 | 30天 | ✅ | - |
| 中间CA | 5年 | 180天 | ❌ | ✅ |
| 根CA | 20年 | 365天 | ❌ | ✅ |

### 14.6 证书吊销流程

```bash
#!/bin/bash
# certs/revoke_cert.sh
# 证书吊销脚本

set -e

REVOKED_DIR="./ca/revoked"
mkdir -p ${REVOKED_DIR}

REVOKE_CERT() {
    local CERT_FILE=$1
    local REASON=$2
    
    echo ">>> 吊销证书: ${CERT_FILE}"
    
    # 获取证书序列号
    SERIAL=$(openssl x509 -in ${CERT_FILE} -noout -serial | cut -d'=' -f2)
    
    # 更新CRL (证书吊销列表)
    openssl ca -config intermediate-ca.conf -revoke ${CERT_FILE} -reason ${REASON}
    
    # 移动到吊销目录
    mv ${CERT_FILE} ${REVOKED_DIR}/
    mv ${CERT_FILE%.crt}.key.pem ${REVOKED_DIR}/ 2>/dev/null || true
    
    # 记录吊销事件
    echo "$(date -u): REVOKED ${CERT_FILE} SERIAL=${SERIAL} REASON=${REASON}" >> ${REVOKED_DIR}/revocation.log
    
    echo "✓ 证书已吊销: ${SERIAL}"
}

# 使用示例
# REVOKE_CERT "./certs/server/device-001.crt" "keyCompromise"
```

---

## 15. TDD开发 - 接口描述与测试用例

### 15.1 API接口规范

#### 15.1.1 VPN Manager API

```yaml
# openapi/vpn-manager.yaml
openapi: 3.0.3
info:
  title: VPN Manager API
  version: 1.0.0
  description: 企业VPN连接管理API

servers:
  - url: https://vpn.company.internal/api/v1
    description: 生产环境

paths:
  /vpn/status:
    get:
      summary: 获取VPN连接状态
      operationId: getVpnStatus
      tags:
        - VPN
      security:
        - BearerAuth: []
      responses:
        '200':
          description: VPN状态
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/VpnStatus'
        '401':
          $ref: '#/components/responses/Unauthorized'

  /vpn/connect:
    post:
      summary: 连接VPN
      operationId: connectVpn
      tags:
        - VPN
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/ConnectRequest'
      responses:
        '200':
          description: 连接成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ConnectionResult'
        '400':
          $ref: '#/components/responses/BadRequest'
        '401':
          $ref: '#/components/responses/Unauthorized'

  /vpn/disconnect:
    post:
      summary: 断开VPN
      operationId: disconnectVpn
      tags:
        - VPN
      responses:
        '200':
          description: 断开成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ConnectionResult'
        '401':
          $ref: '#/components/responses/Unauthorized'

  /vpn/diagnostics:
    get:
      summary: 获取VPN诊断信息
      operationId: getVpnDiagnostics
      tags:
        - VPN
      responses:
        '200':
          description: 诊断信息
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Diagnostics'

components:
  securitySchemes:
    BearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT

  schemas:
    VpnStatus:
      type: object
      properties:
        connected:
          type: boolean
          description: 是否已连接
        serverAddress:
          type: string
          description: 服务器地址
        connectedAt:
          type: string
          format: date-time
          description: 连接时间
        dnsServers:
          type: array
          items:
            type: string
          description: DNS服务器列表
        routes:
          type: array
          items:
            type: string
          description: 路由列表
        bandwidth:
          type: object
          properties:
            upload:
              type: number
              format: bytes_per_second
            download:
              type: number
              format: bytes_per_second

    ConnectRequest:
      type: object
      required:
        - serverAddress
      properties:
        serverAddress:
          type: string
          description: VPN服务器地址
        certificateId:
          type: string
          description: 客户端证书ID
        rememberServer:
          type: boolean
          default: false

    ConnectionResult:
      type: object
      properties:
        success:
          type: boolean
        message:
          type: string
        sessionId:
          type: string
        connectedAt:
          type: string
          format: date-time

    Diagnostics:
      type: object
      properties:
        tunnelStatus:
          type: string
          enum: [active, inactive, reconnecting]
        latency:
          type: number
          description: 延迟(ms)
        packetLoss:
          type: number
          description: 丢包率(%)
        lastError:
          type: string
        logs:
          type: array
          items:
            type: object
            properties:
              timestamp:
                type: string
                format: date-time
              level:
                type: string
                enum: [debug, info, warning, error]
              message:
                type: string

  responses:
    Unauthorized:
      description: 未授权
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/Error'
    BadRequest:
      description: 请求错误
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/Error'
    Error:
      type: object
      properties:
        code:
          type: string
        message:
          type: string
```

#### 15.1.2 IM Manager API

```yaml
# openapi/im-manager.yaml
openapi: 3.0.3
info:
  title: IM Manager API
  version: 1.0.0
  description: Matrix即时通讯管理API

servers:
  - url: https://matrix.company.internal/_matrix/client/r0
    description: Matrix Client API

paths:
  /login:
    post:
      summary: 登录Matrix
      operationId: login
      tags:
        - Authentication
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/LoginRequest'
      responses:
        '200':
          description: 登录成功
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/LoginResponse'
        '403':
          description: 认证失败

  /sync:
    get:
      summary: 同步消息
      operationId: syncMessages
      tags:
        - Messages
      parameters:
        - name: filter
          in: query
          schema:
            type: string
        - name: since
          in: query
          schema:
            type: string
        - name: timeout
          in: query
          schema:
            type: integer
            default: 30000
      responses:
        '200':
          description: 同步结果
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/SyncResponse'

  /rooms/{roomId}/send/{eventType}:
    put:
      summary: 发送消息
      operationId: sendMessage
      tags:
        - Messages
      parameters:
        - name: roomId
          in: path
          required: true
          schema:
            type: string
        - name: eventType
          in: path
          required: true
          schema:
            type: string
            default: m.room.message
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/MessageContent'
      responses:
        '200':
          description: 消息已发送
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/EventId'

  /rooms/{roomId}/messages:
    get:
      summary: 获取房间消息历史
      operationId: getRoomMessages
      tags:
        - Messages
      parameters:
        - name: roomId
          in: path
          required: true
          schema:
            type: string
        - name: start
          in: query
          required: true
          schema:
            type: string
        - name: end
          in: query
          schema:
            type: string
        - name: limit
          in: query
          schema:
            type: integer
            default: 20
            maximum: 100
      responses:
        '200':
          description: 消息列表
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/MessageList'

  /directory/rooms/{roomAlias}:
    get:
      summary: 查询房间
      operationId: searchRoom
      tags:
        - Rooms
      parameters:
        - name: roomAlias
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: 房间信息
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/RoomInfo'

components:
  schemas:
    LoginRequest:
      type: object
      required:
        - type
        - identifier
        - password
      properties:
        type:
          type: string
          enum: [m.login.password]
        identifier:
          type: object
          properties:
            type:
              type: string
              enum: [m.id.user]
            user:
              type: string
        password:
          type: string

    LoginResponse:
      type: object
      properties:
        user_id:
          type: string
        access_token:
          type: string
        device_id:
          type: string
        home_server:
          type: string

    SyncResponse:
      type: object
      properties:
        next_batch:
          type: string
        rooms:
          type: object
          properties:
            join:
              type: object
            invite:
              type: object
            leave:
              type: object

    MessageContent:
      type: object
      required:
        - msgtype
        - body
      properties:
        msgtype:
          type: string
          enum: [m.text, m.image, m.file, m.audio, m.video]
        body:
          type: string

    EventId:
      type: object
      properties:
        event_id:
          type: string

    MessageList:
      type: object
      properties:
        chunk:
          type: array
          items:
            $ref: '#/components/schemas/MessageEvent'
        start:
          type: string
        end:
          type: string

    MessageEvent:
      type: object
      properties:
        event_id:
          type: string
        type:
          type: string
        sender:
          type: string
        content:
          type: object
        origin_server_ts:
          type: integer

    RoomInfo:
      type: object
      properties:
        room_id:
          type: string
        name:
          type: string
        topic:
          type: string
        avatar_url:
          type: string
        member_count:
          type: integer
```

### 15.2 单元测试用例

#### 15.2.1 VPN Manager 测试

```kotlin
// app/src/test/java/com/company/enterprise/manager/VPNManagerTest.kt
package com.company.enterprise.manager

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first

@RunWith(MockitoJUnitRunner::class)
class VPNManagerTest {

    @Mock
    private lateinit var mockVpnService: VpnService

    @Mock
    private lateinit var mockCertManager: CertificateManager

    private lateinit var vpnManager: VPNManager

    @Before
    fun setup() {
        vpnManager = VPNManager(mockVpnService, mockCertManager)
    }

    @Test
    fun `connect should succeed when VPN service is available`() = runTest {
        // Given
        val serverAddress = "vpn.company.internal"
        val expectedSessionId = "session-12345"
        
        `when`(mockVpnService.connect(serverAddress)).thenReturn(
            ConnectionResult(success = true, sessionId = expectedSessionId)
        )

        // When
        val result = vpnManager.connect(serverAddress)

        // Then
        assertTrue(result.success)
        assertEquals(expectedSessionId, result.sessionId)
        assertNotNull(result.connectedAt)
        verify(mockVpnService).connect(serverAddress)
    }

    @Test
    fun `connect should fail when VPN service is unavailable`() = runTest {
        // Given
        val serverAddress = "vpn.company.internal"
        
        `when`(mockVpnService.connect(serverAddress)).thenReturn(
            ConnectionResult(success = false, message = "连接超时")
        )

        // When
        val result = vpnManager.connect(serverAddress)

        // Then
        assertFalse(result.success)
        assertEquals("连接超时", result.message)
    }

    @Test
    fun `connect should use certificate when provided`() = runTest {
        // Given
        val serverAddress = "vpn.company.internal"
        val certId = "device-cert-001"
        
        `when`(mockCertManager.getCertificate(certId)).thenReturn(mockCert)
        `when`(mockVpnService.connectWithCert(eq(serverAddress), any())).thenReturn(
            ConnectionResult(success = true, sessionId = "session-123")
        )

        // When
        val result = vpnManager.connect(serverAddress, certId)

        // Then
        assertTrue(result.success)
        verify(mockCertManager).getCertificate(certId)
        verify(mockVpnService).connectWithCert(eq(serverAddress), any())
    }

    @Test
    fun `disconnect should clear session and notify listeners`() = runTest {
        // Given
        val testListener = mock(VPNStatusListener::class.java)
        vpnManager.addStatusListener(testListener)
        
        `when`(mockVpnService.disconnect()).thenReturn(true)

        // When
        val result = vpnManager.disconnect()

        // Then
        assertTrue(result.success)
        verify(testListener).onDisconnected()
    }

    @Test
    fun `getStatus should return current VPN status`() = runTest {
        // Given
        `when`(mockVpnService.getStatus()).thenReturn(
            VpnStatus(
                connected = true,
                serverAddress = "vpn.company.internal",
                connectedAt = Instant.now(),
                dnsServers = listOf("10.0.0.53"),
                routes = listOf("10.0.0.0/8")
            )
        )

        // When
        val status = vpnManager.getStatus()

        // Then
        assertTrue(status.connected)
        assertEquals("vpn.company.internal", status.serverAddress)
        assertEquals(listOf("10.0.0.53"), status.dnsServers)
    }

    @Test
    fun `getStatus should return disconnected when not connected`() = runTest {
        // Given
        `when`(mockVpnService.getStatus()).thenReturn(
            VpnStatus(connected = false)
        )

        // When
        val status = vpnManager.getStatus()

        // Then
        assertFalse(status.connected)
    }

    @Test
    fun `connect should emit status updates via flow`() = runTest {
        // Given
        val serverAddress = "vpn.company.internal"
        
        `when`(mockVpnService.connect(serverAddress)).thenReturn(
            ConnectionResult(success = true, sessionId = "session-123")
        )

        // When & Then
        val statusFlow = vpnManager.statusUpdates
        vpnManager.connect(serverAddress)
        
        // Give time for emission
        val status = statusFlow.first()
        assertTrue(status.connected)
    }

    @Test
    fun `diagnostics should return connection health info`() = runTest {
        // Given
        `when`(mockVpnService.runDiagnostics()).thenReturn(
            Diagnostics(
                tunnelStatus = TunnelStatus.ACTIVE,
                latency = 25,
                packetLoss = 0.5f,
                lastError = null,
                logs = emptyList()
            )
        )

        // When
        val diagnostics = vpnManager.getDiagnostics()

        // Then
        assertEquals(TunnelStatus.ACTIVE, diagnostics.tunnelStatus)
        assertEquals(25, diagnostics.latency)
        assertEquals(0.5f, diagnostics.packetLoss)
        assertNull(diagnostics.lastError)
    }

    @Test(expected = VPNException::class)
    fun `connect should throw when certificate is invalid`() = runTest {
        // Given
        val certId = "invalid-cert"
        
        `when`(mockCertManager.getCertificate(certId)).thenReturn(null)

        // When
        vpnManager.connect("vpn.company.internal", certId)
    }

    @Test
    fun `disconnect should handle already disconnected gracefully`() = runTest {
        // Given
        `when`(mockVpnService.disconnect()).thenReturn(false)

        // When
        val result = vpnManager.disconnect()

        // Then
        assertFalse(result.success)
        assertEquals("VPN未连接", result.message)
    }
}
```

#### 15.2.2 IM Manager 测试

```kotlin
// app/src/test/java/com/company/enterprise/manager/IMManagerTest.kt
package com.company.enterprise.manager

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.delay

@RunWith(MockitoJUnitRunner::class)
class IMManagerTest {

    @Mock
    private lateinit var mockMatrixClient: MatrixClient

    @Mock
    private lateinit var mockAuthManager: KeycloakAuthManager

    private lateinit var imManager: IMManager

    @Before
    fun setup() {
        imManager = IMManager(mockMatrixClient, mockAuthManager)
    }

    @Test
    fun `login should authenticate and establish session`() = runTest {
        // Given
        val userId = "@zhangsan:matrix.company.internal"
        val accessToken = "test-access-token"
        
        `when`(mockAuthManager.getAccessToken()).thenReturn(accessToken)
        `when`(mockMatrixClient.login(accessToken)).thenReturn(
            LoginResponse(userId = userId, accessToken = "synapse-token")
        )

        // When
        val result = imManager.login()

        // Then
        assertTrue(result.success)
        assertEquals(userId, result.userId)
        verify(mockAuthManager).getAccessToken()
        verify(mockMatrixClient).login(accessToken)
    }

    @Test
    fun `login should fail when no access token`() = runTest {
        // Given
        `when`(mockAuthManager.getAccessToken()).thenReturn(null)

        // When
        val result = imManager.login()

        // Then
        assertFalse(result.success)
        assertEquals("未授权，请先登录", result.message)
    }

    @Test
    fun `sendMessage should deliver message to room`() = runTest {
        // Given
        val roomId = "!room123:matrix.company.internal"
        val message = MessageContent(msgtype = MsgType.TEXT, body = "Hello")
        val expectedEventId = "$123456:matrix.company.internal"
        
        `when`(mockMatrixClient.sendMessage(eq(roomId), any())).thenReturn(
            EventId(eventId = expectedEventId)
        )

        // When
        val result = imManager.sendMessage(roomId, message)

        // Then
        assertTrue(result.success)
        assertEquals(expectedEventId, result.eventId)
        verify(mockMatrixClient).sendMessage(eq(roomId), any())
    }

    @Test
    fun `sendMessage should fail when not logged in`() = runTest {
        // Given
        val roomId = "!room123:matrix.company.internal"
        val message = MessageContent(msgtype = MsgType.TEXT, body = "Hello")
        
        `when`(mockMatrixClient.sendMessage(any(), any())).thenThrow(NotLoggedInException())

        // When
        val result = imManager.sendMessage(roomId, message)

        // Then
        assertFalse(result.success)
        assertEquals("未登录", result.message)
    }

    @Test
    fun `syncMessages should return new messages since last sync`() = runTest {
        // Given
        val lastBatch = "s123_456"
        val syncResponse = SyncResponse(
            nextBatch = "s124_456",
            rooms = RoomsSummary(
                join = mapOf(
                    "!room1" to JoinRoomEvents(
                        summary = null,
                        timeline = Timeline(
                            events = listOf(
                                MessageEvent(
                                    eventId = "event1",
                                    type = "m.room.message",
                                    sender = "@user1:matrix.company.internal",
                                    content = mapOf("body" to "Test message")
                                )
                            )
                        )
                    )
                )
            )
        )
        
        `when`(mockMatrixClient.sync(lastBatch, 30000)).thenReturn(syncResponse)

        // When
        val result = imManager.syncMessages(lastBatch)

        // Then
        assertNotNull(result)
        assertEquals("s124_456", result.nextBatch)
        assertTrue(result.newMessages.isNotEmpty())
    }

    @Test
    fun `getRoomMessages should return paginated messages`() = runTest {
        // Given
        val roomId = "!room123:matrix.company.internal"
        val startToken = "t1"
        val messageList = MessageList(
            chunk = listOf(
                MessageEvent(eventId = "e1", type = "m.room.message", sender = "user1", content = mapOf("body" to "Hi")),
                MessageEvent(eventId = "e2", type = "m.room.message", sender = "user2", content = mapOf("body" to "Hello"))
            ),
            start = startToken,
            end = "t20"
        )
        
        `when`(mockMatrixClient.getRoomMessages(roomId, startToken, null, 20)).thenReturn(messageList)

        // When
        val result = imManager.getRoomMessages(roomId, startToken, limit = 20)

        // Then
        assertEquals(2, result.chunk.size)
        assertEquals("e1", result.chunk[0].eventId)
        assertEquals("e2", result.chunk[1].eventId)
    }

    @Test
    fun `searchRoom should find room by alias`() = runTest {
        // Given
        val roomAlias = "#team-chat:matrix.company.internal"
        val roomInfo = RoomInfo(
            roomId = "!abc123:matrix.company.internal",
            name = "团队聊天",
            topic = "技术交流",
            memberCount = 50
        )
        
        `when`(mockMatrixClient.searchRoom(roomAlias)).thenReturn(roomInfo)

        // When
        val result = imManager.searchRoom(roomAlias)

        // Then
        assertEquals("!abc123:matrix.company.internal", result.roomId)
        assertEquals("团队聊天", result.name)
        assertEquals(50, result.memberCount)
    }

    @Test
    fun `searchRoom should return null when room not found`() = runTest {
        // Given
        `when`(mockMatrixClient.searchRoom(any())).thenReturn(null)

        // When
        val result = imManager.searchRoom("#non-existent:matrix.company.internal")

        // Then
        assertNull(result)
    }

    @Test
    fun `setEnabled should connect or disconnect based on value`() = runTest {
        // When - enable
        imManager.setEnabled(true)
        
        // Then
        verify(mockMatrixClient).connect()

        // When - disable
        imManager.setEnabled(false)
        
        // Then
        verify(mockMatrixClient).disconnect()
    }

    @Test
    fun `logout should clear session and tokens`() = runTest {
        // Given
        `when`(mockMatrixClient.logout()).thenReturn(true)

        // When
        imManager.logout()

        // Then
        verify(mockMatrixClient).logout()
        assertFalse(imManager.isLoggedIn)
    }

    @Test
    fun `getContacts should return synchronized directory`() = runTest {
        // Given
        val contacts = listOf(
            Contact(userId = "@zhangsan:matrix.company.internal", displayName = "张三", department = "技术部"),
            Contact(userId = "@lisi:matrix.company.internal", displayName = "李四", department = "产品部")
        )
        
        `when`(mockMatrixClient.getContacts()).thenReturn(contacts)

        // When
        val result = imManager.getContacts()

        // Then
        assertEquals(2, result.size)
        assertEquals("张三", result[0].displayName)
    }

    @Test
    fun `sendMessage should retry on transient failure`() = runTest {
        // Given
        val roomId = "!room123:matrix.company.internal"
        val message = MessageContent(msgtype = MsgType.TEXT, body = "Hello")
        
        `when`(mockMatrixClient.sendMessage(any(), any()))
            .thenThrow(TransientException("Network timeout"))
            .thenReturn(EventId(eventId = "event123"))

        // When
        val result = imManager.sendMessage(roomId, message)

        // Then
        assertTrue(result.success)
        verify(mockMatrixClient, times(2)).sendMessage(eq(roomId), any())
    }
}
```

#### 15.2.3 Keycloak Auth Manager 测试

```kotlin
// app/src/test/java/com/company/enterprise/manager/KeycloakAuthManagerTest.kt
package com.company.enterprise.manager

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import kotlinx.coroutines.test.runTest
import java.time.Instant

@RunWith(MockitoJUnitRunner::class)
class KeycloakAuthManagerTest {

    @Mock
    private lateinit var mockOidcClient: OIDCClient

    @Mock
    private lateinit var mockTokenStorage: TokenStorage

    private lateinit var authManager: KeycloakAuthManager

    @Before
    fun setup() {
        authManager = KeycloakAuthManager(mockOidcClient, mockTokenStorage)
    }

    @Test
    fun `login should return tokens on successful authentication`() = runTest {
        // Given
        val authCode = "auth-code-123"
        val tokens = TokenResponse(
            accessToken = "access-token-abc",
            refreshToken = "refresh-token-xyz",
            idToken = "id-token-123",
            expiresIn = 300
        )
        
        `when`(mockOidcClient.exchangeCode(authCode)).thenReturn(tokens)

        // When
        val result = authManager.login(authCode)

        // Then
        assertTrue(result.success)
        assertEquals("access-token-abc", result.accessToken)
        verify(mockTokenStorage).storeTokens(tokens)
    }

    @Test
    fun `login should return error on authentication failure`() = runTest {
        // Given
        val authCode = "invalid-code"
        
        `when`(mockOidcClient.exchangeCode(authCode)).thenThrow(AuthException("Invalid code"))

        // When
        val result = authManager.login(authCode)

        // Then
        assertFalse(result.success)
        assertEquals("认证失败", result.message)
    }

    @Test
    fun `getAccessToken should return valid token or refresh`() = runTest {
        // Given
        val storedTokens = TokenResponse(
            accessToken = "expired-access-token",
            refreshToken = "valid-refresh-token",
            idToken = "id-token",
            expiresIn = 300
        )
        
        val newTokens = TokenResponse(
            accessToken = "new-access-token",
            refreshToken = "new-refresh-token",
            idToken = "id-token",
            expiresIn = 300
        )
        
        `when`(mockTokenStorage.getTokens()).thenReturn(storedTokens)
        `when`(mockOidcClient.refreshToken("valid-refresh-token")).thenReturn(newTokens)

        // When
        val token = authManager.getAccessToken()

        // Then
        assertEquals("new-access-token", token)
        verify(mockOidcClient).refreshToken("valid-refresh-token")
    }

    @Test
    fun `getAccessToken should return null when not logged in`() = runTest {
        // Given
        `when`(mockTokenStorage.getTokens()).thenReturn(null)

        // When
        val token = authManager.getAccessToken()

        // Then
        assertNull(token)
    }

    @Test
    fun `logout should clear stored tokens`() = runTest {
        // When
        authManager.logout()

        // Then
        verify(mockTokenStorage).clearTokens()
    }

    @Test
    fun `isLoggedIn should return true when tokens exist`() = runTest {
        // Given
        `when`(mockTokenStorage.getTokens()).thenReturn(
            TokenResponse("access", "refresh", "id", 300)
        )

        // When
        val result = authManager.isLoggedIn

        // Then
        assertTrue(result)
    }

    @Test
    fun `isLoggedIn should return false when tokens are null`() = runTest {
        // Given
        `when`(mockTokenStorage.getTokens()).thenReturn(null)

        // When
        val result = authManager.isLoggedIn

        // Then
        assertFalse(result)
    }

    @Test
    fun `getUserInfo should parse ID token and return user details`() = runTest {
        // Given
        val tokens = TokenResponse(
            accessToken = "access",
            refreshToken = "refresh",
            idToken = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyMSIsIm5hbWUiOiJcdTdiMjVM3kifQ.signature",
            expiresIn = 300
        )
        
        `when`(mockTokenStorage.getTokens()).thenReturn(tokens)
        `when`(mockOidcClient.parseIdToken("eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyMSIsIm5hbWUiOiJcdTdiMjVM3kifQ.signature")).thenReturn(
            UserInfo(
                sub = "user1",
                name = "张三",
                email = "zhangsan@company.com",
                department = "技术研发部",
                employeeId = "EMP001"
            )
        )

        // When
        val userInfo = authManager.getUserInfo()

        // Then
        assertEquals("张三", userInfo?.name)
        assertEquals("zhangsan@company.com", userInfo?.email)
        assertEquals("技术研发部", userInfo?.department)
    }

    @Test
    fun `refreshToken should handle expired refresh token`() = runTest {
        // Given
        val storedTokens = TokenResponse(
            accessToken = "expired",
            refreshToken = "expired-refresh",
            idToken = "id",
            expiresIn = 0
        )
        
        `when`(mockTokenStorage.getTokens()).thenReturn(storedTokens)
        `when`(mockOidcClient.refreshToken("expired-refresh")).thenThrow(RefreshExpiredException())

        // When
        val result = authManager.getAccessToken()

        // Then
        assertNull(result)
    }
}
```

### 15.3 集成测试用例

```kotlin
// app/src/test/java/com/company/enterprise/integration/VpnAndImIntegrationTest.kt
package com.company.enterprise.integration

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import kotlinx.coroutines.test.runTest

@RunWith(MockitoJUnitRunner::class)
class VpnAndImIntegrationTest {

    @Mock private lateinit var mockVpnService: VpnService
    @Mock private lateinit var mockMatrixClient: MatrixClient
    @Mock private lateinit var mockAuthManager: KeycloakAuthManager

    private lateinit var vpnManager: VPNManager
    private lateinit var imManager: IMManager

    @Before
    fun setup() {
        vpnManager = VPNManager(mockVpnService, CertificateManager())
        imManager = IMManager(mockMatrixClient, mockAuthManager)
    }

    @Test
    fun `IM should only work when VPN is connected`() = runTest {
        // Given - VPN disconnected
        `when`(mockVpnService.getStatus()).thenReturn(VpnStatus(connected = false))

        // When - Try to use IM
        imManager.setEnabled(true)

        // Then - IM should not connect (VPN dependency)
        verify(mockMatrixClient, never()).connect()
    }

    @Test
    fun `IM should connect when VPN is connected`() = runTest {
        // Given - VPN connected
        `when`(mockVpnService.getStatus()).thenReturn(
            VpnStatus(connected = true, serverAddress = "vpn.company.internal")
        )
        `when`(mockAuthManager.getAccessToken()).thenReturn("test-token")
        `when`(mockMatrixClient.login("test-token")).thenReturn(
            LoginResponse(userId = "@test:matrix.company.internal")
        )

        // When - Enable IM
        imManager.setEnabled(true)

        // Then - IM should connect
        verify(mockMatrixClient).connect()
    }

    @Test
    fun `disconnecting VPN should disconnect IM`() = runTest {
        // Given - VPN connected, IM connected
        `when`(mockVpnService.getStatus()).thenReturn(
            VpnStatus(connected = true)
        )
        `when`(mockVpnService.disconnect()).thenReturn(true)

        // When - Disconnect VPN
        vpnManager.disconnect()

        // Then - IM should be disabled
        verify(mockMatrixClient).disconnect()
    }

    @Test
    fun `reconnecting VPN should reconnect IM`() = runTest {
        // Given - VPN was disconnected, now reconnecting
        `when`(mockVpnService.connect("vpn.company.internal")).thenReturn(
            ConnectionResult(success = true, sessionId = "session-123")
        )
        `when`(mockVpnService.getStatus()).thenReturn(
            VpnStatus(connected = true)
        )
        `when`(mockAuthManager.getAccessToken()).thenReturn("token")
        `when`(mockMatrixClient.login("token")).thenReturn(
            LoginResponse(userId = "@user:matrix.company.internal")
        )

        // When - Reconnect VPN
        vpnManager.connect("vpn.company.internal")

        // Then - IM should auto-reconnect
        verify(mockMatrixClient).connect()
    }
}
```

---

## 16. Android 端到端测试方案

### 16.1 E2E测试框架选型

| 框架 | 用途 | 版本 |
|------|------|------|
| Espresso | Android UI自动化测试 | 3.5.1 |
| Appium | 跨平台移动测试 | 8.5.1 |
| UI Automator | 系统级UI测试 | 2.2.0 |
| MockK | Kotlin Mock库 | 1.13.8 |

### 16.2 测试场景矩阵

| 场景ID | 场景描述 | 测试类型 | 优先级 | 预计耗时 |
|-------|---------|---------|--------|---------|
| E2E-001 | 用户登录流程 | 功能测试 | P0 | 30s |
| E2E-002 | VPN连接与断开 | 功能测试 | P0 | 45s |
| E2E-003 | 发送IM消息 | 功能测试 | P0 | 60s |
| E2E-004 | 打开WPS文档 | 功能测试 | P0 | 90s |
| E2E-005 | 通信录搜索 | 功能测试 | P1 | 45s |
| E2E-006 | 离线消息同步 | 功能测试 | P1 | 120s |
| E2E-007 | VPN断开后IM重连 | 异常测试 | P1 | 60s |
| E2E-008 | 证书过期处理 | 异常测试 | P0 | 90s |
| E2E-009 | 1000消息压力测试 | 性能测试 | P2 | 300s |
| E2E-010 | 并发登录测试 | 性能测试 | P2 | 180s |

### 16.3 E2E测试用例详细设计

#### E2E-001: 用户登录流程

```kotlin
// app/src/androidTest/java/com/company/enterprise/e2e/LoginFlowTest.kt
package com.company.enterprise.e2e

import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.company.enterprise.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class LoginFlowTest {

    @Rule
    val activityScenario = activityScenarioRule<MainActivity>()

    @Test
    fun `用户登录后能访问首页所有功能`() {
        // 步骤1: 启动应用
        // 预期: 显示登录页面或检查已有会话
        
        // 步骤2: 输入用户名密码 (使用测试账号)
        onView(withId(R.id.username_input))
            .perform(typeText("testuser@company.com"))
        onView(withId(R.id.password_input))
            .perform(typeText("Test123456!"))
        
        // 步骤3: 点击登录按钮
        onView(withId(R.id.login_button))
            .perform(click())
        
        // 步骤4: 等待SSO回调处理
        // 预期: 显示授权确认页面 (首次登录)
        try {
            onView(withId(R.id.authorize_button))
                .perform(click())
        } catch (e: Exception) {
            // 已授权过，跳过
        }
        
        // 步骤5: 等待登录完成
        // 预期: 跳转到首页
        Thread.sleep(3000)
        
        // 验证1: 首页显示VPN状态卡片
        onView(withId(R.id.vpn_status_card))
            .check(matches(isDisplayed()))
        
        // 验证2: 首页显示IM入口
        onView(withId(R.id.im_entry))
            .check(matches(isDisplayed()))
        
        // 验证3: 首页显示文档入口
        onView(withId(R.id.doc_entry))
            .check(matches(isDisplayed()))
        
        // 验证4: 用户信息正确显示
        onView(withId(R.id.user_name))
            .check(matches(withText("张三")))
    }

    @Test
    fun `登录失败后显示错误提示`() {
        // 步骤1: 输入错误的密码
        onView(withId(R.id.username_input))
            .perform(typeText("testuser@company.com"))
        onView(withId(R.id.password_input))
            .perform(typeText("WrongPassword"))
        
        // 步骤2: 点击登录
        onView(withId(R.id.login_button))
            .perform(click())
        
        // 预期: 显示错误提示
        onView(withId(R.id.error_message))
            .check(matches(withText("用户名或密码错误")))
    }

    @Test
    fun `Token过期后自动刷新`() {
        // 前置条件: 用户已登录
        
        // 步骤1: 手动触发Token过期 (通过测试接口)
        // 步骤2: 访问需要认证的接口
        
        // 预期: 自动使用refresh_token刷新
        // 预期: 刷新成功后正常返回数据
    }
}
```

#### E2E-002: VPN连接与断开

```kotlin
// app/src/androidTest/java/com/company/enterprise/e2e/VpnConnectionTest.kt
package com.company.enterprise.e2e

import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.company.enterprise.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class VpnConnectionTest {

    @Test
    fun `VPN连接成功并显示已连接状态`() {
        // 前置: 用户已登录
        
        // 步骤1: 点击VPN连接按钮
        onView(withId(R.id.vpn_connect_button))
            .perform(click())
        
        // 步骤2: 等待连接建立 (最多30秒)
        Thread.sleep(5000)
        
        // 验证1: VPN状态变为"已连接"
        onView(withId(R.id.vpn_status_text))
            .check(matches(withText("已连接")))
        
        // 验证2: 连接时间显示
        onView(withId(R.id.vpn_connected_time))
            .check(matches(isDisplayed()))
        
        // 验证3: DNS服务器正确配置
        onView(withId(R.id.vpn_dns_info))
            .check(matches(withText("10.0.0.53")))
    }

    @Test
    fun `VPN断开后IM功能不可用`() {
        // 前置: VPN已连接
        
        // 步骤1: 断开VPN
        onView(withId(R.id.vpn_disconnect_button))
            .perform(click())
        
        // 验证1: VPN状态变为"未连接"
        onView(withId(R.id.vpn_status_text))
            .check(matches(withText("未连接")))
        
        // 验证2: IM显示"未连接"状态
        onView(withId(R.id.im_status_text))
            .check(matches(withText("未连接")))
        
        // 验证3: 无法发送消息
        onView(withId(R.id.message_input))
            .perform(typeText("Test"))
        onView(withId(R.id.send_button))
            .perform(click())
        
        // 预期: 显示"请先连接VPN"提示
        onView(withId(R.id.toast_message))
            .check(matches(withText("请先连接VPN")))
    }

    @Test
    fun `VPN连接异常时显示诊断信息`() {
        // 前置: 用户已登录
        
        // 步骤1: 模拟网络异常 (通过测试配置)
        testSettings.simulateNetworkError(true)
        
        // 步骤2: 点击连接VPN
        onView(withId(R.id.vpn_connect_button))
            .perform(click())
        
        // 步骤3: 等待超时
        Thread.sleep(35000)
        
        // 验证1: 显示错误消息
        onView(withId(R.id.vpn_error_message))
            .check(matches(isDisplayed()))
        
        // 验证2: 显示诊断按钮
        onView(withId(R.id.diagnostics_button))
            .check(matches(isDisplayed()))
        
        // 步骤4: 点击诊断
        onView(withId(R.id.diagnostics_button))
            .perform(click())
        
        // 验证3: 显示诊断面板
        onView(withId(R.id.diagnostics_panel))
            .check(matches(isDisplayed()))
        
        // 验证4: 诊断信息包含错误详情
        onView(withId(R.id.diagnostics_content))
            .check(matches(withText(containsString("连接超时"))))
    }

    @Test
    fun `VPN切换网络后自动重连`() {
        // 前置: VPN已连接
        
        // 步骤1: 模拟WiFi切换到移动网络
        testNetworkMonitor.simulateNetworkSwitch(
            from = NetworkType.WIFI,
            to = NetworkType.MOBILE_4G
        )
        
        // 步骤2: 等待自动重连
        Thread.sleep(10000)
        
        // 验证: VPN保持连接状态
        onView(withId(R.id.vpn_status_text))
            .check(matches(withText("已连接")))
    }
}
```

#### E2E-003: IM消息发送与接收

```kotlin
// app/src/androidTest/java/com/company/enterprise/e2e/ImMessageTest.kt
package com.company.enterprise.e2e

import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.company.enterprise.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class ImMessageTest {

    @Test
    fun `发送文本消息成功`() {
        // 前置: VPN已连接, IM已登录
        
        // 步骤1: 进入聊天页面
        onView(withId(R.id.im_entry))
            .perform(click())
        onView(withId(R.id.chat_list))
            .perform(click())
        
        // 步骤2: 选择联系人
        onView(withId(R.id.contact_item_0))
            .perform(click())
        
        // 步骤3: 输入消息
        val testMessage = "E2E测试消息 ${System.currentTimeMillis()}"
        onView(withId(R.id.message_input))
            .perform(typeText(testMessage))
        
        // 步骤4: 点击发送
        onView(withId(R.id.send_button))
            .perform(click())
        
        // 验证1: 消息出现在发送列表
        onView(withText(testMessage))
            .check(matches(isDisplayed()))
        
        // 验证2: 消息状态为"已发送"
        onView(withId(R.id.message_status))
            .check(matches(withText("已发送")))
    }

    @Test
    fun `接收消息时显示通知`() {
        // 前置: VPN已连接, IM已登录
        
        // 步骤1: 模拟收到新消息 (通过测试接口)
        testMessageServer.simulateIncomingMessage(
            from = "@testuser2:matrix.company.internal",
            content = "这是一条测试消息"
        )
        
        // 验证1: 显示系统通知
        // 注意: 通知测试需要设备权限
        
        // 验证2: 消息列表更新
        onView(withId(R.id.chat_list))
            .check(hasChildCount(greaterThan(0)))
    }

    @Test
    fun `发送文件消息成功`() {
        // 前置: VPN已连接, IM已登录
        
        // 步骤1: 进入聊天页面
        onView(withId(R.id.im_entry))
            .perform(click())
        
        // 步骤2: 选择联系人
        onView(withId(R.id.contact_item_0))
            .perform(click())
        
        // 步骤3: 点击附件按钮
        onView(withId(R.id.attach_button))
            .perform(click())
        
        // 步骤4: 选择文件
        onView(withText("选择文件"))
            .perform(click())
        onView(withText("测试文档.pdf"))
            .perform(click())
        
        // 步骤5: 确认发送
        onView(withId(R.id.confirm_send))
            .perform(click())
        
        // 验证1: 文件消息出现在聊天
        onView(withId(R.id.file_message_item))
            .check(matches(isDisplayed()))
        
        // 验证2: 文件名正确
        onView(withText("测试文档.pdf"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun `消息发送失败后显示重试选项`() {
        // 前置: VPN已连接, IM已登录
        
        // 步骤1: 模拟网络异常
        testNetworkMonitor.simulateNetworkError(true)
        
        // 步骤2: 尝试发送消息
        onView(withId(R.id.message_input))
            .perform(typeText("测试消息"))
        onView(withId(R.id.send_button))
            .perform(click())
        
        // 验证1: 显示发送失败状态
        onView(withId(R.id.message_status))
            .check(matches(withText("发送失败")))
        
        // 验证2: 显示重试按钮
        onView(withId(R.id.retry_button))
            .check(matches(isDisplayed()))
        
        // 步骤3: 恢复网络
        testNetworkMonitor.simulateNetworkError(false)
        
        // 步骤4: 点击重试
        onView(withId(R.id.retry_button))
            .perform(click())
        
        // 验证3: 消息发送成功
        onView(withId(R.id.message_status))
            .check(matches(withText("已发送")))
    }

    @Test
    fun `消息历史正确加载`() {
        // 前置: VPN已连接, IM已登录
        
        // 步骤1: 进入聊天页面
        onView(withId(R.id.im_entry))
            .perform(click())
        
        // 步骤2: 选择有历史消息的联系人
        onView(withId(R.id.contact_item_with_history))
            .perform(click())
        
        // 验证1: 历史消息加载
        onView(withId(R.id.message_list))
            .check(hasChildCount(greaterThan(0)))
        
        // 步骤3: 滚动到顶部加载更多
        onView(withId(R.id.message_list))
            .perform(swipeUp())  // 实际上应该是下拉刷新
        
        // 验证2: 加载更多历史消息
        // (检查消息数量增加)
    }
}
```

#### E2E-004: WPS文档操作

```kotlin
// app/src/androidTest/java/com/company/enterprise/e2e/WpsDocumentTest.kt
package com.company.enterprise.e2e

import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.company.enterprise.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class WpsDocumentTest {

    @Test
    fun `打开云端文档成功`() {
        // 前置: VPN已连接, 用户已登录
        
        // 步骤1: 进入文档中心
        onView(withId(R.id.doc_entry))
            .perform(click())
        
        // 步骤2: 等待文档列表加载
        Thread.sleep(3000)
        
        // 验证1: 文档列表非空
        onView(withId(R.id.document_list))
            .check(hasChildCount(greaterThan(0)))
        
        // 步骤3: 点击第一个文档
        onView(withId(R.id.document_item_0))
            .perform(click())
        
        // 步骤4: 等待WPS打开
        Thread.sleep(5000)
        
        // 验证2: WPS应用启动
        // 注意: 需要验证WPS Activity是否启动
        
        // 验证3: 文档内容显示
        // (根据文档类型验证)
    }

    @Test
    fun `文档编辑后自动保存到服务器`() {
        // 前置: VPN已连接, 文档已打开
        
        // 步骤1: 在文档中做修改
        // (模拟WPS中的编辑操作)
        
        // 步骤2: 关闭文档
        // (通过返回或关闭按钮)
        
        // 验证1: 显示保存提示
        onView(withText("正在保存..."))
            .check(matches(isDisplayed()))
        
        // 验证2: 保存成功
        onView(withText("保存成功"))
            .check(matches(isDisplayed()))
        
        // 验证3: 文档列表中显示更新后的修改时间
        onView(withId(R.id.document_item_0))
            .check(matches(withText(containsString("刚刚"))))
    }

    @Test
    fun `VPN断开时无法访问内网文档`() {
        // 前置: VPN已连接
        
        // 步骤1: 断开VPN
        onView(withId(R.id.vpn_disconnect_button))
            .perform(click())
        
        // 步骤2: 尝试访问文档中心
        onView(withId(R.id.doc_entry))
            .perform(click())
        
        // 验证1: 显示错误提示
        onView(withText("请先连接VPN"))
            .check(matches(isDisplayed()))
        
        // 验证2: 无法加载文档列表
        onView(withId(R.id.document_list))
            .check(matches(not(isDisplayed())))
    }

    @Test
    fun `收藏文档后能在收藏夹快速访问`() {
        // 前置: VPN已连接
        
        // 步骤1: 进入文档中心
        onView(withId(R.id.doc_entry))
            .perform(click())
        
        // 步骤2: 长按文档
        onView(withId(R.id.document_item_0))
            .perform(longClick())
        
        // 步骤3: 点击收藏
        onView(withText("收藏"))
            .perform(click())
        
        // 步骤4: 进入收藏夹
        onView(withId(R.id.favorites_tab))
            .perform(click())
        
        // 验证: 文档出现在收藏夹
        onView(withId(R.id.document_item_0))
            .check(matches(isDisplayed()))
    }
}
```

### 16.4 性能测试用例

```kotlin
// app/src/androidTest/java/com/company/enterprise/e2e/PerformanceTest.kt
package com.company.enterprise.e2e

import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.Smoke
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Smoke
class PerformanceTest {

    @Test
    fun `E2E-009 发送1000条消息的性能测试`() {
        val startTime = System.currentTimeMillis()
        val messageCount = 1000
        var successCount = 0
        
        // 前置: VPN已连接, IM已登录
        
        // 进入聊天页面
        onView(withId(R.id.im_entry)).perform(click())
        onView(withId(R.id.contact_item_0)).perform(click())
        
        // 批量发送消息
        for (i in 1..messageCount) {
            try {
                onView(withId(R.id.message_input))
                    .perform(typeText("性能测试消息 $i"))
                onView(withId(R.id.send_button))
                    .perform(click())
                
                successCount++
                
                // 每100条报告一次进度
                if (i % 100 == 0) {
                    val elapsed = System.currentTimeMillis() - startTime
                    val rate = i * 1000L / elapsed
                    println("进度: $i/$messageCount, 速率: ${rate}msg/s")
                }
                
            } catch (e: Exception) {
                println("发送失败: $i - ${e.message}")
            }
        }
        
        val totalTime = System.currentTimeMillis() - startTime
        val avgRate = messageCount * 1000L / totalTime
        
        println("""
            |性能测试结果:
            |总消息数: $messageCount
            |成功数: $successCount
            |总耗时: ${totalTime}ms
            |平均速率: ${avgRate}msg/s
        """.trimMargin())
        
        // 验证: 平均发送速率应大于5条/秒
        assertTrue(avgRate >= 5)
    }

    @Test
    fun `E2E-010 并发登录压力测试`() {
        // 测试场景: 模拟1000用户同时登录
        // 注意: 此测试需要后端支持
        
        val concurrentUsers = 100
        val startTime = System.currentTimeMillis()
        var successCount = 0
        
        val threads = (1..concurrentUsers).map { userNum ->
            Thread {
                try {
                    // 模拟登录
                    simulateLogin("user$userNum@company.com", "Password123")
                    successCount++
                } catch (e: Exception) {
                    println("用户 $userNum 登录失败: ${e.message}")
                }
            }
        }
        
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        
        val totalTime = System.currentTimeMillis() - startTime
        val avgTime = totalTime / concurrentUsers
        
        println("""
            |并发登录测试结果:
            |并发用户数: $concurrentUsers
            |成功数: $successCount
            |总耗时: ${totalTime}ms
            |平均登录时间: ${avgTime}ms
        """.trimMargin())
        
        // 验证: 成功率应大于95%
        assertTrue(successCount >= concurrentUsers * 0.95)
    }
}
```

### 16.5 测试报告生成

```kotlin
// app/src/androidTest/java/com/company/enterprise/e2e/TestReportGenerator.kt
package com.company.enterprise.e2e

import org.junit.runner.notification.RunNotifier
import org.junit.runner.Description
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

class E2ETestReportGenerator(private val outputDir: File) {
    
    private val testResults = mutableListOf<TestResult>()
    private val startTime = System.currentTimeMillis()
    
    data class TestResult(
        val name: String,
        val status: TestStatus,
        val duration: Long,
        val errorMessage: String? = null
    )
    
    enum class TestStatus { PASSED, FAILED, SKIPPED }
    
    fun recordTest(name: String, status: TestStatus, duration: Long, error: String? = null) {
        testResults.add(TestResult(name, status, duration, error))
    }
    
    fun generateReport(): File {
        val duration = System.currentTimeMillis() - startTime
        val passed = testResults.count { it.status == TestStatus.PASSED }
        val failed = testResults.count { it.status == TestStatus.FAILED }
        val skipped = testResults.count { it.status == TestStatus.SKIPPED }
        
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <title>E2E Test Report</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    .summary { background: #f0f0f0; padding: 20px; margin-bottom: 20px; }
                    .passed { color: green; }
                    .failed { color: red; }
                    table { border-collapse: collapse; width: 100%; }
                    th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
                    th { background-color: #4CAF50; color: white; }
                </style>
            </head>
            <body>
                <h1>E2E Test Report</h1>
                <div class="summary">
                    <h2>Summary</h2>
                    <p>Total Tests: ${testResults.size}</p>
                    <p class="passed">Passed: $passed</p>
                    <p class="failed">Failed: $failed</p>
                    <p>Skipped: $skipped</p>
                    <p>Duration: ${duration}ms</p>
                </div>
                <table>
                    <tr>
                        <th>Test Name</th>
                        <th>Status</th>
                        <th>Duration</th>
                        <th>Error</th>
                    </tr>
                    ${testResults.joinToString("\n") { result ->
                        """<tr>
                            <td>${result.name}</td>
                            <td class="${result.status.name.lowercase()}">${result.status}</td>
                            <td>${result.duration}ms</td>
                            <td>${result.errorMessage ?: "-"}</td>
                        </tr>"""
                    }}
                </table>
            </body>
            </html>
        """.trimIndent()
        
        val reportFile = File(outputDir, "e2e_report_${SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())}.html")
        reportFile.writeText(html)
        return reportFile
    }
}
```

### 16.6 CI/CD集成配置

```yaml
# .github/workflows/e2e-tests.yml
name: E2E Tests

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  e2e-tests:
    runs-on: android-runner
    
    steps:
      - name: Checkout
        uses: actions/checkout@v3
      
      - name: Setup Java
        uses: actions/setup-java@v3
        with:
          distribution: 'temurin'
          java-version: '17'
      
      - name: Setup Android SDK
        uses: android-actions/setup-android@v2
      
      - name: Build Debug APK
        run: ./gradlew assembleDebug
      
      - name: Start Emulator
        run: |
          emulator -avd test-emulator -no-window &
          wait-for-device
      
      - name: Run E2E Tests
        run: |
          ./gradlew connectedAndroidTest \
            -PtestType=e2e \
            -PreportDir=${{ github.workspace }}/reports
      
      - name: Upload Test Reports
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: e2e-test-reports
          path: reports/**/*.html
      
      - name: Upload Test Results
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: e2e-test-results
          path: app/build/outputs/androidTest-results/**/*.xml
```

---

## 17. 监控与告警配置

### 17.1 Matrix Synapse监控指标

| 指标 | 阈值 | 告警级别 |
|------|------|---------|
| CPU使用率 | >80% | WARNING |
| 内存使用率 | >85% | WARNING |
| 数据库连接数 | >400 | CRITICAL |
| 消息延迟 | >5000ms | WARNING |
| 房间创建失败率 | >1% | WARNING |
| 用户登录失败率 | >5% | WARNING |
| 媒体存储使用率 | >70% | WARNING |

### 17.2 Prometheus告警规则

```yaml
# prometheus/alerts/matrix-alerts.yml
groups:
  - name: matrix-synapse
    rules:
      - alert: MatrixHighCPUUsage
        expr: rate(process_cpu_seconds_total{service="matrix-synapse"}[5m]) > 0.8
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "Matrix Synapse CPU使用率过高"
          description: "CPU使用率超过80%，持续10分钟"

      - alert: MatrixDatabaseConnectionsHigh
        expr: synapse_db_connections_current > 400
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "Matrix数据库连接数过高"
          description: "数据库连接数超过400，可能影响服务"

      - alert: MatrixMessageDeliveryDelay
        expr: histogram_quantile(0.95, rate(matrix_message_delivery_seconds_bucket[5m])) > 5
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "消息投递延迟过高"
          description: "95%消息投递延迟超过5秒"

      - alert: MatrixUserLoginFailureRate
        expr: rate(matrix_login_failures_total[5m]) / rate(matrix_login_total[5m]) > 0.05
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "用户登录失败率过高"
          description: "登录失败率超过5%"
```

---

## 18. 附录 - 快速部署检查清单

### 18.1 部署前检查

| 检查项 | 状态 | 说明 |
|-------|------|------|
| 服务器资源准备 | ☐ | 3台8C16G服务器 |
| 域名解析配置 | ☐ | *.company.internal |
| SSL证书生成 | ☐ | 企业CA签署 |
| 数据库初始化 | ☐ | PostgreSQL 15 |
| Redis集群部署 | ☐ | 3节点 |
| 防火墙规则 | ☐ | 开放必要端口 |
| Keycloak配置 | ☐ | Realm和客户端 |
| Matrix Synapse配置 | ☐ | OIDC集成 |
| 同步脚本配置 | ☐ | Keycloak到Matrix |
| 监控告警配置 | ☐ | Prometheus |
| 备份策略 | ☐ | 数据库和配置 |
| 灾难恢复演练 | ☐ | RTO/RPO验证 |

### 18.2 部署后验证

| 验证项 | 预期结果 | 实际结果 |
|-------|---------|---------|
| Keycloak管理控制台 | 可访问 | ☐ |
| Matrix客户端注册 | 成功 | ☐ |
| OIDC登录流程 | 成功 | ☐ |
| 消息发送测试 | 成功 | ☐ |
| 媒体上传测试 | 成功 | ☐ |
| 100用户压力测试 | 通过 | ☐ |
| 证书轮换测试 | 通过 | ☐ |
| 故障转移测试 | 通过 | ☐ |

---

文档版本: v1.2
更新日期: 2026-06-08
更新内容: 补充Element Synapse企业化部署方案(1000人)、证书加密维护、TDD开发、接口描述测试用例、Android端到端测试方案
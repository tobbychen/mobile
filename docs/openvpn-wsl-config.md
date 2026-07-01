# OpenVPN WSL 开发环境配置

## 概述

在 WSL 环境中部署 OpenVPN，为开发应用提供访问 K8s 内部网络的能力。

## 环境信息

| 项目 | 值 |
|------|-----|
| WSL IP | 172.31.36.32 |
| VPN 子网 | 10.8.0.0/24 |
| VPN 客户端池 | 10.8.0.4 - 10.8.0.65 |
| OpenVPN 端口 | 1194/UDP |
| 隧道接口 | tun0 |
| 隧道 IP | 10.8.0.1 |

## 目录结构

```
/opt/openvpn/data/
├── ca.crt              # CA 证书 (公开)
├── server.crt          # 服务器证书 (公开)
├── server.key          # 服务器私钥 (保密)
├── server.conf         # 服务器配置
├── client.conf         # 客户端配置模板
├── pki/
│   ├── dh.pem          # DH 参数 (2048-bit)
│   └── ta.key          # TLS 认证密钥
└── easy-rsa -> /usr/share/easy-rsa
```

## 服务器配置 (server.conf)

```
port 1194
proto udp
dev tun
server 10.8.0.0 255.255.255.0

# DNS 配置 (推送给客户端)
push "dhcp-option DNS 10.96.0.1"
push "dhcp-option DNS 8.8.8.8"
push "dhcp-option DOMAIN cluster.local"

keepalive 10 120
cipher AES-256-CBC
auth SHA256

dh pki/dh.pem
ca ca.crt
cert server.crt
key server.key
tls-auth pki/ta.key 0

status /var/log/openvpn-status.log
log /var/log/openvpn.log
verb 3
persist-key
persist-tun
duplicate-cn
tun-mtu 1400
```

## 客户端配置 (client.ovpn)

需要连接 VPN 的开发机器使用以下配置：

```ovpn
client
dev tun
proto udp
remote 172.31.36.32 1194
resolv-retry infinite
nobind
persist-key
persist-tun
cipher AES-256-CBC
auth SHA256
verb 3

<ca>
# CA 证书内容
</ca>

<cert>
# 客户端证书 (如有)
</cert>

<key>
# 客户端私钥 (如有)
</key>

<tls-auth>
# TA 密钥内容
key-direction 1
</tls-auth>
```

### 简化版客户端配置 (无客户端证书)

```ovpn
client
dev tun
proto udp
remote 172.31.36.32 1194
resolv-retry infinite
nobind
persist-key
persist-tun
cipher AES-256-CBC
auth SHA256
verb 3

<ca>
-----BEGIN CERTIFICATE-----
# 从 /opt/openvpn/data/ca.crt 复制
-----END CERTIFICATE-----
</ca>

<tls-auth>
-----BEGIN OpenVPN Static key V1-----
# 从 /opt/openvpn/data/pki/ta.key 复制
-----END OpenVPN Static key V1-----
</tls-auth>
key-direction 1
```

## 常用命令

### 启动/停止/重启
```bash
# 启动
cd /opt/openvpn/data && sudo openvpn --config server.conf --daemon

# 停止
sudo killall openvpn

# 重启
sudo killall openvpn; cd /opt/openvpn/data && sudo openvpn --config server.conf --daemon
```

### 查看状态
```bash
# 进程状态
pgrep -a openvpn

# 日志
tail -f /var/log/openvpn.log

# 连接状态
cat /var/log/openvpn-status.log

# 活跃连接
ss -tn | grep 1194
```

### 生成客户端配置
```bash
# 导出客户端配置 (在 WSL 中运行)
cat > ~/client.ovpn << 'EOF'
client
dev tun
proto udp
remote 172.31.36.32 1194
resolv-retry infinite
nobind
persist-key
persist-tun
cipher AES-256-CBC
auth SHA256
verb 3
EOF

# 添加 CA
echo "<ca>" >> ~/client.ovpn
sudo cat /opt/openvpn/data/ca.crt >> ~/client.ovpn
echo "</ca>" >> ~/client.ovpn

# 添加 TA key
echo "<tls-auth>" >> ~/client.ovpn
sudo cat /opt/openvpn/data/pki/ta.key >> ~/client.ovpn
echo "</tls-auth>" >> ~/client.ovpn
echo "key-direction 1" >> ~/client.ovpn

echo "配置文件已生成: ~/client.ovpn"
```

## K8s 访问说明

连接 VPN 后可访问：

| 目标 | 地址 |
|------|------|
| K8s API Server | https://kubernetes.default.svc.cluster.local:443 |
| K8s DNS | 10.96.0.1 |
| 服务发现 | *.svc.cluster.local |

### 示例
```bash
# 连接 VPN 后测试
curl https://kubernetes.default.svc.cluster.local:443/api/v1
ping synapse.matrix.svc.cluster.local
```

## 注意事项

1. **防火墙** - WSL 需要允许 UDP 1194 入站
2. **WSL 重启** - OpenVPN 不会自动启动，需手动运行启动命令
3. **日志位置** - `/var/log/openvpn.log` 和 `/var/log/openvpn-status.log`
4. **安全** - 生产环境请使用强密码保护客户端证书
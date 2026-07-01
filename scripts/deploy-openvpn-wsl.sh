#!/bin/bash
# OpenVPN WSL 部署脚本
# 用途: 在 WSL 中部署 OpenVPN，为开发环境提供 VPN 访问

set -e

# 配置
OVPN_DATA="/opt/openvpn/data"
OVPN_NETWORK="10.8.0.0"
OVPN_NETMASK="255.255.255.0"
VPN_PORT=1194
DNS_SERVER_1="10.96.0.1"
DNS_SERVER_2="8.8.8.8"
OVPN_LOG="/var/log/openvpn.log"
OVPN_STATUS_LOG="/var/log/openvpn-status.log"

echo "=== OpenVPN WSL 部署脚本 ==="

# 检查 root 权限
if [ "$EUID" -ne 0 ]; then
    echo "请使用 root 权限运行: sudo $0"
    exit 1
fi

# 安装依赖
echo "[1/7] 安装依赖..."
apt update
apt install -y openvpn easy-rsa iproute2 iptables

# 创建日志文件
echo "[2/7] 创建日志文件..."
touch "$OVPN_LOG" "$OVPN_STATUS_LOG"
chmod 666 "$OVPN_LOG" "$OVPN_STATUS_LOG"

# 创建数据目录
echo "[3/7] 创建数据目录..."
mkdir -p "$OVPN_DATA/pki"
ln -sf /usr/share/easy-rsa "$OVPN_DATA/easy-rsa"

# 生成证书
echo "[4/7] 生成证书..."
cd "$OVPN_DATA/easy-rsa"

# 初始化 PKI
./easyrsa init-pki --batch

# 生成 CA
./easyrsa build-ca nopass << EOF

EOF

# 生成服务器证书
./easyrsa build-server-full server nopass

# 生成 DH 参数 (2048-bit)
openssl dhparam -out "$OVPN_DATA/pki/dh.pem" 2048

# 生成 TLS 密钥
openvpn --genkey secret "$OVPN_DATA/pki/ta.key"

# 设置证书权限
chmod 640 "$OVPN_DATA/pki/ta.key"

# 复制证书到主目录
cp pki/ca.crt "$OVPN_DATA/"
cp pki/issued/server.crt "$OVPN_DATA/"
cp pki/private/server.key "$OVPN_DATA/"

# 创建服务器配置
echo "[5/7] 创建服务器配置..."
cat > "$OVPN_DATA/server.conf" << EOF
port $VPN_PORT
proto udp
dev tun
server $OVPN_NETWORK $OVPN_NETMASK

# DNS 配置
push "dhcp-option DNS $DNS_SERVER_1"
push "dhcp-option DNS $DNS_SERVER_2"
push "dhcp-option DOMAIN cluster.local"

keepalive 10 120
cipher AES-256-CBC
auth SHA256

dh pki/dh.pem
ca ca.crt
cert server.crt
key server.key
tls-auth pki/ta.key 0

status $OVPN_STATUS_LOG
log $OVPN_LOG
verb 3
persist-key
persist-tun
duplicate-cn
tun-mtu 1400
EOF

# 创建客户端配置模板
echo "[6/7] 创建客户端配置模板..."
WSL_IP=$(hostname -I | awk '{print $1}')
cat > "$OVPN_DATA/client.conf" << EOF
client
dev tun
proto udp
remote $WSL_IP $VPN_PORT
resolv-retry infinite
nobind
persist-key
persist-tun
cipher AES-256-CBC
auth SHA256
verb 3

<ca>
EOF

cat "$OVPN_DATA/ca.crt" >> "$OVPN_DATA/client.conf"

cat >> "$OVPN_DATA/client.conf" << EOF
</ca>

<tls-auth>
EOF

cat "$OVPN_DATA/pki/ta.key" >> "$OVPN_DATA/client.conf"

cat >> "$OVPN_DATA/client.conf" << EOF
</tls-auth>
key-direction 1
EOF

# 配置 iptables 转发
echo "[7/7] 配置网络转发..."
echo 1 > /proc/sys/net/ipv4/ip_forward
iptables -t nat -C POSTROUTING -s $OVPN_NETWORK/$OVPN_NETMASK -j MASQUERADE 2>/dev/null || \
    iptables -t nat -A POSTROUTING -s $OVPN_NETWORK/$OVPN_NETMASK -j MASQUERADE

# 启动 OpenVPN
echo ""
echo "=== 启动 OpenVPN ==="
cd "$OVPN_DATA"
openvpn --config server.conf --daemon

sleep 2

# 检查状态
if pgrep -x "openvpn" > /dev/null; then
    echo ""
    echo "=== OpenVPN 已启动 ==="
    echo "监听端口: $VPN_PORT/UDP"
    echo "VPN 网络: $OVPN_NETWORK/$OVPN_NETMASK"
    echo "WSL IP: $WSL_IP"
    echo "客户端配置: $OVPN_DATA/client.conf"
    echo ""
    echo "查看日志: tail -f $OVPN_LOG"
    echo "查看状态: cat $OVPN_STATUS_LOG"
else
    echo "OpenVPN 启动失败，请检查日志: tail -f $OVPN_LOG"
    exit 1
fi
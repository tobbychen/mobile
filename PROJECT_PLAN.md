# 企业移动端安全VPN+IM系统 - 项目计划

## 版本信息
- 版本: v3.0
- 日期: 2026-06-09
- 状态: 待确认

---

## 1. 项目目标

构建基于OpenVPN的Android移动端解决方案，支撑1000人规模的企业内网安全接入：

- **安全VPN连接** (OpenVPN ics-openvpn开源方案)
- **内网化IM** (Matrix Synapse + Matrix Kotlin SDK)
- **内网WPS云文档访问**
- **Keycloak单点登录**

> ⚠️ **注意**: 本方案暂不启用MDM设备管理，MDM功能后续扩展。

---

## 2. 技术栈

| 组件 | 技术选型 | 版本 |
|------|---------|------|
| 移动端 | Android (Kotlin) | API 34 (minSdk 26) |
| UI框架 | Jetpack Compose | 1.5.x |
| 架构 | MVVM + Clean Architecture | - |
| DI | Hilt | 2.48 |
| 网络 | Retrofit + OkHttp | 4.12.x |
| 异步 | Kotlin Coroutines + Flow | 1.7.x |
| VPN SDK | ics-openvpn (开源) | 0.7.42 |
| IM SDK | Matrix Kotlin SDK | 1.3.x |
| 测试 | Espresso + MockK | 3.5.x / 1.13.x |

---

## 3. Phase 1: 基础架构 (2天)

### 任务清单

| 任务 | 接口/方法 | 测试用例 |
|------|----------|---------|
| 1.1 项目初始化 | `settings.gradle.kts` 配置 | - |
| 1.2 Gradle Wrapper | `gradle wrapper` | - |
| 1.3 依赖配置 | `build.gradle.kts:app` | - |
| 1.4 Application类 | `EnterpriseApp.onCreate()` | - |
| 1.5 MainActivity | `MainActivity.setContent()` | - |
| 1.6 Hilt DI | `@HiltAndroidApp`, `@Inject` | - |
| 1.7 主题配置 | `MaterialTheme` | - |
| 1.8 导航框架 | `NavHost`, `Composable` | - |

### 核心接口

```kotlin
// Application类
interface EnterpriseApplication {
    fun onCreate(): Unit
    fun initializeDagger(): Unit
}

// MainActivity
interface MainActivityContract {
    fun setupContent(): Composable
    fun setupNavigation(): NavHost
}

// DI Module
interface AppModule {
    @Provides fun provideContext(): Context
    @Provides fun provideApplication(): Application
}
```

---

## 4. Phase 2: 核心管理器 (2天)

### 4.1 KeycloakAuthManager

| 接口/方法 | 输入参数 | 返回值 | 测试类型 |
|----------|---------|--------|---------|
| `login(authCode: String)` | authCode: String | Result<TokenResponse> | 单元测试 |
| `logout()` | - | Result<Unit> | 单元测试 |
| `getAccessToken()` | - | String? | 单元测试 |
| `refreshToken()` | - | Result<TokenResponse> | 单元测试 |
| `isLoggedIn` | - | Boolean | 单元测试 |
| `getUserInfo()` | - | UserInfo? | 单元测试 |
| `handleCallback(uri: Uri)` | Uri | Result<AuthCode> | 单元测试 |

**单元测试用例 (8个):**

```kotlin
@Test fun `login should return tokens on success`()
@Test fun `login should fail with invalid code`()
@Test fun `getAccessToken should return null when not logged in`()
@Test fun `getAccessToken should refresh expired token`()
@Test fun `logout should clear stored tokens`()
@Test fun `isLoggedIn returns true when tokens exist`()
@Test fun `isLoggedIn returns false when tokens are null`()
@Test fun `refreshToken should handle expired refresh token`()
```

**E2E测试用例:**

```kotlin
@Test fun `E2E-001: 用户登录后能访问首页所有功能`()
@Test fun `E2E-002: 登录失败后显示错误提示`()
@Test fun `E2E-003: Token过期后自动刷新`()
```

---

### 4.2 VPNManager (OpenVPN)

| 接口/方法 | 输入参数 | 返回值 | 测试类型 |
|----------|---------|--------|---------|
| `connect(ovpnConfig)` | ovpnConfig: String | Result<ConnectionResult> | 单元测试 |
| `connect(ovpnConfig, certPath)` | ovpnConfig, certPath | Result<ConnectionResult> | 单元测试 |
| `disconnect()` | - | Result<ConnectionResult> | 单元测试 |
| `getStatus()` | - | VpnStatus | 单元测试 |
| `getDiagnostics()` | - | Diagnostics | 单元测试 |
| `addStatusListener(listener)` | VPNStatusListener | Unit | 集成测试 |
| `removeStatusListener(listener)` | VPNStatusListener | Unit | 集成测试 |
| `statusUpdates` | - | Flow<VpnStatus> | 单元测试 |

**VpnStatus 数据类:**

```kotlin
data class VpnStatus(
    val connected: Boolean,
    val serverAddress: String? = null,
    val connectedAt: Instant? = null,
    val dnsServers: List<String> = emptyList(),
    val routes: List<String> = emptyList(),
    val bandwidth: Bandwidth? = null,
    val protocol: String? = null  // OpenVPN协议信息
)
```

**OpenVPN集成方式:**

```kotlin
// 使用ics-openvpn库
class OpenVpnManager : IVpnService {
    private val vpnService: OpenVPNService
    
    fun connect(config: String) {
        // config为.ovpn配置文件内容
        vpnService.connect(config)
    }
}
```

**单元测试用例 (10个):**

```kotlin
@Test fun `connect should succeed when OpenVPN service is available`()
@Test fun `connect should fail when OpenVPN service is unavailable`()
@Test fun `connect should use certificate when provided`()
@Test fun `disconnect should clear session and notify listeners`()
@Test fun `getStatus should return current VPN status`()
@Test fun `getStatus should return disconnected when not connected`()
@Test fun `connect should emit status updates via flow`()
@Test fun `diagnostics should return connection health info`()
@Test fun `connect should throw when config is invalid`()
@Test fun `disconnect should handle already disconnected gracefully`()
```

**E2E测试用例:**

```kotlin
@Test fun `E2E-004: VPN连接成功并显示已连接状态`()
@Test fun `E2E-005: VPN断开后IM功能不可用`()
@Test fun `E2E-006: VPN连接异常时显示诊断信息`()
@Test fun `E2E-007: VPN切换网络后自动重连`()
```

---

### 4.3 IMManager (Matrix SDK)

| 接口/方法 | 输入参数 | 返回值 | 测试类型 |
|----------|---------|--------|---------|
| `login()` | - | Result<LoginResponse> | 单元测试 |
| `logout()` | - | Unit | 单元测试 |
| `sendMessage(roomId, content)` | roomId: String, content: MessageContent | Result<EventId> | 单元测试 |
| `syncMessages(since)` | since: String? | Result<SyncResponse> | 单元测试 |
| `getRoomMessages(roomId, start, limit)` | roomId, start, limit | Result<MessageList> | 单元测试 |
| `searchRoom(roomAlias)` | roomAlias: String | RoomInfo? | 单元测试 |
| `getContacts()` | - | List<Contact> | 单元测试 |
| `setEnabled(enabled)` | enabled: Boolean | Unit | 集成测试 |
| `isLoggedIn` | - | Boolean | 单元测试 |

**MessageContent 数据类:**

```kotlin
data class MessageContent(
    val msgtype: MsgType,
    val body: String
)

enum class MsgType { TEXT, IMAGE, FILE, AUDIO, VIDEO }
```

**单元测试用例 (12个):**

```kotlin
@Test fun `login should authenticate and establish session`()
@Test fun `login should fail when no access token`()
@Test fun `sendMessage should deliver message to room`()
@Test fun `sendMessage should fail when not logged in`()
@Test fun `syncMessages should return new messages since last sync`()
@Test fun `getRoomMessages should return paginated messages`()
@Test fun `searchRoom should find room by alias`()
@Test fun `searchRoom should return null when room not found`()
@Test fun `setEnabled should connect or disconnect based on value`()
@Test fun `logout should clear session and tokens`()
@Test fun `getContacts should return synchronized directory`()
@Test fun `sendMessage should retry on transient failure`()
```

**E2E测试用例:**

```kotlin
@Test fun `E2E-008: 发送文本消息成功`()
@Test fun `E2E-009: 接收消息时显示通知`()
@Test fun `E2E-010: 发送文件消息成功`()
@Test fun `E2E-011: 消息发送失败后显示重试选项`()
@Test fun `E2E-012: 消息历史正确加载`()
```

---

### 4.4 DirectoryManager

| 接口/方法 | 输入参数 | 返回值 | 测试类型 |
|----------|---------|--------|---------|
| `searchContacts(query)` | query: String | List<Contact> | 单元测试 |
| `getAllContacts()` | - | List<Contact> | 单元测试 |
| `getContactById(userId)` | userId: String | Contact? | 单元测试 |
| `getContactsByDepartment(dept)` | department: String | List<Contact> | 单元测试 |
| `refreshDirectory()` | - | Result<Unit> | 单元测试 |

**Contact 数据类:**

```kotlin
data class Contact(
    val userId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val department: String? = null,
    val employeeId: String? = null,
    val jobTitle: String? = null,
    val email: String? = null
)
```

**单元测试用例 (7个):**

```kotlin
@Test fun `searchContacts should return matching contacts`()
@Test fun `searchContacts should return empty for no matches`()
@Test fun `getAllContacts should return all contacts`()
@Test fun `getContactById should return contact when exists`()
@Test fun `getContactById should return null when not exists`()
@Test fun `getContactsByDepartment should filter by department`()
@Test fun `refreshDirectory should sync from keycloak`()
```

**E2E测试用例:**

```kotlin
@Test fun `E2E-013: 通信录搜索正确返回结果`()
@Test fun `E2E-014: 按部门筛选联系人`()
@Test fun `E2E-015: 通信录显示用户详情`()
```

---

### 4.5 WPSDocManager

| 接口/方法 | 输入参数 | 返回值 | 测试类型 |
|----------|---------|--------|---------|
| `initWPS()` | - | Result<Unit> | 单元测试 |
| `loadDocuments()` | - | Result<List<WPSDocument>> | 单元测试 |
| `openDocument(doc)` | doc: WPSDocument | Intent? | 单元测试 |
| `saveDocument(doc)` | doc: WPSDocument | Result<Unit> | 单元测试 |
| `getRecentDocuments()` | - | List<WPSDocument> | 单元测试 |
| `getFavoriteDocuments()` | - | List<WPSDocument> | 单元测试 |
| `addToFavorites(doc)` | doc: WPSDocument | Result<Unit> | 单元测试 |

**WPSDocument 数据类:**

```kotlin
data class WPSDocument(
    val id: String,
    val name: String,
    val path: String,
    val size: Long,
    val lastModified: Instant,
    val mimeType: String,
    val thumbnailUrl: String? = null
)
```

**单元测试用例 (7个):**

```kotlin
@Test fun `initWPS should configure WPS client`()
@Test fun `loadDocuments should return document list`()
@Test fun `openDocument should return intent for WPS`()
@Test fun `openDocument should return null when VPN disconnected`()
@Test fun `saveDocument should upload to server`()
@Test fun `getRecentDocuments should return last accessed`()
@Test fun `addToFavorites should persist favorite status`()
```

**E2E测试用例:**

```kotlin
@Test fun `E2E-016: 打开云端文档成功`()
@Test fun `E2E-017: 文档编辑后自动保存到服务器`()
@Test fun `E2E-018: VPN断开时无法访问内网文档`()
@Test fun `E2E-019: 收藏文档后能在收藏夹快速访问`()
```

---

## 5. Phase 3: UI实现 (3天)

### 5.1 HomeScreen

| 组件/方法 | 说明 | 测试类型 |
|----------|------|---------|
| `HomeScreen()` | 主首页Composable | - |
| `VpnStatusCard()` | VPN状态卡片 | UI测试 |
| `QuickActions()` | 快捷操作入口 | UI测试 |
| `RecentConversations()` | 最近会话 | UI测试 |
| `UserProfileHeader()` | 用户信息头部 | UI测试 |

**UI测试用例:**

```kotlin
@Test fun `HomeScreen displays VPN status card`()
@Test fun `HomeScreen displays IM entry when VPN connected`()
@Test fun `HomeScreen displays Doc entry when VPN connected`()
@Test fun `HomeScreen shows user name after login`()
@Test fun `QuickActions navigate to correct screens`()
```

---

### 5.2 VPNScreen

| 组件/方法 | 说明 | 测试类型 |
|----------|------|---------|
| `VPNScreen()` | VPN状态页 | - |
| `ConnectButton()` | 连接/断开按钮 | UI测试 |
| `StatusIndicator()` | 状态指示器 | UI测试 |
| `DiagnosticsPanel()` | 诊断面板 | UI测试 |
| `ConnectionInfo()` | 连接信息展示 | UI测试 |
| `OVPNConfigInput()` | OpenVPN配置文件输入 | UI测试 |

**UI测试用例:**

```kotlin
@Test fun `VPNScreen shows connected status when connected`()
@Test fun `VPNScreen shows disconnected status initially`()
@Test fun `ConnectButton triggers connection on click`()
@Test fun `DiagnosticsPanel shows latency info`()
@Test fun `ConnectionInfo displays DNS servers`()
@Test fun `OVPNConfigInput accepts config paste`()
```

---

### 5.3 MessageListScreen & ChatScreen

| 组件/方法 | 说明 | 测试类型 |
|----------|------|---------|
| `MessageListScreen()` | 消息列表页 | - |
| `ChatListItem()` | 会话列表项 | UI测试 |
| `ChatScreen()` | 聊天页 | - |
| `MessageBubble()` | 消息气泡 | UI测试 |
| `MessageInput()` | 消息输入框 | UI测试 |
| `SendButton()` | 发送按钮 | UI测试 |

**UI测试用例:**

```kotlin
@Test fun `MessageListScreen shows conversation list`()
@Test fun `ChatListItem shows contact name and last message`()
@Test fun `ChatScreen shows message history`()
@Test fun `MessageBubble displays correct sender info`()
@Test fun `MessageInput accepts text input`()
@Test fun `SendButton sends message on click`()
@Test fun `SendButton is disabled when input empty`()
```

---

### 5.4 DocCenterScreen

| 组件/方法 | 说明 | 测试类型 |
|----------|------|---------|
| `DocCenterScreen()` | 文档中心页 | - |
| `DocumentList()` | 文档列表 | UI测试 |
| `DocumentItem()` | 文档项 | UI测试 |
| `FavoriteTab()` | 收藏标签页 | UI测试 |
| `RecentTab()` | 最近标签页 | UI测试 |

**UI测试用例:**

```kotlin
@Test fun `DocCenterScreen shows document list`()
@Test fun `DocumentItem displays name and modified date`()
@Test fun `FavoriteTab shows only favorited documents`()
@Test fun `RecentTab shows recently accessed documents`()
@Test fun `DocumentItem click opens WPS`()
```

---

### 5.5 ContactsScreen

| 组件/方法 | 说明 | 测试类型 |
|----------|------|---------|
| `ContactsScreen()` | 通信录页 | - |
| `ContactList()` | 联系人列表 | UI测试 |
| `ContactItem()` | 联系人项 | UI测试 |
| `SearchBar()` | 搜索栏 | UI测试 |
| `DepartmentFilter()` | 部门筛选 | UI测试 |

**UI测试用例:**

```kotlin
@Test fun `ContactsScreen shows all contacts`()
@Test fun `ContactItem displays name and department`()
@Test fun `SearchBar filters contacts on input`()
@Test fun `DepartmentFilter shows department picker`()
@Test fun `ContactItem click opens chat`()
```

---

## 6. Phase 4: 测试完善 (3天)

### 6.1 单元测试统计

| Manager | 测试用例数 | 覆盖率目标 |
|---------|-----------|-----------|
| KeycloakAuthManager | 8 | 80% |
| VPNManager | 10 | 85% |
| IMManager | 12 | 85% |
| DirectoryManager | 7 | 80% |
| WPSDocManager | 7 | 80% |
| **总计** | **44** | **82%** |

### 6.2 E2E测试统计

| 场景ID | 测试用例 | 优先级 | 测试类型 |
|-------|---------|--------|---------|
| E2E-001 | 用户登录后能访问首页所有功能 | P0 | Espresso |
| E2E-002 | 登录失败后显示错误提示 | P1 | Espresso |
| E2E-003 | Token过期后自动刷新 | P1 | Espresso |
| E2E-004 | VPN连接成功并显示已连接状态 | P0 | Espresso |
| E2E-005 | VPN断开后IM功能不可用 | P0 | Espresso |
| E2E-006 | VPN连接异常时显示诊断信息 | P1 | Espresso |
| E2E-007 | VPN切换网络后自动重连 | P2 | Espresso |
| E2E-008 | 发送文本消息成功 | P0 | Espresso |
| E2E-009 | 接收消息时显示通知 | P1 | Espresso |
| E2E-010 | 发送文件消息成功 | P1 | Espresso |
| E2E-011 | 消息发送失败后显示重试选项 | P1 | Espresso |
| E2E-012 | 消息历史正确加载 | P1 | Espresso |
| E2E-013 | 通信录搜索正确返回结果 | P1 | Espresso |
| E2E-014 | 按部门筛选联系人 | P2 | Espresso |
| E2E-015 | 通信录显示用户详情 | P2 | Espresso |
| E2E-016 | 打开云端文档成功 | P0 | Espresso |
| E2E-017 | 文档编辑后自动保存到服务器 | P1 | Espresso |
| E2E-018 | VPN断开时无法访问内网文档 | P1 | Espresso |
| E2E-019 | 收藏文档后能在收藏夹快速访问 | P2 | Espresso |
| E2E-020 | 1000消息压力测试 | P2 | Performance |
| E2E-021 | 并发登录压力测试 | P2 | Performance |
| **总计** | **21** | - | - |

### 6.3 集成测试

| 测试场景 | 说明 |
|---------|------|
| VPN-IM联调 | VPN断开时IM自动断开连接 |
| VPN-IM重连 | VPN重连后IM自动重连 |
| Auth-VPN联调 | Token过期时VPN保持连接 |
| 全流程测试 | 登录→VPN→IM→文档 |

---

## 7. OpenVPN 配置说明

### OpenVPN .ovpn 配置文件示例

```conf
# client.ovpn
client
dev tun
proto tcp
remote vpn.company.internal 1194
resolv-retry infinite
nobind
persist-key
persist-tun
ca ca.crt
cert client.crt
key client.key
remote-cert-tls server
cipher AES-256-GCM
auth SHA256
compress lz4
verb 3
```

### 证书生成

```bash
# 使用EasyRSA生成证书
./easyrsa gen-req client1 nopass
./easyrsa sign-req client client1
```

---

## 8. 测试用例总览

| 类型 | 数量 |
|------|------|
| 单元测试 | 44个 |
| E2E测试 | 21个 |
| 集成测试 | 4个 |
| **总计** | **69个** |

---

## 9. 项目交付清单

| 交付物 | 状态 |
|-------|------|
| 源代码 (完整Android项目) | ☐ |
| 架构文档 (设计文档v1.3) | 待更新 |
| API文档 (OpenAPI 3.0) | ✅ |
| 单元测试 (44个) | ☐ |
| E2E测试 (21个) | ☐ |
| CI/CD配置 | ☐ |

---

## 10. 下一步行动

确认以上计划后，我将开始：

1. **Phase 1: 基础架构** - 创建项目结构、配置Gradle、Hilt DI
2. **Phase 2: 核心管理器** - 实现5个Manager及其单元测试
3. **Phase 3: UI实现** - 实现5个页面及其UI测试
4. **Phase 4: 测试完善** - 补充E2E测试和CI/CD配置

---

## 附录: 方案变更历史

| 版本 | 日期 | 变更内容 |
|------|------|---------|
| v1.0 | 2026-06-08 | 初始版本 (指掌易SDK) |
| v2.0 | 2026-06-08 | 补充TDD接口和测试用例 |
| v3.0 | 2026-06-09 | 改用OpenVPN，暂不启用MDM |

请确认计划是否满足需求。
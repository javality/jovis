# Jovis IM — 即时通讯系统

一套完整的即时通讯解决方案，包含 **Java 后端服务** 和 **H5 移动端前端**，支持单聊、群聊及丰富的多媒体消息类型。

---

## 核心亮点

- **实时双通道通信**：HTTP RESTful API + Netty WebSocket 双协议并行，消息实时推送零延迟
- **丰富消息类型**：文本、图片、语音（长按录音）、位置（GPS自动定位）、分享链接，覆盖主流IM场景
- **完整群聊管理**：创建/解散群、邀请/踢出成员、群资料编辑、禁言/取消禁言、群主权限管控
- **消息撤回**：2分钟内消息撤回，雪花ID精度安全处理（Long→String序列化）
- **云端文件存储**：腾讯云 COS 对象存储，支持图片/音频/文件上传，格式白名单校验
- **免登录快捷入口**：URL 带 userId 参数自动登录，便于第三方系统集成跳转
- **在线状态管理**：Redis 实现用户在线状态跟踪，支持 TTL 自动过期

---

## 技术架构

### 后端服务

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 21 | 开发语言 |
| Spring Boot | 3.2.5 | Web 框架 & 应用容器 |
| Netty | 4.1.108 | WebSocket 长连接服务 |
| MyBatis-Plus | 3.5.5 | ORM & 数据访问层 |
| MySQL | 8.x | 关系型数据库 |
| Redis | 6.x+ | 在线状态管理 & 缓存 |
| 腾讯云 COS | 5.6.227 | 文件/图片/音频存储 |
| Hutool | 5.8.25 | 工具类库 |

### 前端 H5

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4 | 前端框架 |
| Vite | 5.2 | 构建工具 |
| Vue Router | 4.3 | 路由管理 |
| Pinia | 2.1 | 状态管理 |
| Vant | 4.8 | 移动端 UI 组件库 |
| Axios | 1.7 | HTTP 请求 |
| Sass | 1.72 | CSS 预处理 |

### 系统架构图

```
┌─────────────┐         ┌──────────────────────────────────────┐
│   H5 前端    │◄──────►│          Spring Boot 服务端            │
│  Vue3+Vant  │  HTTP   │                                      │
└──────┬──────┘         │  ┌────────────┐  ┌───────────────┐  │
       │                │  │ REST API   │  │ Netty WS 服务  │  │
       │  WebSocket     │  │ (Port 8081)│  │ (Port 9090)   │  │
       └───────────────►│  └─────┬──────┘  └───────┬───────┘  │
                        │        │                  │          │
                        │  ┌─────▼──────────────────▼───────┐  │
                        │  │         业务逻辑层              │  │
                        │  │  (单聊/群聊/关系链/文件上传)     │  │
                        │  └─────┬──────────────────┬───────┘  │
                        │        │                  │          │
                        │  ┌─────▼──────┐    ┌─────▼──────┐   │
                        │  │   MySQL    │    │   Redis    │   │
                        │  │  数据持久化 │    │ 在线状态管理│   │
                        │  └────────────┘    └────────────┘   │
                        └──────────────────────────────────────┘
```

---

## 快速启动

### 环境要求

- JDK 21+
- Maven 3.2.5+
- MySQL 8.x
- Redis 6.x+
- Node.js 18+（前端开发）

### 后端启动

```bash
# 1. 创建数据库表
mysql -u root -p < src/main/resources/db/schema.sql

# 2. 修改配置文件
编辑 src/main/resources/application.yml
# - 数据库连接信息（URL、用户名、密码）
# - Redis 连接信息
# - 腾讯云 COS 配置（可选）

# 3. 编译并启动
mvn spring-boot:run
```

启动后：
- HTTP 接口：`http://localhost:8081`
- WebSocket：`ws://localhost:9090/ws`

### 前端启动

```bash
cd jovis-h5

# 安装依赖
npm install

# 开发模式启动
npm run dev

# 生产构建
npm run build
```

### 接口文档

详见 [API_DOC.md](./API_DOC.md)，包含完整的 RESTful 接口说明。

---

## 项目结构

```
jovis/
├── src/main/java/com/jovis/im/
│   ├── controller/       # REST API 控制器
│   ├── service/          # 业务逻辑层
│   ├── mapper/           # MyBatis-Plus 数据访问层
│   ├── model/            # 实体类、DTO、VO、枚举
│   ├── netty/            # Netty WebSocket 服务
│   └── config/           # 配置类
├── src/main/resources/
│   ├── application.yml   # 应用配置
│   └── db/schema.sql     # 数据库建表脚本
├── jovis-h5/             # H5 前端项目
│   ├── src/
│   │   ├── views/        # 页面视图
│   │   ├── components/   # 公共组件
│   │   ├── api/          # 接口请求
│   │   ├── stores/       # Pinia 状态管理
│   │   └── router/       # 路由配置
│   └── package.json
├── API_DOC.md            # 接口文档
├── pom.xml               # Maven 配置
└── README.md
```

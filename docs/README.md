# IM 即时通信系统

## 项目简介

IM 是一个功能完善的即时通信系统，支持私聊、群聊、项目群组、文件传输、代码分享等功能。系统采用前后端分离架构，支持 Web 端和桌面客户端（Windows/macOS/Linux）。

## 核心特性

### 通信功能
- **即时通信**: 基于 WebSocket 的全双工实时通信
- **私聊/群聊**: 支持一对一私聊和多人群聊
- **消息类型**: 文本、图片、文件、代码片段、系统消息
- **消息撤回**: 支持 2 分钟内撤回消息
- **@提醒**: 支持 @特定成员或 @全体成员
- **消息回复**: 支持引用回复历史消息

### 群组功能
- **群组管理**: 创建、解散、转让群组
- **成员管理**: 邀请、移除、设置管理员
- **群公告**: 发布、置顶、删除公告
- **项目群组**: 与项目关联的自动群组

### 高级特性
- **会话管理**: 置顶、静音、删除会话
- **未读统计**: 实时未读消息计数
- **消息漫游**: 多端消息同步
- **在线状态**: 实时在线状态显示
- **消息搜索**: 基于 Elasticsearch 的全文检索

### 开放平台
- **OAuth2.0 授权**: 支持第三方系统接入
- **Open API**: 完整的 RESTful API
- **Webhook 回调**: 消息事件通知

## 技术栈

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | Java 开发环境 |
| Spring Boot | 3.2.x | 核心框架 |
| Spring Security | 6.x | 安全框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| Netty | 4.1.x | WebSocket 服务 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 7.0+ | 缓存/消息队列 |
| Elasticsearch | 8.x | 全文检索 |
| MinIO | Latest | 文件存储 |

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4+ | 前端框架 |
| TypeScript | 5.x | 类型安全 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| Element Plus | 2.x | UI 组件库（管理后台） |
| TailwindCSS | 3.x | 样式框架 |
| Tauri | 2.x | 桌面客户端框架 |

## 项目结构

```
im/
├── im-server/                    # 后端服务
│   ├── im-common/               # 公共模块
│   ├── im-core/                 # 核心业务模块
│   ├── im-websocket/            # WebSocket 模块
│   ├── im-admin/                # 管理后台 API
│   └── im-openapi/              # 开放平台 API
│
├── packages/                     # 前端 Monorepo
│   ├── shared/                  # 共享代码
│   ├── im-web/                  # Web 客户端
│   ├── im-client/               # 桌面客户端
│   └── im-admin-web/            # 管理后台
│
├── docs/                        # 文档
├── docker/                      # Docker 配置
└── scripts/                     # 部署脚本
```

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- pnpm 8+
- MySQL 8.0+
- Redis 7.0+

### 后端启动

```bash
# 进入后端目录
cd im-server

# 编译项目
mvn clean package -DskipTests

# 启动核心服务
java -jar im-core/target/im-core-1.0.0.jar

# 启动 WebSocket 服务
java -jar im-websocket/target/im-websocket-1.0.0.jar
```

### 前端启动

```bash
# 安装依赖
pnpm install

# 启动 Web 客户端
pnpm --filter im-web dev

# 启动管理后台
pnpm --filter im-admin-web dev
```

## 文档目录

- [架构设计](./ARCHITECTURE.md) - 系统架构详解
- [API 文档](./API.md) - RESTful API 接口
- [数据库设计](./DATABASE.md) - 表结构设计
- [部署指南](./DEPLOYMENT.md) - 部署与运维
- [开发指南](./DEVELOPMENT.md) - 开发规范

## 许可证

MIT License

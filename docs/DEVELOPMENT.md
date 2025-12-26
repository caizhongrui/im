# 开发指南

## 开发环境搭建

### 1. 环境准备

#### 必需软件

| 软件 | 版本 | 下载地址 |
|------|------|----------|
| JDK | 17+ | https://adoptium.net/ |
| Node.js | 18+ | https://nodejs.org/ |
| pnpm | 8+ | `npm install -g pnpm` |
| Maven | 3.9+ | https://maven.apache.org/ |
| MySQL | 8.0+ | https://dev.mysql.com/ |
| Redis | 7.0+ | https://redis.io/ |
| IDE | - | IntelliJ IDEA / VS Code |

#### IDE 插件推荐

**IntelliJ IDEA**
- Lombok
- MyBatisX
- Spring Boot Assistant

**VS Code**
- Vue - Official
- TypeScript Vue Plugin
- ESLint
- Prettier

### 2. 项目克隆

```bash
git clone https://github.com/your-org/im.git
cd im
```

### 3. 数据库初始化

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE im DEFAULT CHARACTER SET utf8mb4;"

# 导入表结构
mysql -u root -p im < im-server/im-core/src/main/resources/db/schema.sql
```

### 4. 后端启动

```bash
cd im-server

# 安装依赖
mvn clean install -DskipTests

# 启动核心服务
cd im-core
mvn spring-boot:run

# 新终端启动 WebSocket 服务
cd im-websocket
mvn spring-boot:run
```

### 5. 前端启动

```bash
cd packages

# 安装依赖
pnpm install

# 启动 Web 客户端开发服务器
pnpm --filter im-web dev

# 新终端启动管理后台
pnpm --filter im-admin-web dev
```

### 6. 访问地址

| 服务 | 地址 |
|------|------|
| Web 客户端 | http://localhost:5173 |
| 管理后台 | http://localhost:5174 |
| 核心 API | http://localhost:8080 |
| WebSocket | ws://localhost:8081/ws |

---

## 项目结构

### 后端结构

```
im-server/
├── pom.xml                      # 父 POM
├── im-common/                   # 公共模块
│   └── src/main/java/com/im/common/
│       ├── config/              # 配置类
│       │   ├── MybatisPlusConfig.java
│       │   └── RedisConfig.java
│       ├── entity/              # 基础实体
│       │   └── BaseEntity.java
│       ├── exception/           # 异常处理
│       │   ├── BusinessException.java
│       │   └── GlobalExceptionHandler.java
│       ├── result/              # 统一响应
│       │   ├── Result.java
│       │   └── ResultCode.java
│       └── utils/               # 工具类
│
├── im-core/                     # 核心业务模块
│   └── src/main/java/com/im/core/
│       ├── controller/          # REST 控制器
│       │   ├── AuthController.java
│       │   ├── UserController.java
│       │   ├── ConversationController.java
│       │   ├── MessageController.java
│       │   └── GroupController.java
│       ├── dto/                 # 数据传输对象
│       │   ├── request/         # 请求 DTO
│       │   └── response/        # 响应 DTO
│       ├── entity/              # 实体类
│       ├── mapper/              # MyBatis Mapper
│       ├── security/            # 安全配置
│       │   ├── JwtTokenProvider.java
│       │   ├── JwtAuthenticationFilter.java
│       │   ├── SecurityConfig.java
│       │   └── UserPrincipal.java
│       └── service/             # 业务服务
│           ├── impl/            # 服务实现
│           ├── UserService.java
│           ├── ConversationService.java
│           ├── MessageService.java
│           └── GroupService.java
│
├── im-websocket/                # WebSocket 模块
│   └── src/main/java/com/im/websocket/
│       ├── config/              # 配置
│       ├── handler/             # 消息处理器
│       ├── listener/            # 事件监听
│       ├── protocol/            # 消息协议
│       └── server/              # Netty 服务器
│
├── im-admin/                    # 管理后台 API
└── im-openapi/                  # 开放平台 API
```

### 前端结构

```
packages/
├── shared/                      # 共享代码
│   └── src/
│       ├── api/                 # API 封装
│       │   ├── index.ts         # Axios 实例
│       │   ├── user.ts
│       │   ├── conversation.ts
│       │   ├── message.ts
│       │   └── group.ts
│       ├── stores/              # Pinia 状态
│       │   └── index.ts
│       ├── socket/              # WebSocket 客户端
│       │   └── index.ts
│       ├── composables/         # 组合式函数
│       │   └── index.ts
│       ├── components/          # 通用组件
│       ├── types/               # TypeScript 类型
│       │   └── index.ts
│       └── utils/               # 工具函数
│           └── index.ts
│
├── im-web/                      # Web 客户端
│   ├── src/
│   │   ├── views/               # 页面组件
│   │   ├── layouts/             # 布局组件
│   │   ├── router/              # 路由配置
│   │   ├── assets/              # 静态资源
│   │   ├── App.vue
│   │   └── main.ts
│   ├── index.html
│   └── vite.config.ts
│
├── im-client/                   # Tauri 桌面客户端
│   ├── src/                     # Vue 前端
│   └── src-tauri/               # Rust 后端
│       ├── src/
│       │   ├── main.rs
│       │   ├── commands.rs      # Tauri 命令
│       │   ├── tray.rs          # 系统托盘
│       │   └── notification.rs  # 桌面通知
│       └── tauri.conf.json
│
└── im-admin-web/                # 管理后台
    └── src/
        ├── views/
        ├── router/
        └── main.ts
```

---

## 编码规范

### Java 规范

#### 命名约定

```java
// 类名：大驼峰
public class UserService {}

// 方法名：小驼峰
public void sendMessage() {}

// 常量：全大写下划线
public static final String STATUS_ACTIVE = "ACTIVE";

// 变量：小驼峰
private String userName;
```

#### 代码风格

```java
// 1. 使用 Lombok 简化代码
@Data
@Builder
public class UserResponse {
    private Long id;
    private String username;
}

// 2. 使用 Optional 避免空指针
public Optional<User> findById(Long id) {
    return Optional.ofNullable(userMapper.selectById(id));
}

// 3. 使用 Stream API
List<Long> userIds = users.stream()
    .map(User::getId)
    .collect(Collectors.toList());

// 4. 异常处理
if (user == null) {
    throw new BusinessException(ResultCode.USER_NOT_FOUND);
}
```

#### 注释规范

```java
/**
 * 用户服务接口
 *
 * @author developer
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 根据ID获取用户
     *
     * @param id 用户ID
     * @return 用户信息
     * @throws BusinessException 用户不存在时抛出
     */
    UserResponse getById(Long id);
}
```

### TypeScript 规范

#### 命名约定

```typescript
// 接口：I 前缀或大驼峰
interface User {
  id: number
  username: string
}

// 类型：大驼峰
type MessageType = 'TEXT' | 'IMAGE' | 'FILE'

// 函数：小驼峰
function sendMessage() {}

// 常量：全大写或大驼峰
const API_BASE_URL = '/api'
const MessageTypes = {
  TEXT: 'TEXT',
  IMAGE: 'IMAGE'
}
```

#### Vue 组件规范

```vue
<script setup lang="ts">
// 1. 导入顺序：Vue > 外部库 > 内部模块
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'

// 2. Props 定义
interface Props {
  userId: number
  readonly?: boolean
}
const props = withDefaults(defineProps<Props>(), {
  readonly: false
})

// 3. Emits 定义
const emit = defineEmits<{
  (e: 'update', value: string): void
  (e: 'close'): void
}>()

// 4. 响应式状态
const loading = ref(false)
const userStore = useUserStore()

// 5. 计算属性
const displayName = computed(() => userStore.user?.nickname)

// 6. 生命周期
onMounted(() => {
  fetchData()
})

// 7. 方法
async function fetchData() {
  loading.value = true
  try {
    // ...
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="user-card">
    <!-- 模板内容 -->
  </div>
</template>

<style scoped>
.user-card {
  /* 样式 */
}
</style>
```

---

## Git 工作流

### 分支策略

```
main          # 主分支，生产环境
├── develop   # 开发分支
├── feature/* # 功能分支
├── bugfix/*  # 修复分支
└── release/* # 发布分支
```

### 提交规范

```bash
# 格式
<type>(<scope>): <subject>

# 类型
feat:     新功能
fix:      修复 Bug
docs:     文档更新
style:    代码格式
refactor: 重构
test:     测试
chore:    构建/工具

# 示例
feat(message): 添加消息撤回功能
fix(websocket): 修复心跳超时问题
docs(api): 更新 API 文档
```

### 开发流程

```bash
# 1. 从 develop 创建功能分支
git checkout develop
git pull origin develop
git checkout -b feature/message-revoke

# 2. 开发并提交
git add .
git commit -m "feat(message): 添加消息撤回功能"

# 3. 推送并创建 PR
git push origin feature/message-revoke

# 4. Code Review 通过后合并到 develop
```

---

## 测试规范

### 单元测试

```java
@SpringBootTest
class UserServiceTest {

    @Autowired
    private UserService userService;

    @MockBean
    private UserMapper userMapper;

    @Test
    void testGetById_Success() {
        // Given
        User user = new User();
        user.setId(1L);
        user.setUsername("test");
        when(userMapper.selectById(1L)).thenReturn(user);

        // When
        UserResponse result = userService.getById(1L);

        // Then
        assertNotNull(result);
        assertEquals("test", result.getUsername());
    }

    @Test
    void testGetById_NotFound() {
        // Given
        when(userMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            userService.getById(999L);
        });
    }
}
```

### 集成测试

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testLogin_Success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        ResponseEntity<Result<LoginResponse>> response = restTemplate.postForEntity(
            "/api/auth/login",
            request,
            new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getData().getToken());
    }
}
```

### 前端测试

```typescript
// vitest 单元测试
import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import MessageItem from '@/components/MessageItem.vue'

describe('MessageItem', () => {
  it('renders message content', () => {
    const wrapper = mount(MessageItem, {
      props: {
        message: {
          id: 1,
          type: 'TEXT',
          content: 'Hello World',
          senderId: 1
        }
      }
    })

    expect(wrapper.text()).toContain('Hello World')
  })
})
```

---

## 常见问题

### 1. 跨域问题

开发环境已配置代理，无需额外处理。生产环境通过 Nginx 统一入口解决。

```typescript
// vite.config.ts
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/ws': {
        target: 'ws://localhost:8081',
        ws: true
      }
    }
  }
})
```

### 2. 热更新不生效

```bash
# 清理缓存重启
rm -rf node_modules/.vite
pnpm dev
```

### 3. MyBatis 日志

```yaml
# application-dev.yml
logging:
  level:
    com.im.core.mapper: DEBUG
```

### 4. WebSocket 调试

使用浏览器开发者工具的 Network > WS 面板查看 WebSocket 消息。

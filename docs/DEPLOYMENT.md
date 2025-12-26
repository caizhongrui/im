# 部署指南

## 环境要求

### 服务器配置

| 组件 | 最低配置 | 推荐配置 |
|------|----------|----------|
| CPU | 2 核 | 4 核+ |
| 内存 | 4 GB | 8 GB+ |
| 磁盘 | 50 GB SSD | 200 GB SSD |
| 带宽 | 5 Mbps | 20 Mbps+ |

### 软件依赖

| 软件 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | OpenJDK 或 Oracle JDK |
| Node.js | 18+ | LTS 版本 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 7.0+ | 缓存/消息队列 |
| Nginx | 1.24+ | 反向代理 |
| Docker | 24+ | 可选，容器化部署 |

---

## 方式一：传统部署

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE im DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建用户并授权
CREATE USER 'im'@'%' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON im.* TO 'im'@'%';
FLUSH PRIVILEGES;

# 导入表结构
mysql -u im -p im < im-server/im-core/src/main/resources/db/schema.sql
```

### 2. Redis 配置

```bash
# 编辑 redis.conf
vim /etc/redis/redis.conf

# 设置密码
requirepass your_redis_password

# 开启持久化
appendonly yes

# 重启 Redis
systemctl restart redis
```

### 3. 后端部署

#### 3.1 编译项目

```bash
cd im-server

# 编译打包
mvn clean package -DskipTests

# 生成的 JAR 文件
# im-core/target/im-core-1.0.0.jar
# im-websocket/target/im-websocket-1.0.0.jar
# im-admin/target/im-admin-1.0.0.jar
```

#### 3.2 配置文件

创建生产环境配置 `application-prod.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/im?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: im
    password: your_password
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5

  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
      database: 0

jwt:
  secret: your_jwt_secret_key_at_least_32_characters
  expiration: 86400000

logging:
  level:
    root: INFO
    com.im: INFO
  file:
    name: /var/log/im/im-core.log
```

#### 3.3 启动服务

```bash
# 创建日志目录
sudo mkdir -p /var/log/im
sudo chown $USER:$USER /var/log/im

# 启动核心服务
nohup java -jar im-core-1.0.0.jar \
  --spring.profiles.active=prod \
  -Xms512m -Xmx1024m \
  > /dev/null 2>&1 &

# 启动 WebSocket 服务
nohup java -jar im-websocket-1.0.0.jar \
  --spring.profiles.active=prod \
  -Xms256m -Xmx512m \
  > /dev/null 2>&1 &

# 启动管理后台服务
nohup java -jar im-admin-1.0.0.jar \
  --spring.profiles.active=prod \
  -Xms256m -Xmx512m \
  > /dev/null 2>&1 &
```

#### 3.4 Systemd 服务

创建服务文件 `/etc/systemd/system/im-core.service`：

```ini
[Unit]
Description=IM Core Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=im
WorkingDirectory=/opt/im
ExecStart=/usr/bin/java -jar /opt/im/im-core-1.0.0.jar --spring.profiles.active=prod -Xms512m -Xmx1024m
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
# 启用并启动服务
sudo systemctl daemon-reload
sudo systemctl enable im-core
sudo systemctl start im-core
```

### 4. 前端部署

#### 4.1 编译前端

```bash
cd packages

# 安装依赖
pnpm install

# 编译 Web 客户端
pnpm --filter im-web build

# 编译管理后台
pnpm --filter im-admin-web build
```

#### 4.2 Nginx 配置

```nginx
# /etc/nginx/conf.d/im.conf

# Web 客户端
server {
    listen 80;
    server_name im.example.com;

    # 强制 HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name im.example.com;

    ssl_certificate /etc/nginx/ssl/im.example.com.crt;
    ssl_certificate_key /etc/nginx/ssl/im.example.com.key;
    ssl_protocols TLSv1.2 TLSv1.3;

    root /var/www/im-web;
    index index.html;

    # 前端路由
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 代理
    location /api {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # WebSocket 代理
    location /ws {
        proxy_pass http://127.0.0.1:8081;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_read_timeout 86400s;
        proxy_send_timeout 86400s;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }

    # Gzip 压缩
    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml;
    gzip_min_length 1000;
}

# 管理后台
server {
    listen 443 ssl http2;
    server_name admin.im.example.com;

    ssl_certificate /etc/nginx/ssl/im.example.com.crt;
    ssl_certificate_key /etc/nginx/ssl/im.example.com.key;

    root /var/www/im-admin-web;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://127.0.0.1:8082;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

```bash
# 测试配置
sudo nginx -t

# 重载配置
sudo systemctl reload nginx
```

---

## 方式二：Docker 部署

### 1. Docker Compose 配置

创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: im-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root_password
      MYSQL_DATABASE: im
      MYSQL_USER: im
      MYSQL_PASSWORD: im_password
    volumes:
      - mysql_data:/var/lib/mysql
      - ./im-server/im-core/src/main/resources/db/schema.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    container_name: im-redis
    command: redis-server --requirepass redis_password --appendonly yes
    volumes:
      - redis_data:/data
    ports:
      - "6379:6379"
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  im-core:
    build:
      context: ./im-server/im-core
      dockerfile: Dockerfile
    container_name: im-core
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/im
      SPRING_DATASOURCE_USERNAME: im
      SPRING_DATASOURCE_PASSWORD: im_password
      SPRING_DATA_REDIS_HOST: redis
      SPRING_DATA_REDIS_PASSWORD: redis_password
    ports:
      - "8080:8080"

  im-websocket:
    build:
      context: ./im-server/im-websocket
      dockerfile: Dockerfile
    container_name: im-websocket
    depends_on:
      - redis
      - im-core
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATA_REDIS_HOST: redis
      SPRING_DATA_REDIS_PASSWORD: redis_password
    ports:
      - "8081:8081"

  im-web:
    build:
      context: ./packages/im-web
      dockerfile: Dockerfile
    container_name: im-web
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/ssl:/etc/nginx/ssl:ro
    depends_on:
      - im-core
      - im-websocket

volumes:
  mysql_data:
  redis_data:
```

### 2. Dockerfile 示例

后端 Dockerfile (`im-server/im-core/Dockerfile`)：

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/im-core-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

前端 Dockerfile (`packages/im-web/Dockerfile`)：

```dockerfile
FROM node:18-alpine AS builder
WORKDIR /app
COPY package.json pnpm-lock.yaml ./
RUN npm install -g pnpm && pnpm install
COPY . .
RUN pnpm build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80 443
CMD ["nginx", "-g", "daemon off;"]
```

### 3. 启动服务

```bash
# 构建并启动
docker-compose up -d --build

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

---

## 监控与运维

### 健康检查接口

```bash
# 核心服务健康检查
curl http://localhost:8080/actuator/health

# WebSocket 服务健康检查
curl http://localhost:8081/actuator/health
```

### 日志管理

```bash
# 查看实时日志
tail -f /var/log/im/im-core.log

# 日志轮转配置 /etc/logrotate.d/im
/var/log/im/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 644 im im
}
```

### 备份策略

```bash
#!/bin/bash
# /opt/im/backup.sh

DATE=$(date +%Y%m%d)
BACKUP_DIR=/backup/im

# 备份数据库
mysqldump -u im -p'password' im > $BACKUP_DIR/im_$DATE.sql

# 备份 Redis
redis-cli -a 'password' BGSAVE
cp /var/lib/redis/dump.rdb $BACKUP_DIR/redis_$DATE.rdb

# 清理 7 天前的备份
find $BACKUP_DIR -mtime +7 -delete
```

### 性能调优

#### JVM 参数优化

```bash
java -jar im-core-1.0.0.jar \
  -Xms1g -Xmx2g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/var/log/im/heapdump.hprof
```

#### MySQL 优化

```ini
# my.cnf
[mysqld]
innodb_buffer_pool_size = 1G
innodb_log_file_size = 256M
max_connections = 500
query_cache_size = 64M
```

#### Redis 优化

```conf
# redis.conf
maxmemory 1gb
maxmemory-policy allkeys-lru
```

---

## 故障排查

### 常见问题

1. **WebSocket 连接失败**
   - 检查 Nginx WebSocket 代理配置
   - 确认防火墙开放 8081 端口
   - 检查 Token 是否有效

2. **消息推送延迟**
   - 检查 Redis 连接状态
   - 查看 WebSocket 服务日志
   - 确认服务器资源是否充足

3. **数据库连接池耗尽**
   - 增加连接池大小
   - 检查是否有慢查询
   - 优化数据库索引

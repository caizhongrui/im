# 构建阶段
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 复制 pom 文件并下载依赖
COPY pom.xml .
COPY im-common/pom.xml im-common/
COPY im-core/pom.xml im-core/
COPY im-websocket/pom.xml im-websocket/
COPY im-admin/pom.xml im-admin/
COPY im-openapi/pom.xml im-openapi/

# 下载依赖 (利用 Docker 缓存)
RUN mvn dependency:go-offline -B

# 复制源代码
COPY im-common/src im-common/src
COPY im-core/src im-core/src
COPY im-websocket/src im-websocket/src
COPY im-admin/src im-admin/src
COPY im-openapi/src im-openapi/src

# 构建项目
RUN mvn clean package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="IM Team"
LABEL description="IM 即时通信系统后端服务"

# 安装必要工具
RUN apk add --no-cache tzdata curl

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建应用用户
RUN addgroup -g 1000 app && adduser -u 1000 -G app -s /bin/sh -D app

WORKDIR /app

# 从构建阶段复制 JAR 包
COPY --from=builder /build/im-core/target/im-core-*.jar app.jar

# 设置目录权限
RUN chown -R app:app /app

# 切换到应用用户
USER app

# 暴露端口
EXPOSE 8080 8081

# JVM 参数
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=100"

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

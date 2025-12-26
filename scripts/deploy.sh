#!/bin/bash
# IM 即时通信系统 - 部署脚本

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 项目根目录
PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

# 检查环境
check_env() {
    log_info "检查运行环境..."

    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        log_error "Docker Compose 未安装"
        exit 1
    fi

    if ! command -v node &> /dev/null; then
        log_error "Node.js 未安装"
        exit 1
    fi

    if ! command -v pnpm &> /dev/null; then
        log_error "pnpm 未安装，正在安装..."
        npm install -g pnpm
    fi

    log_info "环境检查通过"
}

# 构建前端
build_frontend() {
    log_info "构建前端应用..."

    cd "$PROJECT_ROOT"

    # 安装依赖
    log_info "安装依赖..."
    pnpm install

    # 构建共享模块
    log_info "构建共享模块..."
    pnpm --filter @im/shared build

    # 构建 Web 客户端
    log_info "构建 Web 客户端..."
    pnpm --filter im-web build

    # 构建管理后台
    log_info "构建管理后台..."
    pnpm --filter im-admin-web build

    log_info "前端构建完成"
}

# 构建后端
build_backend() {
    log_info "构建后端服务..."

    cd "$PROJECT_ROOT/im-server"

    if command -v mvn &> /dev/null; then
        mvn clean package -DskipTests -B
    else
        log_warn "Maven 未安装，将使用 Docker 构建"
    fi

    log_info "后端构建完成"
}

# 启动服务
start_services() {
    log_info "启动 Docker 服务..."

    cd "$PROJECT_ROOT"

    # 检查 .env 文件
    if [ ! -f .env ]; then
        log_warn ".env 文件不存在，从模板创建..."
        cp .env.example .env
    fi

    # 启动基础服务
    log_info "启动基础服务 (MySQL, Redis, MinIO, Elasticsearch)..."
    docker compose up -d mysql redis minio elasticsearch

    # 等待服务就绪
    log_info "等待服务就绪..."
    sleep 30

    # 启动应用服务
    log_info "启动应用服务..."
    docker compose up -d im-server nginx

    log_info "所有服务已启动"
}

# 停止服务
stop_services() {
    log_info "停止 Docker 服务..."

    cd "$PROJECT_ROOT"
    docker compose down

    log_info "服务已停止"
}

# 查看状态
show_status() {
    log_info "服务状态:"
    docker compose ps
}

# 查看日志
show_logs() {
    local service=$1
    if [ -z "$service" ]; then
        docker compose logs -f --tail=100
    else
        docker compose logs -f --tail=100 "$service"
    fi
}

# 清理数据
clean_data() {
    log_warn "警告: 此操作将删除所有数据!"
    read -p "确认删除? (y/N): " confirm

    if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
        docker compose down -v
        log_info "数据已清理"
    else
        log_info "操作已取消"
    fi
}

# 初始化 MinIO
init_minio() {
    log_info "初始化 MinIO 存储桶..."

    # 等待 MinIO 启动
    sleep 10

    docker exec im-minio mc alias set local http://localhost:9000 minioadmin minioadmin123
    docker exec im-minio mc mb local/im-files --ignore-existing
    docker exec im-minio mc anonymous set download local/im-files

    log_info "MinIO 初始化完成"
}

# 帮助信息
show_help() {
    echo "IM 即时通信系统 - 部署脚本"
    echo ""
    echo "用法: $0 <命令>"
    echo ""
    echo "命令:"
    echo "  check       检查运行环境"
    echo "  build       构建前端和后端"
    echo "  build-fe    仅构建前端"
    echo "  build-be    仅构建后端"
    echo "  start       启动所有服务"
    echo "  stop        停止所有服务"
    echo "  restart     重启所有服务"
    echo "  status      查看服务状态"
    echo "  logs [服务]  查看日志"
    echo "  clean       清理所有数据"
    echo "  init-minio  初始化 MinIO"
    echo "  deploy      完整部署 (构建 + 启动)"
    echo "  help        显示帮助信息"
}

# 主函数
main() {
    case "${1:-help}" in
        check)
            check_env
            ;;
        build)
            build_frontend
            build_backend
            ;;
        build-fe)
            build_frontend
            ;;
        build-be)
            build_backend
            ;;
        start)
            start_services
            ;;
        stop)
            stop_services
            ;;
        restart)
            stop_services
            start_services
            ;;
        status)
            show_status
            ;;
        logs)
            show_logs "$2"
            ;;
        clean)
            clean_data
            ;;
        init-minio)
            init_minio
            ;;
        deploy)
            check_env
            build_frontend
            start_services
            init_minio
            show_status
            log_info "部署完成!"
            log_info "Web 客户端: http://localhost"
            log_info "管理后台: http://localhost/admin"
            log_info "MinIO 控制台: http://localhost:9001"
            ;;
        help|*)
            show_help
            ;;
    esac
}

main "$@"

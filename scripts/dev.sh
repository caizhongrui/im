#!/bin/bash
# IM 即时通信系统 - 开发环境启动脚本

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# 启动开发环境基础服务
start_dev() {
    log_info "启动开发环境基础服务..."
    docker compose -f docker-compose.dev.yml up -d

    log_info "等待服务启动..."
    sleep 15

    log_info "初始化 MinIO..."
    docker exec im-minio-dev mc alias set local http://localhost:9000 minioadmin minioadmin123 2>/dev/null || true
    docker exec im-minio-dev mc mb local/im-files --ignore-existing 2>/dev/null || true
    docker exec im-minio-dev mc anonymous set download local/im-files 2>/dev/null || true

    log_info "开发环境服务已启动!"
    echo ""
    echo "服务地址:"
    echo "  - MySQL:          localhost:3306 (im_user/im_password)"
    echo "  - Redis:          localhost:6379"
    echo "  - MinIO API:      http://localhost:9000"
    echo "  - MinIO Console:  http://localhost:9001 (minioadmin/minioadmin123)"
    echo "  - Elasticsearch:  http://localhost:9200"
    echo "  - Adminer:        http://localhost:8088"
    echo "  - Redis Commander: http://localhost:8089"
    echo ""
    echo "启动后端: cd im-server && mvn spring-boot:run"
    echo "启动前端: pnpm dev"
}

# 停止开发环境
stop_dev() {
    log_info "停止开发环境服务..."
    docker compose -f docker-compose.dev.yml down
    log_info "服务已停止"
}

# 清理开发环境数据
clean_dev() {
    log_warn "警告: 此操作将删除所有开发数据!"
    read -p "确认删除? (y/N): " confirm

    if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
        docker compose -f docker-compose.dev.yml down -v
        log_info "开发数据已清理"
    else
        log_info "操作已取消"
    fi
}

# 查看日志
show_logs() {
    docker compose -f docker-compose.dev.yml logs -f --tail=100 "$1"
}

# 帮助
show_help() {
    echo "IM 开发环境脚本"
    echo ""
    echo "用法: $0 <命令>"
    echo ""
    echo "命令:"
    echo "  start       启动开发环境服务"
    echo "  stop        停止开发环境服务"
    echo "  restart     重启开发环境服务"
    echo "  clean       清理开发环境数据"
    echo "  logs [服务]  查看日志"
    echo "  status      查看服务状态"
}

case "${1:-help}" in
    start)
        start_dev
        ;;
    stop)
        stop_dev
        ;;
    restart)
        stop_dev
        start_dev
        ;;
    clean)
        clean_dev
        ;;
    logs)
        show_logs "$2"
        ;;
    status)
        docker compose -f docker-compose.dev.yml ps
        ;;
    *)
        show_help
        ;;
esac

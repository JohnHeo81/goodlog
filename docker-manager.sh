#!/bin/bash

# GoodLog Project Docker 관리 스크립트
# 개발 환경 설정 및 관리를 위한 편의 스크립트

set -e

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 로고 출력
print_logo() {
    echo -e "${BLUE}"
    echo "   ___                 _ _                "
    echo "  / _ \  ___   ___  __| | |    ___   __ _ "
    echo " / /_\/ / _ \ / _ \/ _  | |   / _ \ / _  |"
    echo "/  ___/ | (_) | (_) | (_| | |__| (_) | (_| |"
    echo "\_/     \___/ \___/ \__,_|_____\___/ \__, |"
    echo "                                    |___/ "
    echo -e "${NC}"
    echo -e "${GREEN}🌊 DiveLog Project Docker Manager${NC}"
    echo "================================================"
}

# 도움말 출력
show_help() {
    echo -e "${YELLOW}사용법:${NC}"
    echo "  ./docker-manager.sh [명령어]"
    echo ""
    echo -e "${YELLOW}명령어:${NC}"
    echo "  start       - Docker 서비스 시작"
    echo "  stop        - Docker 서비스 중지"
    echo "  restart     - Docker 서비스 재시작"
    echo "  logs        - 로그 확인"
    echo "  status      - 서비스 상태 확인"
    echo "  clean       - 모든 컨테이너 및 볼륨 삭제 (주의!)"
    echo "  backup      - 데이터베이스 백업"
    echo "  restore     - 데이터베이스 복원"
    echo "  help        - 도움말 출력"
    echo ""
}

# Docker Compose 파일 확인
check_docker_compose() {
    if [ ! -f "docker-compose.yml" ]; then
        echo -e "${RED}❌ docker-compose.yml 파일을 찾을 수 없습니다.${NC}"
        exit 1
    fi
}

# Docker 설치 확인
check_docker() {
    if ! command -v docker &> /dev/null; then
        echo -e "${RED}❌ Docker가 설치되어 있지 않습니다.${NC}"
        echo -e "${YELLOW}Docker를 먼저 설치해주세요: https://docs.docker.com/get-docker/${NC}"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        echo -e "${RED}❌ Docker Compose가 설치되어 있지 않습니다.${NC}"
        exit 1
    fi
}

# Docker 서비스 시작
start_services() {
    echo -e "${GREEN}🚀 Docker 서비스를 시작합니다...${NC}"
    docker-compose up -d
    
    echo -e "${GREEN}⏳ MariaDB 초기화를 기다리는 중...${NC}"
    sleep 10
    
    echo -e "${GREEN}✅ 서비스가 성공적으로 시작되었습니다!${NC}"
    echo ""
    echo -e "${YELLOW}📊 접속 정보:${NC}"
    echo "  • MariaDB: localhost:3306"
    echo "  • Redis: localhost:6379"
    echo "  • phpMyAdmin: http://localhost:8080"
    echo ""
    echo -e "${YELLOW}📋 데이터베이스 정보:${NC}"
    echo "  • Database: goodlog_db"
    echo "  • Username: goodlog_user"
    echo "  • Password: goodlog123!"
}

# Docker 서비스 중지
stop_services() {
    echo -e "${YELLOW}🛑 Docker 서비스를 중지합니다...${NC}"
    docker-compose down
    echo -e "${GREEN}✅ 서비스가 중지되었습니다.${NC}"
}

# Docker 서비스 재시작
restart_services() {
    echo -e "${YELLOW}🔄 Docker 서비스를 재시작합니다...${NC}"
    docker-compose restart
    echo -e "${GREEN}✅ 서비스가 재시작되었습니다.${NC}"
}

# 로그 확인
show_logs() {
    echo -e "${BLUE}📋 Docker 서비스 로그:${NC}"
    docker-compose logs -f --tail=100
}

# 서비스 상태 확인
check_status() {
    echo -e "${BLUE}📊 Docker 서비스 상태:${NC}"
    docker-compose ps
    echo ""
    echo -e "${BLUE}💾 볼륨 사용량:${NC}"
    docker system df
}

# 모든 데이터 삭제 (주의!)
clean_all() {
    echo -e "${RED}⚠️  경고: 모든 컨테이너와 데이터가 삭제됩니다!${NC}"
    read -p "정말로 삭제하시겠습니까? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo -e "${YELLOW}🧹 정리 중...${NC}"
        docker-compose down -v --remove-orphans
        docker system prune -f
        echo -e "${GREEN}✅ 정리가 완료되었습니다.${NC}"
    else
        echo -e "${GREEN}취소되었습니다.${NC}"
    fi
}

# 데이터베이스 백업
backup_database() {
    BACKUP_FILE="backup/goodlog_backup_$(date +%Y%m%d_%H%M%S).sql"
    mkdir -p backup
    
    echo -e "${BLUE}💾 데이터베이스 백업 중...${NC}"
    docker-compose exec mariadb mysqldump -u goodlog_user -pgoodlog123! goodlog_db > $BACKUP_FILE
    echo -e "${GREEN}✅ 백업 완료: $BACKUP_FILE${NC}"
}

# 데이터베이스 복원
restore_database() {
    echo -e "${YELLOW}📁 사용 가능한 백업 파일:${NC}"
    ls -la backup/*.sql 2>/dev/null || echo "백업 파일이 없습니다."
    
    read -p "복원할 파일명을 입력하세요: " backup_file
    
    if [ -f "$backup_file" ]; then
        echo -e "${BLUE}🔄 데이터베이스 복원 중...${NC}"
        docker-compose exec -T mariadb mysql -u goodlog_user -pgoodlog123! goodlog_db < $backup_file
        echo -e "${GREEN}✅ 복원 완료${NC}"
    else
        echo -e "${RED}❌ 파일을 찾을 수 없습니다: $backup_file${NC}"
    fi
}

# 메인 실행 로직
main() {
    print_logo
    check_docker
    check_docker_compose
    
    case "$1" in
        "start")
            start_services
            ;;
        "stop")
            stop_services
            ;;
        "restart")
            restart_services
            ;;
        "logs")
            show_logs
            ;;
        "status")
            check_status
            ;;
        "clean")
            clean_all
            ;;
        "backup")
            backup_database
            ;;
        "restore")
            restore_database
            ;;
        "help"|"")
            show_help
            ;;
        *)
            echo -e "${RED}❌ 알 수 없는 명령어: $1${NC}"
            show_help
            exit 1
            ;;
    esac
}

# 스크립트 실행
main "$@"
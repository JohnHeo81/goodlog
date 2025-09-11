#!/bin/bash
# 🌊 GoodLog 개발환경 실행 테스트 스크립트

echo "🌊 GoodLog 개발환경 시작 중..."

# 1. 기존 컨테이너 정리
echo "📦 기존 컨테이너 정리 중..."
docker-compose down --volumes  # 기존 컨테이너와 볼륨 모두 삭제

# 2. 환경변수 파일 확인
echo "⚙️ 환경변수 파일 확인 중..."
if [ ! -f ".env" ]; then  # .env 파일이 없으면
    echo "❌ .env 파일이 없습니다. .env.example을 복사해서 .env 파일을 만드세요."
    echo "   cp .env.example .env"
    exit 1  # 스크립트 종료
fi

# 3. Docker 이미지 빌드
echo "🔨 Docker 이미지 빌드 중..."
docker-compose build --no-cache  # 캐시 없이 새로 빌드

# 4. 서비스 시작 (단계별)
echo "🚀 서비스 시작 중..."

# 데이터베이스 먼저 시작
echo "  📊 데이터베이스 시작 중..."
docker-compose up -d mariadb redis  # MariaDB와 Redis만 먼저 시작

# 데이터베이스 준비될 때까지 대기
echo "  ⏳ 데이터베이스 준비 중... (30초 대기)"
sleep 30  # 30초 대기

# 백엔드 시작
echo "  ⚙️ 백엔드 시작 중..."
docker-compose up -d backend  # 백엔드 시작

# 백엔드 준비될 때까지 대기
echo "  ⏳ 백엔드 준비 중... (60초 대기)"
sleep 60  # 60초 대기

# 프론트엔드 시작
echo "  🌐 프론트엔드 시작 중..."
docker-compose up -d frontend  # 프론트엔드 시작

# 5. 서비스 상태 확인
echo "🔍 서비스 상태 확인 중..."
docker-compose ps  # 실행 중인 컨테이너 목록 표시

# 6. 헬스체크
echo "🏥 헬스체크 실행 중..."

# MariaDB 연결 테스트
echo "  📊 MariaDB 연결 테스트..."
# .env 파일에서 환경변수 로드
source .env
docker-compose exec mariadb mysql -u root -p${DB_ROOT_PASSWORD} -e "SELECT 1;" 2>/dev/null
if [ $? -eq 0 ]; then  # 명령어 성공 시
    echo "  ✅ MariaDB 연결 성공"
else
    echo "  ❌ MariaDB 연결 실패"
fi

# Redis 연결 테스트
echo "  🔄 Redis 연결 테스트..."
docker-compose exec redis redis-cli ping 2>/dev/null
if [ $? -eq 0 ]; then
    echo "  ✅ Redis 연결 성공"
else
    echo "  ❌ Redis 연결 실패"
fi

# Backend 헬스체크 (최대 5번 시도)
echo "  ⚙️ Backend 헬스체크..."
for i in {1..5}; do  # 5번 반복
    response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator/health 2>/dev/null)
    if [ "$response" = "200" ]; then  # HTTP 200 응답 시
        echo "  ✅ Backend 헬스체크 성공"
        break
    else
        echo "  ⏳ Backend 시도 $i/5..."
        sleep 10  # 10초 대기 후 재시도
    fi
done

# Frontend 헬스체크
echo "  🌐 Frontend 헬스체크..."
response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:3000 2>/dev/null)
if [ "$response" = "200" ]; then
    echo "  ✅ Frontend 헬스체크 성공"
else
    echo "  ❌ Frontend 헬스체크 실패"
fi

# 7. 접속 정보 안내
echo ""
echo "🎉 GoodLog 개발환경 시작 완료!"
echo ""
echo "📋 접속 정보:"
echo "  🌐 Frontend:  http://localhost:3000"
echo "  ⚙️ Backend:   http://localhost:8080"
echo "  📊 MariaDB:   localhost:3306"
echo "  🔄 Redis:     localhost:6379"
echo ""
echo "📝 유용한 명령어:"
echo "  전체 로그 보기:     docker-compose logs -f"
echo "  특정 서비스 로그:   docker-compose logs -f backend"
echo "  서비스 중지:       docker-compose down"
echo "  완전 정리:         docker-compose down --volumes"
echo ""

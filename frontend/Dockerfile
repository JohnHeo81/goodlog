# GoodLog Frontend Dockerfile (테스트용 간단 버전)
FROM node:18-alpine AS builder

WORKDIR /app

# package.json과 package-lock.json 복사
COPY package*.json ./

# 의존성 설치 (개발용 포함)
RUN npm install

# 소스 코드 복사
COPY . .

# 빌드 실행
RUN npm run build

# Nginx 단계
FROM nginx:alpine

LABEL maintainer="goodlog-team"
LABEL description="GoodLog Frontend Web Server"

# curl 설치 (헬스체크용)
RUN apk add --no-cache curl

# 빌드된 파일 복사
COPY --from=builder /app/dist /usr/share/nginx/html

# Nginx 설정 복사
COPY nginx.conf /etc/nginx/nginx.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD curl -f http://localhost/ || exit 1

CMD ["nginx", "-g", "daemon off;"]

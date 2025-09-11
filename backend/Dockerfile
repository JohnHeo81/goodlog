# GoodLog Backend Dockerfile (테스트용 간단 버전)
FROM openjdk:17-jdk-slim AS builder

WORKDIR /app

# Gradle 파일들 복사 및 실행 권한 부여
COPY gradlew .
COPY gradle gradle  
COPY build.gradle .
COPY settings.gradle .

# gradlew 실행 권한 부여
RUN chmod +x gradlew

# 의존성 다운로드
RUN ./gradlew dependencies --no-daemon

# 소스 코드 복사
COPY src/ src/

# JAR 빌드
RUN ./gradlew bootJar --no-daemon

# 실행 단계
FROM openjdk:17-jdk-slim

WORKDIR /app

# curl 설치 (헬스체크용)
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# JAR 파일 복사
COPY --from=builder /app/build/libs/*.jar app.jar

# 포트 노출
EXPOSE 8080

# 헬스체크
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 애플리케이션 실행 (root 사용자로)
ENTRYPOINT ["java", "-jar", "app.jar"]

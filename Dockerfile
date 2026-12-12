# =============================================================
# 1단계: Builder Stage (빌드 환경)
# =============================================================
FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /build

# Gradle Wrapper 및 설정 파일 먼저 복사 (의존성 레이어 캐시 활용)
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

RUN chmod +x ./gradlew
# 의존성 먼저 다운로드 (소스 코드만 바뀌었을 때 재다운로드 방지)
RUN ./gradlew dependencies --no-daemon

# 소스 코드 복사 및 실행 가능한 JAR 빌드
COPY src src
RUN ./gradlew bootJar --no-daemon

# =============================================================
# 2단계: Runtime Stage (실행 환경)
# =============================================================
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Spring Boot 기본 설정 시 *-plain.jar 파일이 함께 생성되므로 명확히 제외하거나 단일 JAR만 복사
COPY --from=builder /build/build/libs/*-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

# Render 무료 플랜(512MB RAM) OOM 방지를 위해 힙 메모리 비율 제한
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

# syntax=docker/dockerfile:1
# Callog 백엔드(app 모듈) 이미지. 빌드 컨텍스트는 저장소 루트.
# 실행 단계는 2026-10 OCI 운영 이미지와 같다 (temurin 17 JRE, 사용자 10001, 포트 8083).
# Java 버전은 운영 이미지의 JAVA_VERSION=jdk-17.0.20.1+1 과 같게 고정한다 (2026-12-02 확인).

# ────────────────────────── 빌드 ──────────────────────────

FROM eclipse-temurin:17.0.20.1_1-jdk-jammy AS builder

WORKDIR /workspace

# 의존성 파일을 먼저 복사해 소스만 바뀌었을 때 Gradle 캐시를 재사용한다.
# settings.gradle이 모든 하위 모듈을 포함하므로 각 모듈의 build.gradle도 필요하다.
COPY backend/gradlew backend/build.gradle backend/settings.gradle ./
COPY backend/gradle ./gradle
COPY backend/app/build.gradle ./app/build.gradle
COPY backend/aijudge/build.gradle ./aijudge/build.gradle
COPY backend/matching-evaluation/build.gradle ./matching-evaluation/build.gradle
COPY backend/spring-gw/build.gradle ./spring-gw/build.gradle
COPY backend/eureka/build.gradle ./eureka/build.gradle

# Windows에서 체크아웃된 gradlew의 CRLF를 정리한다.
RUN sed -i 's/\r$//' ./gradlew && chmod +x ./gradlew

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :app:dependencies --no-daemon > /dev/null

# 실행 JAR에는 app 모듈의 main 소스만 필요하다.
COPY backend/app/src/main ./app/src/main

# 운영 jar와 같게 개발용·TLS 프로필 설정은 넣지 않는다
# (2026-10 운영 jar에는 application-dev.yml, application-tls.yml이 없음, 2026-12-02 확인).
RUN rm -f app/src/main/resources/application-dev.yml app/src/main/resources/application-tls.yml

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :app:bootJar --no-daemon \
    && cp app/build/libs/app-*-SNAPSHOT.jar /workspace/app.jar

# ────────────────────────── 실행 ──────────────────────────

FROM eclipse-temurin:17.0.20.1_1-jre-jammy AS runtime

WORKDIR /opt/callog

COPY --from=builder --chown=10001:10001 /workspace/app.jar /opt/callog/app.jar

USER 10001:10001

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "/opt/callog/app.jar"]

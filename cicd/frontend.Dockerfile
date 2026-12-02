# syntax=docker/dockerfile:1
# Callog 프론트엔드 이미지. 빌드 컨텍스트는 저장소 루트.
# nginx 설정(/api 프록시, ACME 경로)은 Helm 차트의 ConfigMap으로 넣는다.

# ────────────────────────── 빌드 ──────────────────────────

FROM node:24.13.0-slim AS builder

WORKDIR /workspace

COPY frontend/package.json frontend/package-lock.json ./

RUN --mount=type=cache,target=/root/.npm \
    npm ci

COPY frontend/index.html frontend/vite.config.js frontend/jsconfig.json \
     frontend/postcss.config.js frontend/tailwind.config.js ./
COPY frontend/public ./public
COPY frontend/plugins ./plugins
COPY frontend/src ./src

RUN npm run build

# ────────────────────────── 실행 ──────────────────────────
# 2026-10 OCI 운영 웹 이미지와 같은 nginx 버전 (운영 이미지 NGINX_VERSION=1.27.5, 2026-12-02 확인).

FROM nginx:1.27.5-alpine AS runtime

COPY --from=builder /workspace/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]

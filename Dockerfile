# syntax=docker/dockerfile:1
#
# Imagem única da aplicação: o frontend (React) é compilado e embutido no backend (Spring Boot),
# que serve a API em /api e as telas na raiz. Somente o banco de dados roda em outro contêiner.

# ---- Etapa 1: compila o frontend -------------------------------------------------------------
FROM node:22-bookworm-slim AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# ---- Etapa 2: compila o backend com o frontend embutido --------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app/backend
COPY backend/pom.xml ./
RUN mvn -B -ntp dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /app/frontend/dist ./src/main/resources/static
RUN mvn -B -ntp clean package -DskipTests

# ---- Etapa 3: imagem final, enxuta e sem privilégios de root --------------------------------
FROM eclipse-temurin:21-jre
RUN groupadd --system locaveic \
    && useradd --system --gid locaveic --home-dir /app locaveic \
    && mkdir -p /app /data/uploads \
    && chown -R locaveic:locaveic /app /data
WORKDIR /app
COPY --from=backend /app/backend/target/locaveic.jar /app/locaveic.jar

ENV TZ=America/Sao_Paulo \
    UPLOAD_DIR=/data/uploads \
    JAVA_OPTS=""

USER locaveic
EXPOSE 8080
VOLUME ["/data/uploads"]
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
    CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/8080' || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/locaveic.jar"]

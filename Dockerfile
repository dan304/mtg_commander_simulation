FROM node:22-bookworm-slim AS frontend
WORKDIR /frontend
COPY frontend/src/main/frontend/package*.json ./
RUN npm ci --legacy-peer-deps
COPY frontend/src/main/frontend/ ./
RUN npm run build -- --configuration production,docker

FROM maven:3.9-eclipse-temurin-25 AS backend
WORKDIR /build
COPY pom.xml ./
COPY backend/pom.xml backend/pom.xml
COPY backend/checkstyle.xml backend/checkstyle.xml
COPY webapp/pom.xml webapp/pom.xml
COPY backend/src/main/ backend/src/main/
COPY webapp/src/main/ webapp/src/main/
COPY docker/application.properties webapp/src/main/resources/application.properties
COPY --from=frontend /frontend/dist/commander-simulator/ webapp/src/main/resources/static/
RUN --mount=type=cache,target=/root/.m2 mvn -B -Dmaven.test.skip=true package

FROM eclipse-temurin:25-jre-noble
RUN apt-get update \
    && apt-get install -y --no-install-recommends postgresql-client \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /app/art-images /app/db-backups \
    && chown -R 10001:10001 /app
WORKDIR /app
COPY --from=backend --chown=10001:10001 /build/webapp/target/webapp-*.jar /app/app.jar
USER 10001:10001
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

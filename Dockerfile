# Part 1: build the pages. Node.js is used only here.
FROM node:24-alpine AS pages
WORKDIR /pages
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# Part 2: build the Java app, with the pages inside it.
FROM maven:3.9-eclipse-temurin-25 AS app
WORKDIR /app
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=pages /pages/dist ./src/main/resources/static
# The tests run before this, with "mvn verify". Inside this build there is no Docker for them.
RUN mvn --batch-mode --no-transfer-progress package -DskipTests

# Part 3: the final image holds only Java and the finished app.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN adduser -S -H todo
COPY --from=app /app/target/todo-app.jar ./
USER todo
EXPOSE 8080
# Fixed memory limits, so that the container stays under 384 MB:
# 128 MB for data (heap), 128 MB for classes, 40 MB for compiled code and 10 MB for buffers.
# The rest is for threads and for Java itself.
ENTRYPOINT ["java", \
    "-Xmx128m", \
    "-XX:MaxMetaspaceSize=128m", \
    "-XX:ReservedCodeCacheSize=40m", \
    "-XX:MaxDirectMemorySize=10m", \
    "-Xss512k", \
    "-XX:+UseSerialGC", \
    "-XX:+ExitOnOutOfMemoryError", \
    "-jar", "todo-app.jar"]

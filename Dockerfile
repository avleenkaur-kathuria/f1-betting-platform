# ---- Stage 1: build the jar (needs a full JDK + Gradle) ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy build files first: Docker caches the dependency download as long as these don't change.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies > /dev/null

COPY src src
# Tests are skipped here: they need Docker themselves (Testcontainers). Run them with ./gradlew test.
RUN ./gradlew --no-daemon bootJar -x test

# ---- Stage 2: small runtime image (JRE only, no build tools) ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Don't run as root inside the container.
RUN useradd --system --uid 1001 app
USER app

COPY --from=build /workspace/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# dependencies first, for layer caching
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies > /dev/null

COPY src src
# tests need Docker (Testcontainers), run them with ./gradlew test instead
RUN ./gradlew --no-daemon bootJar -x test

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --uid 1001 app
USER app

COPY --from=build /workspace/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

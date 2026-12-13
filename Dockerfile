FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY deploy/maven-settings.xml /root/.m2/settings.xml
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2/repository mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 library
COPY --from=build /build/target/campus-library-system-1.0.0.jar /app/app.jar
USER library
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

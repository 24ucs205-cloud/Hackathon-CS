
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests package

# Runtime needs JDK + gcc/g++ + node because CodeExecutionService compiles/runs
# participant submissions (C/C++/Java/JS). This is still demo-only, not a hardened sandbox.
FROM eclipse-temurin:17-jdk
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends gcc g++ nodejs \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]

FROM maven:3.10.2-eclipse-temurin-25 AS builder

RUN apt-get update && \
    apt-get install -y --no-install-recommends libatomic1 && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /build

COPY pom.xml .
COPY src ./src
COPY frontend ./frontend

RUN mvn clean package


FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=builder /build/target/flight-browser-0.0.1.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

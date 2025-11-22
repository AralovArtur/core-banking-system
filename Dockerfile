FROM gradle:8.8-jdk21 AS builder

WORKDIR /app
COPY . .

RUN gradle clean build -x test --no-daemon

FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
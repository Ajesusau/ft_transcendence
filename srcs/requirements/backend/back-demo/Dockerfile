# Usamos una imagen ligera de Alpine con Maven y Java 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline -B -T 1C

COPY src ./src

RUN mvn clean package -DskipTests -B -T 1C

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8081

CMD ["java", "-jar", "app.jar"]
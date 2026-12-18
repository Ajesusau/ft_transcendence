# Usamos una imagen ligera de Alpine con Maven y Java 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

COPY pom.xml .

RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline -B -T 1C

COPY src ./src

RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests -B -T 1C

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

CMD ["sh", "-c", "export VAULT_ROLE_ID=$(cat /vault/approle/role_id) && export VAULT_SECRET_ID=$(cat /vault/approle/secret_id) && java -jar app.jar"]
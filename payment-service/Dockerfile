FROM maven:3.9.0-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom files
COPY pom.xml .
COPY payment-service/pom.xml payment-service/

# Build payment service
RUN mvn clean package -pl payment-service -am -DskipTests

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copy JAR from builder
COPY --from=builder /app/payment-service/target/payment-service-1.0.0.jar app.jar

# Expose port
EXPOSE 8081

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

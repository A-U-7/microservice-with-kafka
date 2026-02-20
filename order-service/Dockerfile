FROM maven:3.9.0-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom files
COPY pom.xml .
COPY order-service/pom.xml order-service/

# Build order service
RUN mvn clean package -pl order-service -am -DskipTests

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copy JAR from builder
COPY --from=builder /app/order-service/target/order-service-1.0.0.jar app.jar

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

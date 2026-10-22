# Stage 1: Build the application using Maven and Java 21
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Copy Maven wrapper and pom.xml first to cache dependencies
COPY pom.xml .
COPY src ./src

# Build clean production package
RUN ./mvnw clean package -DskipTests

# Stage 2: Run the application on a lightweight runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create upload directories for notices and gallery items referenced in your manifest
RUN mkdir -p /app/uploads/notices /app/uploads/gallery

# Copy the built jar from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the application port
EXPOSE 8081

# Run Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]

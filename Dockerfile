# Stage 1: Build the application using Maven and Java 21
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy pom.xml and source files
COPY pom.xml .
COPY src ./src

# Build clean production package using standard maven
RUN mvn clean package -DskipTests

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

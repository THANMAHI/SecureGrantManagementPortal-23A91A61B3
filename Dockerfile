# Step 1: Build the application
FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /app

# Copy pom.xml and download dependencies to cache this layer
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the application JAR
COPY src ./src
RUN mvn package -DskipTests -B

# Step 2: Run the application
FROM eclipse-temurin:8-jre-alpine
WORKDIR /app

# Install curl for healthchecks
RUN apk add --no-cache curl

# Copy the built JAR from the build stage
COPY --from=build /app/target/grant-0.0.1-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8080

# Run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]

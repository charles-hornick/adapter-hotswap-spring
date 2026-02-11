# Build stage
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

# Install Maven
RUN apk add --no-cache maven

# Copy parent POM first (caching)
COPY pom.xml ./pom.xml

# Copy all module POMs (needed for dependency resolution)
COPY primary-service/pom.xml ./primary-service/pom.xml
COPY fallback-service/pom.xml ./fallback-service/pom.xml
COPY hotswap-demo/pom.xml ./hotswap-demo/pom.xml

# Create stub dirs so Maven doesn't complain about missing modules
RUN mkdir -p fallback-service/src/main/java hotswap-demo/src/main/java

# Download dependencies
RUN mvn dependency:go-offline -pl primary-service -am -B 2>/dev/null || true

# Copy source and build
COPY primary-service/src ./primary-service/src
RUN mvn package -pl primary-service -am -DskipTests -B -q

# Runtime stage
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/primary-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

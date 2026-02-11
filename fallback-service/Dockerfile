# Build stage
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app
RUN apk add --no-cache maven

COPY pom.xml ./pom.xml
COPY primary-service/pom.xml ./primary-service/pom.xml
COPY fallback-service/pom.xml ./fallback-service/pom.xml
COPY hotswap-demo/pom.xml ./hotswap-demo/pom.xml

RUN mkdir -p primary-service/src/main/java hotswap-demo/src/main/java
RUN mvn dependency:go-offline -pl fallback-service -am -B 2>/dev/null || true

COPY fallback-service/src ./fallback-service/src
RUN mvn package -pl fallback-service -am -DskipTests -B -q

# Runtime stage
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/fallback-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]

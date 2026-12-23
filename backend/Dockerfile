# Step 1: build the jar. The tests need a database, so GitHub Actions runs them instead
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh ./mvnw --batch-mode dependency:go-offline
COPY src src
RUN sh ./mvnw --batch-mode -DskipTests package

# Step 2: a smaller image with only Java and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar
USER nobody
ENV SPRING_PROFILES_ACTIVE=live
# Render's free plan has 512 MB of memory and a tenth of a processor. Java's heap may use half
# the memory, and the other two options almost halve the time it takes to start
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-jar", "app.jar"]

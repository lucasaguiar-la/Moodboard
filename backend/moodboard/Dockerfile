FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
# O processo roda sem privilégios de root
RUN useradd --system --uid 10001 --no-create-home app
COPY --from=build --chown=app:app /app/target/moodboard-0.0.1-SNAPSHOT.jar app.jar
USER app
EXPOSE 8421
ENTRYPOINT ["java", "-jar", "app.jar"]

# =====================================================================
# Backend Spring Boot — image de production (Java 17, Maven)
# Étape 1 : compilation | Étape 2 : exécution (JRE seul, sans sources)
# =====================================================================

# --- Étape 1 : compilation ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -B -DskipTests package

# --- Étape 2 : exécution ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

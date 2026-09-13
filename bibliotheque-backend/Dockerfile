# Étapes de construction : JDK 8 uniquement.
# Spring Boot 2.4.5 + Lombok 1.18.18 ne compilent pas avec un JDK récent
# (Lombok s'appuie sur des API internes de javac, déplacées après Java 8).
# On garde le pom.xml intact (contrainte de l'épreuve) et on construit avec
# un ancien JDK : c'est la stratégie retenue, documentée dans epreuve/RAPPORT.md.
FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:8-jre-alpine
WORKDIR /app
COPY --from=build /app/target/bibliotheque-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

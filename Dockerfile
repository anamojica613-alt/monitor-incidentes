# Etapa 1: compilar el tablero (Angular)
FROM node:24 AS tablero
WORKDIR /tablero
COPY tablero/package*.json ./
RUN npm ci
COPY tablero/ ./
RUN npm run build

# Etapa 2: compilar la API (Maven)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
COPY --from=tablero /tablero/dist/tablero/browser/ src/main/resources/static/
RUN mvn -B package -DskipTests

# Etapa 3: ejecutar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

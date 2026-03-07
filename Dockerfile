FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /app/app/target/*.jar web-system-personal-account-app-1.0.0.jar
ENTRYPOINT ["java","-jar","web-system-personal-account-app-1.0.0.jar"]
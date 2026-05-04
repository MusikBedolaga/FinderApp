FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /w
COPY pom.xml .
COPY backend/finder-common backend/finder-common
COPY backend/auth-service backend/auth-service
RUN mvn -q -pl backend/auth-service -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
USER root
RUN apk add --no-cache curl
WORKDIR /app
COPY --from=build /w/backend/auth-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]

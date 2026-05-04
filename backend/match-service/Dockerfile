FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /w
COPY pom.xml .
COPY backend/finder-common backend/finder-common
COPY backend/match-service backend/match-service
RUN mvn -q -pl backend/match-service -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
USER root
RUN apk add --no-cache curl
WORKDIR /app
COPY --from=build /w/backend/match-service/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java","-jar","/app/app.jar"]

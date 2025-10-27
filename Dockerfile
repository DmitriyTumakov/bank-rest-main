FROM maven:4.0.0-rc-4-eclipse-temurin-17-alpine AS app
COPY pom.xml /app/
WORKDIR /app/
RUN mvn dependency:go-offline
COPY src /app/src/
RUN mvn clean package -DskipTests

FROM openjdk:17-alpine
WORKDIR /app
ARG JAR_FILE=/app/target/*.jar
COPY --from=app $JAR_FILE /opt/bank-rest/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/bank-rest/app.jar"]
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY voyra-bootstrap/pom.xml voyra-bootstrap/pom.xml
RUN mvn -B -DskipTests dependency:go-offline
COPY voyra-bootstrap/src voyra-bootstrap/src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/voyra-bootstrap/target/voyra-bootstrap-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

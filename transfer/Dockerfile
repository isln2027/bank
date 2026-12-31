FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

COPY mvnw .
COPY pom.xml .
COPY lombok.config .
COPY .mvn .mvn
COPY src ./src

COPY transfer/pom.xml ./transfer/pom.xml
COPY lombok.config ./transfer/lombok.config

COPY account/pom.xml ./account/pom.xml
COPY cash/pom.xml ./cash/pom.xml
COPY notification/pom.xml ./notification/pom.xml
COPY ui/pom.xml ./ui/pom.xml
COPY gateway/pom.xml ./gateway/pom.xml

COPY account-api-spec.yml ./account-api-spec.yml
COPY cash-api-spec.yml ./cash-api-spec.yml
COPY transfer-api-spec.yml ./transfer-api-spec.yml
COPY kafka-api/pom.xml ./kafka-api/pom.xml

RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B -pl transfer -am

COPY transfer/src ./transfer/src
COPY kafka-api/src ./kafka-api/src
RUN ./mvnw -B clean package -DskipTests -pl transfer -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/transfer/target/transfer-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8181
ENTRYPOINT ["java", "-jar", "app.jar"]

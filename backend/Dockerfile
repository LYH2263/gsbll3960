FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY settings.xml /root/.m2/settings.xml
COPY pom.xml ./

COPY src ./src
RUN mvn -s /root/.m2/settings.xml clean package -DskipTests -B

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=Asia/Shanghai

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
ARG MODULE
RUN mvn -B -ntp -pl ${MODULE} -am package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
ENV SPRING_CLOUD_CONFIG_URI=http://config-server:8888
ARG MODULE
COPY --from=build /workspace/${MODULE}/target/${MODULE}-1.0.0.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]

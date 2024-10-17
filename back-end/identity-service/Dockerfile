FROM maven:latest as builder
WORKDIR /identity-service
COPY . .
RUN --mount=type=cache,id=maven,target=/root/.m2 \
    mvn clean package -pl identity-service -am -DskipTests
FROM openjdk:17-alpine
WORKDIR /identity-service
EXPOSE 8080
COPY --from=builder /identity-service/identity-service/target/*.jar ./identity-service.jar
CMD ["java", "-jar" ,"identity-service.jar"]
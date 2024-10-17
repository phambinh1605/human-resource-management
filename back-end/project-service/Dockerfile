FROM maven:latest as builder
WORKDIR /project-service
COPY . .
RUN --mount=type=cache,id=maven,target=/root/.m2 \
    mvn clean package -DskipTests
FROM openjdk:17-alpine
WORKDIR /project-service
EXPOSE 8082
COPY --from=builder /project-service/project-service/target/*.jar ./project-service.jar
CMD ["java", "-jar" ,"project-service.jar"]
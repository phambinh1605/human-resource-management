FROM maven:latest as builder
WORKDIR /profile-service
COPY . .
RUN --mount=type=cache,id=maven,target=/root/.m2 \
    mvn clean package -DskipTests
FROM openjdk:17-alpine
WORKDIR /profile-service
EXPOSE 8081
COPY --from=builder /profile-service/profile-service/target/*.jar ./profile-service.jar
CMD ["java", "-jar" ,"profile-service.jar"]
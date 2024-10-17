FROM maven:latest as builder
WORKDIR /work-service
COPY . .
RUN --mount=type=cache,id=maven,target=/root/.m2 \
    mvn clean package -DskipTests
FROM openjdk:17-alpine
WORKDIR /work-service
EXPOSE 8083
COPY --from=builder /work-service/work-service/target/*.jar ./work-service.jar
CMD ["java", "-jar" ,"work-service.jar"]
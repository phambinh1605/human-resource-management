FROM maven:latest as builder
WORKDIR /eureka-server
COPY . .
RUN --mount=type=cache,id=maven,target=/root/.m2 \
    mvn clean package -DskipTests
FROM openjdk:17-alpine
WORKDIR /eureka-server
EXPOSE 8761
COPY --from=builder /eureka-server/eureka-server/target/*.jar ./eureka-server.jar
CMD ["java", "-jar" ,"eureka-server.jar"]
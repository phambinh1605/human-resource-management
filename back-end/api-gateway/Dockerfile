FROM maven:latest as builder
WORKDIR /api-gateway
COPY . .
RUN --mount=type=cache,id=maven,target=/root/.m2 \
    mvn clean package -DskipTests
FROM openjdk:17-alpine
WORKDIR /api-gateway
EXPOSE 4040
COPY --from=builder /api-gateway/api-gateway/target/*.jar ./api-gateway.jar
CMD ["java", "-jar" ,"api-gateway.jar"]
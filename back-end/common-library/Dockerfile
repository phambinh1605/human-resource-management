FROM maven:latest as builder
WORKDIR /common-library
COPY . .
# Build the common library
RUN mvn clean package -DskipTests

FROM openjdk:17-alpine
WORKDIR /common-library
COPY --from=builder /common-library/target/*.jar ./common-library.jar
CMD ["java", "-jar" ,"common-library.jar"]
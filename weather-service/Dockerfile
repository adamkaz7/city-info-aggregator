FROM maven:3.10.2-eclipse-temurin-21
WORKDIR /app
COPY pom.xml ./
COPY src/ src/
RUN mvn -DskipTests package && mv target/*-SNAPSHOT.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]